package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.DiagnosisUiState
import com.example.model.LeafSource
import com.example.model.LocalizedStrings
import com.example.ui.components.AppTab
import com.example.ui.components.DiagnosisReportSection
import com.example.ui.components.ExhibitionHeaderBanner
import com.example.ui.components.FarmerGuideTab
import com.example.ui.components.KhetBaidBottomNavBar
import com.example.ui.components.KhetBaidNavRail
import com.example.ui.components.KhetBaidTopBar
import com.example.ui.components.LanguageSelectorBar
import com.example.ui.components.LeafStageAndControlsCard
import com.example.ui.components.WesternOdishaCropsTab
import com.example.ui.theme.AmberBorder
import com.example.ui.theme.HarvestAmber
import com.example.ui.theme.KhetBaidTheme
import com.example.ui.theme.MutedMossText
import com.example.ui.theme.WarmMarigoldBg
import com.example.util.LeafImageUtils
import com.example.viewmodel.KhetBaidViewModel
import kotlinx.coroutines.launch

@Composable
fun KhetBaidApp(
    viewModel: KhetBaidViewModel = viewModel()
) {
    val uiModel by viewModel.uiModel.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val strings = LocalizedStrings.get(uiModel.selectedLanguage)
    val coroutineScope = rememberCoroutineScope()

    val compactScrollState = rememberScrollState()
    val leftPaneScrollState = rememberScrollState()
    val rightPaneScrollState = rememberScrollState()

    val tabBackStack = remember { mutableStateListOf(AppTab.HOME) }
    val currentTab = tabBackStack.lastOrNull() ?: AppTab.HOME

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val navigateToTab: (AppTab) -> Unit = { target ->
        if (target == AppTab.HOME) {
            tabBackStack.clear()
            tabBackStack.add(AppTab.HOME)
            coroutineScope.launch {
                compactScrollState.animateScrollTo(0)
                leftPaneScrollState.animateScrollTo(0)
                rightPaneScrollState.animateScrollTo(0)
            }
        } else if (currentTab != target) {
            tabBackStack.add(target)
        }
    }

    val goHomeAndResetIfNeeded: () -> Unit = {
        if (currentTab != AppTab.HOME) {
            navigateToTab(AppTab.HOME)
        } else {
            coroutineScope.launch {
                compactScrollState.animateScrollTo(0)
                leftPaneScrollState.animateScrollTo(0)
                rightPaneScrollState.animateScrollTo(0)
            }
        }
    }

    val hasActiveLeafOrResult = uiModel.selectedBitmap != null || uiModel.uiState !is DiagnosisUiState.Idle
    val canNavigateBack = currentTab != AppTab.HOME || hasActiveLeafOrResult

    val handleBack: () -> Unit = {
        when {
            tabBackStack.size > 1 -> {
                tabBackStack.removeAt(tabBackStack.lastIndex)
            }
            currentTab != AppTab.HOME -> {
                navigateToTab(AppTab.HOME)
            }
            hasActiveLeafOrResult -> {
                viewModel.reset()
                coroutineScope.launch {
                    compactScrollState.animateScrollTo(0)
                    leftPaneScrollState.animateScrollTo(0)
                    rightPaneScrollState.animateScrollTo(0)
                }
            }
        }
    }

    BackHandler(enabled = canNavigateBack) {
        handleBack()
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            viewModel.onImageFromUri(context, uri, LeafSource.CAMERA)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = LeafImageUtils.createCameraCaptureUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            viewModel.showCameraPermissionDeniedNotice()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onImageFromUri(context, uri, LeafSource.GALLERY)
        }
    }

    val launchCameraFlow = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            val uri = LeafImageUtils.createCameraCaptureUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val launchPhotoPicker = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val hasDiagnosis = uiModel.uiState is DiagnosisUiState.Success
    val isAnalyzing = uiModel.uiState is DiagnosisUiState.Loading

    val printCurrentReport = {
        val success = uiModel.uiState as? DiagnosisUiState.Success
        if (success != null) {
            LeafImageUtils.printDiagnosisReport(
                context = context,
                bitmap = uiModel.selectedBitmap,
                diagnosis = success.diagnosis
            )
        }
    }

    val shareCurrentReport = {
        val success = uiModel.uiState as? DiagnosisUiState.Success
        if (success != null) {
            LeafImageUtils.shareDiagnosisText(
                context = context,
                diagnosis = success.diagnosis
            )
        }
    }

    KhetBaidTheme(language = uiModel.selectedLanguage) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 840.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (isExpanded) {
                    KhetBaidNavRail(
                        currentTab = currentTab,
                        canNavigateBack = canNavigateBack,
                        strings = strings,
                        onBackClick = handleBack,
                        onSelectTab = navigateToTab
                    )
                }

                Scaffold(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = {
                        KhetBaidTopBar(
                            currentTab = currentTab,
                            canNavigateBack = canNavigateBack,
                            hasDiagnosis = hasDiagnosis,
                            strings = strings,
                            onBackClick = handleBack,
                            onHomeClick = goHomeAndResetIfNeeded,
                            onShareClick = shareCurrentReport,
                            onHelpClick = { navigateToTab(AppTab.GUIDE) }
                        )
                    },
                    bottomBar = {
                        if (!isExpanded) {
                            KhetBaidBottomNavBar(
                                currentTab = currentTab,
                                strings = strings,
                                onSelectTab = navigateToTab
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentTab) {
                            AppTab.CROPS -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState()),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .widthIn(max = 860.dp)
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        LanguageSelectorBar(
                                            selectedLanguage = uiModel.selectedLanguage,
                                            strings = strings,
                                            onSelectLanguage = viewModel::selectLanguage
                                        )
                                        WesternOdishaCropsTab(
                                            selectedLanguage = uiModel.selectedLanguage,
                                            selectedCrop = uiModel.selectedCrop,
                                            strings = strings,
                                            onSelectCropAndScan = { crop ->
                                                viewModel.selectCrop(crop)
                                                navigateToTab(AppTab.HOME)
                                            },
                                            onBackToHome = { navigateToTab(AppTab.HOME) }
                                        )
                                    }
                                }
                            }

                            AppTab.GUIDE -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState()),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .widthIn(max = 860.dp)
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        LanguageSelectorBar(
                                            selectedLanguage = uiModel.selectedLanguage,
                                            strings = strings,
                                            onSelectLanguage = viewModel::selectLanguage
                                        )
                                        FarmerGuideTab(
                                            strings = strings,
                                            onBackClick = handleBack,
                                            onHomeClick = { navigateToTab(AppTab.HOME) }
                                        )
                                    }
                                }
                            }

                            AppTab.HOME -> {
                                if (isExpanded) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 24.dp, vertical = 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        ExhibitionHeaderBanner(strings = strings)

                                        LanguageSelectorBar(
                                            selectedLanguage = uiModel.selectedLanguage,
                                            strings = strings,
                                            onSelectLanguage = viewModel::selectLanguage
                                        )

                                        if (uiModel.noticeBanner != null) {
                                            NoticeBanner(
                                                message = uiModel.noticeBanner!!,
                                                onDismiss = viewModel::dismissNoticeBanner
                                            )
                                        }

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .weight(0.46f)
                                                    .verticalScroll(leftPaneScrollState),
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                LeafStageAndControlsCard(
                                                    bitmap = uiModel.selectedBitmap,
                                                    source = uiModel.selectedSource,
                                                    selectedLanguage = uiModel.selectedLanguage,
                                                    selectedCrop = uiModel.selectedCrop,
                                                    strings = strings,
                                                    isAnalyzing = isAnalyzing,
                                                    hasDiagnosis = hasDiagnosis,
                                                    isPreparingAudio = ttsState.isPreparingAudio,
                                                    isSpeaking = ttsState.isSpeaking,
                                                    onSelectCrop = viewModel::selectCrop,
                                                    onOpenCamera = launchCameraFlow,
                                                    onUploadImage = launchPhotoPicker,
                                                    onLoadHealthySample = { viewModel.onLoadSample(context, healthy = true) },
                                                    onLoadDiseasedSample = { viewModel.onLoadSample(context, healthy = false) },
                                                    onAnalyzeLeaf = viewModel::analyzeLeaf,
                                                    onToggleVoice = viewModel::toggleSpeakDiagnosis,
                                                    onReset = viewModel::reset,
                                                    onPrintReport = printCurrentReport
                                                )
                                            }

                                            Column(
                                                modifier = Modifier
                                                    .weight(0.54f)
                                                    .verticalScroll(rightPaneScrollState),
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                DiagnosisReportSection(
                                                    uiState = uiModel.uiState,
                                                    strings = strings,
                                                    isLanguageUpdating = uiModel.isLanguageUpdating,
                                                    voiceFallbackNotice = ttsState.fallbackNotice,
                                                    onDismissVoiceNotice = viewModel::dismissVoiceNotice,
                                                    onRetry = viewModel::analyzeLeaf,
                                                    onShare = shareCurrentReport,
                                                    onBackToHome = handleBack
                                                )
                                                Text(
                                                    text = strings.homeFooterNote,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MutedMossText,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(top = 4.dp, bottom = 12.dp)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(compactScrollState),
                                        contentAlignment = Alignment.TopCenter
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .widthIn(max = 680.dp)
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            ExhibitionHeaderBanner(strings = strings)

                                            LanguageSelectorBar(
                                                selectedLanguage = uiModel.selectedLanguage,
                                                strings = strings,
                                                onSelectLanguage = viewModel::selectLanguage
                                            )

                                            if (uiModel.noticeBanner != null) {
                                                NoticeBanner(
                                                    message = uiModel.noticeBanner!!,
                                                    onDismiss = viewModel::dismissNoticeBanner
                                                )
                                            }

                                            LeafStageAndControlsCard(
                                                bitmap = uiModel.selectedBitmap,
                                                source = uiModel.selectedSource,
                                                selectedLanguage = uiModel.selectedLanguage,
                                                selectedCrop = uiModel.selectedCrop,
                                                strings = strings,
                                                isAnalyzing = isAnalyzing,
                                                hasDiagnosis = hasDiagnosis,
                                                isPreparingAudio = ttsState.isPreparingAudio,
                                                isSpeaking = ttsState.isSpeaking,
                                                onSelectCrop = viewModel::selectCrop,
                                                onOpenCamera = launchCameraFlow,
                                                onUploadImage = launchPhotoPicker,
                                                onLoadHealthySample = { viewModel.onLoadSample(context, healthy = true) },
                                                onLoadDiseasedSample = { viewModel.onLoadSample(context, healthy = false) },
                                                onAnalyzeLeaf = viewModel::analyzeLeaf,
                                                onToggleVoice = viewModel::toggleSpeakDiagnosis,
                                                onReset = viewModel::reset,
                                                onPrintReport = printCurrentReport
                                            )

                                            DiagnosisReportSection(
                                                uiState = uiModel.uiState,
                                                strings = strings,
                                                isLanguageUpdating = uiModel.isLanguageUpdating,
                                                voiceFallbackNotice = ttsState.fallbackNotice,
                                                onDismissVoiceNotice = viewModel::dismissVoiceNotice,
                                                onRetry = viewModel::analyzeLeaf,
                                                onShare = shareCurrentReport,
                                                onBackToHome = handleBack
                                            )

                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = strings.homeFooterNote,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MutedMossText,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoticeBanner(
    message: String,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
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
                tint = HarvestAmber
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss",
                    tint = MutedMossText
                )
            }
        }
    }
}
