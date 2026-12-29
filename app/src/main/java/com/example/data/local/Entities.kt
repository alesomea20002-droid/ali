package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

object DefaultCategories {
    val preset = listOf("أرجيلي", "شوي", "كسر")
}

object PaymentMethod {
    const val CASH = "CASH"
    const val DEBT = "DEBT"
}

@Entity(tableName = "stock_in")
data class StockInEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateMillis: Long,
    val quantityKg: Double,
    val pricePerKg: Double,
    val supplierName: String,
    val notes: String = "",
    val category: String = "شوي",
    val extraFees: Double = 0.0,
) {
    val baseCost: Double
        get() = quantityKg * pricePerKg

    val totalCost: Double
        get() = baseCost + extraFees

    val finalPricePerKg: Double
        get() = if (quantityKg > 0.0) totalCost / quantityKg else 0.0
}

@Entity(tableName = "stock_out")
data class StockOutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateMillis: Long,
    val quantityKg: Double,
    val salePricePerKg: Double,
    val customerName: String,
    val notes: String = "",
    val category: String = "شوي",
    val paymentMethod: String = PaymentMethod.CASH,
    val extraFees: Double = 0.0,
) {
    val baseRevenue: Double
        get() = quantityKg * salePricePerKg

    val totalRevenue: Double
        get() = baseRevenue

    val netRevenueAfterFees: Double
        get() = baseRevenue - extraFees
}

object DebtType {
    const val FOR_ME = "FOR_ME"   // لي: الناس اللي عليهم دين إلي
    const val ON_ME = "ON_ME"     // علي: الناس اللي أنا مدين لهم
}

object DebtTransactionKind {
    const val CHARGE = "CHARGE"   // إضافة مبلغ دين جديد
    const val PAYMENT = "PAYMENT" // تسديد دفعة
}

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val personName: String,
    val amount: Double,
    val reason: String,
    val dateMillis: Long,
    val isPaid: Boolean = false,
    val paidDateMillis: Long? = null,
    val kind: String = DebtTransactionKind.CHARGE,
    val linkedStockOutId: Long? = null,
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateMillis: Long,
    val description: String,
    val amount: Double,
)

@Entity(tableName = "other_profits")
data class OtherProfitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateMillis: Long,
    val source: String,
    val amount: Double,
)
