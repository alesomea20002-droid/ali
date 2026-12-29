package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FormatUtils
import com.example.data.local.DebtEntity
import com.example.data.local.DebtTransactionKind
import com.example.data.local.DebtType
import com.example.data.local.ExpenseEntity
import com.example.data.local.OtherProfitEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.StockInEntity
import com.example.data.local.StockOutEntity
import com.example.ui.theme.AmberContainer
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
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.WarmIvory
import com.example.ui.viewmodel.CategoryStockItem
import com.example.ui.viewmodel.EditorSheet
import com.example.ui.viewmodel.PersonDebtSummary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HisabatiEditorSheet(
    sheet: EditorSheet,
    categoryStocks: List<CategoryStockItem>,
    availableCategories: List<String>,
    personsForMe: List<PersonDebtSummary>,
    personsOnMe: List<PersonDebtSummary>,
    stockOutList: List<StockOutEntity>,
    onDismiss: () -> Unit,
    onSaveStockIn: (StockInEntity) -> Unit,
    onSaveStockOut: (StockOutEntity) -> Unit,
    onSaveDebt: (DebtEntity) -> Unit,
    onSaveExpense: (ExpenseEntity) -> Unit,
    onSaveOtherProfit: (OtherProfitEntity) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            when (sheet) {
                is EditorSheet.StockIn -> StockInFormContent(
                    existing = sheet.existing,
                    availableCategories = availableCategories,
                    onSave = {
                        onSaveStockIn(it)
                        onDismiss()
                    },
                    onCancel = onDismiss,
                )

                is EditorSheet.StockOut -> StockOutFormContent(
                    existing = sheet.existing,
                    categoryStocks = categoryStocks,
                    availableCategories = availableCategories,
                    personsForMe = personsForMe,
                    personsOnMe = personsOnMe,
                    stockOutList = stockOutList,
                    onSave = {
                        onSaveStockOut(it)
                        onDismiss()
                    },
                    onCancel = onDismiss,
                )

                is EditorSheet.DebtCharge -> DebtChargeFormContent(
                    existing = sheet.existing,
                    defaultType = sheet.defaultType,
                    lockedPersonName = sheet.lockedPersonName,
                    personsForMe = personsForMe,
                    personsOnMe = personsOnMe,
                    stockOutList = stockOutList,
                    onSave = {
                        onSaveDebt(it)
                        onDismiss()
                    },
                    onCancel = onDismiss,
                )

                is EditorSheet.DebtPayment -> DebtPaymentFormContent(
                    debtType = sheet.debtType,
                    personName = sheet.personName,
                    currentRemaining = sheet.currentRemaining,
                    existing = sheet.existing,
                    onSave = {
                        onSaveDebt(it)
                        onDismiss()
                    },
                    onCancel = onDismiss,
                )

                is EditorSheet.Expense -> ExpenseFormContent(
                    existing = sheet.existing,
                    onSave = {
                        onSaveExpense(it)
                        onDismiss()
                    },
                    onCancel = onDismiss,
                )

                is EditorSheet.OtherProfit -> OtherProfitFormContent(
                    existing = sheet.existing,
                    onSave = {
                        onSaveOtherProfit(it)
                        onDismiss()
                    },
                    onCancel = onDismiss,
                )
            }
        }
    }
}

