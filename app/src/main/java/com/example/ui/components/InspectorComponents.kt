package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.inspector.FileInspectorEngine
import com.example.model.ApkDetails
import com.example.model.AppLanguage
import com.example.model.ArchiveDetails
import com.example.model.FileCategory
import com.example.model.FileInspectionReport
import com.example.model.ImageDetails
import com.example.model.MediaDetails
import com.example.model.PermissionRisk
import com.example.model.SessionInspectionEntry
import com.example.model.TextDetails
import com.example.ui.UiCopy
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalForensicColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmptyInspectorHero(
    language: AppLanguage,
    isInspecting: Boolean,
    sessionHistory: List<SessionInspectionEntry>,
    onPickFile: () -> Unit,
    onSelectHistory: (SessionInspectionEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_inspector_hero_1796840671555),
                        contentDescription = stringResource(R.string.cd_hero_illustration),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.25f),
                                        MaterialTheme.colorScheme.surfaceContainer
                                    )
                                )
                            )
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = UiCopy.aiActiveBadge(language),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = UiCopy.emptyHeadline(language),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = UiCopy.emptyBody(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onPickFile,
                        enabled = !isInspecting,
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 16.dp, horizontal = 20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("pick_file_button")
                    ) {
                        if (isInspecting) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = UiCopy.inspectingNow(language),
                                style = MaterialTheme.typography.labelLarge
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.UploadFile,
                                contentDescription = stringResource(R.string.cd_pick_file),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = UiCopy.pickFilePrimary(language),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // Capabilities Grid
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            CapabilityChip(
                icon = Icons.Filled.Android,
                label = if (language == AppLanguage.GUJARATI) "APK પરમિશન અને DEX" else "APK Permissions & DEX"
            )
            CapabilityChip(
                icon = Icons.Outlined.Fingerprint,
                label = "SHA-256 Hash"
            )
            CapabilityChip(
                icon = Icons.Filled.VideoFile,
                label = if (language == AppLanguage.GUJARATI) "વિડિયો / ઓડિયો મેટાડેટા" else "Media Streams"
            )
            CapabilityChip(
                icon = Icons.Outlined.Memory,
                label = if (language == AppLanguage.GUJARATI) "નેટિવ .so અને ABI" else "Native .so & ABIs"
            )
            CapabilityChip(
                icon = Icons.Outlined.Shield,
                label = if (language == AppLanguage.GUJARATI) "Gemini સુરક્ષા ઓડિટ" else "Gemini Security Audit"
            )
        }

        if (sessionHistory.isNotEmpty()) {
            SessionHistoryStrip(
                language = language,
                history = sessionHistory,
                activeReportId = null,
                onSelectHistory = onSelectHistory
            )
        }
    }
}

