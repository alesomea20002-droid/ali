package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.FormatUtils
import com.example.data.local.DebtEntity
import com.example.data.local.DebtTransactionKind
import com.example.data.local.DebtType
import com.example.data.local.ExpenseEntity
import com.example.data.local.HisabatiDao
import com.example.data.local.HisabatiDatabase
import com.example.data.local.OtherProfitEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.StockInEntity
import com.example.data.local.StockOutEntity
import kotlinx.coroutines.flow.Flow

class HisabatiRepository(
    private val database: HisabatiDatabase,
    private val dao: HisabatiDao = database.hisabatiDao(),
) {
    val allStockIn: Flow<List<StockInEntity>> = dao.observeAllStockIn()
    val allStockOut: Flow<List<StockOutEntity>> = dao.observeAllStockOut()
    val allDebts: Flow<List<DebtEntity>> = dao.observeAllDebts()
    val allExpenses: Flow<List<ExpenseEntity>> = dao.observeAllExpenses()
    val allOtherProfits: Flow<List<OtherProfitEntity>> = dao.observeAllOtherProfits()

    suspend fun saveStockIn(entry: StockInEntity) {
        if (entry.id == 0L) dao.insertStockIn(entry) else dao.updateStockIn(entry)
    }

    suspend fun deleteStockIn(entry: StockInEntity) = dao.deleteStockIn(entry)

    /**
     * Saves a stock-out sale and automatically keeps the customer's linked debt entry
     * in sync inside a single atomic database transaction.
     */
    suspend fun saveStockOut(entry: StockOutEntity) {
        database.withTransaction {
            val stockOutId = if (entry.id == 0L) {
                dao.insertStockOut(entry)
            } else {
                dao.updateStockOut(entry)
                entry.id
            }

            if (entry.paymentMethod == PaymentMethod.DEBT && entry.customerName.isNotBlank()) {
                val existingDebt = dao.getDebtByLinkedStockOutId(stockOutId)
                val autoReason = "بيع فحم (${entry.category}) - ${FormatUtils.formatKg(entry.quantityKg)}"
                val debtRecord = DebtEntity(
                    id = existingDebt?.id ?: 0L,
                    type = DebtType.FOR_ME,
                    personName = entry.customerName.trim(),
                    amount = entry.totalRevenue,
                    reason = autoReason,
                    dateMillis = entry.dateMillis,
                    isPaid = false,
                    paidDateMillis = null,
                    kind = DebtTransactionKind.CHARGE,
                    linkedStockOutId = stockOutId,
                )
                if (existingDebt == null) {
                    dao.insertDebt(debtRecord)
                } else {
                    dao.updateDebt(debtRecord)
                }
            } else {
                // If switched from DEBT to CASH, clean up any previously linked auto-debt
                dao.deleteDebtByLinkedStockOutId(stockOutId)
            }
        }
    }

    suspend fun deleteStockOut(entry: StockOutEntity) {
        database.withTransaction {
            dao.deleteDebtByLinkedStockOutId(entry.id)
            dao.deleteStockOut(entry)
        }
    }

    suspend fun saveDebt(entry: DebtEntity) {
        if (entry.id == 0L) dao.insertDebt(entry) else dao.updateDebt(entry)
    }

    suspend fun deleteDebt(entry: DebtEntity) = dao.deleteDebt(entry)

    suspend fun saveExpense(entry: ExpenseEntity) {
        if (entry.id == 0L) dao.insertExpense(entry) else dao.updateExpense(entry)
    }

    suspend fun deleteExpense(entry: ExpenseEntity) = dao.deleteExpense(entry)

    suspend fun saveOtherProfit(entry: OtherProfitEntity) {
        if (entry.id == 0L) dao.insertOtherProfit(entry) else dao.updateOtherProfit(entry)
    }

    suspend fun deleteOtherProfit(entry: OtherProfitEntity) = dao.deleteOtherProfit(entry)
}
