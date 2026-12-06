package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.ai.LeafDoctorRepository
import com.example.model.AppLanguage
import com.example.model.DiagnosisUiState
import com.example.model.LeafDiagnosis
import com.example.model.LeafSource
import com.example.model.LocalizedStrings
import com.example.model.WesternOdishaCrop
import com.example.model.WesternOdishaCrops
import com.example.util.LeafImageUtils
import com.example.util.TtsManager
import com.example.util.TtsUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KhetBaidUiModel(
    val selectedLanguage: AppLanguage = AppLanguage.SAMBALPURI,
    val selectedCrop: WesternOdishaCrop = WesternOdishaCrops.AUTO,
    val selectedBitmap: Bitmap? = null,
    val selectedSource: LeafSource? = null,
    val uiState: DiagnosisUiState = DiagnosisUiState.Idle,
    val isLanguageUpdating: Boolean = false,
    val noticeBanner: String? = null
)

class KhetBaidViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LeafDoctorRepository()
    private val ttsManager = TtsManager(application, repository)

    private val diagnosisCache = mutableMapOf<String, LeafDiagnosis>()
    private var currentBitmapHash: String = ""
    private var analysisJob: Job? = null

    private val _uiModel = MutableStateFlow(KhetBaidUiModel())
    val uiModel: StateFlow<KhetBaidUiModel> = _uiModel.asStateFlow()

    val ttsState: StateFlow<TtsUiState> = ttsManager.state

    private fun cacheKey(bitmapHash: String, language: AppLanguage, crop: WesternOdishaCrop): String =
        "$bitmapHash:${language.name}:${crop.id}"

    fun selectLanguage(language: AppLanguage) {
        if (_uiModel.value.selectedLanguage == language) return
        ttsManager.stop()
        ttsManager.clearNotice()
        ttsManager.refreshLanguageNotice(language)

        val currentCrop = _uiModel.value.selectedCrop
        val cached = diagnosisCache[cacheKey(currentBitmapHash, language, currentCrop)]
        if (cached != null) {
            _uiModel.update {
                it.copy(
                    selectedLanguage = language,
                    uiState = DiagnosisUiState.Success(cached),
                    isLanguageUpdating = false,
                    noticeBanner = null
                )
            }
            ttsManager.prewarmDiagnosis(cached, viewModelScope)
            return
        }

        val currentBitmap = _uiModel.value.selectedBitmap
        val hadResult = _uiModel.value.uiState is DiagnosisUiState.Success

        _uiModel.update {
            it.copy(
                selectedLanguage = language,
                noticeBanner = null
            )
        }

        if (hadResult && currentBitmap != null) {
            runAnalysis(
                bitmap = currentBitmap,
                bitmapHash = currentBitmapHash,
                language = language,
                crop = currentCrop,
                isLanguageSwitch = true
            )
        }
    }

    fun selectCrop(crop: WesternOdishaCrop) {
        if (_uiModel.value.selectedCrop.id == crop.id) return
        ttsManager.stop()
        val language = _uiModel.value.selectedLanguage
        val cached = diagnosisCache[cacheKey(currentBitmapHash, language, crop)]
        val hadResult = _uiModel.value.uiState is DiagnosisUiState.Success
        val currentBitmap = _uiModel.value.selectedBitmap

        _uiModel.update {
            it.copy(
                selectedCrop = crop,
                uiState = if (cached != null) DiagnosisUiState.Success(cached) else if (hadResult) it.uiState else DiagnosisUiState.Idle,
                noticeBanner = null
            )
        }

        if (hadResult && cached == null && currentBitmap != null) {
            runAnalysis(
                bitmap = currentBitmap,
                bitmapHash = currentBitmapHash,
                language = language,
                crop = crop,
                isLanguageSwitch = false
            )
        }
    }

    fun onImageFromUri(context: Context, uri: Uri, source: LeafSource) {
        analysisJob?.cancel()
        ttsManager.stop()
        ttsManager.clearNotice()

        viewModelScope.launch {
            val bitmap = LeafImageUtils.decodeScaledBitmapFromUri(context, uri)
            if (bitmap == null) {
                val strings = LocalizedStrings.get(_uiModel.value.selectedLanguage)
                _uiModel.update {
                    it.copy(noticeBanner = strings.errorTitle)
                }
                return@launch
            }
            currentBitmapHash = LeafImageUtils.computeBitmapHash(bitmap)
            _uiModel.update {
                it.copy(
                    selectedBitmap = bitmap,
                    selectedSource = source,
                    uiState = DiagnosisUiState.Idle,
                    isLanguageUpdating = false,
                    noticeBanner = null
                )
            }
        }
    }

    fun onLoadSample(context: Context, healthy: Boolean) {
        analysisJob?.cancel()
        ttsManager.stop()
        ttsManager.clearNotice()

        viewModelScope.launch {
            val resId = if (healthy) {
                R.drawable.img_sample_healthy_leaf
            } else {
                R.drawable.img_sample_diseased_leaf
            }
            val bitmap = LeafImageUtils.decodeScaledBitmapFromDrawable(context, resId) ?: return@launch
            currentBitmapHash = if (healthy) "sample_healthy" else "sample_diseased"
            _uiModel.update {
                it.copy(
                    selectedBitmap = bitmap,
                    selectedSource = if (healthy) LeafSource.SAMPLE_HEALTHY else LeafSource.SAMPLE_DISEASED,
                    uiState = DiagnosisUiState.Idle,
                    isLanguageUpdating = false,
                    noticeBanner = null
                )
            }
        }
    }

    fun analyzeLeaf() {
        val bitmap = _uiModel.value.selectedBitmap ?: return
        val language = _uiModel.value.selectedLanguage
        val crop = _uiModel.value.selectedCrop
        val cached = diagnosisCache[cacheKey(currentBitmapHash, language, crop)]
        if (cached != null) {
            _uiModel.update { it.copy(uiState = DiagnosisUiState.Success(cached), noticeBanner = null) }
            ttsManager.prewarmDiagnosis(cached, viewModelScope)
            return
        }
        runAnalysis(
            bitmap = bitmap,
            bitmapHash = currentBitmapHash,
            language = language,
            crop = crop,
            isLanguageSwitch = false
        )
    }

    private fun runAnalysis(
        bitmap: Bitmap,
        bitmapHash: String,
        language: AppLanguage,
        crop: WesternOdishaCrop,
        isLanguageSwitch: Boolean
    ) {
        analysisJob?.cancel()
        ttsManager.stop()
        ttsManager.clearNotice()

        analysisJob = viewModelScope.launch {
            _uiModel.update {
                if (isLanguageSwitch) {
                    it.copy(isLanguageUpdating = true, noticeBanner = null)
                } else {
                    it.copy(uiState = DiagnosisUiState.Loading, isLanguageUpdating = false, noticeBanner = null)
                }
            }
            try {
                val diagnosis = repository.analyzeLeaf(
                    bitmap = bitmap,
                    language = language,
                    selectedCrop = crop
                )
                diagnosisCache[cacheKey(bitmapHash, language, crop)] = diagnosis
                _uiModel.update {
                    it.copy(
                        uiState = DiagnosisUiState.Success(diagnosis),
                        isLanguageUpdating = false
                    )
                }
                ttsManager.prewarmDiagnosis(diagnosis, viewModelScope)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiModel.update {
                    it.copy(
                        uiState = DiagnosisUiState.Error(
                            e.localizedMessage ?: "Failed to analyze leaf."
                        ),
                        isLanguageUpdating = false
                    )
                }
            }
        }
    }

    fun toggleSpeakDiagnosis() {
        val success = _uiModel.value.uiState as? DiagnosisUiState.Success ?: return
        val state = ttsManager.state.value
        if (state.isSpeaking || state.isPreparingAudio) {
            ttsManager.stop()
        } else {
            ttsManager.speakDiagnosis(success.diagnosis, viewModelScope)
        }
    }

    fun dismissVoiceNotice() {
        ttsManager.clearNotice()
    }

    fun showCameraPermissionDeniedNotice() {
        val strings = LocalizedStrings.get(_uiModel.value.selectedLanguage)
        _uiModel.update { it.copy(noticeBanner = strings.cameraPermissionDenied) }
    }

    fun dismissNoticeBanner() {
        _uiModel.update { it.copy(noticeBanner = null) }
    }

    fun reset() {
        analysisJob?.cancel()
        ttsManager.stop()
        ttsManager.clearNotice()
        currentBitmapHash = ""
        _uiModel.update {
            it.copy(
                selectedCrop = WesternOdishaCrops.AUTO,
                selectedBitmap = null,
                selectedSource = null,
                uiState = DiagnosisUiState.Idle,
                isLanguageUpdating = false,
                noticeBanner = null
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
