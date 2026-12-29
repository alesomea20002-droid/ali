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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.FormatUtils
import com.example.data.YearMonthKey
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
import com.example.ui.viewmodel.CategoryStockItem
import com.example.ui.viewmodel.DebtTab
import com.example.ui.viewmodel.HisabatiUiState
import com.example.ui.viewmodel.InventoryTab

@Composable
fun HomeScreen(
    state: HisabatiUiState,
    onQuickStockIn: () -> Unit,
    onQuickStockOut: () -> Unit,
    onQuickAddDebt: () -> Unit,
    onQuickAddExpense: () -> Unit,
    onQuickAddOtherProfit: () -> Unit,
    onNavigateInventory: (InventoryTab) -> Unit,
    onNavigateDebts: (DebtTab) -> Unit,
    onNavigateExpenses: () -> Unit,
    onOpenCategoryDetail: (String) -> Unit,
    onEditCategory: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dashboard = state.dashboard
    val currentMonthLabel = YearMonthKey.current().toArabicLabel()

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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Luxury Hero Welcome Banner
            item {
                HeroWelcomeBanner(currentMonthLabel = currentMonthLabel)
            }

            // Quick Actions Section Title (shown first at top)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(22.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(BrightGold),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "أزرار سريعة",
                        color = BrightGold,
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            }

            // Quick Actions Grid (2x2 + Other Profits full-width)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        QuickActionButton(
                            title = "إدخال فحم",
                            subtitle = "تسجيل شراء",
                            icon = Icons.Rounded.AddShoppingCart,
                            isPrimaryGold = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_stock_in_button"),
                            onClick = onQuickStockIn,
                        )
                        QuickActionButton(
                            title = "إخراج فحم",
                            subtitle = "كاش أو دين",
                            icon = Icons.Rounded.Sell,
                            isPrimaryGold = false,
                            accentColor = EmeraldAccent,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_stock_out_button"),
                            onClick = onQuickStockOut,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        QuickActionButton(
                            title = "إضافة دين",
                            subtitle = "لي أو علي",
                            icon = Icons.Rounded.AccountBalanceWallet,
                            isPrimaryGold = false,
                            accentColor = BrightGold,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_add_debt_button"),
                            onClick = onQuickAddDebt,
                        )
                        QuickActionButton(
                            title = "إضافة مصروف",
                            subtitle = "نقل أو إيجار",
                            icon = Icons.Rounded.ReceiptLong,
                            isPrimaryGold = false,
                            accentColor = CrimsonAccent,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_add_expense_button"),
                            onClick = onQuickAddExpense,
                        )
                    }
                    QuickActionButton(
                        title = "أرباح أخرى",
                        subtitle = "تسجيل ربح من تجارتك الثانية",
                        icon = Icons.Rounded.BusinessCenter,
                        isPrimaryGold = false,
                        accentColor = EmeraldAccent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_add_other_profit_button"),
                        onClick = onQuickAddOtherProfit,
                    )
                }
            }

            // Section Title: Stock by Category (placed underneath Quick Actions)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(22.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(BrightGold),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "مخزون المستودع حسب الصنف",
                            color = BrightGold,
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                    Text(
                        text = "كل صنف منفصل",
                        color = MutedSand,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            // Individual Category Stock Cards (never merged!)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    dashboard.categoryStocks.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { item ->
                                CategoryStockCard(
                                    item = item,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("kpi_category_${item.category}"),
                                    onClick = { onOpenCategoryDetail(item.category) },
                                    onEditCategory = { onEditCategory(item.category) },
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Two-Column KPIs: Debts For Me / Debts On Me
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CompactKpiCard(
                        title = "إجمالي الديون لي",
                        subtitle = "على الناس",
                        value = FormatUtils.formatMoney(dashboard.totalDebtsForMe),
                        accentColor = EmeraldAccent,
                        iconBg = EmeraldContainer,
                        icon = Icons.Rounded.ArrowDownward,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_debts_for_me_card"),
                        onClick = { onNavigateDebts(DebtTab.FOR_ME) },
                    )
                    CompactKpiCard(
                        title = "إجمالي الديون علي",
                        subtitle = "للناس",
                        value = FormatUtils.formatMoney(dashboard.totalDebtsOnMe),
                        accentColor = CrimsonAccent,
                        iconBg = CrimsonContainer,
                        icon = Icons.Rounded.ArrowUpward,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_debts_on_me_card"),
                        onClick = { onNavigateDebts(DebtTab.ON_ME) },
                    )
                }
            }

            // Total Warehouse Charcoal Value (including extra fees)
            item {
                WarehouseStockValueCard(
                    totalValue = dashboard.totalWarehouseStockValue,
                    totalAvailableKg = dashboard.totalAvailableStockKg,
                    onClick = { onNavigateInventory(InventoryTab.STOCK_IN) },
                )
            }
        }
    }
}

