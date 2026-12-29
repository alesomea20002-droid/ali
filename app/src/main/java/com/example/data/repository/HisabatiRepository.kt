package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.FormatUtils
import com.example.data.backup.BackupManager
import com.example.data.backup.HisabatiBackupData
import com.example.data.backup.RestoreMode
import com.example.data.backup.RestoreResult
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
import java.util.Locale
import kotlin.math.roundToLong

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

    suspend fun exportBackupSnapshot(
        nowMillis: Long = System.currentTimeMillis(),
        presetCategories: List<String> = emptyList(),
    ): HisabatiBackupData {
        return database.withTransaction {
            HisabatiBackupData(
                version = BackupManager.SCHEMA_VERSION,
                exportedAtMillis = nowMillis,
                stockIn = dao.getAllStockIn(),
                stockOut = dao.getAllStockOut(),
                debts = dao.getAllDebts(),
                expenses = dao.getAllExpenses(),
                otherProfits = dao.getAllOtherProfits(),
                categories = presetCategories,
            )
        }
    }

    /**
     * Atomically renames a charcoal category across stock-in, stock-out, and auto-linked debt reasons.
     */
    suspend fun renameCategory(oldName: String, newName: String): Int {
        val oldKey = oldName.norm()
        val cleanNew = newName.trim()
        if (oldKey.isEmpty() || cleanNew.isEmpty()) return 0

        return database.withTransaction {
            var updatedCount = 0
            val stockInRows = dao.getAllStockIn()
            stockInRows.forEach { row ->
                if (row.category.ifBlank { "شوي" }.norm() == oldKey) {
                    dao.updateStockIn(row.copy(category = cleanNew))
                    updatedCount++
                }
            }

            val renamedSaleOldCategory = mutableMapOf<Long, String>()
            val stockOutRows = dao.getAllStockOut()
            stockOutRows.forEach { row ->
                val rawCat = row.category.ifBlank { "شوي" }
                if (rawCat.norm() == oldKey) {
                    dao.updateStockOut(row.copy(category = cleanNew))
                    renamedSaleOldCategory[row.id] = rawCat.trim()
                    updatedCount++
                }
            }

            if (renamedSaleOldCategory.isNotEmpty()) {
                val debts = dao.getAllDebts()
                debts.forEach { debt ->
                    val linkedOldCat = debt.linkedStockOutId?.let { renamedSaleOldCategory[it] }
                    if (linkedOldCat != null) {
                        val updatedReason = debt.reason.replace("($linkedOldCat)", "($cleanNew)")
                        if (updatedReason != debt.reason) {
                            dao.updateDebt(debt.copy(reason = updatedReason))
                            updatedCount++
                        }
                    }
                }
            }
            updatedCount
        }
    }

    suspend fun restoreBackup(backup: HisabatiBackupData, mode: RestoreMode): RestoreResult {
        return database.withTransaction {
            when (mode) {
                RestoreMode.REPLACE -> {
                    dao.clearDebts()
                    dao.clearStockOut()
                    dao.clearStockIn()
                    dao.clearExpenses()
                    dao.clearOtherProfits()

                    var added = 0
                    val stockOutIdMap = mutableMapOf<Long, Long>()

                    backup.stockIn.forEach { entry ->
                        dao.insertStockIn(entry.copy(id = 0L))
                        added++
                    }
                    backup.stockOut.forEach { entry ->
                        val newId = dao.insertStockOut(entry.copy(id = 0L))
                        if (entry.id > 0L) stockOutIdMap[entry.id] = newId
                        added++
                    }
                    backup.debts.forEach { entry ->
                        val mappedLink = entry.linkedStockOutId?.let { stockOutIdMap[it] }
                        dao.insertDebt(entry.copy(id = 0L, linkedStockOutId = mappedLink))
                        added++
                    }
                    backup.expenses.forEach { entry ->
                        dao.insertExpense(entry.copy(id = 0L))
                        added++
                    }
                    backup.otherProfits.forEach { entry ->
                        dao.insertOtherProfit(entry.copy(id = 0L))
                        added++
                    }
                    RestoreResult(addedCount = added, skippedCount = 0, mode = mode)
                }

                RestoreMode.MERGE -> {
                    var added = 0
                    var skipped = 0

                    val existingStockInKeys = dao.getAllStockIn().map { it.dedupKey() }.toMutableSet()
                    val existingStockOutByKey = dao.getAllStockOut().associateBy { it.dedupKey() }.toMutableMap()
                    val existingDebtKeys = dao.getAllDebts().map { it.dedupKey() }.toMutableSet()
                    val existingExpenseKeys = dao.getAllExpenses().map { it.dedupKey() }.toMutableSet()
                    val existingOtherProfitKeys = dao.getAllOtherProfits().map { it.dedupKey() }.toMutableSet()

                    val stockOutIdMap = mutableMapOf<Long, Long>()

                    backup.stockIn.forEach { entry ->
                        val key = entry.dedupKey()
                        if (existingStockInKeys.add(key)) {
                            dao.insertStockIn(entry.copy(id = 0L))
                            added++
                        } else {
                            skipped++
                        }
                    }

                    backup.stockOut.forEach { entry ->
                        val key = entry.dedupKey()
                        val existing = existingStockOutByKey[key]
                        if (existing != null) {
                            if (entry.id > 0L) stockOutIdMap[entry.id] = existing.id
                            skipped++
                        } else {
                            val newId = dao.insertStockOut(entry.copy(id = 0L))
                            existingStockOutByKey[key] = entry.copy(id = newId)
                            if (entry.id > 0L) stockOutIdMap[entry.id] = newId
                            added++
                        }
                    }

                    backup.debts.forEach { entry ->
                        val mappedLink = entry.linkedStockOutId?.let { stockOutIdMap[it] }
                        val candidate = entry.copy(id = 0L, linkedStockOutId = mappedLink)
                        val key = candidate.dedupKey()
                        // Also prevent duplicating auto-linked debts already linked to the same sale
                        val alreadyLinked = mappedLink != null && dao.getDebtByLinkedStockOutId(mappedLink) != null
                        if (!alreadyLinked && existingDebtKeys.add(key)) {
                            dao.insertDebt(candidate)
                            added++
                        } else {
                            skipped++
                        }
                    }

                    backup.expenses.forEach { entry ->
                        val key = entry.dedupKey()
                        if (existingExpenseKeys.add(key)) {
                            dao.insertExpense(entry.copy(id = 0L))
                            added++
                        } else {
                            skipped++
                        }
                    }

                    backup.otherProfits.forEach { entry ->
                        val key = entry.dedupKey()
                        if (existingOtherProfitKeys.add(key)) {
                            dao.insertOtherProfit(entry.copy(id = 0L))
                            added++
                        } else {
                            skipped++
                        }
                    }

                    RestoreResult(addedCount = added, skippedCount = skipped, mode = mode)
                }
            }
        }
    }

    private fun String.norm(): String = trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)
    private fun Double.cents(): Long = (this * 100.0).roundToLong()

    private fun StockInEntity.dedupKey(): String =
        "$dateMillis|${category.norm()}|${quantityKg.cents()}|${pricePerKg.cents()}|${extraFees.cents()}|${supplierName.norm()}|${notes.norm()}"

    private fun StockOutEntity.dedupKey(): String =
        "$dateMillis|${category.norm()}|${quantityKg.cents()}|${salePricePerKg.cents()}|${extraFees.cents()}|${customerName.norm()}|$paymentMethod|${notes.norm()}"

    private fun DebtEntity.dedupKey(): String =
        "$type|$kind|${personName.norm()}|${amount.cents()}|${reason.norm()}|$dateMillis|$isPaid|${paidDateMillis ?: -1L}"

    private fun ExpenseEntity.dedupKey(): String =
        "$dateMillis|${description.norm()}|${amount.cents()}"

    private fun OtherProfitEntity.dedupKey(): String =
        "$dateMillis|${source.norm()}|${amount.cents()}"
}
