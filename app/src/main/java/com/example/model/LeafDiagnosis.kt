package com.example.model

enum class LeafHealthStatus {
    HEALTHY,
    DISEASED,
    NOT_A_LEAF
}

enum class LeafSource {
    CAMERA,
    GALLERY,
    SAMPLE_HEALTHY,
    SAMPLE_DISEASED
}

data class LeafDiagnosis(
    val language: AppLanguage,
    val healthStatus: LeafHealthStatus,
    val healthBadgeLabel: String,
    val visualObservation: String,
    val cropOrPlantName: String,
    val diseaseName: String,
    val visibleSymptoms: String,
    val cause: String,
    val remedyName: String,
    val dosageAndQuantity: String,
    val organicAlternative: String,
    val preventionTips: List<String>,
    val farmerGreeting: String
)

sealed interface DiagnosisUiState {
    data object Idle : DiagnosisUiState
    data object Loading : DiagnosisUiState
    data class Success(val diagnosis: LeafDiagnosis) : DiagnosisUiState
    data class Error(val message: String) : DiagnosisUiState
}
