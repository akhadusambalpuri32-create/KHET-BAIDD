package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.model.AppLanguage
import com.example.model.LeafDiagnosis
import com.example.model.LeafHealthStatus
import com.example.model.LocalizedStrings
import com.example.model.WesternOdishaCrop
import com.example.model.WesternOdishaCrops
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject

private const val TAG = "LeafDoctorRepository"

data class GeneratedSpeechAudio(
    val bytes: ByteArray,
    val mimeType: String
)

class LeafDoctorRepository {

    private val diagnosisSchema = Schema.obj(
        properties = mapOf(
            "healthStatus" to Schema.enumeration(
                values = listOf("HEALTHY", "DISEASED", "NOT_A_LEAF"),
                description = "HEALTHY if the leaf is healthy, DISEASED if it shows any disease, pest damage, or nutrient deficiency, or NOT_A_LEAF if the image does not show a plant leaf."
            ),
            "healthBadgeLabel" to Schema.string(
                description = "Short badge label in the target language (e.g. Healthy Leaf or Diseased / Needs Attention)."
            ),
            "visualObservation" to Schema.string(
                description = "One-sentence visual observation note describing leaf color, spots, lesions, pests, or overall vigor in the target language."
            ),
            "cropOrPlantName" to Schema.string(
                description = "Likely crop, grain, vegetable, or flower name (e.g., Paddy / Rice, Brinjal, Tomato, Marigold, Moong, Cotton) in the target language."
            ),
            "diseaseName" to Schema.string(
                description = "Common name of the likely leaf disease, nutrient deficiency, or pest issue (or healthy leaf status name if healthy) in the target language."
            ),
            "visibleSymptoms" to Schema.string(
                description = "Clear description of the visible symptoms on the leaf in the target language."
            ),
            "cause" to Schema.string(
                description = "Clear explanation of why this occurs (fungus, bacteria, virus, sap-sucking insects, waterlogging, poor drainage, nutrient deficiency, weather/humidity, or good care if healthy) in the target language."
            ),
            "remedyName" to Schema.string(
                description = "Specific recommended medicine, fungicide, pesticide, nutrient spray, or maintenance care name in the target language."
            ),
            "dosageAndQuantity" to Schema.string(
                description = "Exact practical dosage and quantity (e.g. ml per liter of water or grams per liter of water), spray timing, and safety note in the target language."
            ),
            "organicAlternative" to Schema.string(
                description = "A practical organic or farmer-friendly home remedy (such as Neem oil 1500 ppm at 3 ml/L water, baking soda spray, buttermilk spray, or compost care) in the target language."
            ),
            "preventionTips" to Schema.array(
                items = Schema.string(),
                description = "3 to 4 short, practical prevention tips in the target language."
            ),
            "farmerGreeting" to Schema.string(
                description = "A brief, warm 1-sentence greeting addressing the farmer/student in the target language."
            )
        )
    )

    private val schemaGenerationConfig by lazy {
        generationConfig {
            responseMimeType = "application/json"
            responseSchema = diagnosisSchema
            temperature = 0.25f
        }
    }

