package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FormatUtils
import com.example.data.local.PaymentMethod
import com.example.data.local.StockOutEntity
import com.example.ui.components.LuxuryEmptyState
import com.example.ui.components.normalizeArabicName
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
import com.example.ui.viewmodel.DebtTab
import com.example.ui.viewmodel.HisabatiUiState
import com.example.ui.viewmodel.SaleBatchProfit

@Composable
fun CategoryDetailScreen(
    categoryName: String,
    state: HisabatiUiState,
    onBack: () -> Unit,
    onOpenDebtPerson: (personKey: String, tab: DebtTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCashCustomer by remember(categoryName) { mutableStateOf<String?>(null) }

    BackHandler(onBack = onBack)

    val normCategory = remember(categoryName) { normalizeArabicName(categoryName) }
    val categoryStock = remember(state.dashboard.categoryStocks, normCategory) {
        state.dashboard.categoryStocks.firstOrNull {
            normalizeArabicName(it.category) == normCategory
        }
    }

    val categorySales = remember(state.stockOutList, normCategory) {
        state.stockOutList
            .filter { normalizeArabicName(it.category.ifBlank { "شوي" }) == normCategory }
            .sortedWith(compareByDescending<StockOutEntity> { it.dateMillis }.thenByDescending { it.id })
    }

    val totalOutKg = remember(categorySales) { categorySales.sumOf { it.quantityKg } }
    val availableKg = categoryStock?.availableKg ?: 0.0
    val totalProfit = remember(categorySales, state.saleProfits) {
        categorySales.sumOf { state.saleProfits[it.id]?.profit ?: 0.0 }
    }

    fun handlePersonClick(customerName: String) {
        val normCustomer = normalizeArabicName(customerName)
        val matchForMe = state.personsForMe.firstOrNull {
            normalizeArabicName(it.displayName) == normCustomer
        }
        if (matchForMe != null) {
            onOpenDebtPerson(matchForMe.personKey, DebtTab.FOR_ME)
            return
        }
        val matchOnMe = state.personsOnMe.firstOrNull {
            normalizeArabicName(it.displayName) == normCustomer
        }
        if (matchOnMe != null) {
            onOpenDebtPerson(matchOnMe.personKey, DebtTab.ON_ME)
            return
        }
        // Cash-only customer: open full customer charcoal purchases log modal
        selectedCashCustomer = customerName.trim().ifEmpty { "زبون نقدي" }
    }

    val profitColor = if (totalProfit < 0.0) CrimsonAccent else EmeraldAccent
    val formattedWholeTotalProfit = FormatUtils.formatWholeMoney(totalProfit)
    val displayTotalProfit = if (formattedWholeTotalProfit != "0" && !formattedWholeTotalProfit.startsWith("-")) {
        "+$formattedWholeTotalProfit"
    } else {
        formattedWholeTotalProfit
    }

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
            Spacer(modifier = Modifier.height(10.dp))

            // Top Header with Back Button + Category Title + Available Stock Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("category_detail_back"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "رجوع",
                        tint = BrightGold,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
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
                        modifier = Modifier.size(21.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = categoryName,
                        color = BrightGold,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "تفاصيل المخرجات والأرباح",
                        color = MutedSand,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Summary Card: Output Kg next to Available Kg + Net Profit strip (no decimals on coal profit)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("category_detail_summary_card"),
                shape = RoundedCornerShape(20.dp),
                color = CharcoalCard,
                border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.6f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF211C11), CharcoalCard),
                            ),
                        )
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        // First item renders on the RIGHT in RTL
                        CategorySummaryStatTile(
                            label = "المتاح",
                            value = FormatUtils.formatKg(availableKg),
                            valueColor = if (availableKg < 0.0) CrimsonAccent else EmeraldAccent,
                            icon = Icons.Rounded.Category,
                            iconTint = if (availableKg < 0.0) CrimsonAccent else EmeraldAccent,
                            modifier = Modifier.weight(1f),
                        )
                        // Second item renders on the LEFT in RTL
                        CategorySummaryStatTile(
                            label = "الكمية المخرّجة",
                            value = FormatUtils.formatKg(totalOutKg),
                            valueColor = BrightGold,
                            icon = Icons.Rounded.Inventory2,
                            iconTint = BrightGold,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (totalProfit < 0.0) CrimsonContainer.copy(alpha = 0.85f)
                                else EmeraldContainer.copy(alpha = 0.6f),
                            )
                            .border(
                                width = 1.dp,
                                color = profitColor.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(14.dp),
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = if (totalProfit < 0.0) Icons.Rounded.TrendingDown else Icons.Rounded.TrendingUp,
                                contentDescription = null,
                                tint = profitColor,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = if (totalProfit < 0.0) "صافي الخسارة" else "صافي الربح",
                                color = WarmIvory,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                        Text(
                            text = displayTotalProfit,
                            color = profitColor,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Section Title: All Records Only
            Text(
                text = "سجل الكل (${categorySales.size})",
                color = BrightGold,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(bottom = 8.dp),
            )

            if (categorySales.isEmpty()) {
                LuxuryEmptyState(
                    icon = Icons.Rounded.Inventory2,
                    title = "لا توجد عمليات إخراج لهذا الصنف بعد",
                    hint = "عند بيع أو إخراج كمية من «$categoryName» ستظهر هنا مع صافي الربح وأسماء المستفيدين",
                    actionLabel = "رجوع",
                    onAction = onBack,
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(top = 2.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(categorySales, key = { "cat_sale_${it.id}" }) { sale ->
                        CategorySaleOperationCard(
                            sale = sale,
                            batchProfit = state.saleProfits[sale.id],
                            onPersonClick = { handlePersonClick(sale.customerName) },
                        )
                    }
                }
            }
        }
    }

    selectedCashCustomer?.let { customerName ->
        val normTarget = normalizeArabicName(customerName)
        val customerSales = state.stockOutList
            .filter { normalizeArabicName(it.customerName.ifBlank { "زبون نقدي" }) == normTarget }
            .sortedWith(compareByDescending<StockOutEntity> { it.dateMillis }.thenByDescending { it.id })

        CustomerSalesHistorySheet(
            customerName = customerName,
            sales = customerSales,
            saleProfits = state.saleProfits,
            onDismiss = { selectedCashCustomer = null },
        )
    }
}

