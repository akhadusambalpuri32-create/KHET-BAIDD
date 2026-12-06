package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.CropCategory
import com.example.model.UiStrings
import com.example.model.WesternOdishaCrop
import com.example.model.WesternOdishaCrops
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
import com.example.ui.theme.WarmMarigoldBg

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WesternOdishaCropsTab(
    selectedLanguage: AppLanguage,
    selectedCrop: WesternOdishaCrop,
    strings: UiStrings,
    onSelectCropAndScan: (WesternOdishaCrop) -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TabActionHeaderRow(
            title = strings.cropsDirectoryTitle,
            subtitle = strings.cropsDirectorySubtitle,
            strings = strings,
            onBackClick = onBackToHome,
            onHomeClick = onBackToHome
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("crops_search_input"),
            placeholder = { Text(text = strings.searchCropsHint) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = ForestEmerald
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = strings.closeBtn,
                            tint = MutedMossText
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ForestEmerald,
                unfocusedBorderColor = SoftSageBorder,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        val query = searchQuery.trim().lowercase()
        CropCategory.entries.forEach { category ->
            val crops = WesternOdishaCrops.all.filter { crop ->
                crop.category == category && (
                    query.isEmpty() ||
                        crop.english.lowercase().contains(query) ||
                        crop.sambalpuri.lowercase().contains(query) ||
                        crop.odia.lowercase().contains(query) ||
                        crop.hindi.lowercase().contains(query)
                    )
            }
            if (crops.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, SoftSageBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = category.label(selectedLanguage),
                            style = MaterialTheme.typography.titleMedium,
                            color = ForestEmerald,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            crops.forEach { crop ->
                                val isSelected = crop.id == selectedCrop.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onSelectCropAndScan(crop) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("dir_crop_${crop.id}"),
                                    label = {
                                        Text(
                                            text = crop.displayName(selectedLanguage),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (isSelected) Icons.Rounded.Check else Icons.Rounded.Eco,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ForestEmerald,
                                        selectedLabelColor = Color.White,
                                        selectedLeadingIconColor = Color(0xFFFFE082),
                                        containerColor = SoftCreamSurface,
                                        labelColor = MaterialTheme.colorScheme.onSurface,
                                        iconColor = LeafGreen
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = strings.reportFooterNote,
            style = MaterialTheme.typography.labelMedium,
            color = MutedMossText,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun FarmerGuideTab(
    strings: UiStrings,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TabActionHeaderRow(
            title = strings.guideTitle,
            subtitle = strings.exhibitionTagline,
            strings = strings,
            onBackClick = onBackClick,
            onHomeClick = onHomeClick
        )

        GuideCard(
            title = strings.howToUseTitle,
            icon = Icons.Rounded.MenuBook,
            accentColor = ForestEmerald,
            containerColor = MintMist,
            borderColor = SoftSageBorder,
            items = strings.guideSteps
        )

        GuideCard(
            title = strings.photoTipsTitle,
            icon = Icons.Rounded.CameraAlt,
            accentColor = SkyInfoBlue,
            containerColor = SkyInfoBg,
            borderColor = SkyInfoBorder,
            items = strings.photoTips
        )

        GuideCard(
            title = strings.safetyTitle,
            icon = Icons.Rounded.HealthAndSafety,
            accentColor = HarvestAmber,
            containerColor = WarmMarigoldBg,
            borderColor = AmberBorder,
            items = strings.safetyTips
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, SoftSageBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MintMist),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Science,
                            contentDescription = null,
                            tint = ForestEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = strings.exhibitionAboutTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = ForestEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MintMist,
                    border = BorderStroke(1.dp, SoftSageBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Science,
                                contentDescription = null,
                                tint = ForestEmerald,
                                modifier = Modifier.padding(top = 2.dp).size(16.dp)
                            )
                            Text(
                                text = "${strings.motiveLabel}: ${strings.motiveBadgeText}",
                                style = MaterialTheme.typography.labelLarge,
                                color = ForestEmerald,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = ForestEmerald,
                                modifier = Modifier.padding(top = 2.dp).size(16.dp)
                            )
                            Text(
                                text = "${strings.schoolLabel}: ${strings.schoolNameLine}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = null,
                                tint = ForestEmerald,
                                modifier = Modifier.padding(top = 2.dp).size(16.dp)
                            )
                            Text(
                                text = "${strings.teamLabel}: ${strings.creatorsCreditLine}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Text(
                    text = strings.exhibitionAboutBody,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun TabActionHeaderRow(
    title: String,
    subtitle: String,
    strings: UiStrings,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, SoftSageBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("tab_back_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    border = BorderStroke(1.5.dp, SoftSageBorder)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = ForestEmerald
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = strings.backBtn, color = ForestEmerald)
                }

                OutlinedButton(
                    onClick = onHomeClick,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("tab_home_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MintMist,
                        contentColor = ForestEmerald
                    ),
                    border = BorderStroke(1.5.dp, ForestEmerald)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = strings.homeBtn, fontWeight = FontWeight.Bold)
                }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = ForestEmerald,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedMossText
            )
        }
    }
}

@Composable
private fun GuideCard(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    borderColor: Color,
    items: List<String>
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.5.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
            items.forEach { item ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .size(16.dp)
                    )
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