@Composable
private fun SheetHeader(
    title: String,
    subtitle: String,
    onClose: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = BrightGold,
                style = MaterialTheme.typography.headlineMedium,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = MutedSand,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        IconButton(
            onClick = onClose,
            modifier = Modifier.testTag("close_sheet_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "إغلاق",
                tint = MutedSand,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun CategorySelectorField(
    category: String,
    onCategoryChange: (String) -> Unit,
    availableCategories: List<String>,
    isError: Boolean,
    testTagPrefix: String,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "الصنف",
            color = BrightGold,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            availableCategories.forEach { preset ->
                val selected = category.trim().equals(preset.trim(), ignoreCase = true)
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("${testTagPrefix}_chip_$preset")
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) ChampagneGold else CharcoalElevated)
                        .border(
                            width = 1.2.dp,
                            color = if (selected) BrightGold else GoldOutline,
                            shape = RoundedCornerShape(14.dp),
                        )
                        .clickable { onCategoryChange(preset) }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = preset,
                        color = if (selected) ObsidianDeep else WarmIvory,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        LuxuryTextField(
            value = category,
            onValueChange = onCategoryChange,
            label = "اسم الصنف (أو اكتب صنفاً جديداً)",
            placeholder = "مثال: أرجيلي، شوي، كسر",
            leadingIcon = Icons.Rounded.Category,
            isError = isError,
            errorMessage = "يرجى اختيار أو كتابة الصنف",
            testTag = "${testTagPrefix}_category_input",
        )
    }
}

@Composable
private fun LiveTotalBanner(
    label: String,
    amount: Double,
    accentColor: Color = BrightGold,
    baseLabel: String? = null,
    baseAmount: Double = 0.0,
    extraFees: Double = 0.0,
    finalUnitPriceLabel: String? = null,
    finalUnitPrice: Double = 0.0,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GoldContainer)
            .border(1.2.dp, GoldOutline, RoundedCornerShape(16.dp))
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (baseLabel != null && extraFees > 0.0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = baseLabel,
                    color = MutedSand,
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = FormatUtils.formatMoney(baseAmount),
                    color = WarmIvory,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "أجور إضافية",
                    color = MutedSand,
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = "+ ${FormatUtils.formatMoney(extraFees)}",
                    color = BrightGold,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                color = WarmIvory,
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = FormatUtils.formatMoney(amount),
                color = accentColor,
                style = MaterialTheme.typography.headlineMedium,
            )
        }
        if (finalUnitPriceLabel != null && finalUnitPrice > 0.0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianBlack.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = finalUnitPriceLabel,
                    color = MutedSand,
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = "${FormatUtils.formatMoney(finalUnitPrice)} / كغ",
                    color = BrightGold,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
private fun StockOutSummaryBanner(
    saleLabel: String,
    baseRevenue: Double,
    saleAccentColor: Color,
    quantityKg: Double,
    categoryAvgCost: Double,
    extraFees: Double,
    hasCostData: Boolean,
    estimatedProfit: Double,
) {
    val quantityCost = quantityKg * categoryAvgCost
    val isLoss = estimatedProfit < 0.0
    val profitColor = if (isLoss) CrimsonAccent else EmeraldAccent

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GoldContainer)
            .border(1.2.dp, if (baseRevenue > 0.0 && isLoss && hasCostData) CrimsonAccent else GoldOutline, RoundedCornerShape(16.dp))
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = saleLabel,
                color = WarmIvory,
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = FormatUtils.formatMoney(baseRevenue),
                color = saleAccentColor,
                style = MaterialTheme.typography.headlineMedium,
            )
        }
        if (hasCostData && quantityCost > 0.0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "تكلفة الصنف (مع الأجور الإضافية)",
                    color = MutedSand,
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = "- ${FormatUtils.formatMoney(quantityCost)}",
                    color = WarmIvory,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
        if (extraFees > 0.0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "أجرة الباص / أجور إضافية",
                    color = MutedSand,
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = "- ${FormatUtils.formatMoney(extraFees)}",
                    color = CrimsonAccent,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
        if (baseRevenue > 0.0 && (hasCostData || extraFees > 0.0)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (hasCostData && isLoss) CrimsonContainer else ObsidianBlack.copy(alpha = 0.6f))
                    .border(
                        width = 1.dp,
                        color = if (hasCostData && isLoss) CrimsonAccent.copy(alpha = 0.65f) else Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                    )
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = when {
                        !hasCostData -> "الصافي بعد أجرة الباص"
                        isLoss -> "خسارة الدفعة"
                        else -> "ربح الدفعة"
                    },
                    color = if (hasCostData && isLoss) CrimsonAccent else WarmIvory,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                )
                val displayedValue = if (hasCostData) estimatedProfit else baseRevenue - extraFees
                Text(
                    text = if (hasCostData) {
                        FormatUtils.formatWholeMoney(displayedValue)
                    } else {
                        FormatUtils.formatMoney(displayedValue)
                    },
                    color = if (hasCostData) profitColor else BrightGold,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
private fun StockInFormContent(
    existing: StockInEntity?,
    availableCategories: List<String>,
    onSave: (StockInEntity) -> Unit,
    onCancel: () -> Unit,
) {
    var dateMillis by remember(existing) {
        mutableLongStateOf(existing?.dateMillis ?: FormatUtils.todayStartMillis())
    }
    var categoryText by remember(existing) {
        mutableStateOf(existing?.category ?: availableCategories.firstOrNull() ?: "شوي")
    }
    var qtyText by remember(existing) {
        mutableStateOf(existing?.let { FormatUtils.formatEditableNumber(it.quantityKg) } ?: "")
    }
    var priceText by remember(existing) {
        mutableStateOf(existing?.let { FormatUtils.formatEditableNumber(it.pricePerKg) } ?: "")
    }
    var extraFeesText by remember(existing) {
        mutableStateOf(
            existing?.extraFees?.takeIf { it > 0.0 }?.let { FormatUtils.formatEditableNumber(it) } ?: "",
        )
    }
    var supplierText by remember(existing) {
        mutableStateOf(existing?.supplierName ?: "")
    }
    var notesText by remember(existing) {
        mutableStateOf(existing?.notes ?: "")
    }
    var submitted by remember { mutableStateOf(false) }

    val parsedQty = FormatUtils.parsePositiveDouble(qtyText)
    val parsedPrice = FormatUtils.parsePositiveDouble(priceText)
    val parsedExtraFees = FormatUtils.parseNonNegativeDouble(extraFeesText)
    val baseCost by remember(qtyText, priceText) {
        derivedStateOf {
            (FormatUtils.parsePositiveDouble(qtyText) ?: 0.0) *
                (FormatUtils.parsePositiveDouble(priceText) ?: 0.0)
        }
    }
    val extraFeesValue by remember(extraFeesText) {
        derivedStateOf { FormatUtils.parseNonNegativeDouble(extraFeesText) ?: 0.0 }
    }
    val total by remember(baseCost, extraFeesValue) {
        derivedStateOf { baseCost + extraFeesValue }
    }
    val finalPricePerKg by remember(qtyText, total) {
        derivedStateOf {
            val q = FormatUtils.parsePositiveDouble(qtyText) ?: 0.0
            if (q > 0.0) total / q else 0.0
        }
    }

    SheetHeader(
        title = if (existing == null) "إدخال فحم جديد" else "تعديل سجل إدخال الفحم",
        subtitle = "أدخل الصنف وبيانات الشحنة المشتراة للمستودع",
        onClose = onCancel,
    )

    CategorySelectorField(
        category = categoryText,
        onCategoryChange = { categoryText = it },
        availableCategories = availableCategories,
        isError = submitted && categoryText.isBlank(),
        testTagPrefix = "stock_in",
    )
    Spacer(modifier = Modifier.height(14.dp))

    LuxuryDateField(
        dateMillis = dateMillis,
        onDateSelected = { dateMillis = it },
        label = "التاريخ",
        testTag = "stock_in_date_field",
    )
    Spacer(modifier = Modifier.height(14.dp))

    LuxuryTextField(
        value = qtyText,
        onValueChange = { qtyText = it },
        label = "الكمية بالكيلو",
        placeholder = "مثال: 500",
        leadingIcon = Icons.Rounded.Scale,
        suffixText = "كغ",
        keyboardType = KeyboardType.Decimal,
        isError = submitted && parsedQty == null,
        errorMessage = "أدخل كمية صحيحة أكبر من صفر",
        testTag = "stock_in_qty_input",
    )
    Spacer(modifier = Modifier.height(14.dp))

    LuxuryTextField(
        value = priceText,
        onValueChange = { priceText = it },
        label = "سعر الكيلو",
        placeholder = "مثال: 4.5",
        leadingIcon = Icons.Rounded.AttachMoney,
        keyboardType = KeyboardType.Decimal,
        isError = submitted && parsedPrice == null,
        errorMessage = "أدخل سعراً صحيحاً أكبر من صفر",
        testTag = "stock_in_price_input",
    )
    Spacer(modifier = Modifier.height(14.dp))

    LuxuryTextField(
        value = extraFeesText,
        onValueChange = { extraFeesText = it },
        label = "أجور إضافية",
        placeholder = "المبلغ فقط (اختياري)",
        leadingIcon = Icons.Rounded.Payments,
        keyboardType = KeyboardType.Decimal,
        isError = submitted && parsedExtraFees == null,
        errorMessage = "أدخل مبلغاً صحيحاً أو اتركه فارغاً",
        testTag = "stock_in_extra_fees_input",
    )
    Spacer(modifier = Modifier.height(14.dp))

    LuxuryTextField(
        value = supplierText,
        onValueChange = { supplierText = it },
        label = "المورد",
        placeholder = "اسم المورد أو الشركة",
        leadingIcon = Icons.Rounded.LocalShipping,
        isError = submitted && supplierText.isBlank(),
        errorMessage = "يرجى إدخال اسم المورد",
        testTag = "stock_in_supplier_input",
    )
    Spacer(modifier = Modifier.height(14.dp))

    LuxuryTextField(
        value = notesText,
        onValueChange = { notesText = it },
        label = "ملاحظات (اختياري)",
        placeholder = "درجة الجودة أو رقم الفاتورة",
        leadingIcon = Icons.Rounded.NoteAlt,
        singleLine = false,
        testTag = "stock_in_notes_input",
    )
    Spacer(modifier = Modifier.height(18.dp))

    LiveTotalBanner(
        label = "إجمالي تكلفة الشحنة",
        amount = total,
        accentColor = BrightGold,
        baseLabel = "تكلفة الفحم الأساسية",
        baseAmount = baseCost,
        extraFees = extraFeesValue,
        finalUnitPriceLabel = "سعر الكيلو النهائي",
        finalUnitPrice = finalPricePerKg,
    )
    Spacer(modifier = Modifier.height(20.dp))

    LuxuryGoldButton(
        text = if (existing == null) "حفظ إدخال الفحم" else "تحديث السجل",
        icon = Icons.Rounded.Save,
        testTag = "stock_in_save_button",
        onClick = {
            submitted = true
            if (
                categoryText.isNotBlank() &&
                parsedQty != null &&
                parsedPrice != null &&
                parsedExtraFees != null &&
                supplierText.isNotBlank()
            ) {
                onSave(
                    StockInEntity(
                        id = existing?.id ?: 0L,
                        dateMillis = dateMillis,
                        quantityKg = parsedQty,
                        pricePerKg = parsedPrice,
                        supplierName = supplierText.trim(),
                        notes = notesText.trim(),
                        category = categoryText.trim(),
                        extraFees = parsedExtraFees,
                    ),
                )
            }
        },
    )
}

@Composable
private fun StockOutFormContent(
    existing: StockOutEntity?,
    categoryStocks: List<CategoryStockItem>,
    availableCategories: List<String>,
    personsForMe: List<PersonDebtSummary>,
    personsOnMe: List<PersonDebtSummary>,
    stockOutList: List<StockOutEntity>,
    onSave: (StockOutEntity) -> Unit,
    onCancel: () -> Unit,
) {
    var dateMillis by remember(existing) {
        mutableLongStateOf(existing?.dateMillis ?: FormatUtils.todayStartMillis())
    }
    var categoryText by remember(existing) {
        mutableStateOf(existing?.category ?: availableCategories.firstOrNull() ?: "شوي")
    }
    var paymentMethod by remember(existing) {
        mutableStateOf(existing?.paymentMethod ?: PaymentMethod.CASH)
    }
    var qtyText by remember(existing) {
        mutableStateOf(existing?.let { FormatUtils.formatEditableNumber(it.quantityKg) } ?: "")
    }
    var priceText by remember(existing) {
        mutableStateOf(existing?.let { FormatUtils.formatEditableNumber(it.salePricePerKg) } ?: "")
    }
    var extraFeesText by remember(existing) {
        mutableStateOf(
            existing?.extraFees?.takeIf { it > 0.0 }?.let { FormatUtils.formatEditableNumber(it) } ?: "",
        )
    }
    var customerText by remember(existing) {
        mutableStateOf(existing?.customerName ?: "")
    }
    var notesText by remember(existing) {
        mutableStateOf(existing?.notes ?: "")
    }
    var submitted by remember { mutableStateOf(false) }

    val parsedQty = FormatUtils.parsePositiveDouble(qtyText)
    val parsedPrice = FormatUtils.parsePositiveDouble(priceText)
    val parsedExtraFees = FormatUtils.parseNonNegativeDouble(extraFeesText)
    val categoryAvailableBase = categoryStocks
        .firstOrNull { it.category.trim().equals(categoryText.trim(), ignoreCase = true) }
        ?.availableKg ?: 0.0
    val sameExistingCategory = existing != null &&
        existing.category.trim().equals(categoryText.trim(), ignoreCase = true)
    val adjustedAvailable = categoryAvailableBase + if (sameExistingCategory) existing.quantityKg else 0.0
    val exceedsStock = parsedQty != null && parsedQty > adjustedAvailable
    val isDebt = paymentMethod == PaymentMethod.DEBT
    val customerRequiredAndMissing = isDebt && customerText.isBlank()

    val baseRevenue by remember(qtyText, priceText) {
        derivedStateOf {
            (FormatUtils.parsePositiveDouble(qtyText) ?: 0.0) *
                (FormatUtils.parsePositiveDouble(priceText) ?: 0.0)
        }
    }
    val extraFeesValue by remember(extraFeesText) {
        derivedStateOf { FormatUtils.parseNonNegativeDouble(extraFeesText) ?: 0.0 }
    }
    val categoryAvgCost = categoryStocks
        .firstOrNull { it.category.trim().equals(categoryText.trim(), ignoreCase = true) }
        ?.avgCostPerKg ?: 0.0
    val estimatedBatchProfit by remember(qtyText, baseRevenue, extraFeesValue, categoryAvgCost) {
        derivedStateOf {
            val q = FormatUtils.parsePositiveDouble(qtyText) ?: 0.0
            baseRevenue - (q * categoryAvgCost) - extraFeesValue
        }
    }

    SheetHeader(
        title = if (existing == null) "إخراج فحم (بيع)" else "تعديل عملية البيع",
        subtitle = "المتاح من صنف «${categoryText.trim().ifEmpty { "—" }}»: ${FormatUtils.formatKg(adjustedAvailable)}",
        onClose = onCancel,
    )

    CategorySelectorField(
        category = categoryText,
        onCategoryChange = { categoryText = it },
        availableCategories = availableCategories,
        isError = submitted && categoryText.isBlank(),
        testTagPrefix = "stock_out",
    )
    Spacer(modifier = Modifier.height(14.dp))

    // Payment Method Selector: كاش أو دين
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "طريقة الدفع",
            color = BrightGold,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianBlack)
                .border(1.2.dp, GoldOutline, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SegmentChoiceChip(
                label = "كاش (نقدي)",
                icon = Icons.Rounded.Payments,
                selected = paymentMethod == PaymentMethod.CASH,
                selectedColor = EmeraldContainer,
                selectedTextColor = EmeraldAccent,
                selectedBorder = EmeraldAccent,
                modifier = Modifier
                    .weight(1f)
                    .testTag("payment_method_cash"),
                onClick = { paymentMethod = PaymentMethod.CASH },
            )
            SegmentChoiceChip(
                label = "دين (آجل)",
                icon = Icons.Rounded.AccountBalanceWallet,
                selected = paymentMethod == PaymentMethod.DEBT,
                selectedColor = AmberContainer,
                selectedTextColor = BrightGold,
                selectedBorder = ChampagneGold,
                modifier = Modifier
                    .weight(1f)
                    .testTag("payment_method_debt"),
                onClick = { paymentMethod = PaymentMethod.DEBT },
            )
        }
    }

    if (isDebt) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(GoldContainer)
                .border(1.dp, ChampagneGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.AccountBalanceWallet,
                contentDescription = null,
                tint = BrightGold,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "سيُسجَّل إجمالي المبلغ تلقائياً في صفحة الديون (لي) على الزبون.",
                color = WarmIvory,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            )
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    val customerSuggestions = remember(personsForMe, personsOnMe, stockOutList) {
        buildPersonSuggestions(
            personsForMe = personsForMe,
            personsOnMe = personsOnMe,
            stockOutList = stockOutList,
            preferredDebtType = DebtType.FOR_ME,
        )
    }

    NameAutocompleteField(
        value = customerText,
        onValueChange = { customerText = it },
        suggestions = customerSuggestions,
        label = if (isDebt) "اسم الزبون (مطلوب للدين)" else "اسم الزبون (اختياري)",
        placeholder = if (isDebt) "أدخل اسم الزبون لتسجيل الدين عليه" else "مثال: مطعم الشرق",
        leadingIcon = Icons.Rounded.Person,
        isError = submitted && customerRequiredAndMissing,
        errorMessage = "يرجى إدخال اسم الزبون لتسجيل المبلغ في ديون لي",
        testTag = "stock_out_customer_input",
    )
    Spacer(modifier = Modifier.height(14.dp))

    LuxuryDateField(
        dateMillis = dateMillis,
        onDateSelected = { dateMillis = it },
        label = "التاريخ",
        testTag = "stock_out_date_field",
    )
    Spacer(modifier = Modifier.height(14.dp))

    LuxuryTextField(
        value = qtyText,
        onValueChange = { qtyText = it },
        label = "الكمية بالكيلو",
        placeholder = "مثال: 100",
        leadingIcon = Icons.Rounded.Scale,
        suffixText = "كغ",
        keyboardType = KeyboardType.Decimal,
        isError = submitted && parsedQty == null,
        errorMessage = "أدخل كمية صحيحة أكبر من صفر",
        testTag = "stock_out_qty_input",
    )

    if (exceedsStock) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(AmberContainer)
                .border(1.dp, AmberWarning.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = AmberWarning,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "تنبيه: الكمية أكبر من المتاح لهذا الصنف (${FormatUtils.formatKg(adjustedAvailable)})",
                color = AmberWarning,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            )
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    LuxuryTextField(
        value = priceText,
        onValueChange = { priceText = it },
        label = "سعر بيع الكيلو",
        placeholder = "مثال: 7",
        leadingIcon = Icons.Rounded.AttachMoney,
        keyboardType = KeyboardType.Decimal,
        isError = submitted && parsedPrice == null,
        errorMessage = "أدخل سعر بيع صحيح أكبر من صفر",
        testTag = "stock_out_price_input",
    )
    Spacer(modifier = Modifier.height(14.dp))

    LuxuryTextField(
        value = extraFeesText,
        onValueChange = { extraFeesText = it },
        label = "أجور إضافية / أجرة الباص (اختياري)",
        placeholder = "تُخصم من ربح هذه الدفعة إن وجدت",
        leadingIcon = Icons.Rounded.Payments,
        keyboardType = KeyboardType.Decimal,
        isError = submitted && parsedExtraFees == null,
        errorMessage = "أدخل مبلغاً صحيحاً أو اتركه فارغاً",
        testTag = "stock_out_extra_fees_input",
    )
    Spacer(modifier = Modifier.height(14.dp))

    LuxuryTextField(
        value = notesText,
        onValueChange = { notesText = it },
        label = "ملاحظات (اختياري)",
        placeholder = "تفاصيل التوصيل أو اتفاق السداد",
        leadingIcon = Icons.Rounded.Inventory2,
        singleLine = false,
        testTag = "stock_out_notes_input",
    )
    Spacer(modifier = Modifier.height(18.dp))

    StockOutSummaryBanner(
        saleLabel = if (isDebt) "إجمالي المبلغ (سيُسجّل ديناً)" else "إجمالي قيمة البيع (كاش)",
        baseRevenue = baseRevenue,
        saleAccentColor = if (isDebt) BrightGold else EmeraldAccent,
        quantityKg = parsedQty ?: 0.0,
        categoryAvgCost = categoryAvgCost,
        extraFees = extraFeesValue,
        hasCostData = categoryAvgCost > 0.0,
        estimatedProfit = estimatedBatchProfit,
    )
    Spacer(modifier = Modifier.height(20.dp))

    LuxuryGoldButton(
        text = when {
            existing != null -> "تحديث العملية"
            isDebt -> "حفظ البيع وتسجيل الدين"
            else -> "حفظ البيع النقدي"
        },
        icon = Icons.Rounded.Save,
        testTag = "stock_out_save_button",
        onClick = {
            submitted = true
            val validCustomer = if (isDebt) customerText.isNotBlank() else true
            if (
                categoryText.isNotBlank() &&
                parsedQty != null &&
                parsedPrice != null &&
                parsedExtraFees != null &&
                validCustomer
            ) {
                onSave(
                    StockOutEntity(
                        id = existing?.id ?: 0L,
                        dateMillis = dateMillis,
                        quantityKg = parsedQty,
                        salePricePerKg = parsedPrice,
                        customerName = customerText.trim().ifEmpty { "زبون نقدي" },
                        notes = notesText.trim(),
                        category = categoryText.trim(),
                        paymentMethod = paymentMethod,
                        extraFees = parsedExtraFees,
                    ),
                )
            }
        },
    )
}

