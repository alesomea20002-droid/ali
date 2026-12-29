package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HisabatiDao {
    // Stock In (إدخال فحم)
    @Query("SELECT * FROM stock_in ORDER BY dateMillis DESC, id DESC")
    fun observeAllStockIn(): Flow<List<StockInEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockIn(entry: StockInEntity): Long

    @Update
    suspend fun updateStockIn(entry: StockInEntity)

    @Delete
    suspend fun deleteStockIn(entry: StockInEntity)

    // Stock Out (إخراج فحم)
    @Query("SELECT * FROM stock_out ORDER BY dateMillis DESC, id DESC")
    fun observeAllStockOut(): Flow<List<StockOutEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockOut(entry: StockOutEntity): Long

    @Update
    suspend fun updateStockOut(entry: StockOutEntity)

    @Delete
    suspend fun deleteStockOut(entry: StockOutEntity)

    // Debts (الديون والدفعات)
    @Query("SELECT * FROM debts ORDER BY dateMillis DESC, id DESC")
    fun observeAllDebts(): Flow<List<DebtEntity>>

    @Query("SELECT * FROM debts WHERE linkedStockOutId = :stockOutId LIMIT 1")
    suspend fun getDebtByLinkedStockOutId(stockOutId: Long): DebtEntity?

    @Query("DELETE FROM debts WHERE linkedStockOutId = :stockOutId")
    suspend fun deleteDebtByLinkedStockOutId(stockOutId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebt(entry: DebtEntity): Long

    @Update
    suspend fun updateDebt(entry: DebtEntity)

    @Delete
    suspend fun deleteDebt(entry: DebtEntity)

    // Expenses (المصروفات)
    @Query("SELECT * FROM expenses ORDER BY dateMillis DESC, id DESC")
    fun observeAllExpenses(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(entry: ExpenseEntity): Long

    @Update
    suspend fun updateExpense(entry: ExpenseEntity)

    @Delete
    suspend fun deleteExpense(entry: ExpenseEntity)

    // Other Profits (أرباح أخرى)
    @Query("SELECT * FROM other_profits ORDER BY dateMillis DESC, id DESC")
    fun observeAllOtherProfits(): Flow<List<OtherProfitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOtherProfit(entry: OtherProfitEntity): Long

    @Update
    suspend fun updateOtherProfit(entry: OtherProfitEntity)

    @Delete
    suspend fun deleteOtherProfit(entry: OtherProfitEntity)
}
