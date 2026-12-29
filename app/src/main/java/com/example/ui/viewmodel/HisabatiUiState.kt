package com.example.ui.viewmodel

import com.example.data.YearMonthKey
import com.example.data.backup.LastBackupInfo
import com.example.data.local.DebtEntity
import com.example.data.local.DebtTransactionKind
import com.example.data.local.DebtType
import com.example.data.local.DefaultCategories
import com.example.data.local.ExpenseEntity
import com.example.data.local.OtherProfitEntity
import com.example.data.local.StockInEntity
import com.example.data.local.StockOutEntity
import java.util.Locale

enum class HisabatiDestination {
    HOME,
    INVENTORY,
    DEBTS,
    EXPENSES,
    PROFITS,
    SETTINGS,
}

enum class InventoryTab {
    STOCK_IN,
    STOCK_OUT,
}

enum class DebtTab {
    FOR_ME,
    ON_ME,
}

data class CategoryStockItem(
    val category: String,
    val availableKg: Double,
    val totalInKg: Double,
    val totalOutKg: Double,
    val avgCostPerKg: Double,
)

data class PersonDebtSummary(
    val personKey: String,
    val displayName: String,
    val type: String,
    val totalCharged: Double,
    val totalPaid: Double,
    val remainingBalance: Double,
    val latestDateMillis: Long,
    val transactions: List<DebtEntity>,
)

data class MonthlyProfitSummary(
    val month: YearMonthKey,
    val totalSales: Double = 0.0,
    val totalSoldKg: Double = 0.0,
    val avgCostPerKg: Double = 0.0,
    val cogs: Double = 0.0,
    val totalOutgoingExtraFees: Double = 0.0,
    val coalProfit: Double = 0.0,
    val otherProfitsTotal: Double = 0.0,
    val combinedProfit: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val remainingAfterExpenses: Double = 0.0,
    val totalPurchases: Double = 0.0,
    val netProfit: Double = 0.0,
    val monthSalesEntries: List<StockOutEntity> = emptyList(),
    val monthExpenseEntries: List<ExpenseEntity> = emptyList(),
    val monthOtherProfitEntries: List<OtherProfitEntity> = emptyList(),
)

data class SaleBatchProfit(
    val saleAmount: Double,
    val unitCostPerKg: Double,
    val quantityCost: Double,
    val extraFees: Double,
    val profit: Double,
    val hasCostData: Boolean,
)

data class HomeDashboardSummary(
    val categoryStocks: List<CategoryStockItem> = emptyList(),
    val currentMonthProfit: Double = 0.0,
    val currentMonthCoalProfit: Double = 0.0,
    val currentMonthOtherProfits: Double = 0.0,
    val currentMonthSales: Double = 0.0,
    val totalDebtsForMe: Double = 0.0,
    val totalDebtsOnMe: Double = 0.0,
    val avgCostPerKg: Double = 0.0,
    val totalAvailableStockKg: Double = 0.0,
    val totalWarehouseStockValue: Double = 0.0,
    val allCategories: List<String> = DefaultCategories.preset,
)

sealed interface EditorSheet {
    data class StockIn(val existing: StockInEntity? = null) : EditorSheet
    data class StockOut(val existing: StockOutEntity? = null) : EditorSheet
    data class DebtCharge(
        val existing: DebtEntity? = null,
        val defaultType: String = DebtType.FOR_ME,
        val lockedPersonName: String? = null,
    ) : EditorSheet
    data class DebtPayment(
        val debtType: String,
        val personName: String,
        val currentRemaining: Double,
        val existing: DebtEntity? = null,
    ) : EditorSheet
    data class Expense(val existing: ExpenseEntity? = null) : EditorSheet
    data class OtherProfit(val existing: OtherProfitEntity? = null) : EditorSheet
}

