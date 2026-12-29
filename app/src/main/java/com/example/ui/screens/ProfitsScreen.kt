package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FormatUtils
import com.example.data.YearMonthKey
import com.example.data.local.OtherProfitEntity
import com.example.ui.components.LuxurySectionCard
import com.example.ui.components.RecordActionButtons
import com.example.ui.theme.AmberWarning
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
import com.example.ui.theme.WarmIvory
import com.example.ui.viewmodel.HisabatiUiState

@Composable
fun ProfitsScreen(
    state: HisabatiUiState,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onResetCurrentMonth: () -> Unit,
    onAddOtherProfit: () -> Unit,
    onEditOtherProfit: (OtherProfitEntity) -> Unit,
    onDeleteOtherProfit: (OtherProfitEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val profit = state.monthlyProfit
    val isCurrentMonth = profit.month == YearMonthKey.current()
    val isCoalPositive = profit.coalProfit >= 0.0
    val isCombinedPositive = profit.combinedProfit >= 0.0
    val isRemainingPositive = profit.remainingAfterExpenses >= 0.0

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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "تقرير الأرباح",
                        color = BrightGold,
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    Text(
                        text = "ربح الفحم منفصل عن الأرباح الأخرى، والمصروفات لا تُطرح من الربح",
                        color = MutedSand,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            // 1. Month Picker Bar
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = CharcoalCard,
                    border = BorderStroke(1.2.dp, GoldOutline),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        IconButton(
                            onClick = onPrevMonth,
                            modifier = Modifier.testTag("profit_prev_month_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "الشهر السابق",
                                tint = BrightGold,
                                modifier = Modifier.size(26.dp),
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !isCurrentMonth, onClick = onResetCurrentMonth)
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = profit.month.toArabicLabel(),
                                color = BrightGold,
                                style = MaterialTheme.typography.titleLarge,
                            )
                            if (!isCurrentMonth) {
                                Text(
                                    text = "اضغط للعودة للشهر الحالي",
                                    color = MutedSand,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }

                        IconButton(
                            onClick = onNextMonth,
                            modifier = Modifier.testTag("profit_next_month_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "الشهر التالي",
                                tint = BrightGold,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }
            }

            // 2. Hero Combined Monthly Profit Card at TOP (enlarged, with Remaining After Expenses inside)
            item {
                val shape = RoundedCornerShape(24.dp)
                val accent = if (isCombinedPositive) BrightGold else CrimsonAccent
                val badgeTint = if (isCombinedPositive) BrightGold else CrimsonAccent
                val remainingAccent = if (isRemainingPositive) EmeraldAccent else CrimsonAccent
                val remainingBg = if (isRemainingPositive) EmeraldContainer.copy(alpha = 0.5f) else CrimsonContainer
                val remainingBorder = if (isRemainingPositive) EmeraldAccent.copy(alpha = 0.65f) else CrimsonAccent
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profit_net_card")
                        .clip(shape)
                        .background(
                            Brush.linearGradient(
                                colors = if (isCombinedPositive) {
                                    listOf(Color(0xFF2E2510), Color(0xFF1A160D), CharcoalCard)
                                } else {
                                    listOf(CrimsonContainer, CharcoalCard)
                                },
                            ),
                        )
                        .border(1.8.dp, if (isCombinedPositive) BrightGold else CrimsonAccent, shape)
                        .padding(20.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isCurrentMonth) {
                                        "أرباح هذا الشهر (${profit.month.toArabicLabel()})"
                                    } else {
                                        "أرباح ${profit.month.toArabicLabel()}"
                                    },
                                    color = WarmIvory,
                                    style = MaterialTheme.typography.titleLarge,
                                )
                                Text(
                                    text = "ربح الفحم + الأرباح الأخرى",
                                    color = ChampagneGold,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(if (isCombinedPositive) GoldContainer else CrimsonContainer)
                                    .border(
                                        1.2.dp,
                                        if (isCombinedPositive) ChampagneGold else CrimsonAccent,
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (isCombinedPositive) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
                                    contentDescription = null,
                                    tint = badgeTint,
                                    modifier = Modifier.size(25.dp),
                                )
                            }
                        }

                        Text(
                            text = FormatUtils.formatWholeMoney(profit.combinedProfit),
                            color = accent,
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 38.sp),
                        )

                        Text(
                            text = "الفحم: ${FormatUtils.formatWholeMoney(profit.coalProfit)}  +  أخرى: ${FormatUtils.formatWholeMoney(profit.otherProfitsTotal)}",
                            color = WarmIvory.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        )

                        // Remaining after expenses strip (red if expenses > profit)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profit_remaining_after_expenses_card")
                                .clip(RoundedCornerShape(14.dp))
                                .background(remainingBg)
                                .border(1.2.dp, remainingBorder, RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = remainingAccent,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "الباقي بعد المصروفات",
                                        color = if (isRemainingPositive) WarmIvory else CrimsonAccent,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    )
                                    if (!isRemainingPositive) {
                                        Text(
                                            text = "المصروفات أكبر من الربح",
                                            color = CrimsonAccent.copy(alpha = 0.9f),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    }
                                }
                            }
                            Text(
                                text = FormatUtils.formatWholeMoney(profit.remainingAfterExpenses),
                                color = remainingAccent,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }
                }
            }

            // 3. Compact Coal Profit Card (ربح الفحم منفصل ومصغّر)
            item {
                val shape = RoundedCornerShape(18.dp)
                val accent = if (isCoalPositive) BrightGold else CrimsonAccent
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profit_coal_card")
                        .clip(shape)
                        .background(
                            Brush.linearGradient(
                                colors = if (isCoalPositive) {
                                    listOf(Color(0xFF1F1A10), CharcoalCard)
                                } else {
                                    listOf(CrimsonContainer, CharcoalCard)
                                },
                            ),
                        )
                        .border(
                            1.2.dp,
                            if (isCoalPositive) GoldOutline else CrimsonAccent,
                            shape,
                        )
                        .padding(14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isCoalPositive) GoldContainer else CrimsonContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "ربح الفحم",
                                        color = WarmIvory,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    )
                                    val marginPct = if (profit.totalSales > 0.0) {
                                        (profit.coalProfit / profit.totalSales) * 100.0
                                    } else 0.0
                                    Text(
                                        text = if (profit.totalSales > 0.0) {
                                            "هامش الربح: ${FormatUtils.formatQuantity(marginPct)}%"
                                        } else {
                                            "لا توجد مبيعات فحم هذا الشهر"
                                        },
                                        color = MutedSand,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                            }
                            Text(
                                text = FormatUtils.formatWholeMoney(profit.coalProfit),
                                color = accent,
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
                            )
                        }

                        // Compact breakdown inside coal card
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MiniBreakdownPill(
                                label = "المبيعات",
                                value = FormatUtils.formatWholeMoney(profit.totalSales),
                                accent = EmeraldAccent,
                                modifier = Modifier.weight(1f),
                            )
                            MiniBreakdownPill(
                                label = "تكلفة الفحم",
                                value = FormatUtils.formatWholeMoney(profit.cogs),
                                accent = AmberWarning,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (profit.totalOutgoingExtraFees > 0.0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CrimsonContainer.copy(alpha = 0.55f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "أجور إضافية (إخراج فحم / باص)",
                                    color = WarmIvory,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                                Text(
                                    text = "- ${FormatUtils.formatWholeMoney(profit.totalOutgoingExtraFees)}",
                                    color = CrimsonAccent,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                        }

                        ProfitDistributionBar(
                            sales = profit.totalSales,
                            cogs = profit.cogs,
                            expenses = profit.totalOutgoingExtraFees,
                            netProfit = profit.coalProfit,
                        )
                    }
                }
            }

            // 4. Other Profits Card (الأرباح الأخرى منفصلة مع مصدر كل ربح)
            item {
                LuxurySectionCard(
                    borderColor = ChampagneGold.copy(alpha = 0.65f),
                    modifier = Modifier.testTag("profit_other_card"),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(EmeraldContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.BusinessCenter,
                                        contentDescription = null,
                                        tint = EmeraldAccent,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "الأرباح الأخرى",
                                        color = WarmIvory,
                                        style = MaterialTheme.typography.titleLarge,
                                    )
                                    Text(
                                        text = "تجارتك الثانية (${profit.monthOtherProfitEntries.size} عملية)",
                                        color = MutedSand,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                            Text(
                                text = FormatUtils.formatWholeMoney(profit.otherProfitsTotal),
                                color = EmeraldAccent,
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp),
                            )
                        }

                        // Inline Add Button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("add_other_profit_inline_button")
                                .clip(RoundedCornerShape(14.dp))
                                .background(GoldContainer)
                                .border(1.dp, ChampagneGold.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                                .clickable(onClick = onAddOtherProfit)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "إضافة ربح آخر",
                                color = BrightGold,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }

                        if (profit.monthOtherProfitEntries.isEmpty()) {
                            Text(
                                text = "لا توجد أرباح أخرى مسجلة في ${profit.month.toArabicLabel()}",
                                color = MutedSand,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                            )
                        } else {
                            HorizontalDivider(color = GoldOutlineSubtle, thickness = 1.dp)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                profit.monthOtherProfitEntries.forEach { entry ->
                                    OtherProfitEntryRow(
                                        entry = entry,
                                        onEdit = { onEditOtherProfit(entry) },
                                        onDelete = { onDeleteOtherProfit(entry) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. General Expenses Card (المصروفات لا تُطرح من الربح)
            item {
                ProfitMetricRow(
                    title = "المصروفات (للمتابعة)",
                    subtitle = "${profit.monthExpenseEntries.size} عملية مصروف • لا تُطرح من الربح",
                    value = FormatUtils.formatWholeMoney(profit.totalExpenses),
                    accentColor = MutedSand,
                    iconBg = CrimsonContainer.copy(alpha = 0.6f),
                    icon = Icons.Rounded.ReceiptLong,
                )
            }

            // Month Purchases Info Strip
            if (profit.totalPurchases > 0.0) {
                item {
                    LuxurySectionCard(borderColor = GoldOutlineSubtle) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Sell,
                                    contentDescription = null,
                                    tint = BrightGold,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "مشتريات الفحم خلال الشهر",
                                        color = WarmIvory,
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = "تُحتسب ضمن متوسط التكلفة عند البيع",
                                        color = MutedSand,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                            Text(
                                text = FormatUtils.formatMoney(profit.totalPurchases),
                                color = BrightGold,
                                style = MaterialTheme.typography.titleLarge,
                            )
                        }
                    }
                }
            }

            // Month Sales Preview List (with per-batch profit/loss strips)
            if (profit.monthSalesEntries.isNotEmpty()) {
                item {
                    Text(
                        text = "مبيعات ${profit.month.toArabicLabel()} (${profit.monthSalesEntries.size})",
                        color = BrightGold,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                items(profit.monthSalesEntries, key = { "msale_${it.id}" }) { sale ->
                    val batchProfit = state.saleProfits[sale.id]
                    val isLoss = (batchProfit?.profit ?: 0.0) < 0.0
                    val profitColor = if (isLoss) CrimsonAccent else EmeraldAccent
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = CharcoalCard,
                        border = BorderStroke(
                            1.dp,
                            if (isLoss) CrimsonAccent.copy(alpha = 0.55f) else GoldOutlineSubtle,
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = sale.customerName,
                                        color = WarmIvory,
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = "${FormatUtils.formatDate(sale.dateMillis)} • ${sale.category} • ${FormatUtils.formatKg(sale.quantityKg)}",
                                        color = MutedSand,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                                Text(
                                    text = FormatUtils.formatMoney(sale.totalRevenue),
                                    color = BrightGold,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            if (batchProfit != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isLoss) CrimsonContainer else EmeraldContainer.copy(alpha = 0.65f),
                                        )
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = if (isLoss) "خسارة الدفعة" else "ربح الدفعة",
                                        color = profitColor,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    )
                                    val formattedProfit = FormatUtils.formatWholeMoney(batchProfit.profit)
                                    Text(
                                        text = if (formattedProfit != "0" && !formattedProfit.startsWith("-")) {
                                            "+$formattedProfit"
                                        } else {
                                            formattedProfit
                                        },
                                        color = profitColor,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Month Expenses Preview List
            if (profit.monthExpenseEntries.isNotEmpty()) {
                item {
                    Text(
                        text = "مصروفات ${profit.month.toArabicLabel()} (${profit.monthExpenseEntries.size})",
                        color = BrightGold,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                items(profit.monthExpenseEntries, key = { "mexp_${it.id}" }) { exp ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = CharcoalCard,
                        border = BorderStroke(1.dp, GoldOutlineSubtle),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = exp.description,
                                    color = WarmIvory,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = FormatUtils.formatDate(exp.dateMillis),
                                    color = MutedSand,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            Text(
                                text = FormatUtils.formatMoney(exp.amount),
                                color = CrimsonAccent,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniBreakdownPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CharcoalElevated)
            .border(1.dp, GoldOutlineSubtle, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
    ) {
        Text(
            text = label,
            color = MutedSand,
            style = MaterialTheme.typography.labelSmall,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            color = accent,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        )
    }
}

@Composable
private fun OtherProfitEntryRow(
    entry: OtherProfitEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("other_profit_row_${entry.id}")
            .clip(RoundedCornerShape(14.dp))
            .background(CharcoalElevated)
            .border(1.dp, GoldOutlineSubtle, RoundedCornerShape(14.dp))
            .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.source,
                color = WarmIvory,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                text = FormatUtils.formatDate(entry.dateMillis),
                color = MutedSand,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "+${FormatUtils.formatMoney(entry.amount)}",
                color = EmeraldAccent,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
            RecordActionButtons(
                onEdit = onEdit,
                onDelete = onDelete,
                editTag = "edit_other_profit_${entry.id}",
                deleteTag = "delete_other_profit_${entry.id}",
            )
        }
    }
}

@Composable
private fun ProfitMetricRow(
    title: String,
    subtitle: String,
    value: String,
    accentColor: Color,
    iconBg: Color,
    icon: ImageVector,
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
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        color = WarmIvory,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = subtitle,
                        color = MutedSand,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            Text(
                text = value,
                color = accentColor,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 23.sp),
            )
        }
    }
}

@Composable
private fun ProfitDistributionBar(
    sales: Double,
    cogs: Double,
    expenses: Double,
    netProfit: Double,
) {
    val total = maxOf(sales, cogs + expenses, 1.0)
    val cogsFraction = (cogs / total).toFloat().coerceIn(0f, 1f)
    val expensesFraction = (expenses / total).toFloat().coerceIn(0f, 1f)
    val profitFraction = if (netProfit > 0.0) (netProfit / total).toFloat().coerceIn(0f, 1f) else 0f

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(50)),
        ) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = Color(0xFF2B2731),
                size = Size(w, h),
                cornerRadius = CornerRadius(h / 2f, h / 2f),
            )
            var offsetX = 0f
            val cogsW = w * cogsFraction
            if (cogsW > 0f) {
                drawRect(
                    color = AmberWarning,
                    topLeft = Offset(offsetX, 0f),
                    size = Size(cogsW, h),
                )
                offsetX += cogsW
            }
            val expW = w * expensesFraction
            if (expW > 0f) {
                drawRect(
                    color = CrimsonAccent,
                    topLeft = Offset(offsetX, 0f),
                    size = Size(expW, h),
                )
                offsetX += expW
            }
            val profW = w * profitFraction
            if (profW > 0f) {
                drawRect(
                    color = EmeraldAccent,
                    topLeft = Offset(offsetX, 0f),
                    size = Size(minOf(profW, w - offsetX), h),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            LegendDot(color = AmberWarning, label = "تكلفة الفحم")
            LegendDot(color = CrimsonAccent, label = "أجور إخراج")
            LegendDot(color = EmeraldAccent, label = "ربح الفحم")
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = MutedSand,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        )
    }
}