@Composable
private fun DebtChargeFormContent(
    existing: DebtEntity?,
    defaultType: String,
    lockedPersonName: String?,
    personsForMe: List<PersonDebtSummary>,
    personsOnMe: List<PersonDebtSummary>,
    stockOutList: List<StockOutEntity>,
    onSave: (DebtEntity) -> Unit,
    onCancel: () -> Unit,
) {
    var selectedType by remember(existing, defaultType) {
        mutableStateOf(existing?.type ?: defaultType)
    }
    var personName by remember(existing, lockedPersonName) {
        mutableStateOf(existing?.personName ?: lockedPersonName ?: "")
    }
    var amountText by remember(existing) {
        mutableStateOf(existing?.let { FormatUtils.formatEditableNumber(it.amount) } ?: "")
    }
    var reasonText by remember(existing) { mutableStateOf(existing?.reason ?: "") }
    var dateMillis by remember(existing) {
        mutableLongStateOf(existing?.dateMillis ?: FormatUtils.todayStartMillis())
    }
    var submitted by remember { mutableStateOf(false) }

    val parsedAmount = FormatUtils.parsePositiveDouble(amountText)
    val isAddingToExisting = lockedPersonName != null && existing == null

    SheetHeader(
        title = when {
            existing != null -> "تعديل مبلغ الدين"
            isAddingToExisting -> "إضافة مبلغ لـ $lockedPersonName"
            else -> "إضافة دين جديد"
        },
        subtitle = if (selectedType == DebtType.FOR_ME) {
            "سيُضاف المبلغ إلى حساب (لي)"
        } else {
            "سيُضاف المبلغ إلى حساب (علي)"
        },
        onClose = onCancel,
    )

    if (!isAddingToExisting && existing == null) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianBlack)
                .border(1.dp, GoldOutline, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SegmentChoiceChip(
                label = "لي (على الناس)",
                icon = null,
                selected = selectedType == DebtType.FOR_ME,
                selectedColor = EmeraldContainer,
                selectedTextColor = EmeraldAccent,
                selectedBorder = EmeraldAccent,
                modifier = Modifier
                    .weight(1f)
                    .testTag("debt_type_for_me_button"),
                onClick = { selectedType = DebtType.FOR_ME },
            )
            SegmentChoiceChip(
                label = "علي (للناس)",
                icon = null,
                selected = selectedType == DebtType.ON_ME,
                selectedColor = CrimsonContainer,
                selectedTextColor = CrimsonAccent,
                selectedBorder = CrimsonAccent,
                modifier = Modifier
                    .weight(1f)
                    .testTag("debt_type_on_me_button"),
                onClick = { selectedType = DebtType.ON_ME },
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

    if (!isAddingToExisting) {
        val debtPersonSuggestions = remember(personsForMe, personsOnMe, stockOutList, selectedType) {
            buildPersonSuggestions(
                personsForMe = personsForMe,
                personsOnMe = personsOnMe,
                stockOutList = stockOutList,
                preferredDebtType = selectedType,
            )
        }
        NameAutocompleteField(
            value = personName,
            onValueChange = { personName = it },
            suggestions = debtPersonSuggestions,
            label = "الاسم",
            placeholder = "اسم الشخص أو الجهة",
            leadingIcon = Icons.Rounded.Person,
            isError = submitted && personName.isBlank(),
            errorMessage = "يرجى إدخال الاسم",
            testTag = "debt_person_input",
        )
        Spacer(modifier = Modifier.height(14.dp))
    }

    LuxuryTextField(
        value = amountText,
        onValueChange = { amountText = it },
        label = "المبلغ",
        placeholder = "مثال: 500",
        leadingIcon = Icons.Rounded.AttachMoney,
        keyboardType = KeyboardType.Decimal,
        isError = submitted && parsedAmount == null,
        errorMessage = "أدخل مبلغاً صحيحاً أكبر من صفر",
        testTag = "debt_amount_input",
    )
    Spacer(modifier = Modifier.height(14.dp))

    LuxuryTextField(
        value = reasonText,
        onValueChange = { reasonText = it },
        label = "البيان / السبب",
        placeholder = "مثال: دفعة فحم أو سلفة",
        leadingIcon = Icons.Rounded.Description,
        isError = submitted && reasonText.isBlank(),
        errorMessage = "يرجى إدخال السبب",
        testTag = "debt_reason_input",
    )
    Spacer(modifier = Modifier.height(14.dp))

    LuxuryDateField(
        dateMillis = dateMillis,
        onDateSelected = { dateMillis = it },
        label = "التاريخ",
        testTag = "debt_date_field",
    )
    Spacer(modifier = Modifier.height(22.dp))

    LuxuryGoldButton(
        text = if (existing == null) "إضافة المبلغ" else "تحديث العملية",
        icon = Icons.Rounded.Save,
        testTag = "debt_save_button",
        onClick = {
            submitted = true
            val finalName = if (isAddingToExisting) lockedPersonName.orEmpty() else personName.trim()
            if (finalName.isNotBlank() && parsedAmount != null && reasonText.isNotBlank()) {
                onSave(
                    DebtEntity(
                        id = existing?.id ?: 0L,
                        type = selectedType,
                        personName = finalName,
                        amount = parsedAmount,
                        reason = reasonText.trim(),
                        dateMillis = dateMillis,
                        isPaid = false,
                        paidDateMillis = null,
                        kind = DebtTransactionKind.CHARGE,
                        linkedStockOutId = existing?.linkedStockOutId,
                    ),
                )
            }
        },
    )
}

@Composable
private fun DebtPaymentFormContent(
    debtType: String,
    personName: String,
    currentRemaining: Double,
    existing: DebtEntity?,
    onSave: (DebtEntity) -> Unit,
    onCancel: () -> Unit,
) {
    var amountText by remember(existing) {
        mutableStateOf(existing?.let { FormatUtils.formatEditableNumber(it.amount) } ?: "")
    }
    var reasonText by remember(existing) {
        mutableStateOf(existing?.reason ?: "دفعة سداد")
    }
    var dateMillis by remember(existing) {
        mutableLongStateOf(existing?.dateMillis ?: FormatUtils.todayStartMillis())
    }
    var submitted by remember { mutableStateOf(false) }

    val parsedAmount = FormatUtils.parsePositiveDouble(amountText)
    val effectiveMax = currentRemaining + (existing?.amount ?: 0.0)

    SheetHeader(
        title = if (existing == null) "تسجيل دفعة سداد" else "تعديل دفعة السداد",
        subtitle = "الشخص: $personName",
        onClose = onCancel,
    )

    // Remaining Balance Highlight Card
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GoldContainer)
            .border(1.dp, GoldOutline, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = "الرصيد المتبقي",
                color = MutedSand,
                style = MaterialTheme.typography.labelSmall,
            )
            Text(
                text = FormatUtils.formatMoney(effectiveMax.coerceAtLeast(0.0)),
                color = BrightGold,
                style = MaterialTheme.typography.headlineMedium,
            )
        }
        if (effectiveMax > 0.0) {
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("fill_full_payment_button")
                    .clip(RoundedCornerShape(12.dp))
                    .background(EmeraldContainer)
                    .border(1.dp, EmeraldAccent, RoundedCornerShape(12.dp))
                    .clickable { amountText = FormatUtils.formatEditableNumber(effectiveMax) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "تسديد الكل",
                    color = EmeraldAccent,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    LuxuryTextField(
        value = amountText,
        onValueChange = { amountText = it },
        label = "مبلغ الدفعة",
        placeholder = "أدخل المبلغ المسدد",
        leadingIcon = Icons.Rounded.Payments,
        keyboardType = KeyboardType.Decimal,
        isError = submitted && parsedAmount == null,
        errorMessage = "أدخل مبلغاً صحيحاً أكبر من صفر",
        testTag = "payment_amount_input",
    )
    Spacer(modifier = Modifier.height(14.dp))

    LuxuryTextField(
        value = reasonText,
        onValueChange = { reasonText = it },
        label = "البيان / ملاحظة",
        placeholder = "مثال: دفعة نقدية أو تحويل",
        leadingIcon = Icons.Rounded.Description,
        testTag = "payment_reason_input",
    )
    Spacer(modifier = Modifier.height(14.dp))

    LuxuryDateField(
        dateMillis = dateMillis,
        onDateSelected = { dateMillis = it },
        label = "تاريخ الدفعة",
        testTag = "payment_date_field",
    )
    Spacer(modifier = Modifier.height(22.dp))

    LuxuryGoldButton(
        text = if (existing == null) "تسجيل السداد" else "تحديث الدفعة",
        icon = Icons.Rounded.Save,
        testTag = "payment_save_button",
        onClick = {
            submitted = true
            if (parsedAmount != null) {
                onSave(
                    DebtEntity(
                        id = existing?.id ?: 0L,
                        type = debtType,
                        personName = personName.trim(),
                        amount = parsedAmount,
                        reason = reasonText.trim().ifEmpty { "دفعة سداد" },
                        dateMillis = dateMillis,
                        isPaid = true,
                        paidDateMillis = dateMillis,
                        kind = DebtTransactionKind.PAYMENT,
                        linkedStockOutId = null,
                    ),
                )
            }
        },
    )
}

@Composable
private fun SegmentChoiceChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    selected: Boolean,
    selectedColor: Color,
    selectedTextColor: Color,
    selectedBorder: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) selectedColor else Color.Transparent)
            .border(
                width = if (selected) 1.5.dp else 0.dp,
                color = if (selected) selectedBorder else Color.Transparent,
                shape = RoundedCornerShape(12.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) selectedTextColor else MutedSand,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = label,
            color = if (selected) selectedTextColor else MutedSand,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
            maxLines = 1,
        )
    }
}