sealed interface DeleteConfirmation {
    data class StockIn(val entry: StockInEntity) : DeleteConfirmation
    data class StockOut(val entry: StockOutEntity) : DeleteConfirmation
    data class Debt(val entry: DebtEntity) : DeleteConfirmation
    data class Expense(val entry: ExpenseEntity) : DeleteConfirmation
    data class OtherProfit(val entry: OtherProfitEntity) : DeleteConfirmation
}

data class HisabatiUiState(
    val stockInList: List<StockInEntity> = emptyList(),
    val stockOutList: List<StockOutEntity> = emptyList(),
    val personsForMe: List<PersonDebtSummary> = emptyList(),
    val personsOnMe: List<PersonDebtSummary> = emptyList(),
    val expensesList: List<ExpenseEntity> = emptyList(),
    val otherProfitsList: List<OtherProfitEntity> = emptyList(),
    val selectedMonth: YearMonthKey = YearMonthKey.current(),
    val dashboard: HomeDashboardSummary = HomeDashboardSummary(),
    val monthlyProfit: MonthlyProfitSummary = MonthlyProfitSummary(month = YearMonthKey.current()),
    val saleProfits: Map<Long, SaleBatchProfit> = emptyMap(),
    val totalRecordCount: Int = 0,
    val lastBackupInfo: LastBackupInfo? = null,
    val isBackupBusy: Boolean = false,
)

