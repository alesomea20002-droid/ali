package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupManager
import com.example.data.backup.HisabatiBackupData
import com.example.data.backup.RestoreMode
import com.example.data.local.CategoryPrefs
import com.example.data.local.DebtEntity
import com.example.data.local.DebtTransactionKind
import com.example.data.local.DebtType
import com.example.data.local.ExpenseEntity
import com.example.data.local.HisabatiDatabase
import com.example.data.local.OtherProfitEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.StockInEntity
import com.example.data.local.StockOutEntity
import com.example.data.repository.HisabatiRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BackupManagerTest {

    private lateinit var database: HisabatiDatabase
    private lateinit var repository: HisabatiRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, HisabatiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = HisabatiRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun defaultFileNameMatchesExpectedDateFormat() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 29, 10, 0, 0)
        }
        assertEquals("hisabati-backup-2026-12-29.json", BackupManager.defaultFileName(cal.timeInMillis))
    }

    @Test
    fun roundTripSerializeAndValidatePreservesAllTables() {
        val original = HisabatiBackupData(
            version = 1,
            exportedAtMillis = 1798548000000L,
            stockIn = listOf(
                StockInEntity(
                    id = 5, dateMillis = 1798500000000L, quantityKg = 100.0, pricePerKg = 4.5,
                    supplierName = "أبو أحمد", notes = "ممتاز", category = "أرجيلي", extraFees = 25.0,
                ),
            ),
            stockOut = listOf(
                StockOutEntity(
                    id = 12, dateMillis = 1798510000000L, quantityKg = 40.0, salePricePerKg = 9.0,
                    customerName = "خالد", notes = "توصيل", category = "أرجيلي",
                    paymentMethod = PaymentMethod.DEBT, extraFees = 15.0,
                ),
            ),
            debts = listOf(
                DebtEntity(
                    id = 7, type = DebtType.FOR_ME, personName = "خالد", amount = 360.0,
                    reason = "بيع فحم (أرجيلي) - 40 كغ", dateMillis = 1798510000000L,
                    kind = DebtTransactionKind.CHARGE, linkedStockOutId = 12L,
                ),
            ),
            expenses = listOf(
                ExpenseEntity(id = 3, dateMillis = 1798520000000L, description = "إيجار", amount = 120.0),
            ),
            otherProfits = listOf(
                OtherProfitEntity(id = 9, dateMillis = 1798530000000L, source = "تجارة التوابل", amount = 250.0),
            ),
        )

        val json = BackupManager.serialize(original)
        val parsed = BackupManager.parseAndValidate(json)
        assertTrue(parsed.isSuccess)
        val restored = parsed.getOrThrow()
        assertEquals(5, restored.totalRecords)
        assertEquals("أرجيلي", restored.stockIn.single().category)
        assertEquals(25.0, restored.stockIn.single().extraFees, 0.001)
        assertEquals(12L, restored.debts.single().linkedStockOutId)
        assertEquals("تجارة التوابل", restored.otherProfits.single().source)
        assertEquals(250.0, restored.otherProfits.single().amount, 0.001)
    }

    @Test
    fun rejectsForeignOrInvalidBackupFiles() {
        assertTrue(BackupManager.parseAndValidate("").isFailure)
        assertTrue(BackupManager.parseAndValidate("{not json").isFailure)
        assertTrue(BackupManager.parseAndValidate("""{"app":"other","version":1,"data":{}}""").isFailure)
        assertTrue(BackupManager.parseAndValidate("""{"app":"hisabati","version":99,"data":{}}""").isFailure)
        assertTrue(
            BackupManager.parseAndValidate(
                """{"app":"hisabati","version":1,"data":{"expenses":[{"dateMillis":1,"description":"x","amount":-5}]}}""",
            ).isFailure,
        )
    }

    @Test
    fun mergeSkipsDuplicatesAndReplaceRebuildsLinkedDebts() = runBlocking {
        // Seed initial data
        repository.saveStockIn(
            StockInEntity(dateMillis = 1000L, quantityKg = 50.0, pricePerKg = 4.0, supplierName = "المورد أ", category = "شوي"),
        )
        repository.saveStockOut(
            StockOutEntity(
                dateMillis = 2000L, quantityKg = 10.0, salePricePerKg = 10.0,
                customerName = "زبون ١", category = "شوي", paymentMethod = PaymentMethod.DEBT,
            ),
        )
        repository.saveExpense(ExpenseEntity(dateMillis = 3000L, description = "كهرباء", amount = 40.0))

        val firstSnapshot = repository.exportBackupSnapshot(5000L)
        assertEquals(4, firstSnapshot.totalRecords) // stockIn + stockOut + auto debt + expense

        // Merging identical backup must add 0 and skip 4
        val mergeSame = repository.restoreBackup(firstSnapshot, RestoreMode.MERGE)
        assertEquals(0, mergeSame.addedCount)
        assertEquals(4, mergeSame.skippedCount)

        // Merging backup with 1 new otherProfit adds only that 1 record
        val extended = firstSnapshot.copy(
            otherProfits = listOf(
                OtherProfitEntity(id = 1, dateMillis = 4000L, source = "عطور", amount = 300.0),
            ),
        )
        val mergeNew = repository.restoreBackup(extended, RestoreMode.MERGE)
        assertEquals(1, mergeNew.addedCount)
        assertEquals(4, mergeNew.skippedCount)

        // Replace mode rebuilds all rows and preserves linkedStockOutId mapping
        val replaceResult = repository.restoreBackup(firstSnapshot, RestoreMode.REPLACE)
        assertEquals(4, replaceResult.addedCount)
        val afterReplace = repository.exportBackupSnapshot(6000L)
        assertEquals(4, afterReplace.totalRecords)
        val saleId = afterReplace.stockOut.single().id
        val linkedDebt = afterReplace.debts.single()
        assertNotNull(linkedDebt.linkedStockOutId)
        assertEquals(saleId, linkedDebt.linkedStockOutId)
    }

    @Test
    fun renameCategoryUpdatesInventoryDebtsAndPresetPrefs() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val categoryPrefs = CategoryPrefs(context)
        categoryPrefs.savePresets(listOf("أرجيلي", "شوي", "كسر"))

        repository.saveStockIn(
            StockInEntity(dateMillis = 1000L, quantityKg = 30.0, pricePerKg = 5.0, supplierName = "مورد", category = "أرجيلي"),
        )
        repository.saveStockOut(
            StockOutEntity(
                dateMillis = 2000L, quantityKg = 10.0, salePricePerKg = 12.0,
                customerName = "سامي", category = "أرجيلي", paymentMethod = PaymentMethod.DEBT,
            ),
        )

        val updatedPresets = categoryPrefs.renamePreset("أرجيلي", "أرجيلة")
        assertEquals(listOf("أرجيلة", "شوي", "كسر"), updatedPresets)
        assertEquals(listOf("أرجيلة", "شوي", "كسر"), categoryPrefs.loadPresets())

        val changedRows = repository.renameCategory("أرجيلي", "أرجيلة")
        assertEquals(3, changedRows) // stock_in + stock_out + linked debt reason

        val snapshot = repository.exportBackupSnapshot(3000L, updatedPresets)
        assertEquals("أرجيلة", snapshot.stockIn.single().category)
        assertEquals("أرجيلة", snapshot.stockOut.single().category)
        assertTrue(snapshot.debts.single().reason.contains("(أرجيلة)"))
    }
}