@Composable
private fun ExpenseFormContent(
    existing: ExpenseEntity?,
    onSave: (ExpenseEntity) -> Unit,
    onCancel: () -> Unit,
) {
    var dateMillis by remember(existing) {
        mutableLongStateOf(existing?.dateMillis ?: FormatUtils.todayStartMillis())
    }
    var descriptionText by remember(existing) { mutableStateOf(existing?.description ?: "") }
    var amountText by remember(existing) {
        mutableStateOf(existing?.let { FormatUtils.formatEditableNumber(it.amount) } ?: "")
    }
    var submitted by remember { mutableStateOf(false) }

    val parsedAmount = FormatUtils.parsePositiveDouble(amountText)

    SheetHeader(
        title = if (existing == null) "إضافة مصروف جديد" else "تعديل المصروف",
        subtitle = "سجّل مصاريف النقل، الإيجار، العمالة وغيرها",
        onClose = onCancel,
    )

    LuxuryDateField(
        dateMillis = dateMillis,
        onDateSelected = { dateMillis = it },
        label = "التاريخ",
        testTag = "expense_date_field",
    )
    Spacer(modifier = Modifier.height(14.dp))

    LuxuryTextField(
        value = descriptionText,
        onValueChange = { descriptionText = it },
        label = "الوصف",
        placeholder = "مثال: إيجار المستودع أو أجور تحميل",
        leadingIcon = Icons.Rounded.Description,
        isError = submitted && descriptionText.isBlank(),
        errorMessage = "يرجى إدخال وصف المصروف",
        testTag = "expense_description_input",
    )
    Spacer(modifier = Modifier.height(14.dp))

    LuxuryTextField(
        value = amountText,
        onValueChange = { amountText = it },
        label = "المبلغ",
        placeholder = "مثال: 350",
        leadingIcon = Icons.Rounded.AttachMoney,
        keyboardType = KeyboardType.Decimal,
        isError = submitted && parsedAmount == null,
        errorMessage = "أدخل مبلغاً صحيحاً أكبر من صفر",
        testTag = "expense_amount_input",
    )
    Spacer(modifier = Modifier.height(22.dp))

    LuxuryGoldButton(
        text = if (existing == null) "حفظ المصروف" else "تحديث المصروف",
        icon = Icons.Rounded.Save,
        testTag = "expense_save_button",
        onClick = {
            submitted = true
            if (descriptionText.isNotBlank() && parsedAmount != null) {
                onSave(
                    ExpenseEntity(
                        id = existing?.id ?: 0L,
                        dateMillis = dateMillis,
                        description = descriptionText.trim(),
                        amount = parsedAmount,
                    ),
                )
            }
        },
    )
}

