package com.example.model

enum class AppLanguage {
    GUJARATI,
    ENGLISH
}

enum class AnalysisFocus {
    OVERVIEW,
    SECURITY,
    TECHNICAL
}

enum class InspectorTab {
    OVERVIEW,
    AI_ANALYSIS,
    RAW_LOG
}

enum class FileCategory {
    APK,
    VIDEO,
    AUDIO,
    IMAGE,
    ARCHIVE,
    DOCUMENT,
    OTHER
}

enum class PermissionRisk {
    HIGH,
    SENSITIVE,
    NORMAL
}

data class ApkPermissionInfo(
    val fullName: String,
    val shortName: String,
    val risk: PermissionRisk
)

data class ApkDetails(
    val packageName: String?,
    val versionName: String?,
    val versionCode: Long?,
    val minSdk: Int?,
    val targetSdk: Int?,
    val permissions: List<ApkPermissionInfo>,
    val totalZipEntries: Int,
    val dexCount: Int,
    val nativeLibraries: List<String>,
    val totalNativeLibCount: Int,
    val supportedAbis: List<String>,
    val parseWarning: String? = null
)

data class MediaDetails(
    val durationMs: Long,
    val formattedDuration: String,
    val width: Int?,
    val height: Int?,
    val bitrateBps: Long?,
    val formattedBitrate: String,
    val hasAudio: Boolean,
    val hasVideo: Boolean,
    val containerMime: String?,
    val frameRate: String?,
    val errorMessage: String? = null
)

data class ImageDetails(
    val width: Int,
    val height: Int,
    val decodedMimeType: String?
)

data class ArchiveDetails(
    val totalEntries: Int,
    val uncompressedBytes: Long,
    val sampleEntries: List<String>
)

data class TextDetails(
    val lineCount: Int,
    val charCount: Int
)

data class FileInspectionReport(
    val id: String,
    val inspectedAtMillis: Long,
    val fileName: String,
    val sizeBytes: Long,
    val formattedSize: String,
    val mimeType: String,
    val sha256: String,
    val category: FileCategory,
    val apkDetails: ApkDetails? = null,
    val mediaDetails: MediaDetails? = null,
    val imageDetails: ImageDetails? = null,
    val archiveDetails: ArchiveDetails? = null,
    val textDetails: TextDetails? = null,
    val rawMetadataText: String
)

sealed interface AiAnalysisState {
    data object Idle : AiAnalysisState
    data object Loading : AiAnalysisState
    data class Streaming(val text: String) : AiAnalysisState
    data class Success(
        val text: String,
        val language: AppLanguage,
        val focus: AnalysisFocus
    ) : AiAnalysisState
    data class Error(val message: String) : AiAnalysisState
}

data class SessionInspectionEntry(
    val report: FileInspectionReport,
    val cachedAiState: AiAnalysisState = AiAnalysisState.Idle
)