object ProfitCalculator {
    private fun normalizeKey(raw: String): String =
        raw.trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)

    fun extractAllCategories(
        stockInList: List<StockInEntity>,
        stockOutList: List<StockOutEntity>,
        presetCategories: List<String> = DefaultCategories.preset,
    ): List<String> {
        val seen = LinkedHashMap<String, String>()
        presetCategories.forEach { cat ->
            val clean = cat.trim()
            if (clean.isNotEmpty()) {
                seen.putIfAbsent(normalizeKey(clean), clean)
            }
        }
        stockInList.forEach { entry ->
            val clean = entry.category.trim().ifEmpty { presetCategories.firstOrNull() ?: "شوي" }
            seen.putIfAbsent(normalizeKey(clean), clean)
        }
        stockOutList.forEach { entry ->
            val clean = entry.category.trim().ifEmpty { presetCategories.firstOrNull() ?: "شوي" }
            seen.putIfAbsent(normalizeKey(clean), clean)
        }
        return seen.values.toList()
    }

    fun calculateCategoryStocks(
        stockInList: List<StockInEntity>,
        stockOutList: List<StockOutEntity>,
        presetCategories: List<String> = DefaultCategories.preset,
    ): List<CategoryStockItem> {
        val categories = extractAllCategories(stockInList, stockOutList, presetCategories)
        return categories.mapNotNull { displayName ->
            val key = normalizeKey(displayName)
            val inRows = stockInList.filter { normalizeKey(it.category.ifBlank { "شوي" }) == key }
            val outRows = stockOutList.filter { normalizeKey(it.category.ifBlank { "شوي" }) == key }
            // Keep preset categories always visible when there are records, or keep any category with movements
            val totalIn = inRows.sumOf { it.quantityKg }
            val totalOut = outRows.sumOf { it.quantityKg }
            val avgCost = if (totalIn > 0.0) {
                inRows.sumOf { it.totalCost } / totalIn
            } else 0.0

            val isPreset = presetCategories.any { normalizeKey(it) == key }
            if (isPreset || inRows.isNotEmpty() || outRows.isNotEmpty()) {
                CategoryStockItem(
                    category = displayName,
                    availableKg = totalIn - totalOut,
                    totalInKg = totalIn,
                    totalOutKg = totalOut,
                    avgCostPerKg = avgCost,
                )
            } else {
                null
            }
        }
    }

    fun groupDebtsByPerson(
        debts: List<DebtEntity>,
        type: String,
    ): List<PersonDebtSummary> {
        return debts
            .filter { it.type == type }
            .groupBy { normalizeKey(it.personName) }
            .map { (key, entries) ->
                val sortedTx = entries.sortedWith(
                    compareByDescending<DebtEntity> { it.dateMillis }
                        .thenByDescending { it.id },
                )
                val displayName = sortedTx.firstOrNull()?.personName?.trim().orEmpty()
                val totalCharged = sortedTx
                    .filter { it.kind == DebtTransactionKind.CHARGE }
                    .sumOf { it.amount }
                val totalPaid = sortedTx
                    .filter { it.kind == DebtTransactionKind.PAYMENT }
                    .sumOf { it.amount }
                val remaining = totalCharged - totalPaid
                val latestDate = sortedTx.maxOfOrNull { it.dateMillis } ?: 0L

                PersonDebtSummary(
                    personKey = key,
                    displayName = displayName,
                    type = type,
                    totalCharged = totalCharged,
                    totalPaid = totalPaid,
                    remainingBalance = remaining,
                    latestDateMillis = latestDate,
                    transactions = sortedTx,
                )
            }
            .sortedWith(
                compareByDescending<PersonDebtSummary> { it.remainingBalance > 0.0 }
                    .thenByDescending { it.remainingBalance }
                    .thenByDescending { it.latestDateMillis },
            )
    }

    fun calculateWeightedAverageCost(
        stockInList: List<StockInEntity>,
        upToMillis: Long? = null,
        category: String? = null,
    ): Double {
        val catFiltered = if (category != null) {
            val key = normalizeKey(category)
            stockInList.filter { normalizeKey(it.category.ifBlank { "شوي" }) == key }
        } else {
            stockInList
        }
        val basePool = catFiltered.ifEmpty { stockInList }
        val relevant = if (upToMillis != null) {
            basePool.filter { it.dateMillis <= upToMillis }
        } else {
            basePool
        }
        val pool = relevant.ifEmpty { basePool }
        val totalKg = pool.sumOf { it.quantityKg }
        if (totalKg <= 0.0) return 0.0
        val totalCost = pool.sumOf { it.totalCost }
        return totalCost / totalKg
    }

    fun calculateSaleBatchProfit(
        sale: StockOutEntity,
        stockInList: List<StockInEntity>,
        upToMillis: Long? = null,
    ): SaleBatchProfit {
        val unitCost = calculateWeightedAverageCost(
            stockInList = stockInList,
            upToMillis = upToMillis,
            category = sale.category,
        )
        val quantityCost = sale.quantityKg * unitCost
        val profit = sale.baseRevenue - quantityCost - sale.extraFees
        return SaleBatchProfit(
            saleAmount = sale.baseRevenue,
            unitCostPerKg = unitCost,
            quantityCost = quantityCost,
            extraFees = sale.extraFees,
            profit = profit,
            hasCostData = unitCost > 0.0,
        )
    }

    fun calculateMonthlyProfit(
        month: YearMonthKey,
        stockInList: List<StockInEntity>,
        stockOutList: List<StockOutEntity>,
        expensesList: List<ExpenseEntity>,
        otherProfitsList: List<OtherProfitEntity> = emptyList(),
    ): MonthlyProfitSummary {
        val start = month.startMillis()
        val end = month.endMillis()

        val monthSalesEntries = stockOutList.filter { it.dateMillis in start..end }
        val monthExpenseEntries = expensesList.filter { it.dateMillis in start..end }
        val monthPurchasesEntries = stockInList.filter { it.dateMillis in start..end }
        val monthOtherProfitEntries = otherProfitsList.filter { it.dateMillis in start..end }

        val totalSales = monthSalesEntries.sumOf { it.baseRevenue }
        val totalSoldKg = monthSalesEntries.sumOf { it.quantityKg }
        val totalOutgoingExtraFees = monthSalesEntries.sumOf { it.extraFees }
        // Calculate COGS per category for accurate profitability across charcoal types
        val cogs = monthSalesEntries.sumOf { sale ->
            val unitCost = calculateWeightedAverageCost(
                stockInList = stockInList,
                upToMillis = end,
                category = sale.category,
            )
            sale.quantityKg * unitCost
        }
        val avgCost = if (totalSoldKg > 0.0) {
            cogs / totalSoldKg
        } else {
            calculateWeightedAverageCost(stockInList, upToMillis = end)
        }
        val coalProfit = totalSales - cogs - totalOutgoingExtraFees
        val otherProfitsTotal = monthOtherProfitEntries.sumOf { it.amount }
        // Expenses are NOT deducted from total profit
        val combinedProfit = coalProfit + otherProfitsTotal
        val totalExpenses = monthExpenseEntries.sumOf { it.amount }
        val remainingAfterExpenses = combinedProfit - totalExpenses
        val totalPurchases = monthPurchasesEntries.sumOf { it.totalCost }

        return MonthlyProfitSummary(
            month = month,
            totalSales = totalSales,
            totalSoldKg = totalSoldKg,
            avgCostPerKg = avgCost,
            cogs = cogs,
            totalOutgoingExtraFees = totalOutgoingExtraFees,
            coalProfit = coalProfit,
            otherProfitsTotal = otherProfitsTotal,
            combinedProfit = combinedProfit,
            totalExpenses = totalExpenses,
            remainingAfterExpenses = remainingAfterExpenses,
            totalPurchases = totalPurchases,
            netProfit = combinedProfit,
            monthSalesEntries = monthSalesEntries,
            monthExpenseEntries = monthExpenseEntries,
            monthOtherProfitEntries = monthOtherProfitEntries,
        )
    }

    fun calculateDashboard(
        stockInList: List<StockInEntity>,
        stockOutList: List<StockOutEntity>,
        debtsList: List<DebtEntity>,
        expensesList: List<ExpenseEntity>,
        otherProfitsList: List<OtherProfitEntity> = emptyList(),
        currentMonth: YearMonthKey = YearMonthKey.current(),
        presetCategories: List<String> = DefaultCategories.preset,
    ): HomeDashboardSummary {
        val categoryStocks = calculateCategoryStocks(stockInList, stockOutList, presetCategories)
        val currentMonthSummary = calculateMonthlyProfit(
            month = currentMonth,
            stockInList = stockInList,
            stockOutList = stockOutList,
            expensesList = expensesList,
            otherProfitsList = otherProfitsList,
        )
        val personsForMe = groupDebtsByPerson(debtsList, DebtType.FOR_ME)
        val personsOnMe = groupDebtsByPerson(debtsList, DebtType.ON_ME)
        val forMeTotal = personsForMe.filter { it.remainingBalance > 0.0 }.sumOf { it.remainingBalance }
        val onMeTotal = personsOnMe.filter { it.remainingBalance > 0.0 }.sumOf { it.remainingBalance }
        val avgCost = calculateWeightedAverageCost(stockInList)
        val totalAvailableStockKg = categoryStocks.sumOf { it.availableKg.coerceAtLeast(0.0) }
        val totalWarehouseStockValue = categoryStocks.sumOf { item ->
            if (item.availableKg > 0.0 && item.avgCostPerKg > 0.0) {
                item.availableKg * item.avgCostPerKg
            } else 0.0
        }
        val allCategories = extractAllCategories(stockInList, stockOutList, presetCategories)

        return HomeDashboardSummary(
            categoryStocks = categoryStocks,
            currentMonthProfit = currentMonthSummary.combinedProfit,
            currentMonthCoalProfit = currentMonthSummary.coalProfit,
            currentMonthOtherProfits = currentMonthSummary.otherProfitsTotal,
            currentMonthSales = currentMonthSummary.totalSales,
            totalDebtsForMe = forMeTotal,
            totalDebtsOnMe = onMeTotal,
            avgCostPerKg = avgCost,
            totalAvailableStockKg = totalAvailableStockKg,
            totalWarehouseStockValue = totalWarehouseStockValue,
            allCategories = allCategories,
        )
    }
}
