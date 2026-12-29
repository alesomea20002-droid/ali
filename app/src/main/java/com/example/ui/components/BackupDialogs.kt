package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MergeType
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.FormatUtils
import com.example.data.backup.BackupManager
import com.example.data.backup.HisabatiBackupData
import com.example.data.backup.LastBackupInfo
import com.example.data.backup.RestoreMode
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldOutline
import com.example.ui.theme.GoldOutlineSubtle
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.WarmGoldDark
import com.example.ui.theme.WarmIvory

@Composable
fun BackupSectionCard(
    lastBackupInfo: LastBackupInfo?,
    totalRecordCount: Int,
    isBusy: Boolean,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(22.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("backup_section_card"),
        shape = shape,
        color = CharcoalCard,
        border = BorderStroke(1.2.dp, GoldOutline),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GoldContainer)
                            .border(1.dp, GoldOutline, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Backup,
                            contentDescription = null,
                            tint = BrightGold,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "النسخ الاحتياطي",
                            color = BrightGold,
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "حفظ محلي بصيغة JSON بدون تسجيل دخول",
                            color = MutedSand,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (isBusy) {
                    CircularProgressIndicator(
                        color = BrightGold,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Export / Save Backup Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("backup_export_button")
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(BrightGold, ChampagneGold, WarmGoldDark),
                            ),
                        )
                        .clickable(enabled = !isBusy, onClick = onExportClick)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FileDownload,
                            contentDescription = "حفظ نسخة احتياطية",
                            tint = ObsidianDeep,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "نسخة احتياطية",
                            color = ObsidianDeep,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                        )
                    }
                }

                // Import / Restore Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("backup_import_button")
                        .clip(RoundedCornerShape(16.dp))
                        .background(CharcoalElevated)
                        .border(1.3.dp, ChampagneGold.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
                        .clickable(enabled = !isBusy, onClick = onImportClick)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FileUpload,
                            contentDescription = "استيراد نسخة احتياطية",
                            tint = BrightGold,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "استيراد",
                            color = BrightGold,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                        )
                    }
                }
            }

            // Status Line
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("backup_status_line")
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianBlack.copy(alpha = 0.65f))
                    .border(1.dp, GoldOutlineSubtle, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = if (lastBackupInfo != null) EmeraldAccent else MutedSand,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                val statusText = if (lastBackupInfo != null) {
                    "آخر حفظ: ${BackupManager.formatBackupTimestamp(lastBackupInfo.timestampMillis)} • ${lastBackupInfo.recordCount} سجل"
                } else {
                    "لم يتم حفظ نسخة احتياطية بعد • الحالي: $totalRecordCount سجل"
                }
                Text(
                    text = statusText,
                    color = if (lastBackupInfo != null) WarmIvory.copy(alpha = 0.9f) else MutedSand,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun RestoreBackupDialog(
    backup: HisabatiBackupData,
    currentRecordCount: Int,
    onSelectMode: (RestoreMode) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("restore_backup_dialog"),
            shape = RoundedCornerShape(26.dp),
            color = CharcoalCard,
            border = BorderStroke(1.4.dp, ChampagneGold),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "استعادة النسخة الاحتياطية",
                    color = BrightGold,
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = "تم التحقق من صحة الملف (${FormatUtils.formatDate(backup.exportedAtMillis)}). اختر طريقة الاستعادة:",
                    color = WarmIvory,
                    style = MaterialTheme.typography.bodyMedium,
                )

                // Summary Breakdown
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianBlack.copy(alpha = 0.7f))
                        .border(1.dp, GoldOutlineSubtle, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SummaryStatLine("إجمالي سجلات الملف", "${backup.totalRecords} سجل", BrightGold)
                    SummaryStatLine("السجلات الحالية على جهازك", "$currentRecordCount سجل", MutedSand)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "إدخال: ${backup.stockIn.size} • إخراج: ${backup.stockOut.size} • ديون: ${backup.debts.size} • مصروفات: ${backup.expenses.size} • أخرى: ${backup.otherProfits.size}",
                        color = MutedSand,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }

                // Option 1: Merge without duplicates
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("restore_merge_button")
                        .clip(RoundedCornerShape(16.dp))
                        .background(EmeraldContainer)
                        .border(1.4.dp, EmeraldAccent, RoundedCornerShape(16.dp))
                        .clickable { onSelectMode(RestoreMode.MERGE) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.MergeType,
                            contentDescription = null,
                            tint = EmeraldAccent,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "دمج بدون تكرار",
                                color = EmeraldAccent,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = "يبقي بياناتك الحالية ويضيف السجلات الجديدة فقط",
                                color = WarmIvory.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }

                // Option 2: Replace current data
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("restore_replace_button")
                        .clip(RoundedCornerShape(16.dp))
                        .background(CrimsonContainer)
                        .border(1.4.dp, CrimsonAccent, RoundedCornerShape(16.dp))
                        .clickable { onSelectMode(RestoreMode.REPLACE) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            tint = CrimsonAccent,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "استبدال البيانات الحالية",
                                color = CrimsonAccent,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = "يحذف البيانات الحالية ويستبدلها ببيانات الملف بالكامل",
                                color = WarmIvory.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("restore_cancel_button"),
                    ) {
                        Text(
                            text = "إلغاء",
                            color = MutedSand,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatLine(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = WarmIvory,
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = value,
            color = valueColor,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        )
    }
}
