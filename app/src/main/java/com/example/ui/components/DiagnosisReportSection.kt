package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.DiagnosisUiState
import com.example.model.LeafDiagnosis
import com.example.model.LeafHealthStatus
import com.example.model.UiStrings
import com.example.ui.theme.AlertBlushBg
import com.example.ui.theme.AlertBorder
import com.example.ui.theme.AmberBorder
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.HarvestAmber
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.MintMist
import com.example.ui.theme.MutedMossText
import com.example.ui.theme.SkyInfoBg
import com.example.ui.theme.SkyInfoBlue
import com.example.ui.theme.SkyInfoBorder
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SoftSageBorder
import com.example.ui.theme.TerracottaAlert
import com.example.ui.theme.WarmMarigoldBg

@Composable
fun DiagnosisReportSection(
    uiState: DiagnosisUiState,
    strings: UiStrings,
    isLanguageUpdating: Boolean,
    voiceFallbackNotice: String?,
    onDismissVoiceNotice: () -> Unit,
    onRetry: () -> Unit,
    onShare: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (voiceFallbackNotice != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("voice_fallback_banner"),
                shape = RoundedCornerShape(16.dp),
                color = WarmMarigoldBg,
                border = BorderStroke(1.5.dp, AmberBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = HarvestAmber,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = voiceFallbackNotice,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismissVoiceNotice) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss",
                            tint = MutedMossText
                        )
                    }
                }
            }
        }

        if (isLanguageUpdating) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = SkyInfoBg,
                border = BorderStroke(1.dp, SkyInfoBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = strings.translatingSubtitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = SkyInfoBlue
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp)),
                        color = SkyInfoBlue
                    )
                }
            }
        }

        when (uiState) {
            DiagnosisUiState.Idle -> {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, SoftSageBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MintMist),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFlorist,
                                contentDescription = null,
                                tint = ForestEmerald,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Text(
                            text = strings.emptyReportTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = ForestEmerald,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = strings.emptyReportBody,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MutedMossText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            DiagnosisUiState.Loading -> {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, SoftSageBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(48.dp),
                            color = ForestEmerald,
                            strokeWidth = 4.dp
                        )
                        Text(
                            text = strings.loadingTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = ForestEmerald,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = strings.loadingSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedMossText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            is DiagnosisUiState.Error -> {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = AlertBlushBg,
                    border = BorderStroke(1.5.dp, AlertBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = TerracottaAlert,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = strings.errorTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = TerracottaAlert
                            )
                        }
                        Text(
                            text = uiState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Button(
                            onClick = onRetry,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("retry_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TerracottaAlert,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = strings.retryBtn)
                        }
                    }
                }
            }

            is DiagnosisUiState.Success -> {
                StructuredDiagnosisCards(
                    diagnosis = uiState.diagnosis,
                    strings = strings,
                    onShare = onShare,
                    onBackToHome = onBackToHome
                )
            }
        }
    }
}

