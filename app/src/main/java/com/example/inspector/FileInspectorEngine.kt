package com.example.inspector

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import com.example.model.ApkDetails
import com.example.model.ApkPermissionInfo
import com.example.model.ArchiveDetails
import com.example.model.FileCategory
import com.example.model.FileInspectionReport
import com.example.model.ImageDetails
import com.example.model.MediaDetails
import com.example.model.PermissionRisk
import com.example.model.TextDetails
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipFile

object FileInspectorEngine {

    private val HIGH_RISK_PERMISSIONS = setOf(
        "READ_SMS", "SEND_SMS", "RECEIVE_SMS", "RECEIVE_MMS", "RECEIVE_WAP_PUSH",
        "READ_CALL_LOG", "WRITE_CALL_LOG", "PROCESS_OUTGOING_CALLS", "CALL_PHONE",
        "SYSTEM_ALERT_WINDOW", "REQUEST_INSTALL_PACKAGES", "BIND_ACCESSIBILITY_SERVICE",
        "BIND_DEVICE_ADMIN", "MANAGE_EXTERNAL_STORAGE", "READ_CONTACTS", "WRITE_CONTACTS",
        "RECORD_AUDIO", "CAMERA", "ACCESS_FINE_LOCATION", "ACCESS_BACKGROUND_LOCATION",
        "QUERY_ALL_PACKAGES", "PACKAGE_USAGE_STATS", "READ_PHONE_NUMBERS"
    )

    private val SENSITIVE_PERMISSIONS = setOf(
        "INTERNET", "ACCESS_COARSE_LOCATION", "READ_PHONE_STATE", "WRITE_SETTINGS",
        "GET_ACCOUNTS", "READ_EXTERNAL_STORAGE", "WRITE_EXTERNAL_STORAGE",
        "READ_MEDIA_IMAGES", "READ_MEDIA_VIDEO", "READ_MEDIA_AUDIO",
        "BLUETOOTH_CONNECT", "BLUETOOTH_SCAN", "POST_NOTIFICATIONS",
        "BODY_SENSORS", "ACTIVITY_RECOGNITION", "INSTALL_PACKAGES", "RECEIVE_BOOT_COMPLETED"
    )