@Composable
private fun CapabilityChip(
    icon: ImageVector,
    label: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun SessionHistoryStrip(
    language: AppLanguage,
    history: List<SessionInspectionEntry>,
    activeReportId: String?,
    onSelectHistory: (SessionInspectionEntry) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = UiCopy.recentSessionTitle(language),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(history, key = { it.report.id }) { entry ->
                val isSelected = entry.report.id == activeReportId
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectHistory(entry) }
                        .minimumInteractiveComponentSize()
                        .testTag("history_item_${entry.report.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = categoryIcon(entry.report.category),
                            contentDescription = stringResource(R.string.cd_history_item),
                            tint = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = entry.report.fileName,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.width(136.dp)
                            )
                            Text(
                                text = "${entry.report.category.name} • ${entry.report.formattedSize}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FileHeaderCard(
    report: FileInspectionReport,
    language: AppLanguage,
    onCopyHash: () -> Unit,
    onShareReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = categoryIcon(report.category),
                            contentDescription = stringResource(R.string.cd_file_category_icon),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = report.fileName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MetaPill(
                            text = report.category.name,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        MetaPill(
                            text = report.formattedSize,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onShareReport,
                    modifier = Modifier.testTag("share_report_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = stringResource(R.string.cd_share_report),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "MIME",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = report.mimeType,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }

            // SHA-256 Digest Block
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.GUJARATI) "SHA-256 ફિંગરપ્રિન્ટ" else "SHA-256 DIGEST",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = report.sha256,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onCopyHash,
                        modifier = Modifier.testTag("copy_hash_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_hash),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ApkDetailsCard(
    details: ApkDetails,
    language: AppLanguage
) {
    val forensic = LocalForensicColors.current
    val highCount = details.permissions.count { it.risk == PermissionRisk.HIGH }
    val sensitiveCount = details.permissions.count { it.risk == PermissionRisk.SENSITIVE }
    val normalCount = details.permissions.count { it.risk == PermissionRisk.NORMAL }
    var showAllPermissions by remember(details) { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Package Identity & Architecture Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeaderRow(
                    icon = Icons.Filled.Android,
                    title = if (language == AppLanguage.GUJARATI) "APK પેકેજ વિગતો" else "APK Package Identity"
                )

                if (details.packageName != null) {
                    KeyValueRow(
                        label = "Package ID",
                        value = details.packageName,
                        mono = true
                    )
                    KeyValueRow(
                        label = if (language == AppLanguage.GUJARATI) "વર્ઝન" else "Version",
                        value = "${details.versionName ?: "N/A"} (code ${details.versionCode ?: "-"})"
                    )
                    if (details.minSdk != null || details.targetSdk != null) {
                        KeyValueRow(
                            label = "Android SDK",
                            value = "minSdk ${details.minSdk ?: "?"} • targetSdk ${details.targetSdk ?: "?"}"
                        )
                    }
                } else if (details.parseWarning != null) {
                    Text(
                        text = details.parseWarning,
                        style = MaterialTheme.typography.bodySmall,
                        color = forensic.warningAccent
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatTile(
                        title = "ZIP Entries",
                        value = details.totalZipEntries.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        title = "DEX Files",
                        value = details.dexCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        title = "Native .so",
                        value = details.totalNativeLibCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (details.supportedAbis.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (language == AppLanguage.GUJARATI) "સપોર્ટેડ CPU આર્કિટેક્ચર (ABI)" else "Supported ABIs",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            details.supportedAbis.forEach { abi ->
                                MetaPill(
                                    text = abi,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        // Permissions Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeaderRow(
                    icon = Icons.Filled.Security,
                    title = if (language == AppLanguage.GUJARATI) {
                        "માંગેલી પરમિશન (${details.permissions.size})"
                    } else {
                        "Requested Permissions (${details.permissions.size})"
                    }
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RiskSummaryBadge(
                        label = UiCopy.riskLabel(PermissionRisk.HIGH, language),
                        count = highCount,
                        accentColor = forensic.dangerAccent,
                        modifier = Modifier.weight(1f)
                    )
                    RiskSummaryBadge(
                        label = UiCopy.riskLabel(PermissionRisk.SENSITIVE, language),
                        count = sensitiveCount,
                        accentColor = forensic.warningAccent,
                        modifier = Modifier.weight(1f)
                    )
                    RiskSummaryBadge(
                        label = UiCopy.riskLabel(PermissionRisk.NORMAL, language),
                        count = normalCount,
                        accentColor = forensic.safeAccent,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (details.permissions.isEmpty()) {
                    Text(
                        text = if (language == AppLanguage.GUJARATI) {
                            "કોઈ વિશેષ પરમિશન મળી નથી."
                        } else {
                            "No requested permissions declared."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    val displayed = if (showAllPermissions) details.permissions else details.permissions.take(12)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        displayed.forEach { perm ->
                            val dotColor = when (perm.risk) {
                                PermissionRisk.HIGH -> forensic.dangerAccent
                                PermissionRisk.SENSITIVE -> forensic.warningAccent
                                PermissionRisk.NORMAL -> forensic.safeAccent
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(dotColor)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = perm.shortName,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = perm.fullName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        if (details.permissions.size > 12) {
                            Text(
                                text = if (showAllPermissions) {
                                    if (language == AppLanguage.GUJARATI) "ઓછું બતાવો" else "Show fewer"
                                } else {
                                    if (language == AppLanguage.GUJARATI) {
                                        "વધુ ${details.permissions.size - 12} પરમિશન જુઓ"
                                    } else {
                                        "Show all ${details.permissions.size} permissions"
                                    }
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showAllPermissions = !showAllPermissions }
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                                    .testTag("toggle_all_permissions")
                            )
                        }
                    }
                }
            }
        }

        // Native Libraries Card
        if (details.nativeLibraries.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SectionHeaderRow(
                        icon = Icons.Outlined.Memory,
                        title = if (language == AppLanguage.GUJARATI) {
                            "નેટિવ લાઇબ્રેરીઝ (${details.totalNativeLibCount})"
                        } else {
                            "Native Libraries (${details.totalNativeLibCount})"
                        }
                    )
                    details.nativeLibraries.forEach { lib ->
                        Text(
                            text = "• $lib",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MediaDetailsCard(
    details: MediaDetails,
    language: AppLanguage
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeaderRow(
                icon = if (details.hasVideo) Icons.Filled.VideoFile else Icons.Filled.AudioFile,
                title = if (language == AppLanguage.GUJARATI) "મીડિયા મેટાડેટા" else "Media Stream Metadata"
            )

            if (details.errorMessage != null) {
                Text(
                    text = details.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatTile(
                        title = if (language == AppLanguage.GUJARATI) "સમયગાળો" else "Duration",
                        value = details.formattedDuration,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        title = if (language == AppLanguage.GUJARATI) "બિટરેટ" else "Bitrate",
                        value = details.formattedBitrate,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (details.width != null && details.height != null) {
                    KeyValueRow(
                        label = if (language == AppLanguage.GUJARATI) "રિઝોલ્યુશન" else "Resolution",
                        value = "${details.width} × ${details.height} px",
                        mono = true
                    )
                }
                KeyValueRow(
                    label = if (language == AppLanguage.GUJARATI) "વિડિયો ટ્રેક" else "Video Track",
                    value = if (details.hasVideo) "Yes" else "No"
                )
                KeyValueRow(
                    label = if (language == AppLanguage.GUJARATI) "ઓડિયો ટ્રેક" else "Audio Track",
                    value = if (details.hasAudio) "Yes" else "No"
                )
                if (!details.containerMime.isNullOrBlank()) {
                    KeyValueRow(
                        label = "Container",
                        value = details.containerMime,
                        mono = true
                    )
                }
                if (!details.frameRate.isNullOrBlank()) {
                    KeyValueRow(
                        label = "Frame Rate",
                        value = "${details.frameRate} fps",
                        mono = true
                    )
                }
            }
        }
    }
}

@Composable
fun ExtraFileDetailsCard(
    imageDetails: ImageDetails?,
    archiveDetails: ArchiveDetails?,
    textDetails: TextDetails?,
    language: AppLanguage
) {
    if (imageDetails == null && archiveDetails == null && textDetails == null) return

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (imageDetails != null) {
                SectionHeaderRow(
                    icon = Icons.Filled.Image,
                    title = if (language == AppLanguage.GUJARATI) "ઇમેજ વિગતો" else "Image Properties"
                )
                KeyValueRow(
                    label = if (language == AppLanguage.GUJARATI) "પરિમાણ" else "Dimensions",
                    value = "${imageDetails.width} × ${imageDetails.height} px",
                    mono = true
                )
                if (!imageDetails.decodedMimeType.isNullOrBlank()) {
                    KeyValueRow(label = "Format", value = imageDetails.decodedMimeType, mono = true)
                }
            }

            if (archiveDetails != null) {
                SectionHeaderRow(
                    icon = Icons.Filled.FolderZip,
                    title = if (language == AppLanguage.GUJARATI) "આર્કાઇવ વિગતો" else "Archive Contents"
                )
                KeyValueRow(label = "Total Entries", value = archiveDetails.totalEntries.toString(), mono = true)
                KeyValueRow(
                    label = "Uncompressed",
                    value = FileInspectorEngine.formatBytes(archiveDetails.uncompressedBytes)
                )
                if (archiveDetails.sampleEntries.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    archiveDetails.sampleEntries.forEach { entry ->
                        Text(
                            text = "• $entry",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (textDetails != null) {
                SectionHeaderRow(
                    icon = Icons.Filled.Description,
                    title = if (language == AppLanguage.GUJARATI) "ટેક્સ્ટ વિગતો" else "Text Metrics"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        title = if (language == AppLanguage.GUJARATI) "લાઇન્સ" else "Lines",
                        value = textDetails.lineCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        title = if (language == AppLanguage.GUJARATI) "અક્ષરો" else "Characters",
                        value = textDetails.charCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    icon: ImageVector,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun KeyValueRow(
    label: String,
    value: String,
    mono: Boolean = false
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = value,
            fontFamily = if (mono) JetBrainsMonoFontFamily else null,
            style = if (mono) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun StatTile(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RiskSummaryBadge(
    label: String,
    count: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accentColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = accentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MetaPill(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

fun categoryIcon(category: FileCategory): ImageVector = when (category) {
    FileCategory.APK -> Icons.Filled.Android
    FileCategory.VIDEO -> Icons.Filled.VideoFile
    FileCategory.AUDIO -> Icons.Filled.AudioFile
    FileCategory.IMAGE -> Icons.Filled.Image
    FileCategory.ARCHIVE -> Icons.Filled.FolderZip
    FileCategory.DOCUMENT -> Icons.Filled.Description
    FileCategory.OTHER -> Icons.Filled.InsertDriveFile
}
