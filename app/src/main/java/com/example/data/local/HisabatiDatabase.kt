package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        StockInEntity::class,
        StockOutEntity::class,
        DebtEntity::class,
        ExpenseEntity::class,
        OtherProfitEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
abstract class HisabatiDatabase : RoomDatabase() {
    abstract fun hisabatiDao(): HisabatiDao

    companion object {
        @Volatile
        private var INSTANCE: HisabatiDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE stock_in ADD COLUMN category TEXT NOT NULL DEFAULT 'شوي'")
                db.execSQL("ALTER TABLE stock_out ADD COLUMN category TEXT NOT NULL DEFAULT 'شوي'")
                db.execSQL("ALTER TABLE stock_out ADD COLUMN paymentMethod TEXT NOT NULL DEFAULT 'CASH'")
                db.execSQL("ALTER TABLE debts ADD COLUMN kind TEXT NOT NULL DEFAULT 'CHARGE'")
                db.execSQL("ALTER TABLE debts ADD COLUMN linkedStockOutId INTEGER")

                // Preserve previously paid single-row debts as matching PAYMENT ledger entries
                db.execSQL(
                    """
                    INSERT INTO debts (type, personName, amount, reason, dateMillis, isPaid, paidDateMillis, kind, linkedStockOutId)
                    SELECT type, personName, amount, 'تسديد سابق: ' || reason,
                           COALESCE(paidDateMillis, dateMillis), 1, paidDateMillis, 'PAYMENT', NULL
                    FROM debts
                    WHERE isPaid = 1 AND kind = 'CHARGE'
                    """.trimIndent(),
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE stock_in ADD COLUMN extraFees REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE stock_out ADD COLUMN extraFees REAL NOT NULL DEFAULT 0.0")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS other_profits (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        dateMillis INTEGER NOT NULL,
                        source TEXT NOT NULL,
                        amount REAL NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        fun getInstance(context: Context): HisabatiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HisabatiDatabase::class.java,
                    "hisabati_warehouse.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigrationOnDowngrade()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
