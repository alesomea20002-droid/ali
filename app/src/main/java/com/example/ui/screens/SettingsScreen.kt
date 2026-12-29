package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.FormatUtils
import com.example.ui.components.BackupSectionCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldOutline
import com.example.ui.theme.GoldOutlineSubtle
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.WarmIvory
import com.example.ui.viewmodel.CategoryStockItem
import com.example.ui.viewmodel.HisabatiUiState

@Composable
fun SettingsScreen(
    state: HisabatiUiState,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onEditCategory: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "الضبط",
                        color = BrightGold,
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    Text(
                        text = "النسخ الاحتياطي وإدارة أسماء أصناف الفحم",
                        color = MutedSand,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            // Backup & Import Section
            item {
                BackupSectionCard(
                    lastBackupInfo = state.lastBackupInfo,
                    totalRecordCount = state.totalRecordCount,
                    isBusy = state.isBackupBusy,
                    onExportClick = onExportBackup,
                    onImportClick = onImportBackup,
                )
            }

            // Charcoal Categories Rename Management Section
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_categories_card"),
                    shape = RoundedCornerShape(22.dp),
                    color = CharcoalCard,
                    border = BorderStroke(1.2.dp, GoldOutline),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GoldContainer)
                                    .border(1.dp, GoldOutline, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Category,
                                    contentDescription = null,
                                    tint = BrightGold,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "أسماء أصناف الفحم",
                                    color = BrightGold,
                                    style = MaterialTheme.typography.titleLarge,
                                )
                                Text(
                                    text = "عدّل اسم أي صنف وسيُحدّث تلقائياً بكل السجلات",
                                    color = MutedSand,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }

                        HorizontalDivider(color = GoldOutlineSubtle, thickness = 1.dp)

                        val categories = state.dashboard.categoryStocks
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            categories.forEach { catItem ->
                                CategoryManageRow(
                                    item = catItem,
                                    onEdit = { onEditCategory(catItem.category) },
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun CategoryManageRow(
    item: CategoryStockItem,
    onEdit: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_category_row_${item.category}")
            .clip(RoundedCornerShape(14.dp))
            .background(CharcoalElevated)
            .border(1.dp, GoldOutlineSubtle, RoundedCornerShape(14.dp))
            .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.category,
                color = WarmIvory,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                text = "الرصيد الحالي: ${FormatUtils.formatKg(item.availableKg)}",
                color = MutedSand,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Row(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("settings_edit_category_${item.category}")
                .clip(RoundedCornerShape(12.dp))
                .background(GoldContainer)
                .border(1.dp, ChampagneGold.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                .clickable(onClick = onEdit)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "تعديل اسم الصنف ${item.category}",
                tint = BrightGold,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "تعديل",
                color = BrightGold,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