@Composable
private fun CategorySummaryStatTile(
    label: String,
    value: String,
    valueColor: Color,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianBlack.copy(alpha = 0.58f))
            .border(1.dp, GoldOutlineSubtle, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                color = MutedSand,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = value,
            color = valueColor,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CategorySaleOperationCard(
    sale: StockOutEntity,
    batchProfit: SaleBatchProfit?,
    onPersonClick: () -> Unit,
) {
    val isDebt = sale.paymentMethod == PaymentMethod.DEBT
    val typeLabel = if (isDebt) "دين" else "نقدي"
    val typeColor = if (isDebt) CrimsonAccent else EmeraldAccent
    val typeBg = if (isDebt) CrimsonContainer else EmeraldContainer

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CharcoalCard,
        border = BorderStroke(1.dp, GoldOutlineSubtle),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Tappable Person Name Row -> Opens full person operations history
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("category_sale_person_${sale.id}")
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onPersonClick)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GoldContainer)
                            .border(1.dp, GoldOutlineSubtle, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = BrightGold,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = sale.customerName.ifBlank { "زبون نقدي" },
                            color = WarmIvory,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = MutedSand,
                                modifier = Modifier.size(12.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = FormatUtils.formatDate(sale.dateMillis),
                                color = MutedSand,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        color = typeBg,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(0.8.dp, typeColor.copy(alpha = 0.5f)),
                    ) {
                        Text(
                            text = typeLabel,
                            color = typeColor,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "عرض سجل ${sale.customerName}",
                        tint = MutedSand,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            HorizontalDivider(color = GoldOutlineSubtle.copy(alpha = 0.55f))

            // Quantity, Amount & Optional Extra Fee
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = buildString {
                        append("الكمية: ${FormatUtils.formatKg(sale.quantityKg)}")
                        if (sale.extraFees > 0.0) {
                            append(" • أجرة: -${FormatUtils.formatMoney(sale.extraFees)}")
                        }
                    },
                    color = WarmIvory.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = FormatUtils.formatMoney(sale.totalRevenue),
                    color = BrightGold,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }

            // Associated Profit / Loss Strip (whole numbers, no decimals for coal profit)
            if (batchProfit != null) {
                val isLoss = batchProfit.profit < 0.0
                val pColor = if (isLoss) CrimsonAccent else EmeraldAccent
                val pBg = if (isLoss) CrimsonContainer else EmeraldContainer.copy(alpha = 0.65f)
                val formattedProfit = FormatUtils.formatWholeMoney(batchProfit.profit)
                val displayProfit = if (formattedProfit != "0" && !formattedProfit.startsWith("-")) {
                    "+$formattedProfit"
                } else {
                    formattedProfit
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(pBg)
                        .border(0.8.dp, pColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isLoss) "خسارة العملية" else "ربح العملية",
                        color = pColor,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = displayProfit,
                        color = pColor,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomerSalesHistorySheet(
    customerName: String,
    sales: List<StockOutEntity>,
    saleProfits: Map<Long, SaleBatchProfit>,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val totalAmount = remember(sales) { sales.sumOf { it.totalRevenue } }
    val totalKg = remember(sales) { sales.sumOf { it.quantityKg } }
    val totalProfit = remember(sales, saleProfits) { sales.sumOf { saleProfits[it.id]?.profit ?: 0.0 } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CharcoalCard,
        scrimColor = Color.Black.copy(alpha = 0.72f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .width(48.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(GoldOutline),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = customerName,
                        color = BrightGold,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "سجل عمليات إخراج الفحم (${sales.size})",
                        color = MutedSand,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "إغلاق",
                        tint = MutedSand,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val formattedProfit = FormatUtils.formatWholeMoney(totalProfit)
                CategorySummaryStatTile(
                    label = "إجمالي الكمية",
                    value = FormatUtils.formatKg(totalKg),
                    valueColor = WarmIvory,
                    icon = Icons.Rounded.Inventory2,
                    iconTint = BrightGold,
                    modifier = Modifier.weight(1f),
                )
                CategorySummaryStatTile(
                    label = "إجمالي المبيعات",
                    value = FormatUtils.formatMoney(totalAmount),
                    valueColor = BrightGold,
                    icon = Icons.Rounded.Payments,
                    iconTint = EmeraldAccent,
                    modifier = Modifier.weight(1f),
                )
                CategorySummaryStatTile(
                    label = "الربح",
                    value = formattedProfit,
                    valueColor = if (totalProfit < 0.0) CrimsonAccent else EmeraldAccent,
                    icon = Icons.Rounded.TrendingUp,
                    iconTint = if (totalProfit < 0.0) CrimsonAccent else EmeraldAccent,
                    modifier = Modifier.weight(1f),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(sales, key = { "cs_${it.id}" }) { sale ->
                    val bp = saleProfits[sale.id]
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianBlack.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, GoldOutlineSubtle),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "${sale.category} • ${FormatUtils.formatKg(sale.quantityKg)}",
                                    color = WarmIvory,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                )
                                Text(
                                    text = FormatUtils.formatMoney(sale.totalRevenue),
                                    color = BrightGold,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "${FormatUtils.formatDate(sale.dateMillis)} • ${if (sale.paymentMethod == PaymentMethod.DEBT) "دين" else "نقدي"}",
                                    color = MutedSand,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                                if (bp != null) {
                                    Text(
                                        text = "الربح: ${FormatUtils.formatWholeMoney(bp.profit)}",
                                        color = if (bp.profit < 0.0) CrimsonAccent else EmeraldAccent,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