@Composable
private fun OtherProfitFormContent(
    existing: OtherProfitEntity?,
    onSave: (OtherProfitEntity) -> Unit,
    onCancel: () -> Unit,
) {
    var dateMillis by remember(existing) {
        mutableLongStateOf(existing?.dateMillis ?: FormatUtils.todayStartMillis())
    }
    var sourceText by remember(existing) { mutableStateOf(existing?.source ?: "") }
    var amountText by remember(existing) {
        mutableStateOf(existing?.let { FormatUtils.formatEditableNumber(it.amount) } ?: "")
    }
    var submitted by remember { mutableStateOf(false) }

    val parsedAmount = FormatUtils.parsePositiveDouble(amountText)

    SheetHeader(
        title = if (existing == null) "إضافة ربح آخر" else "تعديل الربح الآخر",
        subtitle = "سجّل أرباح تجارتك الثانية مع مصدر كل ربح",
        onClose = onCancel,
    )

    LuxuryDateField(
        dateMillis = dateMillis,
        onDateSelected = { dateMillis = it },
        label = "التاريخ",
        testTag = "other_profit_date_field",
    )
    Spacer(modifier = Modifier.height(14.dp))

    LuxuryTextField(
        value = sourceText,
        onValueChange = { sourceText = it },
        label = "مصدر الربح",
        placeholder = "مثال: تجارة التوابل، عطور، وسيط...",
        leadingIcon = Icons.Rounded.Description,
        isError = submitted && sourceText.isBlank(),
        errorMessage = "يرجى إدخال مصدر الربح",
        testTag = "other_profit_source_input",
    )
    Spacer(modifier = Modifier.height(14.dp))

    LuxuryTextField(
        value = amountText,
        onValueChange = { amountText = it },
        label = "مبلغ الربح",
        placeholder = "مثال: 500",
        leadingIcon = Icons.Rounded.AttachMoney,
        keyboardType = KeyboardType.Decimal,
        isError = submitted && parsedAmount == null,
        errorMessage = "أدخل مبلغاً صحيحاً أكبر من صفر",
        testTag = "other_profit_amount_input",
    )
    Spacer(modifier = Modifier.height(22.dp))

    LuxuryGoldButton(
        text = if (existing == null) "حفظ الربح" else "تحديث الربح",
        icon = Icons.Rounded.Save,
        testTag = "other_profit_save_button",
        onClick = {
            submitted = true
            if (sourceText.isNotBlank() && parsedAmount != null) {
                onSave(
                    OtherProfitEntity(
                        id = existing?.id ?: 0L,
                        dateMillis = dateMillis,
                        source = sourceText.trim(),
                        amount = parsedAmount,
                    ),
                )
            }
        },
    )
}

