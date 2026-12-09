package com.example.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiInspectorService
import com.example.inspector.FileInspectorEngine
import com.example.model.AiAnalysisState
import com.example.model.AnalysisFocus
import com.example.model.AppLanguage
import com.example.model.FileInspectionReport
import com.example.model.InspectorTab
import com.example.model.SessionInspectionEntry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "FileInspectorVM"
private const val MAX_SESSION_HISTORY = 10

data class FileInspectorUiState(
    val isInspectingFile: Boolean = false,
    val fileError: String? = null,
    val currentReport: FileInspectionReport? = null,
    val aiState: AiAnalysisState = AiAnalysisState.Idle,
    val sessionHistory: List<SessionInspectionEntry> = emptyList(),
    val language: AppLanguage = AppLanguage.GUJARATI,
    val analysisFocus: AnalysisFocus = AnalysisFocus.OVERVIEW,
    val selectedTab: InspectorTab = InspectorTab.OVERVIEW,
    val isDarkTheme: Boolean = true
)

class FileInspectorViewModel(
    private val geminiService: GeminiInspectorService = GeminiInspectorService()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FileInspectorUiState())
    val uiState: StateFlow<FileInspectorUiState> = _uiState.asStateFlow()

    private var activeInspectionJob: Job? = null
    private var activeAiJob: Job? = null

    fun inspectFile(context: Context, uri: Uri) {
        activeInspectionJob?.cancel()
        activeAiJob?.cancel()

        val appContext = context.applicationContext
        activeInspectionJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isInspectingFile = true,
                    fileError = null,
                    aiState = AiAnalysisState.Idle
                )
            }

            val result = FileInspectorEngine.inspectUri(appContext, uri)
            result.fold(
                onSuccess = { report ->
                    _uiState.update { state ->
                        val updatedHistory = (
                            listOf(SessionInspectionEntry(report = report)) +
                                state.sessionHistory.filterNot { it.report.sha256 == report.sha256 && it.report.fileName == report.fileName }
                            ).take(MAX_SESSION_HISTORY)

                        state.copy(
                            isInspectingFile = false,
                            fileError = null,
                            currentReport = report,
                            sessionHistory = updatedHistory,
                            selectedTab = InspectorTab.OVERVIEW
                        )
                    }
                    runAiAnalysis(
                        report = report,
                        language = _uiState.value.language,
                        focus = _uiState.value.analysisFocus
                    )
                },
                onFailure = { throwable ->
                    if (throwable is CancellationException) throw throwable
                    Log.e(TAG, "File inspection failed", throwable)
                    _uiState.update {
                        it.copy(
                            isInspectingFile = false,
                            fileError = throwable.localizedMessage ?: "Failed to inspect the selected file."
                        )
                    }
                }
            )
        }
    }

    fun selectTab(tab: InspectorTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun toggleTheme() {
        _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
    }

    fun toggleLanguage() {
        val nextLang = if (_uiState.value.language == AppLanguage.GUJARATI) {
            AppLanguage.ENGLISH
        } else {
            AppLanguage.GUJARATI
        }
        _uiState.update { it.copy(language = nextLang) }

        val report = _uiState.value.currentReport
        if (report != null) {
            runAiAnalysis(report = report, language = nextLang, focus = _uiState.value.analysisFocus)
        }
    }

    fun selectAnalysisFocus(focus: AnalysisFocus) {
        if (_uiState.value.analysisFocus == focus && _uiState.value.aiState is AiAnalysisState.Success) {
            return
        }
        _uiState.update { it.copy(analysisFocus = focus) }
        val report = _uiState.value.currentReport
        if (report != null) {
            runAiAnalysis(report = report, language = _uiState.value.language, focus = focus)
        }
    }

    fun retryAiAnalysis() {
        val report = _uiState.value.currentReport ?: return
        runAiAnalysis(
            report = report,
            language = _uiState.value.language,
            focus = _uiState.value.analysisFocus
        )
    }

    fun selectHistoryEntry(entry: SessionInspectionEntry) {
        activeAiJob?.cancel()
        _uiState.update {
            it.copy(
                currentReport = entry.report,
                fileError = null,
                aiState = entry.cachedAiState,
                selectedTab = InspectorTab.OVERVIEW
            )
        }
        if (entry.cachedAiState is AiAnalysisState.Idle || entry.cachedAiState is AiAnalysisState.Error) {
            runAiAnalysis(
                report = entry.report,
                language = _uiState.value.language,
                focus = _uiState.value.analysisFocus
            )
        }
    }

    fun clearCurrentInspection() {
        activeInspectionJob?.cancel()
        activeAiJob?.cancel()
        _uiState.update {
            it.copy(
                isInspectingFile = false,
                fileError = null,
                currentReport = null,
                aiState = AiAnalysisState.Idle,
                selectedTab = InspectorTab.OVERVIEW
            )
        }
    }

    private fun runAiAnalysis(
        report: FileInspectionReport,
        language: AppLanguage,
        focus: AnalysisFocus
    ) {
        activeAiJob?.cancel()
        activeAiJob = viewModelScope.launch {
            _uiState.update { it.copy(aiState = AiAnalysisState.Loading) }
            try {
                val fullText = geminiService.streamMetadataAnalysis(
                    metadata = report.rawMetadataText,
                    language = language,
                    focus = focus,
                    onResetForAttempt = {
                        _uiState.update { it.copy(aiState = AiAnalysisState.Loading) }
                    },
                    onTextUpdate = { partial ->
                        _uiState.update { it.copy(aiState = AiAnalysisState.Streaming(partial)) }
                    }
                )

                if (fullText.isNotBlank()) {
                    val successState = AiAnalysisState.Success(
                        text = fullText,
                        language = language,
                        focus = focus
                    )
                    _uiState.update { state ->
                        val updatedHistory = state.sessionHistory.map { entry ->
                            if (entry.report.id == report.id) {
                                entry.copy(cachedAiState = successState)
                            } else {
                                entry
                            }
                        }
                        state.copy(
                            aiState = successState,
                            sessionHistory = updatedHistory
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(aiState = AiAnalysisState.Error("Gemini returned an empty analysis."))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI analysis timed out after fallback attempt", e)
                val msg = if (language == AppLanguage.GUJARATI) {
                    "AI વિશ્લેષણ સમયમર્યાદા સમાપ્ત થઈ. કૃપા કરીને ફરી પ્રયાસ કરો."
                } else {
                    "AI analysis timed out. Please tap Retry to try again."
                }
                _uiState.update { it.copy(aiState = AiAnalysisState.Error(msg)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI analysis failed", e)
                _uiState.update {
                    it.copy(
                        aiState = AiAnalysisState.Error(
                            e.localizedMessage ?: "AI analysis failed. Please try again."
                        )
                    )
                }
            }
        }
    }
}
