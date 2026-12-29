package com.example

import com.example.data.FormatUtils
import com.example.data.YearMonthKey
import com.example.data.local.DebtEntity
import com.example.data.local.DebtTransactionKind
import com.example.data.local.DebtType
import com.example.data.local.ExpenseEntity
import com.example.data.local.OtherProfitEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.StockInEntity
import com.example.data.local.StockOutEntity
import com.example.ui.viewmodel.ProfitCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class ProfitCalculatorTest {

    @Test
    fun keepsCharcoalCategoriesSeparateAndCalculatesPerCategoryProfit() {
        val month = YearMonthKey(2026, 11) // December 2026
        val midMonth = month.startMillis() + 5L * 24 * 60 * 60 * 1000

        val stockIn = listOf(
            StockInEntity(
                id = 1, dateMillis = midMonth, quantityKg = 100.0, pricePerKg = 4.0,
                supplierName = "أبو أحمد", category = "شوي",
            ),
            StockInEntity(
                id = 2, dateMillis = midMonth, quantityKg = 50.0, pricePerKg = 8.0,
                supplierName = "شركة النور", category = "أرجيلي",
            ),
            StockInEntity(
                id = 3, dateMillis = midMonth, quantityKg = 40.0, pricePerKg = 3.0,
                supplierName = "أبو أحمد", category = "كسر",
            ),
        )
        val stockOut = listOf(
            StockOutEntity(
                id = 1, dateMillis = midMonth, quantityKg = 30.0, salePricePerKg = 10.0,
                customerName = "مطعم الشرق", category = "شوي", paymentMethod = PaymentMethod.CASH,
            ),
            StockOutEntity(
                id = 2, dateMillis = midMonth, quantityKg = 20.0, salePricePerKg = 15.0,
                customerName = "خالد", category = "أرجيلي", paymentMethod = PaymentMethod.DEBT,
            ),
        )
        val expenses = listOf(
            ExpenseEntity(id = 1, dateMillis = midMonth, description = "أجور نقل", amount = 60.0),
        )

        val categoryStocks = ProfitCalculator.calculateCategoryStocks(stockIn, stockOut)
        assertEquals(3, categoryStocks.size)
        val argili = categoryStocks.first { it.category == "أرجيلي" }
        val shawi = categoryStocks.first { it.category == "شوي" }
        val kasr = categoryStocks.first { it.category == "كسر" }
        assertEquals(30.0, argili.availableKg, 0.001)
        assertEquals(70.0, shawi.availableKg, 0.001)
        assertEquals(40.0, kasr.availableKg, 0.001)

        // Sales = (30*10) + (20*15) = 600
        // COGS = (30*4) + (20*8) = 120 + 160 = 280
        // General expenses (60) are NOT deducted from net profit
        // Net profit = 600 - 280 = 320
        val summary = ProfitCalculator.calculateMonthlyProfit(month, stockIn, stockOut, expenses)
        assertEquals(600.0, summary.totalSales, 0.001)
        assertEquals(280.0, summary.cogs, 0.001)
        assertEquals(60.0, summary.totalExpenses, 0.001)
        assertEquals(320.0, summary.netProfit, 0.001)
    }

    @Test
    fun groupsDebtTransactionsByPersonWithLiveRemainingBalance() {
        val now = FormatUtils.todayStartMillis()
        val debts = listOf(
            DebtEntity(
                id = 1, type = DebtType.FOR_ME, personName = "خالد",
                amount = 500.0, reason = "بيع فحم (أرجيلي)", dateMillis = now - 86_400_000,
                kind = DebtTransactionKind.CHARGE, linkedStockOutId = 10L,
            ),
            DebtEntity(
                id = 2, type = DebtType.FOR_ME, personName = "خالد ",
                amount = 200.0, reason = "دفعة ثانية", dateMillis = now,
                kind = DebtTransactionKind.CHARGE,
            ),
            DebtEntity(
                id = 3, type = DebtType.FOR_ME, personName = "خالد",
                amount = 300.0, reason = "دفعة سداد", dateMillis = now + 1000,
                kind = DebtTransactionKind.PAYMENT, isPaid = true,
            ),
            DebtEntity(
                id = 4, type = DebtType.ON_ME, personName = "المورد سعيد",
                amount = 450.0, reason = "باقي شحنة", dateMillis = now,
                kind = DebtTransactionKind.CHARGE,
            ),
        )

        val forMe = ProfitCalculator.groupDebtsByPerson(debts, DebtType.FOR_ME)
        assertEquals(1, forMe.size)
        assertEquals("خالد", forMe.first().displayName)
        assertEquals(700.0, forMe.first().totalCharged, 0.001)
        assertEquals(300.0, forMe.first().totalPaid, 0.001)
        assertEquals(400.0, forMe.first().remainingBalance, 0.001)
        assertEquals(3, forMe.first().transactions.size)

        val onMe = ProfitCalculator.groupDebtsByPerson(debts, DebtType.ON_ME)
        assertEquals(1, onMe.size)
        assertEquals(450.0, onMe.first().remainingBalance, 0.001)

        val dashboard = ProfitCalculator.calculateDashboard(emptyList(), emptyList(), debts, emptyList())
        assertEquals(400.0, dashboard.totalDebtsForMe, 0.001)
        assertEquals(450.0, dashboard.totalDebtsOnMe, 0.001)
    }

    @Test
    fun parsesArabicIndicDigitsAndDecimalSeparator() {
        assertEquals(125.5, FormatUtils.parsePositiveDouble("١٢٥٫٥") ?: 0.0, 0.001)
        assertEquals(null, FormatUtils.parsePositiveDouble("0"))
        assertEquals(null, FormatUtils.parsePositiveDouble("-5"))
        assertEquals(0.0, FormatUtils.parseNonNegativeDouble("") ?: -1.0, 0.001)
        assertEquals(0.0, FormatUtils.parseNonNegativeDouble("٠") ?: -1.0, 0.001)
        assertEquals(null, FormatUtils.parseNonNegativeDouble("-10"))
    }

    @Test
    fun includesExtraFeesInStockInFinalCostPerKgAndStockOutTotal() {
        val month = YearMonthKey(2026, 11)
        val midMonth = month.startMillis() + 5L * 24 * 60 * 60 * 1000

        // StockIn: 100 kg * 4.0 + 100.0 extraFees = 500.0 totalCost -> 5.0 finalPricePerKg
        val purchase = StockInEntity(
            id = 1,
            dateMillis = midMonth,
            quantityKg = 100.0,
            pricePerKg = 4.0,
            supplierName = "أبو أحمد",
            category = "شوي",
            extraFees = 100.0,
        )
        assertEquals(400.0, purchase.baseCost, 0.001)
        assertEquals(500.0, purchase.totalCost, 0.001)
        assertEquals(5.0, purchase.finalPricePerKg, 0.001)

        // StockOut: 40 kg * 10.0 = 400.0 baseRevenue, extraFees = 50.0 (deducted from profit!)
        val sale = StockOutEntity(
            id = 1,
            dateMillis = midMonth,
            quantityKg = 40.0,
            salePricePerKg = 10.0,
            customerName = "مطعم الشرق",
            category = "شوي",
            paymentMethod = PaymentMethod.DEBT,
            extraFees = 50.0,
        )
        assertEquals(400.0, sale.baseRevenue, 0.001)
        assertEquals(400.0, sale.totalRevenue, 0.001)
        assertEquals(350.0, sale.netRevenueAfterFees, 0.001)

        // COGS = 40 * 5.0 = 200.0
        // Sales = 400.0
        // Outgoing extraFees = 50.0 (deducted from batch profit!)
        // Net Profit = 400.0 - 200.0 - 50.0 = 150.0
        val summary = ProfitCalculator.calculateMonthlyProfit(
            month = month,
            stockInList = listOf(purchase),
            stockOutList = listOf(sale),
            expensesList = emptyList(),
        )
        assertEquals(400.0, summary.totalSales, 0.001)
        assertEquals(5.0, summary.avgCostPerKg, 0.001)
        assertEquals(200.0, summary.cogs, 0.001)
        assertEquals(50.0, summary.totalOutgoingExtraFees, 0.001)
        assertEquals(150.0, summary.netProfit, 0.001)

        // Verify per-batch profit helper matches exact formula
        val profitableBatch = ProfitCalculator.calculateSaleBatchProfit(sale, listOf(purchase))
        assertEquals(400.0, profitableBatch.saleAmount, 0.001)
        assertEquals(200.0, profitableBatch.quantityCost, 0.001)
        assertEquals(50.0, profitableBatch.extraFees, 0.001)
        assertEquals(150.0, profitableBatch.profit, 0.001)

        // Verify loss batch (sale = 40*4 = 160, cost = 40*5 = 200, bus fee = 30 -> profit = -70)
        val lossSale = sale.copy(id = 2, salePricePerKg = 4.0, extraFees = 30.0)
        val lossBatch = ProfitCalculator.calculateSaleBatchProfit(lossSale, listOf(purchase))
        assertEquals(-70.0, lossBatch.profit, 0.001)
    }

    @Test
    fun separatesCoalAndOtherProfitsAndComputesRemainingAfterExpenses() {
        val month = YearMonthKey(2026, 11)
        val otherMonth = YearMonthKey(2026, 10)
        val midMonth = month.startMillis() + 5L * 24 * 60 * 60 * 1000
        val prevMonthMid = otherMonth.startMillis() + 5L * 24 * 60 * 60 * 1000

        val stockIn = listOf(
            StockInEntity(
                id = 1, dateMillis = midMonth, quantityKg = 100.0, pricePerKg = 4.0,
                supplierName = "أبو أحمد", category = "شوي",
            ),
        )
        val stockOut = listOf(
            StockOutEntity(
                id = 1, dateMillis = midMonth, quantityKg = 50.0, salePricePerKg = 10.0,
                customerName = "خالد", category = "شوي", paymentMethod = PaymentMethod.CASH,
                extraFees = 20.0,
            ),
        )
        // Coal profit = 500 - 200 - 20 = 280
        val otherProfits = listOf(
            OtherProfitEntity(id = 1, dateMillis = midMonth, source = "تجارة التوابل", amount = 150.0),
            OtherProfitEntity(id = 2, dateMillis = midMonth + 86_400_000, source = "عطور", amount = 70.0),
            OtherProfitEntity(id = 3, dateMillis = prevMonthMid, source = "شهر سابق", amount = 999.0),
        )
        val expenses = listOf(
            ExpenseEntity(id = 1, dateMillis = midMonth, description = "إيجار", amount = 200.0),
        )

        val summary = ProfitCalculator.calculateMonthlyProfit(
            month = month,
            stockInList = stockIn,
            stockOutList = stockOut,
            expensesList = expenses,
            otherProfitsList = otherProfits,
        )
        assertEquals(280.0, summary.coalProfit, 0.001)
        assertEquals(220.0, summary.otherProfitsTotal, 0.001)
        assertEquals(2, summary.monthOtherProfitEntries.size)
        // Combined = 280 + 220 = 500 (expenses 200 NOT deducted)
        assertEquals(500.0, summary.combinedProfit, 0.001)
        assertEquals(500.0, summary.netProfit, 0.001)
        assertEquals(200.0, summary.totalExpenses, 0.001)
        // Remaining after expenses = 500 - 200 = 300
        assertEquals(300.0, summary.remainingAfterExpenses, 0.001)
    }
}