@Composable
private fun StructuredDiagnosisCards(
    diagnosis: LeafDiagnosis,
    strings: UiStrings,
    onShare: () -> Unit,
    onBackToHome: () -> Unit
) {
    val isHealthy = diagnosis.healthStatus == LeafHealthStatus.HEALTHY
    val isNotLeaf = diagnosis.healthStatus == LeafHealthStatus.NOT_A_LEAF

    val statusBg = when (diagnosis.healthStatus) {
        LeafHealthStatus.HEALTHY -> MintMist
        LeafHealthStatus.DISEASED -> AlertBlushBg
        LeafHealthStatus.NOT_A_LEAF -> WarmMarigoldBg
    }
    val statusBorder = when (diagnosis.healthStatus) {
        LeafHealthStatus.HEALTHY -> SoftSageBorder
        LeafHealthStatus.DISEASED -> AlertBorder
        LeafHealthStatus.NOT_A_LEAF -> AmberBorder
    }
    val statusAccent = when (diagnosis.healthStatus) {
        LeafHealthStatus.HEALTHY -> ForestEmerald
        LeafHealthStatus.DISEASED -> TerracottaAlert
        LeafHealthStatus.NOT_A_LEAF -> HarvestAmber
    }
    val statusIcon = when (diagnosis.healthStatus) {
        LeafHealthStatus.HEALTHY -> Icons.Rounded.CheckCircle
        LeafHealthStatus.DISEASED -> Icons.Rounded.WarningAmber
        LeafHealthStatus.NOT_A_LEAF -> Icons.Rounded.Info
    }
    val fallbackStatusText = when (diagnosis.healthStatus) {
        LeafHealthStatus.HEALTHY -> strings.healthyStatusFallback
        LeafHealthStatus.DISEASED -> strings.diseasedStatusFallback
        LeafHealthStatus.NOT_A_LEAF -> strings.notLeafStatusFallback
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Health Status Badge + Visual Observation Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("health_status_card"),
            shape = RoundedCornerShape(20.dp),
            color = statusBg,
            border = BorderStroke(1.5.dp, statusBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (diagnosis.farmerGreeting.isNotBlank()) {
                    Text(
                        text = diagnosis.farmerGreeting,
                        style = MaterialTheme.typography.titleMedium,
                        color = statusAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = statusAccent,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = statusIcon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = diagnosis.healthBadgeLabel.ifBlank { fallbackStatusText },
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (diagnosis.cropOrPlantName.isNotBlank()) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, statusBorder)
                        ) {
                            Text(
                                text = "${strings.cropLabel}: ${diagnosis.cropOrPlantName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                if (diagnosis.visualObservation.isNotBlank()) {
                    Text(
                        text = "${strings.observationLabel}: ${diagnosis.visualObservation}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (!isNotLeaf) {
            // 2. Disease Name & Visible Symptoms Card
            DiagnosisSectionCard(
                title = strings.diseaseNameHeader,
                icon = Icons.Rounded.Biotech,
                accentColor = if (isHealthy) LeafGreen else TerracottaAlert,
                containerColor = MaterialTheme.colorScheme.surface,
                borderColor = SoftSageBorder,
                modifier = Modifier.testTag("disease_name_card")
            ) {
                Text(
                    text = diagnosis.diseaseName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = if (isHealthy) ForestEmerald else TerracottaAlert,
                    fontWeight = FontWeight.Bold
                )
                if (diagnosis.visibleSymptoms.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${strings.symptomsLabel}: ${diagnosis.visibleSymptoms}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // 3. Cause Card
            DiagnosisSectionCard(
                title = strings.causeHeader,
                icon = Icons.Rounded.Info,
                accentColor = SkyInfoBlue,
                containerColor = SkyInfoBg,
                borderColor = SkyInfoBorder,
                modifier = Modifier.testTag("cause_card")
            ) {
                Text(
                    text = diagnosis.cause,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // 4. Solution with Medicine / Remedy Name & Quantity Card
            DiagnosisSectionCard(
                title = strings.solutionHeader,
                icon = Icons.Rounded.MedicalServices,
                accentColor = ForestEmerald,
                containerColor = MintMist,
                borderColor = SoftSageBorder,
                modifier = Modifier.testTag("solution_card")
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, SoftSageBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${strings.medicineLabel}:",
                            style = MaterialTheme.typography.labelLarge,
                            color = ForestEmerald
                        )
                        Text(
                            text = diagnosis.remedyName,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${strings.dosageLabel}:",
                            style = MaterialTheme.typography.labelLarge,
                            color = ForestEmerald
                        )
                        Text(
                            text = diagnosis.dosageAndQuantity,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (diagnosis.organicAlternative.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = WarmMarigoldBg,
                        border = BorderStroke(1.dp, AmberBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Spa,
                                contentDescription = null,
                                tint = HarvestAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = strings.organicLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF8A4B00)
                                )
                                Text(
                                    text = diagnosis.organicAlternative,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // 5. Prevention Tips Card
            if (diagnosis.preventionTips.isNotEmpty()) {
                DiagnosisSectionCard(
                    title = strings.preventionHeader,
                    icon = Icons.Rounded.Shield,
                    accentColor = LeafGreen,
                    containerColor = SoftCreamSurface,
                    borderColor = SoftSageBorder,
                    modifier = Modifier.testTag("prevention_card")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        diagnosis.preventionTips.forEachIndexed { index, tip ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(ForestEmerald),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = tip,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Common Bottom Report Actions: Share, Back, Home
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onShare,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("report_share_button"),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                border = BorderStroke(1.5.dp, SoftSageBorder)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = ForestEmerald
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = strings.shareBtn, color = ForestEmerald)
            }

            OutlinedButton(
                onClick = onBackToHome,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("report_back_home_button"),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MintMist,
                    contentColor = ForestEmerald
                ),
                border = BorderStroke(1.5.dp, ForestEmerald)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = strings.homeBtn, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DiagnosisSectionCard(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.5.dp, borderColor),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            }
            content()
        }
    }
}