    suspend fun inspectUri(context: Context, uri: Uri): Result<FileInspectionReport> =
        withContext(Dispatchers.IO) {
            val fileName = getFileName(context, uri)
            val mimeType = context.contentResolver.getType(uri) ?: inferMimeFromExtension(fileName)
            val tempFile = File(context.cacheDir, "inspect_temp_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}")

            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                    ?: return@withContext Result.failure(IllegalStateException("Unable to read the selected file."))

                inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        input.copyTo(output)
                    }
                }

                val sizeBytes = tempFile.length()
                val formattedSize = formatBytes(sizeBytes)
                val sha256 = calculateSha256(tempFile)
                val category = classifyFile(fileName, mimeType)

                val sb = StringBuilder()
                sb.appendLine("Name: $fileName")
                sb.appendLine("Size: $sizeBytes bytes ($formattedSize)")
                sb.appendLine("MIME: $mimeType")
                sb.appendLine("Category: ${category.name}")
                sb.appendLine("SHA-256: $sha256")

                var apkDetails: ApkDetails? = null
                var mediaDetails: MediaDetails? = null
                var imageDetails: ImageDetails? = null
                var archiveDetails: ArchiveDetails? = null
                var textDetails: TextDetails? = null

                when (category) {
                    FileCategory.APK -> {
                        val details = inspectApk(context, tempFile)
                        apkDetails = details
                        sb.appendLine()
                        sb.appendLine("--- APK Details ---")
                        if (details.packageName != null) {
                            sb.appendLine("Package: ${details.packageName}")
                            sb.appendLine("Version: ${details.versionName ?: "N/A"} (code: ${details.versionCode ?: "N/A"})")
                            if (details.minSdk != null || details.targetSdk != null) {
                                sb.appendLine("SDK: min=${details.minSdk ?: "N/A"}, target=${details.targetSdk ?: "N/A"}")
                            }
                            sb.appendLine("Permissions (${details.permissions.size}):")
                            details.permissions.take(30).forEach { perm ->
                                sb.appendLine("  - [${perm.risk.name}] ${perm.fullName}")
                            }
                            if (details.permissions.size > 30) {
                                sb.appendLine("  ... and ${details.permissions.size - 30} more")
                            }
                        } else if (details.parseWarning != null) {
                            sb.appendLine(details.parseWarning)
                        }
                        sb.appendLine("Total Zip Entries: ${details.totalZipEntries}")
                        sb.appendLine("DEX Files: ${details.dexCount}")
                        if (details.supportedAbis.isNotEmpty()) {
                            sb.appendLine("ABIs: ${details.supportedAbis.joinToString(", ")}")
                        }
                        if (details.nativeLibraries.isNotEmpty()) {
                            sb.appendLine("Native Libraries (${details.totalNativeLibCount} total, sample):")
                            details.nativeLibraries.forEach { lib ->
                                sb.appendLine("  - $lib")
                            }
                        }
                    }

                    FileCategory.VIDEO, FileCategory.AUDIO -> {
                        val details = inspectMedia(tempFile)
                        mediaDetails = details
                        sb.appendLine()
                        sb.appendLine("--- Media Details ---")
                        if (details.errorMessage != null) {
                            sb.appendLine("Media error: ${details.errorMessage}")
                        } else {
                            sb.appendLine("Duration: ${details.durationMs / 1000} sec (${details.formattedDuration})")
                            if (details.width != null && details.height != null) {
                                sb.appendLine("Resolution: ${details.width}x${details.height}")
                            }
                            sb.appendLine("Bitrate: ${details.bitrateBps ?: "N/A"} bps (${details.formattedBitrate})")
                            sb.appendLine("Has Video: ${if (details.hasVideo) "yes" else "no"}")
                            sb.appendLine("Has Audio: ${if (details.hasAudio) "yes" else "no"}")
                            if (!details.containerMime.isNullOrBlank()) {
                                sb.appendLine("Container MIME: ${details.containerMime}")
                            }
                            if (!details.frameRate.isNullOrBlank()) {
                                sb.appendLine("Frame Rate: ${details.frameRate}")
                            }
                        }
                    }

                    FileCategory.IMAGE -> {
                        val details = inspectImage(tempFile)
                        imageDetails = details
                        if (details != null) {
                            sb.appendLine()
                            sb.appendLine("--- Image Details ---")
                            sb.appendLine("Dimensions: ${details.width}x${details.height} px")
                            if (!details.decodedMimeType.isNullOrBlank()) {
                                sb.appendLine("Format: ${details.decodedMimeType}")
                            }
                        }
                    }

                    FileCategory.ARCHIVE -> {
                        val details = inspectArchive(tempFile)
                        archiveDetails = details
                        if (details != null) {
                            sb.appendLine()
                            sb.appendLine("--- Archive Details ---")
                            sb.appendLine("Total Entries: ${details.totalEntries}")
                            sb.appendLine("Uncompressed Size: ${formatBytes(details.uncompressedBytes)}")
                            if (details.sampleEntries.isNotEmpty()) {
                                sb.appendLine("Sample Entries:")
                                details.sampleEntries.forEach { sb.appendLine("  - $it") }
                            }
                        }
                    }

                    FileCategory.DOCUMENT, FileCategory.OTHER -> {
                        if (isInspectableText(fileName, mimeType) && sizeBytes <= 2 * 1024 * 1024) {
                            val details = inspectTextFile(tempFile)
                            textDetails = details
                            if (details != null) {
                                sb.appendLine()
                                sb.appendLine("--- Text Details ---")
                                sb.appendLine("Lines: ${details.lineCount}")
                                sb.appendLine("Characters: ${details.charCount}")
                            }
                        }
                    }
                }

                Result.success(
                    FileInspectionReport(
                        id = UUID.randomUUID().toString(),
                        inspectedAtMillis = System.currentTimeMillis(),
                        fileName = fileName,
                        sizeBytes = sizeBytes,
                        formattedSize = formattedSize,
                        mimeType = mimeType,
                        sha256 = sha256,
                        category = category,
                        apkDetails = apkDetails,
                        mediaDetails = mediaDetails,
                        imageDetails = imageDetails,
                        archiveDetails = archiveDetails,
                        textDetails = textDetails,
                        rawMetadataText = sb.toString().trimEnd()
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            } finally {
                if (tempFile.exists()) {
                    tempFile.delete()
                }
            }
        }

    private fun inspectApk(context: Context, apkFile: File): ApkDetails {
        val pm = context.packageManager
        val pkgInfo = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(
                    apkFile.absolutePath,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_PERMISSIONS)
            }
        } catch (_: Exception) {
            null
        }

        val permissions = (pkgInfo?.requestedPermissions ?: emptyArray())
            .map { perm ->
                val short = perm.substringAfterLast('.')
                val risk = when {
                    short in HIGH_RISK_PERMISSIONS -> PermissionRisk.HIGH
                    short in SENSITIVE_PERMISSIONS -> PermissionRisk.SENSITIVE
                    else -> PermissionRisk.NORMAL
                }
                ApkPermissionInfo(fullName = perm, shortName = short, risk = risk)
            }
            .sortedBy { it.risk.ordinal }

        val versionCode: Long? = pkgInfo?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                it.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                it.versionCode.toLong()
            }
        }

        val minSdk = pkgInfo?.applicationInfo?.minSdkVersion
        val targetSdk = pkgInfo?.applicationInfo?.targetSdkVersion

        var totalZipEntries = 0
        var dexCount = 0
        var nativeLibs = emptyList<String>()
        var totalNativeCount = 0
        var abis = emptyList<String>()
        var parseWarning: String? = if (pkgInfo == null) "Package archive manifest could not be parsed." else null

        try {
            ZipFile(apkFile).use { zip ->
                val entries = zip.entries().toList()
                totalZipEntries = entries.size
                dexCount = entries.count { it.name.endsWith(".dex", ignoreCase = true) }
                val allSo = entries.filter { it.name.endsWith(".so", ignoreCase = true) }.map { it.name }
                totalNativeCount = allSo.size
                nativeLibs = allSo.take(20)
                abis = allSo
                    .mapNotNull { path ->
                        val parts = path.split("/")
                        if (parts.size >= 3 && parts[0] == "lib") parts[1] else null
                    }
                    .distinct()
                    .sorted()
            }
        } catch (e: Exception) {
            parseWarning = listOfNotNull(parseWarning, "Zip read error: ${e.message}").joinToString(" | ")
        }

        return ApkDetails(
            packageName = pkgInfo?.packageName,
            versionName = pkgInfo?.versionName,
            versionCode = versionCode,
            minSdk = minSdk,
            targetSdk = targetSdk,
            permissions = permissions,
            totalZipEntries = totalZipEntries,
            dexCount = dexCount,
            nativeLibraries = nativeLibs,
            totalNativeLibCount = totalNativeCount,
            supportedAbis = abis,
            parseWarning = parseWarning
        )
    }

    private fun inspectMedia(mediaFile: File): MediaDetails {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(mediaFile.absolutePath)
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                ?.toIntOrNull()
            val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                ?.toIntOrNull()
            val bitrateBps = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)
                ?.toLongOrNull()
            val hasAudio = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO)
                .equals("yes", ignoreCase = true)
            val hasVideo = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO)
                .equals("yes", ignoreCase = true)
            val containerMime = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE)
            val frameRate = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_CAPTURE_FRAMERATE)

            MediaDetails(
                durationMs = durationMs,
                formattedDuration = formatDuration(durationMs),
                width = width,
                height = height,
                bitrateBps = bitrateBps,
                formattedBitrate = formatBitrate(bitrateBps),
                hasAudio = hasAudio,
                hasVideo = hasVideo,
                containerMime = containerMime,
                frameRate = frameRate
            )
        } catch (e: Exception) {
            MediaDetails(
                durationMs = 0L,
                formattedDuration = "0:00",
                width = null,
                height = null,
                bitrateBps = null,
                formattedBitrate = "N/A",
                hasAudio = false,
                hasVideo = false,
                containerMime = null,
                frameRate = null,
                errorMessage = e.message ?: "Unable to extract media metadata."
            )
        } finally {
            retriever.release()
        }
    }

    private fun inspectImage(imageFile: File): ImageDetails? {
        return try {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(imageFile.absolutePath, options)
            if (options.outWidth > 0 && options.outHeight > 0) {
                ImageDetails(
                    width = options.outWidth,
                    height = options.outHeight,
                    decodedMimeType = options.outMimeType
                )
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun inspectArchive(archiveFile: File): ArchiveDetails? {
        return try {
            ZipFile(archiveFile).use { zip ->
                val entries = zip.entries().toList()
                val uncompressed = entries.sumOf { if (it.size > 0) it.size else 0L }
                ArchiveDetails(
                    totalEntries = entries.size,
                    uncompressedBytes = uncompressed,
                    sampleEntries = entries.take(15).map { it.name }
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun inspectTextFile(file: File): TextDetails? {
        return try {
            var lines = 0
            var chars = 0
            file.bufferedReader().useLines { seq ->
                seq.forEach { line ->
                    lines++
                    chars += line.length + 1
                }
            }
            TextDetails(lineCount = lines, charCount = chars)
        } catch (_: Exception) {
            null
        }
    }

    private fun classifyFile(fileName: String, mimeType: String): FileCategory {
        val lower = fileName.lowercase(Locale.ROOT)
        return when {
            lower.endsWith(".apk") || mimeType == "application/vnd.android.package-archive" -> FileCategory.APK
            mimeType.startsWith("video/") || lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".mov") || lower.endsWith(".webm") -> FileCategory.VIDEO
            mimeType.startsWith("audio/") || lower.endsWith(".mp3") || lower.endsWith(".wav") || lower.endsWith(".m4a") || lower.endsWith(".ogg") || lower.endsWith(".flac") -> FileCategory.AUDIO
            mimeType.startsWith("image/") || lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".webp") || lower.endsWith(".gif") -> FileCategory.IMAGE
            lower.endsWith(".zip") || lower.endsWith(".jar") || lower.endsWith(".aab") || mimeType == "application/zip" -> FileCategory.ARCHIVE
            mimeType.startsWith("text/") || mimeType == "application/pdf" || mimeType == "application/json" || lower.endsWith(".pdf") || lower.endsWith(".txt") || lower.endsWith(".json") || lower.endsWith(".xml") || lower.endsWith(".md") -> FileCategory.DOCUMENT
            else -> FileCategory.OTHER
        }
    }

    private fun isInspectableText(fileName: String, mimeType: String): Boolean {
        val lower = fileName.lowercase(Locale.ROOT)
        return mimeType.startsWith("text/") ||
            mimeType == "application/json" ||
            mimeType == "application/xml" ||
            lower.endsWith(".txt") || lower.endsWith(".json") || lower.endsWith(".xml") ||
            lower.endsWith(".kt") || lower.endsWith(".java") || lower.endsWith(".md") ||
            lower.endsWith(".csv") || lower.endsWith(".log")
    }

    private fun inferMimeFromExtension(fileName: String): String {
        return when (fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)) {
            "apk" -> "application/vnd.android.package-archive"
            "mp4" -> "video/mp4"
            "mp3" -> "audio/mpeg"
            "zip" -> "application/zip"
            "pdf" -> "application/pdf"
            "json" -> "application/json"
            "txt" -> "text/plain"
            else -> "application/octet-stream"
        }
    }

    private fun getFileName(context: Context, uri: Uri): String {
        var name = "unknown_file"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) {
                val displayName = cursor.getString(idx)
                if (!displayName.isNullOrBlank()) {
                    name = displayName
                }
            }
        }
        return name
    }

    private fun calculateSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { fis ->
            val buffer = ByteArray(8192)
            var read: Int
            while (fis.read(buffer).also { read = it } > 0) {
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun formatBytes(bytes: Long): String {
        if (bytes < 1024L) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024.0) return String.format(Locale.US, "%.2f MB", mb)
        val gb = mb / 1024.0
        return String.format(Locale.US, "%.2f GB", gb)
    }

    private fun formatDuration(durationMs: Long): String {
        val totalSec = durationMs / 1000
        val hours = totalSec / 3600
        val minutes = (totalSec % 3600) / 60
        val seconds = totalSec % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%d:%02d", minutes, seconds)
        }
    }

    private fun formatBitrate(bps: Long?): String {
        if (bps == null || bps <= 0L) return "N/A"
        return when {
            bps >= 1_000_000 -> String.format(Locale.US, "%.2f Mbps", bps / 1_000_000.0)
            bps >= 1_000 -> String.format(Locale.US, "%.0f kbps", bps / 1_000.0)
            else -> "$bps bps"
        }
    }
}
