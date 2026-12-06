package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.UiStrings
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.MintMist
import com.example.ui.theme.MutedMossText
import com.example.ui.theme.SoftCreamSurface

enum class AppTab {
    HOME,
    CROPS,
    GUIDE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KhetBaidTopBar(
    currentTab: AppTab,
    canNavigateBack: Boolean,
    hasDiagnosis: Boolean,
    strings: UiStrings,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onShareClick: () -> Unit,
    onHelpClick: () -> Unit
) {
    val barTitle = when (currentTab) {
        AppTab.HOME -> strings.appTitle
        AppTab.CROPS -> strings.cropsDirectoryTitle
        AppTab.GUIDE -> strings.guideTitle
    }

    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = ForestEmerald,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor = Color.White
        ),
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("top_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.backBtn
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .padding(start = 12.dp, end = 4.dp)
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_khet_baid_icon),
                        contentDescription = strings.appTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        },
        title = {
            Column {
                Text(
                    text = barTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = strings.schoolNameLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.88f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        actions = {
            IconButton(
                onClick = onHomeClick,
                modifier = Modifier.testTag("top_home_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = strings.homeBtn
                )
            }
            if (hasDiagnosis) {
                IconButton(
                    onClick = onShareClick,
                    modifier = Modifier.testTag("top_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = strings.shareBtn
                    )
                }
            }
            IconButton(
                onClick = onHelpClick,
                modifier = Modifier.testTag("top_help_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                    contentDescription = strings.helpBtn
                )
            }
        }
    )
}

@Composable
fun KhetBaidBottomNavBar(
    currentTab: AppTab,
    strings: UiStrings,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        contentColor = ForestEmerald,
        tonalElevation = 4.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        NavigationBarItem(
            selected = currentTab == AppTab.HOME,
            onClick = { onSelectTab(AppTab.HOME) },
            modifier = Modifier.testTag("nav_home"),
            icon = {
                Icon(
                    imageVector = if (currentTab == AppTab.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                    contentDescription = strings.navHome
                )
            },
            label = {
                Text(
                    text = strings.navHome,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ForestEmerald,
                selectedTextColor = ForestEmerald,
                indicatorColor = MintMist,
                unselectedIconColor = MutedMossText,
                unselectedTextColor = MutedMossText
            )
        )

        NavigationBarItem(
            selected = currentTab == AppTab.CROPS,
            onClick = { onSelectTab(AppTab.CROPS) },
            modifier = Modifier.testTag("nav_crops"),
            icon = {
                Icon(
                    imageVector = if (currentTab == AppTab.CROPS) Icons.Rounded.Grass else Icons.Outlined.Grass,
                    contentDescription = strings.navCrops
                )
            },
            label = {
                Text(
                    text = strings.navCrops,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ForestEmerald,
                selectedTextColor = ForestEmerald,
                indicatorColor = MintMist,
                unselectedIconColor = MutedMossText,
                unselectedTextColor = MutedMossText
            )
        )

        NavigationBarItem(
            selected = currentTab == AppTab.GUIDE,
            onClick = { onSelectTab(AppTab.GUIDE) },
            modifier = Modifier.testTag("nav_guide"),
            icon = {
                Icon(
                    imageVector = if (currentTab == AppTab.GUIDE) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook,
                    contentDescription = strings.navGuide
                )
            },
            label = {
                Text(
                    text = strings.navGuide,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ForestEmerald,
                selectedTextColor = ForestEmerald,
                indicatorColor = MintMist,
                unselectedIconColor = MutedMossText,
                unselectedTextColor = MutedMossText
            )
        )
    }
}

@Composable
fun KhetBaidNavRail(
    currentTab: AppTab,
    canNavigateBack: Boolean,
    strings: UiStrings,
    onBackClick: () -> Unit,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationRail(
        containerColor = SoftCreamSurface,
        contentColor = ForestEmerald,
        header = {
            Spacer(modifier = Modifier.height(8.dp))
            if (canNavigateBack) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("rail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.backBtn,
                        tint = ForestEmerald
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ForestEmerald),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_khet_baid_icon),
                        contentDescription = strings.appTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }
        }
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        NavigationRailItem(
            selected = currentTab == AppTab.HOME,
            onClick = { onSelectTab(AppTab.HOME) },
            modifier = Modifier.testTag("rail_home"),
            icon = {
                Icon(
                    imageVector = if (currentTab == AppTab.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                    contentDescription = strings.navHome
                )
            },
            label = { Text(text = strings.navHome, maxLines = 1) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = ForestEmerald,
                selectedTextColor = ForestEmerald,
                indicatorColor = MintMist,
                unselectedIconColor = MutedMossText,
                unselectedTextColor = MutedMossText
            )
        )
        NavigationRailItem(
            selected = currentTab == AppTab.CROPS,
            onClick = { onSelectTab(AppTab.CROPS) },
            modifier = Modifier.testTag("rail_crops"),
            icon = {
                Icon(
                    imageVector = if (currentTab == AppTab.CROPS) Icons.Rounded.Grass else Icons.Outlined.Grass,
                    contentDescription = strings.navCrops
                )
            },
            label = { Text(text = strings.navCrops, maxLines = 1) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = ForestEmerald,
                selectedTextColor = ForestEmerald,
                indicatorColor = MintMist,
                unselectedIconColor = MutedMossText,
                unselectedTextColor = MutedMossText
            )
        )
        NavigationRailItem(
            selected = currentTab == AppTab.GUIDE,
            onClick = { onSelectTab(AppTab.GUIDE) },
            modifier = Modifier.testTag("rail_guide"),
            icon = {
                Icon(
                    imageVector = if (currentTab == AppTab.GUIDE) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook,
                    contentDescription = strings.navGuide
                )
            },
            label = { Text(text = strings.navGuide, maxLines = 1) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = ForestEmerald,
                selectedTextColor = ForestEmerald,
                indicatorColor = MintMist,
                unselectedIconColor = MutedMossText,
                unselectedTextColor = MutedMossText
            )
        )
    }
}