@Composable
private fun HeroWelcomeBanner(currentMonthLabel: String) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_charcoal_hero_1798548252562)
    } else null

    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 152.dp)
            .clip(shape)
            .border(1.2.dp, GoldOutline, shape),
    ) {
        AsyncImage(
            model = R.drawable.img_charcoal_hero_1798548252562,
            contentDescription = "خلفية فاخرة لتطبيق حساباتي",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianDeep.copy(alpha = 0.88f),
                            ObsidianDeep.copy(alpha = 0.62f),
                            ObsidianDeep.copy(alpha = 0.35f),
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(GoldContainer.copy(alpha = 0.9f))
                            .border(1.2.dp, BrightGold, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = BrightGold,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "حساباتي",
                            color = BrightGold,
                            style = MaterialTheme.typography.headlineLarge,
                        )
                        Text(
                            text = "إدارة مستودع الفحم",
                            color = WarmIvory.copy(alpha = 0.88f),
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text(
                            text = "Ali.S",
                            color = ChampagneGold,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp,
                            ),
                            maxLines = 1,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
                Surface(
                    color = CharcoalElevated.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, GoldOutline),
                ) {
                    Text(
                        text = currentMonthLabel,
                        color = BrightGold,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
            Text(
                text = "أهلاً بك، كل حساباتك محفوظة بأمان على جهازك",
                color = WarmIvory.copy(alpha = 0.9f),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CategoryStockCard(
    item: CategoryStockItem,
    onClick: () -> Unit,
    onEditCategory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(22.dp)
    val isNegative = item.availableKg < 0.0
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF221D11), CharcoalCard),
                ),
            )
            .border(
                width = 1.3.dp,
                color = if (isNegative) CrimsonAccent else ChampagneGold.copy(alpha = 0.78f),
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 14.dp),
    ) {
        Column {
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
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(GoldContainer)
                            .border(1.dp, GoldOutline, RoundedCornerShape(9.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Category,
                            contentDescription = null,
                            tint = BrightGold,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = item.category,
                        color = WarmIvory,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onEditCategory,
                    modifier = Modifier.testTag("edit_category_${item.category}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "تعديل اسم الصنف ${item.category}",
                        tint = ChampagneGold,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = FormatUtils.formatQuantity(item.availableKg),
                    color = if (isNegative) CrimsonAccent else BrightGold,
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 28.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "كغ",
                    color = ChampagneGold,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(bottom = 5.dp),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "داخل ${FormatUtils.formatQuantity(item.totalInKg)} • خارج ${FormatUtils.formatQuantity(item.totalOutKg)}",
                color = MutedSand,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CompactKpiCard(
    title: String,
    subtitle: String,
    value: String,
    accentColor: Color,
    iconBg: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(22.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = CharcoalCard,
        border = BorderStroke(1.dp, GoldOutlineSubtle),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Text(
                    text = subtitle,
                    color = MutedSand,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                color = WarmIvory,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = accentColor,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isPrimaryGold: Boolean,
    accentColor: Color = BrightGold,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .heightIn(min = 84.dp)
            .clip(shape)
            .then(
                if (isPrimaryGold) {
                    Modifier.background(
                        Brush.linearGradient(colors = listOf(BrightGold, ChampagneGold, WarmGoldDark)),
                    )
                } else {
                    Modifier
                        .background(CharcoalElevated)
                        .border(1.2.dp, GoldOutline, shape)
                },
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        if (isPrimaryGold) ObsidianDeep.copy(alpha = 0.16f) else GoldContainer,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isPrimaryGold) ObsidianDeep else accentColor,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    color = if (isPrimaryGold) ObsidianDeep else WarmIvory,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp),
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    color = if (isPrimaryGold) ObsidianDeep.copy(alpha = 0.78f) else MutedSand,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun WarehouseStockValueCard(
    totalValue: Double,
    totalAvailableKg: Double,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_warehouse_stock_value_card")
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF241E11), CharcoalCard),
                ),
            )
            .border(1.3.dp, ChampagneGold.copy(alpha = 0.78f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
    ) {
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
                        .background(GoldContainer)
                        .border(1.dp, GoldOutline, RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Inventory2,
                        contentDescription = null,
                        tint = BrightGold,
                        modifier = Modifier.size(23.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "قيمة الفحم بالمستودع",
                        color = WarmIvory,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${FormatUtils.formatKg(totalAvailableKg)} متاح • شامل الأجور الإضافية",
                        color = MutedSand,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = FormatUtils.formatMoney(totalValue),
                color = BrightGold,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
        }
    }
}
