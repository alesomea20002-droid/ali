package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FormatUtils
import com.example.data.local.PaymentMethod
import com.example.data.local.StockInEntity
import com.example.data.local.StockOutEntity
import com.example.ui.components.LuxuryEmptyState
import com.example.ui.components.LuxurySectionCard
import com.example.ui.components.RecordActionButtons
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldOutline
import com.example.ui.theme.GoldOutlineSubtle
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.WarmIvory
import com.example.ui.viewmodel.HisabatiUiState
import com.example.ui.viewmodel.InventoryTab

@Composable
fun InventoryScreen(
    state: HisabatiUiState,
    selectedTab: InventoryTab,
    onSelectTab: (InventoryTab) -> Unit,
    onAddStockIn: () -> Unit,
    onEditStockIn: (StockInEntity) -> Unit,
    onDeleteStockIn: (StockInEntity) -> Unit,
    onAddStockOut: () -> Unit,
    onEditStockOut: (StockOutEntity) -> Unit,
    onDeleteStockOut: (StockOutEntity) -> Unit,
    onOpenCategoryDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "حركة المستودع",
                color = BrightGold,
                style = MaterialTheme.typography.headlineLarge,
            )
            Text(
                text = "المتاح لكل صنف منفصل وسجل عمليات الإدخال والإخراج",
                color = MutedSand,
                style = MaterialTheme.typography.bodySmall,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Separate per-category stock chips strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.dashboard.categoryStocks.forEach { cat ->
                    Surface(
                        onClick = { onOpenCategoryDetail(cat.category) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("inventory_category_chip_${cat.category}"),
                        shape = RoundedCornerShape(14.dp),
                        color = GoldContainer,
                        border = BorderStroke(
                            1.dp,
                            if (cat.availableKg < 0.0) CrimsonAccent else GoldOutline,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${cat.category}: ",
                                color = WarmIvory,
                                style = MaterialTheme.typography.labelMedium,
                            )
                            Text(
                                text = FormatUtils.formatKg(cat.availableKg),
                                color = if (cat.availableKg < 0.0) CrimsonAccent else BrightGold,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Luxury Segmented Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CharcoalCard)
                    .border(1.dp, GoldOutline, RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                InventoryTabButton(
                    label = "إدخال (${state.stockInList.size})",
                    selected = selectedTab == InventoryTab.STOCK_IN,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_stock_in"),
                    onClick = { onSelectTab(InventoryTab.STOCK_IN) },
                )
                InventoryTabButton(
                    label = "إخراج (${state.stockOutList.size})",
                    selected = selectedTab == InventoryTab.STOCK_OUT,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_stock_out"),
                    onClick = { onSelectTab(InventoryTab.STOCK_OUT) },
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedTab == InventoryTab.STOCK_IN) {
                if (state.stockInList.isEmpty()) {
                    LuxuryEmptyState(
                        icon = Icons.Rounded.AddShoppingCart,
                        title = "لا توجد عمليات إدخال فحم بعد",
                        hint = "اضغط على الزر أدناه لتسجيل أول شحنة فحم للمستودع",
                        actionLabel = "إدخال فحم",
                        onAction = onAddStockIn,
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.stockInList, key = { "in_${it.id}" }) { entry ->
                            StockInRecordCard(
                                entry = entry,
                                onEdit = { onEditStockIn(entry) },
                                onDelete = { onDeleteStockIn(entry) },
                            )
                        }
                    }
                }
            } else {
                if (state.stockOutList.isEmpty()) {
                    LuxuryEmptyState(
                        icon = Icons.Rounded.Sell,
                        title = "لا توجد عمليات إخراج فحم بعد",
                        hint = "اضغط على الزر أدناه لتسجيل أول عملية بيع فحم",
                        actionLabel = "إخراج فحم",
                        onAction = onAddStockOut,
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.stockOutList, key = { "out_${it.id}" }) { entry ->
                            StockOutRecordCard(
                                entry = entry,
                                batchProfit = state.saleProfits[entry.id],
                                onEdit = { onEditStockOut(entry) },
                                onDelete = { onDeleteStockOut(entry) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InventoryTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) ChampagneGold else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) ObsidianDeep else MutedSand,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun CategoryBadge(category: String) {
    Surface(
        color = GoldContainer,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, GoldOutline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Category,
                contentDescription = null,
                tint = BrightGold,
                modifier = Modifier.size(13.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = category,
                color = BrightGold,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Composable
private fun PaymentMethodBadge(paymentMethod: String) {
    val isDebt = paymentMethod == PaymentMethod.DEBT
    Surface(
        color = if (isDebt) AmberContainer else EmeraldContainer,
        shape = RoundedCornerShape(50),
        border = BorderStroke(
            1.dp,
            if (isDebt) ChampagneGold.copy(alpha = 0.65f) else EmeraldAccent.copy(alpha = 0.55f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (isDebt) Icons.Rounded.AccountBalanceWallet else Icons.Rounded.Payments,
                contentDescription = null,
                tint = if (isDebt) BrightGold else EmeraldAccent,
                modifier = Modifier.size(13.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isDebt) "دين" else "كاش",
                color = if (isDebt) BrightGold else EmeraldAccent,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Composable
private fun StockInRecordCard(
    entry: StockInEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    LuxurySectionCard(borderColor = GoldOutlineSubtle) {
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
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(GoldContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalShipping,
                        contentDescription = null,
                        tint = BrightGold,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = entry.supplierName,
                        color = WarmIvory,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CategoryBadge(category = entry.category)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = MutedSand,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = FormatUtils.formatDate(entry.dateMillis),
                                color = MutedSand,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
            RecordActionButtons(
                onEdit = onEdit,
                onDelete = onDelete,
                editTag = "edit_stock_in_${entry.id}",
                deleteTag = "delete_stock_in_${entry.id}",
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = GoldOutlineSubtle)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column {
                Text(
                    text = "الكمية: ${FormatUtils.formatKg(entry.quantityKg)}",
                    color = WarmIvory,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    text = "سعر الكيلو: ${FormatUtils.formatMoney(entry.pricePerKg)}",
                    color = MutedSand,
                    style = MaterialTheme.typography.bodySmall,
                )
                if (entry.extraFees > 0.0) {
                    Text(
                        text = "أجور إضافية: ${FormatUtils.formatMoney(entry.extraFees)} • النهائي: ${FormatUtils.formatMoney(entry.finalPricePerKg)}/كغ",
                        color = BrightGold,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "الإجمالي",
                    color = MutedSand,
                    style = MaterialTheme.typography.labelSmall,
                )
                Text(
                    text = FormatUtils.formatMoney(entry.totalCost),
                    color = BrightGold,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                )
            }
        }

        if (entry.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "ملاحظة: ${entry.notes}",
                color = MutedSand,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun StockOutRecordCard(
    entry: StockOutEntity,
    batchProfit: com.example.ui.viewmodel.SaleBatchProfit?,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    LuxurySectionCard(borderColor = GoldOutlineSubtle) {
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
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (entry.paymentMethod == PaymentMethod.DEBT) AmberContainer else EmeraldContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = if (entry.paymentMethod == PaymentMethod.DEBT) BrightGold else EmeraldAccent,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = entry.customerName,
                        color = WarmIvory,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CategoryBadge(category = entry.category)
                        PaymentMethodBadge(paymentMethod = entry.paymentMethod)
                    }
                }
            }
            RecordActionButtons(
                onEdit = onEdit,
                onDelete = onDelete,
                editTag = "edit_stock_out_${entry.id}",
                deleteTag = "delete_stock_out_${entry.id}",
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = GoldOutlineSubtle)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column {
                Text(
                    text = "الكمية: ${FormatUtils.formatKg(entry.quantityKg)}",
                    color = WarmIvory,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    text = "${FormatUtils.formatDate(entry.dateMillis)} • سعر الكيلو: ${FormatUtils.formatMoney(entry.salePricePerKg)}",
                    color = MutedSand,
                    style = MaterialTheme.typography.bodySmall,
                )
                if (entry.extraFees > 0.0) {
                    Text(
                        text = "أجرة الباص / إضافية: -${FormatUtils.formatMoney(entry.extraFees)}",
                        color = CrimsonAccent,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "إجمالي البيع",
                    color = MutedSand,
                    style = MaterialTheme.typography.labelSmall,
                )
                Text(
                    text = FormatUtils.formatMoney(entry.totalRevenue),
                    color = if (entry.paymentMethod == PaymentMethod.DEBT) BrightGold else EmeraldAccent,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                )
            }
        }

        if (batchProfit != null) {
            Spacer(modifier = Modifier.height(10.dp))
            val isLoss = batchProfit.profit < 0.0
            val stripColor = if (isLoss) CrimsonAccent else EmeraldAccent
            val stripBg = if (isLoss) com.example.ui.theme.CrimsonContainer else EmeraldContainer.copy(alpha = 0.72f)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stock_out_profit_strip_${entry.id}")
                    .clip(RoundedCornerShape(12.dp))
                    .background(stripBg)
                    .border(1.dp, stripColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isLoss) "خسارة الدفعة" else "ربح الدفعة",
                        color = stripColor,
                        style = MaterialTheme.typography.labelLarge,
                    )
                    val breakdown = buildString {
                        if (batchProfit.hasCostData) {
                            append("التكلفة: ${FormatUtils.formatMoney(batchProfit.quantityCost)}")
                        } else {
                            append("لا توجد مشتريات مسجلة لهذا الصنف بعد")
                        }
                        if (batchProfit.extraFees > 0.0) {
                            append(" • أجرة: ${FormatUtils.formatMoney(batchProfit.extraFees)}")
                        }
                    }
                    Text(
                        text = breakdown,
                        color = WarmIvory.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
                val formattedProfit = FormatUtils.formatWholeMoney(batchProfit.profit)
                Text(
                    text = if (formattedProfit != "0" && !formattedProfit.startsWith("-")) {
                        "+$formattedProfit"
                    } else {
                        formattedProfit
                    },
                    color = stripColor,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
        }

        if (entry.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "ملاحظة: ${entry.notes}",
                color = MutedSand,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
