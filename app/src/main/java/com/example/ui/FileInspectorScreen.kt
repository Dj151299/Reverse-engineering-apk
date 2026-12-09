package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.AiAnalysisState
import com.example.model.AppLanguage
import com.example.model.FileInspectionReport
import com.example.model.InspectorTab
import com.example.ui.components.AiAnalysisFullSection
import com.example.ui.components.AiPreviewBanner
import com.example.ui.components.ApkDetailsCard
import com.example.ui.components.EmptyInspectorHero
import com.example.ui.components.ExtraFileDetailsCard
import com.example.ui.components.FileHeaderCard
import com.example.ui.components.MediaDetailsCard
import com.example.ui.components.RawLogSection
import com.example.ui.components.SessionHistoryStrip
import com.example.viewmodel.FileInspectorViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileInspectorScreen(
    viewModel: FileInspectorViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.inspectFile(context, uri)
        }
    }

    val currentReport = uiState.currentReport

    BackHandler(enabled = currentReport != null) {
        viewModel.clearCurrentInspection()
    }

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        scope.launch {
            snackbarHostState.showSnackbar(UiCopy.copiedMessage(uiState.language, label))
        }
    }

    fun shareReport(report: FileInspectionReport) {
        val aiText = when (val ai = uiState.aiState) {
            is AiAnalysisState.Success -> "\n\n--- AI Analysis ---\n${ai.text}"
            is AiAnalysisState.Streaming -> "\n\n--- AI Analysis ---\n${ai.text}"
            else -> ""
        }
        val shareText = "${report.rawMetadataText}$aiText"
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "File Inspector: ${report.fileName}")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(
            Intent.createChooser(sendIntent, UiCopy.shareReportTitle(uiState.language))
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                navigationIcon = {
                    if (currentReport != null) {
                        IconButton(
                            onClick = { viewModel.clearCurrentInspection() },
                            modifier = Modifier.testTag("back_to_home_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = UiCopy.appTitle(uiState.language),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = UiCopy.appTagline(uiState.language),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { viewModel.toggleLanguage() }
                            .minimumInteractiveComponentSize()
                            .testTag("language_toggle")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (uiState.language == AppLanguage.GUJARATI) "ગુજ" else "EN",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(
                        onClick = { viewModel.toggleTheme() },
                        modifier = Modifier.testTag("theme_toggle")
                    ) {
                        Icon(
                            imageVector = if (uiState.isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = stringResource(R.string.cd_toggle_theme),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (currentReport != null) {
                ExtendedFloatingActionButton(
                    onClick = {
                        if (!uiState.isInspectingFile) {
                            filePicker.launch(arrayOf("*/*"))
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.UploadFile,
                            contentDescription = stringResource(R.string.cd_pick_file)
                        )
                    },
                    text = {
                        Text(text = UiCopy.pickAnother(uiState.language))
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("fab_pick_file")
                )
            }
        }
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.isInspectingFile && currentReport != null) {
                    LinearProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                    )
                }

                if (uiState.fileError != null) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = uiState.fileError.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                if (currentReport == null) {
                    EmptyInspectorHero(
                        language = uiState.language,
                        isInspecting = uiState.isInspectingFile,
                        sessionHistory = uiState.sessionHistory,
                        onPickFile = { filePicker.launch(arrayOf("*/*")) },
                        onSelectHistory = { viewModel.selectHistoryEntry(it) }
                    )
                } else {
                    FileHeaderCard(
                        report = currentReport,
                        language = uiState.language,
                        onCopyHash = { copyToClipboard("SHA-256", currentReport.sha256) },
                        onShareReport = { shareReport(currentReport) }
                    )

                    InspectorTabBar(
                        selectedTab = uiState.selectedTab,
                        language = uiState.language,
                        isAiStreaming = uiState.aiState is AiAnalysisState.Loading ||
                            uiState.aiState is AiAnalysisState.Streaming,
                        onSelectTab = { viewModel.selectTab(it) }
                    )

                    AnimatedContent(
                        targetState = uiState.selectedTab,
                        label = "inspector_tab_content"
                    ) { tab ->
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            when (tab) {
                                InspectorTab.OVERVIEW -> {
                                    AiPreviewBanner(
                                        aiState = uiState.aiState,
                                        language = uiState.language,
                                        onOpenAiTab = { viewModel.selectTab(InspectorTab.AI_ANALYSIS) },
                                        onRetry = { viewModel.retryAiAnalysis() }
                                    )
                                    currentReport.apkDetails?.let { apk ->
                                        ApkDetailsCard(details = apk, language = uiState.language)
                                    }
                                    currentReport.mediaDetails?.let { media ->
                                        MediaDetailsCard(details = media, language = uiState.language)
                                    }
                                    ExtraFileDetailsCard(
                                        imageDetails = currentReport.imageDetails,
                                        archiveDetails = currentReport.archiveDetails,
                                        textDetails = currentReport.textDetails,
                                        language = uiState.language
                                    )
                                }

                                InspectorTab.AI_ANALYSIS -> {
                                    AiAnalysisFullSection(
                                        aiState = uiState.aiState,
                                        language = uiState.language,
                                        selectedFocus = uiState.analysisFocus,
                                        onSelectFocus = { viewModel.selectAnalysisFocus(it) },
                                        onRetry = { viewModel.retryAiAnalysis() },
                                        onCopyAnalysis = { copyToClipboard("AI Analysis", it) }
                                    )
                                }

                                InspectorTab.RAW_LOG -> {
                                    RawLogSection(
                                        rawMetadata = currentReport.rawMetadataText,
                                        language = uiState.language,
                                        onCopyRaw = { copyToClipboard("Metadata", currentReport.rawMetadataText) }
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.sessionHistory.size > 1) {
                        SessionHistoryStrip(
                            language = uiState.language,
                            history = uiState.sessionHistory,
                            activeReportId = currentReport.id,
                            onSelectHistory = { viewModel.selectHistoryEntry(it) }
                        )
                    }

                    // Generous clearance for Extended FAB
                    Spacer(modifier = Modifier.height(76.dp))
                }
            }
        }
    }
}

@Composable
private fun InspectorTabBar(
    selectedTab: InspectorTab,
    language: AppLanguage,
    isAiStreaming: Boolean,
    onSelectTab: (InspectorTab) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            InspectorTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectTab(tab) }
                        .minimumInteractiveComponentSize()
                        .testTag("tab_${tab.name.lowercase()}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                    ) {
                        val suffix = if (tab == InspectorTab.AI_ANALYSIS && isAiStreaming) " •" else ""
                        Text(
                            text = UiCopy.tabLabel(tab, language) + suffix,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
