package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.ai.GeneratedSpeechAudio
import com.example.ai.LeafDoctorRepository
import com.example.model.AppLanguage
import com.example.model.LeafDiagnosis
import com.example.model.LocalizedStrings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.resume

private const val TAG = "TtsManager"

data class TtsUiState(
    val isEngineReady: Boolean = false,
    val isPreparingAudio: Boolean = false,
    val isSpeaking: Boolean = false,
    val fallbackNotice: String? = null
)

class TtsManager(
    context: Context,
    private val repository: LeafDoctorRepository
) {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private var playbackJob: Job? = null
    private val playbackToken = AtomicLong(0L)
    private val audioCache = ConcurrentHashMap<String, GeneratedSpeechAudio>()
    private val inflightPart1 = ConcurrentHashMap<String, Deferred<GeneratedSpeechAudio?>>()

    private val _state = MutableStateFlow(TtsUiState())
    val state: StateFlow<TtsUiState> = _state.asStateFlow()

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _state.value = _state.value.copy(
                            isPreparingAudio = false,
                            isSpeaking = true,
                            fallbackNotice = null
                        )
                    }

                    override fun onDone(utteranceId: String?) {
                        _state.value = _state.value.copy(
                            isPreparingAudio = false,
                            isSpeaking = false
                        )
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _state.value = _state.value.copy(
                            isPreparingAudio = false,
                            isSpeaking = false
                        )
                    }
                })
                _state.value = _state.value.copy(isEngineReady = true)
            } else {
                Log.w(TAG, "TextToSpeech init failed with status=$status")
                _state.value = _state.value.copy(isEngineReady = false)
            }
        }
    }

    fun prewarmDiagnosis(diagnosis: LeafDiagnosis, scope: CoroutineScope) {
        if (!repository.isCloudTtsAvailableNow()) return
        val (part1Text, _) = buildSpokenSegments(diagnosis)
        if (part1Text.isBlank()) return
        val part1Key = "${diagnosis.language.name}:p1:${part1Text.hashCode()}"
        if (audioCache.containsKey(part1Key) || inflightPart1.containsKey(part1Key)) return

        val deferred = scope.async {
            try {
                repository.generateFluentIndianSpeech(
                    spokenText = part1Text,
                    language = diagnosis.language,
                    timeoutMs = 7_000L
                )?.also { audio ->
                    audioCache[part1Key] = audio
                }
            } finally {
                inflightPart1.remove(part1Key)
            }
        }
        inflightPart1[part1Key] = deferred
    }

    fun speakDiagnosis(diagnosis: LeafDiagnosis, scope: CoroutineScope) {
        stop()
        val token = playbackToken.incrementAndGet()
        val (part1Text, part2Text) = buildSpokenSegments(diagnosis)
        val fullText = listOf(part1Text, part2Text).filter { it.isNotBlank() }.joinToString(" ")

        playbackJob = scope.launch {
            _state.value = _state.value.copy(
                isPreparingAudio = true,
                isSpeaking = false,
                fallbackNotice = null
            )

            try {
                // Tier 1 (Zero-Delay Prewarmed or Fast Cloud TTS):
                // 1) Instant hit from audioCache (0ms)
                // 2) Short await on already-running prewarm (max 2.2s)
                // 3) Tight fresh fetch (max 3.0s) before instant on-device Sambalpuri fallback
                val part1Key = "${diagnosis.language.name}:p1:${part1Text.hashCode()}"
                val part1Audio = audioCache[part1Key]
                    ?: inflightPart1[part1Key]?.let { running ->
                        withTimeoutOrNull(2_200L) { running.await() }
                    }
                    ?: repository.generateFluentIndianSpeech(
                        spokenText = part1Text,
                        language = diagnosis.language,
                        timeoutMs = 3_000L
                    )?.also { audioCache[part1Key] = it }

                if (token != playbackToken.get()) return@launch

                if (part1Audio != null) {
                    // Start prefetching Part 2 in parallel while Part 1 plays
                    val part2Key = "${diagnosis.language.name}:p2:${part2Text.hashCode()}"
                    val part2Deferred: Deferred<GeneratedSpeechAudio?>? = if (part2Text.isNotBlank()) {
                        async {
                            audioCache[part2Key]
                                ?: repository.generateFluentIndianSpeech(
                                    spokenText = part2Text,
                                    language = diagnosis.language,
                                    timeoutMs = 12_000L
                                )?.also { audioCache[part2Key] = it }
                        }
                    } else {
                        null
                    }

                    val part1Completed = playGeneratedAudioAndAwait(
                        audio = part1Audio,
                        partIndex = 1,
                        expectedToken = token
                    )

                    if (!part1Completed || token != playbackToken.get()) {
                        part2Deferred?.cancel()
                        return@launch
                    }

                    val part2Audio = part2Deferred?.await()
                    if (token != playbackToken.get()) return@launch

                    if (part2Audio != null) {
                        playGeneratedAudioAndAwait(
                            audio = part2Audio,
                            partIndex = 2,
                            expectedToken = token
                        )
                    } else if (part2Text.isNotBlank()) {
                        // Finish Part 2 cleanly with on-device Indian TTS if Cloud Part 2 was unavailable
                        speakWithOnDeviceIndianTts(diagnosis, part2Text, token)
                    }
                    if (token == playbackToken.get()) {
                        _state.value = _state.value.copy(
                            isPreparingAudio = false,
                            isSpeaking = false
                        )
                    }
                    return@launch
                }

                // Tier 2 & 3: Instant On-Device Indian TTS (native or-IN, or phonetic hi-IN, or en-IN)
                speakWithOnDeviceIndianTts(diagnosis, fullText, token)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Error during speech playback, falling back to on-device Indian TTS", e)
                if (token == playbackToken.get()) {
                    speakWithOnDeviceIndianTts(diagnosis, fullText, token)
                }
            }
        }
    }

    private suspend fun playGeneratedAudioAndAwait(
        audio: GeneratedSpeechAudio,
        partIndex: Int,
        expectedToken: Long
    ): Boolean {
        val outFile = withContext(Dispatchers.IO) {
            try {
                val lowerMime = audio.mimeType.lowercase()
                val (fileExt, playableBytes) = when {
                    lowerMime.contains("l16") || lowerMime.contains("pcm") -> {
                        val sampleRate = Regex("rate=(\\d+)").find(lowerMime)
                            ?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 24000
                        "wav" to wrapPcm16AsWav(audio.bytes, sampleRate)
                    }
                    lowerMime.contains("wav") -> "wav" to audio.bytes
                    lowerMime.contains("ogg") -> "ogg" to audio.bytes
                    lowerMime.contains("aac") -> "aac" to audio.bytes
                    else -> "mp3" to audio.bytes
                }

                File(appContext.cacheDir, "khet_baid_voice_part$partIndex.$fileExt").apply {
                    writeBytes(playableBytes)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to write Gemini TTS audio file", e)
                null
            }
        } ?: return false

        return withContext(Dispatchers.Main) {
            if (expectedToken != playbackToken.get()) return@withContext false

            suspendCancellableCoroutine { cont ->
                var playerRef: MediaPlayer? = null

                fun finish(success: Boolean) {
                    if (cont.isActive) cont.resume(success)
                }

                cont.invokeOnCancellation {
                    try {
                        playerRef?.stop()
                    } catch (_: Exception) {
                    }
                    try {
                        playerRef?.release()
                    } catch (_: Exception) {
                    }
                    if (mediaPlayer === playerRef) {
                        mediaPlayer = null
                    }
                }

                try {
                    mediaPlayer?.release()
                    val player = MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build()
                        )
                        setDataSource(outFile.absolutePath)
                        setOnPreparedListener { mp ->
                            if (expectedToken != playbackToken.get()) {
                                mp.release()
                                finish(false)
                                return@setOnPreparedListener
                            }
                            _state.value = _state.value.copy(
                                isPreparingAudio = false,
                                isSpeaking = true,
                                fallbackNotice = null
                            )
                            mp.start()
                        }
                        setOnCompletionListener { mp ->
                            mp.release()
                            if (mediaPlayer === mp) mediaPlayer = null
                            finish(true)
                        }
                        setOnErrorListener { mp, what, extra ->
                            Log.w(TAG, "MediaPlayer error what=$what extra=$extra")
                            mp.release()
                            if (mediaPlayer === mp) mediaPlayer = null
                            _state.value = _state.value.copy(
                                isPreparingAudio = false,
                                isSpeaking = false
                            )
                            finish(false)
                            true
                        }
                        prepareAsync()
                    }
                    playerRef = player
                    mediaPlayer = player
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to initialize MediaPlayer", e)
                    finish(false)
                }
            }
        }
    }

    private suspend fun speakWithOnDeviceIndianTts(
        diagnosis: LeafDiagnosis,
        spokenText: String,
        expectedToken: Long
    ) {
        // Wait briefly (up to 1.5s) if TextToSpeech service is still binding
        var waitedMs = 0
        while (!_state.value.isEngineReady && waitedMs < 1500) {
            if (expectedToken != playbackToken.get()) return
            delay(150L)
            waitedMs += 150
        }

        val engine = tts
        val strings = LocalizedStrings.get(diagnosis.language)

        if (engine == null || !_state.value.isEngineReady) {
            _state.value = _state.value.copy(
                isPreparingAudio = false,
                isSpeaking = false,
                fallbackNotice = strings.voiceUnavailableNote
            )
            return
        }

        val resolvedCall: Pair<Locale, String>? = resolveOnDeviceLocaleAndText(engine, diagnosis.language, spokenText)
        if (resolvedCall == null) {
            _state.value = _state.value.copy(
                isPreparingAudio = false,
                isSpeaking = false,
                fallbackNotice = strings.voiceUnavailableNote
            )
            return
        }

        val (chosenLocale, preparedText) = resolvedCall
        val maxLen = TextToSpeech.getMaxSpeechInputLength().coerceAtLeast(1000)
        val trimmedText = if (preparedText.length > maxLen) {
            preparedText.substring(0, maxLen)
        } else {
            preparedText
        }

        val result = withContext(Dispatchers.Main) {
            if (expectedToken != playbackToken.get()) return@withContext TextToSpeech.ERROR
            engine.language = chosenLocale
            val rate = when (diagnosis.language) {
                AppLanguage.SAMBALPURI -> 0.96f
                AppLanguage.ENGLISH -> 0.96f
                else -> 0.94f
            }
            val pitch = if (diagnosis.language == AppLanguage.SAMBALPURI) 1.04f else 1.02f
            engine.setSpeechRate(rate)
            engine.setPitch(pitch)
            engine.speak(trimmedText, TextToSpeech.QUEUE_FLUSH, null, "khet_baid_utterance_$expectedToken")
        }

        if (result == TextToSpeech.ERROR) {
            Log.w(TAG, "TextToSpeech.speak returned ERROR for locale=$chosenLocale")
            if (expectedToken == playbackToken.get()) {
                _state.value = _state.value.copy(
                    isPreparingAudio = false,
                    isSpeaking = false,
                    fallbackNotice = strings.voiceUnavailableNote
                )
            }
            return
        }

        // Watchdog in case device TTS engine never triggers UtteranceProgressListener.onStart within 3s
        delay(3_000L)
        if (expectedToken == playbackToken.get() && _state.value.isPreparingAudio && !_state.value.isSpeaking) {
            _state.value = _state.value.copy(
                isPreparingAudio = false,
                isSpeaking = false,
                fallbackNotice = strings.voiceUnavailableNote
            )
        }
    }

    private fun resolveOnDeviceLocaleAndText(
        engine: TextToSpeech,
        language: AppLanguage,
        spokenText: String
    ): Pair<Locale, String>? {
        val targetLocale = language.ttsLocale
        if (isLocaleReady(engine, targetLocale)) {
            return targetLocale to spokenText
        }

        val baseLocale = Locale.forLanguageTag(targetLocale.language)
        if (isLocaleReady(engine, baseLocale)) {
            return baseLocale to spokenText
        }

        if (language == AppLanguage.SAMBALPURI || language == AppLanguage.ODIA) {
            val hindiIndian = Locale.forLanguageTag("hi-IN")
            val hindiBase = Locale.forLanguageTag("hi")
            val chosenHindi = when {
                isLocaleReady(engine, hindiIndian) -> hindiIndian
                isLocaleReady(engine, hindiBase) -> hindiBase
                else -> null
            }
            if (chosenHindi != null) {
                val useSambalpuriTone = (language == AppLanguage.SAMBALPURI)
                return chosenHindi to transliterateOdiaToDevanagariPhonetic(
                    input = spokenText,
                    sambalpuriTone = useSambalpuriTone
                )
            }
        }

        if (language == AppLanguage.ENGLISH) {
            val englishIndian = Locale.forLanguageTag("en-IN")
            val englishBase = Locale.forLanguageTag("en")
            val chosenEnglish = when {
                isLocaleReady(engine, englishIndian) -> englishIndian
                isLocaleReady(engine, englishBase) -> englishBase
                else -> null
            }
            if (chosenEnglish != null) {
                return chosenEnglish to spokenText
            }
        }

        return null
    }

    private fun isLocaleReady(engine: TextToSpeech, locale: Locale): Boolean {
        val status = engine.isLanguageAvailable(locale)
        return status != TextToSpeech.LANG_MISSING_DATA &&
            status != TextToSpeech.LANG_NOT_SUPPORTED
    }

    private fun buildSpokenSegments(diagnosis: LeafDiagnosis): Pair<String, String> =
        buildSpokenSegmentsForDiagnosis(diagnosis)

    fun stop() {
        playbackToken.incrementAndGet()
        playbackJob?.cancel()
        playbackJob = null
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        _state.value = _state.value.copy(
            isPreparingAudio = false,
            isSpeaking = false
        )
    }

    fun clearNotice() {
        _state.value = _state.value.copy(fallbackNotice = null)
    }

    fun refreshLanguageNotice(language: AppLanguage) {
        _state.value = _state.value.copy(fallbackNotice = null)
    }

    fun shutdown() {
        stop()
        tts?.shutdown()
        tts = null
    }

    private fun wrapPcm16AsWav(pcmData: ByteArray, sampleRate: Int): ByteArray {
        val channels = 1
        val bitsPerSample = 16
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8
        val totalDataLen = pcmData.size + 36

        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(totalDataLen)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM subchunk size
            putShort(1) // PCM audio format
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort(blockAlign.toShort())
            putShort(bitsPerSample.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(pcmData.size)
        }.array()

        return ByteArrayOutputStream(44 + pcmData.size).apply {
            write(header)
            write(pcmData)
        }.toByteArray()
    }

    companion object {
        fun buildSpokenSegmentsForDiagnosis(diagnosis: LeafDiagnosis): Pair<String, String> {
            val endPunct = if (diagnosis.language == AppLanguage.ENGLISH) "." else "।"
            val sep = "$endPunct "

            val part1 = buildString {
                if (diagnosis.farmerGreeting.isNotBlank()) {
                    append(diagnosis.farmerGreeting.trimEnd('.', '।')).append(sep)
                }
                if (diagnosis.cropOrPlantName.isNotBlank()) {
                    append(diagnosis.cropOrPlantName).append(": ")
                }
                val badge = diagnosis.healthBadgeLabel.ifBlank { diagnosis.diseaseName }
                if (badge.isNotBlank()) {
                    append(badge.trimEnd('.', '।')).append(sep)
                }
                if (diagnosis.diseaseName.isNotBlank() && diagnosis.diseaseName != badge) {
                    append(diagnosis.diseaseName.trimEnd('.', '।')).append(sep)
                }
                if (diagnosis.remedyName.isNotBlank()) {
                    append(diagnosis.remedyName.trimEnd('.', '।')).append(sep)
                }
                if (diagnosis.dosageAndQuantity.isNotBlank()) {
                    append(diagnosis.dosageAndQuantity.trimEnd('.', '।')).append(endPunct)
                }
            }.trim()

            val part2 = buildString {
                if (diagnosis.cause.isNotBlank()) {
                    append(diagnosis.cause.trimEnd('.', '।')).append(sep)
                }
                if (diagnosis.organicAlternative.isNotBlank()) {
                    append(diagnosis.organicAlternative.trimEnd('.', '।')).append(sep)
                }
                val topTips = diagnosis.preventionTips.take(2)
                if (topTips.isNotEmpty()) {
                    append(topTips.joinToString(sep) { it.trimEnd('.', '।') }).append(endPunct)
                }
            }.trim()

            return part1 to part2
        }

        /**
         * Maps Odia Unicode characters (U+0B00..U+0B7F) to their phonetic Devanagari
         * equivalents (U+0900..U+097F) so Indian Hindi TTS (hi-IN) speaks natural Sambalpuri
         * immediately without delay when an Odia voice pack is not installed or cloud audio times out.
         */
        fun transliterateOdiaToDevanagariPhonetic(
            input: String,
            sambalpuriTone: Boolean = true
        ): String {
            val out = StringBuilder(input.length + 16)
            var i = 0
            while (i < input.length) {
                val ch = input[i]
                // Strip ZWNJ / ZWJ so words like ରୋଗ୍‌ଧରା speak smoothly as a single word
                if (ch == '\u200C' || ch == '\u200D') {
                    i++
                    continue
                }

                // Sambalpuri phonology: କ୍ଷ (Ka + Halant + Ssa) -> ख्य (e.g., ଲକ୍ଷଣ୍ -> लख्यन्)
                if (sambalpuriTone &&
                    ch == '\u0B15' &&
                    i + 2 < input.length &&
                    input[i + 1] == '\u0B4D' &&
                    input[i + 2] == '\u0B37'
                ) {
                    out.append("ख्य")
                    i += 3
                    continue
                }

                // Sambalpuri/Odia ଋ / ୃ -> रु / ्रु (e.g., କୃଷି -> क्रुसि)
                if (sambalpuriTone && ch == '\u0B0B') {
                    out.append("रु")
                    i++
                    continue
                }
                if (sambalpuriTone && ch == '\u0B43') {
                    out.append("\u094Dरु")
                    i++
                    continue
                }

                // Standalone Odia ଯ (not preceded by halant ୍) is pronounced 'ज' (e.g., ଯେନ୍ତା -> जेन्ता, ଯତନ୍ -> जतन्)
                if (ch == '\u0B2F') {
                    val precededByHalant = i > 0 && input[i - 1] == '\u0B4D'
                    out.append(if (precededByHalant) '\u092F' else '\u091C')
                    i++
                    continue
                }

                // Sambalpuri soft sibilant: ଶ and ଷ soften to स unless ଷ is in ଷ୍ଟ/ଷ୍ଠ/ଷ୍ଣ/ଷ୍ପ
                if (sambalpuriTone && (ch == '\u0B36' || ch == '\u0B37')) {
                    val isRetroflexCluster = ch == '\u0B37' &&
                        i + 2 < input.length &&
                        input[i + 1] == '\u0B4D' &&
                        (input[i + 2] == '\u0B1F' || input[i + 2] == '\u0B20' || input[i + 2] == '\u0B23' || input[i + 2] == '\u0B2A')
                    out.append(if (isRetroflexCluster) '\u0937' else '\u0938')
                    i++
                    continue
                }

                val code = ch.code
                val mapped: Char = when (code) {
                    in 0x0B01..0x0B03,
                    in 0x0B05..0x0B0C,
                    in 0x0B0F..0x0B10,
                    in 0x0B13..0x0B28,
                    in 0x0B2A..0x0B30,
                    in 0x0B32..0x0B33,
                    in 0x0B35..0x0B39,
                    0x0B3C,
                    in 0x0B3E..0x0B44,
                    in 0x0B47..0x0B48,
                    in 0x0B4B..0x0B4D,
                    0x0B5C, 0x0B5D,
                    in 0x0B66..0x0B6F -> (code - 0x0200).toChar()
                    0x0B5F -> '\u092F' // Odia YY -> Devanagari Ya
                    0x0B71 -> '\u0935' // Odia Wa -> Devanagari Va
                    0x0B3D -> '\u093D' // Avagraha
                    0x0B60 -> '\u0960' // Vocalic RR
                    0x0B61 -> '\u0961' // Vocalic LL
                    0x0B70 -> ' '      // Isshar
                    else -> ch
                }
                out.append(mapped)
                i++
            }
            return out.toString()
        }
    }
}