    // Use high-volume gemini-3.5-flash-lite first to avoid exhausting the stricter 20/day free-tier limit on gemini-3.8-flash
    private val primaryLiteModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = schemaGenerationConfig
        )
    }

    private val secondaryFlashModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = schemaGenerationConfig
        )
    }

    @OptIn(PublicPreviewAPI::class)
    private val ttsModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.1-flash-tts-preview",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
                speechConfig = SpeechConfig(Voice("Aoede"))
            }
        )
    }

    @Volatile
    private var skipPrimaryLiteForQuota: Boolean = false

    @Volatile
    private var skipSecondaryFlashForQuota: Boolean = false

    @Volatile
    private var cloudTtsCooldownUntilMs: Long = 0L

    fun isCloudTtsAvailableNow(): Boolean =
        System.currentTimeMillis() >= cloudTtsCooldownUntilMs

    suspend fun analyzeLeaf(
        bitmap: Bitmap,
        language: AppLanguage,
        selectedCrop: WesternOdishaCrop = WesternOdishaCrops.AUTO
    ): LeafDiagnosis {
        val strings = LocalizedStrings.get(language)
        val prompt = buildPrompt(language, selectedCrop)

        try {
            val jsonText = withTimeout(60_000L) {
                generateWithModelFallback(bitmap = bitmap, prompt = prompt)
            }
            return parseDiagnosisJson(jsonText, language)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Leaf analysis timed out", e)
            throw IllegalStateException(strings.highDemandError)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Leaf analysis failed", e)
            if (isQuotaExceededError(e)) {
                val retryHint = Regex("retry in ([0-9a-zA-Z.]+)", RegexOption.IGNORE_CASE)
                    .find(e.message ?: "")
                    ?.groupValues?.getOrNull(1)
                val suffix = if (!retryHint.isNullOrBlank()) " ($retryHint)" else ""
                throw IllegalStateException("${strings.quotaExceededError}$suffix")
            }
            if (isTransientDemandError(e)) {
                throw IllegalStateException(strings.highDemandError)
            }
            throw IllegalStateException(
                e.localizedMessage ?: "Failed to analyze leaf image. Please try again."
            )
        }
    }

    suspend fun generateFluentIndianSpeech(
        spokenText: String,
        language: AppLanguage,
        timeoutMs: Long = 3_500L
    ): GeneratedSpeechAudio? {
        if (spokenText.isBlank() || !isCloudTtsAvailableNow()) {
            return null
        }

        val accentDirective = when (language) {
            AppLanguage.SAMBALPURI ->
                "Speak naturally, warmly, and fluently in an authentic Western Odisha Sambalpuri (Kosli) Indian tone with clear village-advisor rhythm:"
            AppLanguage.ODIA ->
                "Speak naturally and fluently in a warm Indian Odia accent:"
            AppLanguage.HINDI ->
                "Speak naturally and fluently in a warm Indian Hindi accent:"
            AppLanguage.ENGLISH ->
                "Speak naturally and fluently in a clear Indian English accent:"
        }

        return try {
            coroutineScope {
                val ttsDeferred = async {
                    val response = ttsModel.generateContent("$accentDirective $spokenText")
                    val parts = response.candidates.firstOrNull()?.content?.parts.orEmpty()
                    val audioPart = parts.filterIsInstance<InlineDataPart>().firstOrNull()
                    if (audioPart != null && audioPart.inlineData.isNotEmpty()) {
                        GeneratedSpeechAudio(
                            bytes = audioPart.inlineData,
                            mimeType = audioPart.mimeType
                        )
                    } else {
                        null
                    }
                }

                val result = withTimeoutOrNull(timeoutMs) {
                    ttsDeferred.await()
                }
                if (result == null) {
                    // Cancel in background without blocking fallback to on-device Indian TTS
                    ttsDeferred.cancel()
                    cloudTtsCooldownUntilMs = System.currentTimeMillis() + 90_000L
                    Log.w(TAG, "Cloud TTS timed out after ${timeoutMs}ms, switching immediately to on-device Indian TTS")
                }
                result
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val cooldownMs = if (isQuotaExceededError(e)) 30 * 60_000L else 90_000L
            cloudTtsCooldownUntilMs = System.currentTimeMillis() + cooldownMs
            Log.w(TAG, "Cloud TTS generation failed, switching to on-device Indian TTS", e)
            null
        }
    }

    private suspend fun generateWithModelFallback(
        bitmap: Bitmap,
        prompt: String
    ): String {
        val modelQueue = buildList<Pair<String, GenerativeModel>> {
            if (!skipPrimaryLiteForQuota) {
                add("gemini-3.5-flash-lite" to primaryLiteModel)
            }
            if (!skipSecondaryFlashForQuota) {
                add("gemini-3.8-flash" to secondaryFlashModel)
            }
            // If both were flagged earlier in session, still allow one fresh attempt in case quota reset
            if (isEmpty()) {
                add("gemini-3.5-flash-lite" to primaryLiteModel)
                add("gemini-3.8-flash" to secondaryFlashModel)
            }
        }

        var lastError: Exception? = null

        for ((modelName, model) in modelQueue) {
            var attempt = 0
            while (attempt < 2) {
                attempt++
                try {
                    val response = model.generateContent(
                        content {
                            image(bitmap)
                            text(prompt)
                        }
                    )
                    val text = response.text
                    if (!text.isNullOrBlank()) {
                        // Reset quota flag on success
                        if (modelName == "gemini-3.5-flash-lite") skipPrimaryLiteForQuota = false
                        if (modelName == "gemini-3.8-flash") skipSecondaryFlashForQuota = false
                        return text
                    }
                    lastError = IllegalStateException("AI returned an empty response.")
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    lastError = e
                    Log.w(TAG, "$modelName attempt $attempt failed: ${e.message}")
                    if (isQuotaExceededError(e)) {
                        if (modelName == "gemini-3.5-flash-lite") skipPrimaryLiteForQuota = true
                        if (modelName == "gemini-3.8-flash") skipSecondaryFlashForQuota = true
                        // Do NOT retry the same quota-exhausted model; move immediately to next model
                        break
                    } else if (isTransientDemandError(e) && attempt == 1) {
                        delay(900L)
                    } else if (isTransientDemandError(e)) {
                        // Move to alternate model
                        break
                    } else {
                        throw e
                    }
                }
            }
        }

        throw lastError ?: IllegalStateException("AI service is temporarily unavailable.")
    }

    private fun isQuotaExceededError(e: Throwable): Boolean {
        val msg = (e.message ?: "") + " " + (e.cause?.message ?: "")
        val lower = msg.lowercase()
        return lower.contains("quota exceeded") ||
            lower.contains("exceeded your current quota") ||
            lower.contains("free_tier_requests") ||
            lower.contains("free tier") ||
            lower.contains("resource_exhausted") ||
            lower.contains("rate limit") ||
            lower.contains("429")
    }

    private fun isTransientDemandError(e: Throwable): Boolean {
        val msg = (e.message ?: "") + " " + (e.cause?.message ?: "")
        val lower = msg.lowercase()
        return lower.contains("high demand") ||
            lower.contains("spike in demand") ||
            lower.contains("temporarily") ||
            lower.contains("try again later") ||
            lower.contains("unavailable") ||
            lower.contains("overloaded") ||
            lower.contains("503") ||
            lower.contains("500")
    }

    private fun buildPrompt(
        language: AppLanguage,
        selectedCrop: WesternOdishaCrop
    ): String = buildString {
        appendLine("You are 'Khet Baid' (ଖେତ୍ ବୈଦ୍), an expert agricultural scientist and crop leaf doctor for a school science exhibition ('Bal Vaigyanik Pradarshani — AI for Better Life') serving farmers in Western Odisha (Sambalpur, Bargarh, Balangir, Sonepur, Jharsuguda, Sundargarh, Kalahandi, Nuapada).")
        appendLine("Inspect the provided image carefully.")
        appendLine()
        appendLine("WESTERN ODISHA CROPS, GRAINS, VEGETABLES & FLOWERS CONTEXT:")
        appendLine("Support all Western Odisha crops, grains, pulses, oilseeds, vegetables, cash crops, fruits, and flowers including:")
        appendLine("- Grains & Millets: Paddy/Rice (ଧାନ — Blast, Brown Spot, Bacterial Leaf Blight, Sheath Blight, Tungro, Stem Borer/BPH), Maize (ମକା), Finger Millet/Ragi (ମାଣ୍ଡିଆ).")
        appendLine("- Pulses & Oilseeds: Green Gram/Moong (ମୁଗ), Black Gram/Urad (ବିରି), Pigeon Pea/Arhar (ହରଡ଼), Groundnut (ଚିନାବାଦାମ୍ — Tikka leaf spot), Mustard (ସୋରିଷ), Sesame (ରାଶି).")
        appendLine("- Vegetables: Brinjal/Eggplant (ବାଇଗଣ୍ — Phomopsis blight, Little leaf, Bacterial wilt, Shoot & fruit borer, Whitefly/Jassid), Tomato (ଟମାଟୋ/ବିଲାତି — Early/Late blight, Leaf curl virus, Septoria leaf spot), Chili (ମରିଚ୍/ଲଙ୍କା — Leaf curl, Anthracnose, Thrips/Mites), Okra (ଭେଣ୍ଡି — Yellow vein mosaic), Pointed Gourd/Parwal (ପୋଟଳ), Bitter Gourd (କଲରା), Ridge Gourd (ଜହ୍ନି), Cabbage/Cauliflower (କୋବି), Potato (ଆଲୁ), Onion (ପିଆଜ୍), Pumpkin (କଖାରୁ).")
        appendLine("- Flowers: Marigold (ଗେଣ୍ଡୁ ଫୁଲ୍ — Alternaria leaf spot, Powdery mildew, Red spider mite), Rose (ଗୋଲାପ୍ — Black spot, Powdery mildew, Aphids/Thrips), Hibiscus (ମନ୍ଦାର — Leaf spot, Mealybug), Jasmine (ମଲ୍ଲି), Chrysanthemum (ସେବତୀ).")
        appendLine("- Cash Crops & Fruits: Cotton (କପା), Turmeric (ହଳଦୀ — Leaf blotch/spot), Sugarcane (ଆଖୁ), Banana (କଦଳୀ — Sigatoka), Mango (ଆମ୍ବ), Papaya (ଅମୃତଭଣ୍ଡା).")
        if (selectedCrop.aiHint.isNotBlank()) {
            appendLine()
            appendLine("USER-SELECTED CROP HINT: The farmer/student indicated this leaf is from: ${selectedCrop.aiHint}. Use this crop context unless the image clearly shows something completely different (such as a non-leaf object).")
        }
        appendLine()
        appendLine("CRITICAL LANGUAGE REQUIREMENT:")
        appendLine("Write EVERY SINGLE text field in the JSON response in: ${language.promptInstruction}")
        appendLine("Do NOT mix languages unnecessarily except keeping standard medicine/fungicide names recognizable if helpful (e.g., Neem Oil 1500 ppm, Mancozeb 75% WP, Tricyclazole 75% WP, Carbendazim, Copper Oxychloride, Imidacloprid).")
        appendLine()
        appendLine("DIAGNOSTIC RULES:")
        appendLine("1. If the image is NOT a plant or crop leaf, set healthStatus to 'NOT_A_LEAF' and politely ask the user to capture or upload a clear crop leaf photo.")
        appendLine("2. If the leaf looks healthy and green without spots, curling, chlorosis, mildew, or pest damage, set healthStatus to 'HEALTHY', explain why it looks healthy, and give simple preventive care & balanced nutrition tips.")
        appendLine("3. If the leaf shows any disease, fungal/bacterial spot, blight, powdery mildew, rust, mosaic/leaf curl virus, yellowing/nutrient deficiency, or insect/aphid/mite/chewing damage, set healthStatus to 'DISEASED' and provide:")
        appendLine("   - Clear common disease/issue name and visible symptoms")
        appendLine("   - Practical cause (pathogen, pest, waterlogging/drainage, or weather)")
        appendLine("   - Specific medicine/remedy name AND exact dosage/quantity per liter of water (e.g., 2 g/L or 3 ml/L) plus spray timing (morning/evening) and basic safety care")
        appendLine("   - An accessible organic/home alternative")
        appendLine("   - 3 to 4 practical prevention tips for Western Odisha farmers.")
    }

    private fun parseDiagnosisJson(
        jsonString: String,
        language: AppLanguage
    ): LeafDiagnosis {
        val json = JSONObject(jsonString)
        val statusRaw = json.optString("healthStatus", "DISEASED").uppercase()
        val status = when (statusRaw) {
            "HEALTHY" -> LeafHealthStatus.HEALTHY
            "NOT_A_LEAF" -> LeafHealthStatus.NOT_A_LEAF
            else -> LeafHealthStatus.DISEASED
        }

        val tipsArray = json.optJSONArray("preventionTips")
        val tips = buildList {
            if (tipsArray != null) {
                for (i in 0 until tipsArray.length()) {
                    val tip = tipsArray.optString(i).trim()
                    if (tip.isNotEmpty()) add(tip)
                }
            }
        }

        return LeafDiagnosis(
            language = language,
            healthStatus = status,
            healthBadgeLabel = json.optString("healthBadgeLabel"),
            visualObservation = json.optString("visualObservation"),
            cropOrPlantName = json.optString("cropOrPlantName"),
            diseaseName = json.optString("diseaseName"),
            visibleSymptoms = json.optString("visibleSymptoms"),
            cause = json.optString("cause"),
            remedyName = json.optString("remedyName"),
            dosageAndQuantity = json.optString("dosageAndQuantity"),
            organicAlternative = json.optString("organicAlternative"),
            preventionTips = tips,
            farmerGreeting = json.optString("farmerGreeting")
        )
    }
}
