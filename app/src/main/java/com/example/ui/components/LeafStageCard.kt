package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.CropCategory
import com.example.model.LeafSource
import com.example.model.UiStrings
import com.example.model.WesternOdishaCrop
import com.example.model.WesternOdishaCrops
import com.example.ui.theme.AlertBlushBg
import com.example.ui.theme.AlertBorder
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.HarvestAmber
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.MintMist
import com.example.ui.theme.MutedMossText
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SoftSageBorder
import com.example.ui.theme.TerracottaAlert

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeafStageAndControlsCard(
    bitmap: Bitmap?,
    source: LeafSource?,
    selectedLanguage: AppLanguage,
    selectedCrop: WesternOdishaCrop,
    strings: UiStrings,
    isAnalyzing: Boolean,
    hasDiagnosis: Boolean,
    isPreparingAudio: Boolean,
    isSpeaking: Boolean,
    onSelectCrop: (WesternOdishaCrop) -> Unit,
    onOpenCamera: () -> Unit,
    onUploadImage: () -> Unit,
    onLoadHealthySample: () -> Unit,
    onLoadDiseasedSample: () -> Unit,
    onAnalyzeLeaf: () -> Unit,
    onToggleVoice: () -> Unit,
    onReset: () -> Unit,
    onPrintReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAllCropsSheet by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, SoftSageBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.leafStageTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (source != null) {
                    val sourceLabel = when (source) {
                        LeafSource.CAMERA -> strings.sourceCameraTag
                        LeafSource.GALLERY -> strings.sourceGalleryTag
                        LeafSource.SAMPLE_HEALTHY -> strings.sourceHealthySampleTag
                        LeafSource.SAMPLE_DISEASED -> strings.sourceDiseasedSampleTag
                    }
                    Surface(
                        color = MintMist,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, SoftSageBorder)
                    ) {
                        Text(
                            text = sourceLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = ForestEmerald,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Leaf Preview Frame
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(SoftCreamSurface)
                    .border(1.5.dp, SoftSageBorder, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (bitmap != null) {
                    val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = strings.leafStageTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(MintMist),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Eco,
                                contentDescription = null,
                                tint = ForestEmerald,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Text(
                            text = strings.leafStagePlaceholderTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = strings.leafStagePlaceholderHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedMossText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Western Odisha Crop / Grain / Flower Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Grass,
                            contentDescription = null,
                            tint = ForestEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.cropSelectorTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    TextButton(
                        onClick = { showAllCropsSheet = true },
                        modifier = Modifier.testTag("all_crops_button"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = ForestEmerald
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.moreCropsBtn,
                            style = MaterialTheme.typography.labelMedium,
                            color = ForestEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                val visibleChips = remember(selectedCrop) {
                    if (WesternOdishaCrops.quickChips.any { it.id == selectedCrop.id }) {
                        WesternOdishaCrops.quickChips
                    } else {
                        listOf(WesternOdishaCrops.AUTO, selectedCrop) +
                            WesternOdishaCrops.quickChips.drop(1)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    visibleChips.forEach { crop ->
                        val isSelected = crop.id == selectedCrop.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectCrop(crop) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("crop_chip_${crop.id}"),
                            label = {
                                Text(
                                    text = crop.displayName(selectedLanguage),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            leadingIcon = if (isSelected) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForestEmerald,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color(0xFFFFE082),
                                containerColor = SoftCreamSurface,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = SoftSageBorder,
                                selectedBorderColor = ForestEmerald
                            )
                        )
                    }
                }
            }

            // Input Row 1: Camera & Upload
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onOpenCamera,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("camera_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MintMist,
                        contentColor = ForestEmerald
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.openCameraBtn,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FilledTonalButton(
                    onClick = onUploadImage,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("upload_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MintMist,
                        contentColor = ForestEmerald
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.uploadImageBtn,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Input Row 2: Demo Samples (Healthy & Diseased)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onLoadHealthySample,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("sample_healthy_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = LeafGreen
                    ),
                    border = BorderStroke(1.5.dp, SoftSageBorder)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Eco,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.sampleHealthyBtn,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onLoadDiseasedSample,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("sample_diseased_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = AlertBlushBg,
                        contentColor = TerracottaAlert
                    ),
                    border = BorderStroke(1.5.dp, AlertBorder)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BugReport,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.sampleDiseasedBtn,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Primary Analyze Action Button
            Button(
                onClick = onAnalyzeLeaf,
                enabled = bitmap != null && !isAnalyzing,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("analyze_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestEmerald,
                    contentColor = Color.White,
                    disabledContainerColor = SoftSageBorder,
                    disabledContentColor = MutedMossText
                )
            ) {
                if (isAnalyzing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = strings.analyzingBtn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = Color(0xFFFFE082)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = strings.analyzeBtn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Secondary Action Buttons: Voice, Print, Reset
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val voiceActive = isSpeaking || isPreparingAudio
                OutlinedButton(
                    onClick = onToggleVoice,
                    enabled = hasDiagnosis,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("listen_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (voiceActive) Color(0xFFFFF8E7) else Color.White,
                        contentColor = if (voiceActive) HarvestAmber else ForestEmerald
                    ),
                    border = BorderStroke(
                        1.5.dp,
                        if (hasDiagnosis) SoftSageBorder else SoftSageBorder.copy(alpha = 0.5f)
                    )
                ) {
                    if (isPreparingAudio) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = HarvestAmber
                        )
                    } else {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Rounded.StopCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (voiceActive) strings.stopVoiceBtn else strings.listenBtn,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onPrintReport,
                    enabled = hasDiagnosis,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("print_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    border = BorderStroke(
                        1.5.dp,
                        if (hasDiagnosis) SoftSageBorder else SoftSageBorder.copy(alpha = 0.5f)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Print,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.printBtn,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onReset,
                    enabled = bitmap != null || hasDiagnosis,
                    modifier = Modifier
                        .weight(0.85f)
                        .heightIn(min = 48.dp)
                        .testTag("reset_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = TerracottaAlert
                    ),
                    border = BorderStroke(
                        1.5.dp,
                        if (bitmap != null || hasDiagnosis) AlertBorder else SoftSageBorder.copy(alpha = 0.5f)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = strings.resetBtn,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    if (showAllCropsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAllCropsSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            AllWesternOdishaCropsSheetContent(
                selectedLanguage = selectedLanguage,
                selectedCrop = selectedCrop,
                strings = strings,
                onSelectCrop = { crop ->
                    onSelectCrop(crop)
                    showAllCropsSheet = false
                },
                onClose = { showAllCropsSheet = false }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AllWesternOdishaCropsSheetContent(
    selectedLanguage: AppLanguage,
    selectedCrop: WesternOdishaCrop,
    strings: UiStrings,
    onSelectCrop: (WesternOdishaCrop) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.allCropsSheetTitle,
                style = MaterialTheme.typography.titleLarge,
                color = ForestEmerald,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onClose) {
                Text(text = strings.closeBtn, color = ForestEmerald)
            }
        }

        CropCategory.entries.forEach { category ->
            val cropsInCat = WesternOdishaCrops.all.filter { it.category == category }
            if (cropsInCat.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = category.label(selectedLanguage),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        cropsInCat.forEach { crop ->
                            val isSelected = crop.id == selectedCrop.id
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectCrop(crop) },
                                modifier = Modifier.heightIn(min = 48.dp),
                                label = {
                                    Text(
                                        text = crop.displayName(selectedLanguage),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                leadingIcon = if (isSelected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ForestEmerald,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color(0xFFFFE082),
                                    containerColor = SoftCreamSurface,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
