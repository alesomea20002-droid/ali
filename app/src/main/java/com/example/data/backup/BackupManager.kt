package com.example.data.backup

import android.content.Context
import com.example.data.local.DebtEntity
import com.example.data.local.DebtTransactionKind
import com.example.data.local.DebtType
import com.example.data.local.ExpenseEntity
import com.example.data.local.OtherProfitEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.StockInEntity
import com.example.data.local.StockOutEntity
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class RestoreMode {
    MERGE,
    REPLACE,
}

data class LastBackupInfo(
    val timestampMillis: Long,
    val recordCount: Int,
)

data class RestoreResult(
    val addedCount: Int,
    val skippedCount: Int,
    val mode: RestoreMode,
)

data class HisabatiBackupData(
    val version: Int = BackupManager.SCHEMA_VERSION,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val stockIn: List<StockInEntity> = emptyList(),
    val stockOut: List<StockOutEntity> = emptyList(),
    val debts: List<DebtEntity> = emptyList(),
    val expenses: List<ExpenseEntity> = emptyList(),
    val otherProfits: List<OtherProfitEntity> = emptyList(),
    val categories: List<String> = emptyList(),
) {
    val totalRecords: Int
        get() = stockIn.size + stockOut.size + debts.size + expenses.size + otherProfits.size
}

class BackupPrefs(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadLastBackup(): LastBackupInfo? {
        val timestamp = prefs.getLong(KEY_LAST_BACKUP_MILLIS, 0L)
        if (timestamp <= 0L) return null
        val count = prefs.getInt(KEY_LAST_BACKUP_COUNT, 0)
        return LastBackupInfo(timestampMillis = timestamp, recordCount = count)
    }

    fun saveLastBackup(timestampMillis: Long, recordCount: Int) {
        prefs.edit()
            .putLong(KEY_LAST_BACKUP_MILLIS, timestampMillis)
            .putInt(KEY_LAST_BACKUP_COUNT, recordCount)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "hisabati_backup_prefs"
        private const val KEY_LAST_BACKUP_MILLIS = "last_backup_millis"
        private const val KEY_LAST_BACKUP_COUNT = "last_backup_count"
    }
}

object BackupManager {
    const val APP_IDENTIFIER = "hisabati"
    const val SCHEMA_VERSION = 1

    fun defaultFileName(nowMillis: Long = System.currentTimeMillis()): String {
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))
        return "hisabati-backup-$dateStr.json"
    }

    fun formatBackupTimestamp(millis: Long): String {
        return SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(millis))
    }

    fun serialize(backup: HisabatiBackupData): String {
        val root = JSONObject().apply {
            put("app", APP_IDENTIFIER)
            put("version", SCHEMA_VERSION)
            put("exportedAtMillis", backup.exportedAtMillis)
            put("recordCount", backup.totalRecords)
            put(
                "data",
                JSONObject().apply {
                    put("stockIn", serializeStockIn(backup.stockIn))
                    put("stockOut", serializeStockOut(backup.stockOut))
                    put("debts", serializeDebts(backup.debts))
                    put("expenses", serializeExpenses(backup.expenses))
                    put("otherProfits", serializeOtherProfits(backup.otherProfits))
                    if (backup.categories.isNotEmpty()) {
                        put(
                            "categories",
                            JSONArray().apply { backup.categories.forEach { put(it) } },
                        )
                    }
                },
            )
        }
        return root.toString(2)
    }

    fun parseAndValidate(rawJson: String): Result<HisabatiBackupData> {
        val trimmed = rawJson.trim().removePrefix("\uFEFF")
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("الملف المختار فارغ."))
        }

        return try {
            val root = JSONObject(trimmed)
            val appTag = root.optString("app", "")
            if (appTag != APP_IDENTIFIER) {
                return Result.failure(
                    IllegalArgumentException("هذا الملف ليس نسخة احتياطية صالحة لتطبيق حساباتي."),
                )
            }

            val version = root.optInt("version", -1)
            if (version != SCHEMA_VERSION) {
                return Result.failure(
                    IllegalArgumentException("إصدار ملف النسخة الاحتياطية غير مدعوم ($version)."),
                )
            }

            val exportedAtMillis = root.optLong("exportedAtMillis", 0L)
            val dataObj = root.optJSONObject("data")
                ?: return Result.failure(
                    IllegalArgumentException("بنية ملف النسخة الاحتياطية غير مكتملة (بيانات مفقودة)."),
                )

            val stockIn = parseStockIn(dataObj.optJSONArray("stockIn"))
            val stockOut = parseStockOut(dataObj.optJSONArray("stockOut"))
            val debts = parseDebts(dataObj.optJSONArray("debts"))
            val expenses = parseExpenses(dataObj.optJSONArray("expenses"))
            val otherProfits = parseOtherProfits(dataObj.optJSONArray("otherProfits"))
            val categories = parseCategories(dataObj.optJSONArray("categories"))

            Result.success(
                HisabatiBackupData(
                    version = version,
                    exportedAtMillis = if (exportedAtMillis > 0L) exportedAtMillis else System.currentTimeMillis(),
                    stockIn = stockIn,
                    stockOut = stockOut,
                    debts = debts,
                    expenses = expenses,
                    otherProfits = otherProfits,
                    categories = categories,
                ),
            )
        } catch (_: JSONException) {
            Result.failure(IllegalArgumentException("تعذر قراءة الملف: تأكد من أنه ملف JSON صالح."))
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        }
    }

    private fun serializeStockIn(items: List<StockInEntity>): JSONArray {
        return JSONArray().apply {
            items.forEach { item ->
                put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("dateMillis", item.dateMillis)
                        put("quantityKg", item.quantityKg)
                        put("pricePerKg", item.pricePerKg)
                        put("supplierName", item.supplierName)
                        put("notes", item.notes)
                        put("category", item.category)
                        put("extraFees", item.extraFees)
                    },
                )
            }
        }
    }

    private fun serializeStockOut(items: List<StockOutEntity>): JSONArray {
        return JSONArray().apply {
            items.forEach { item ->
                put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("dateMillis", item.dateMillis)
                        put("quantityKg", item.quantityKg)
                        put("salePricePerKg", item.salePricePerKg)
                        put("customerName", item.customerName)
                        put("notes", item.notes)
                        put("category", item.category)
                        put("paymentMethod", item.paymentMethod)
                        put("extraFees", item.extraFees)
                    },
                )
            }
        }
    }

    private fun serializeDebts(items: List<DebtEntity>): JSONArray {
        return JSONArray().apply {
            items.forEach { item ->
                put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("type", item.type)
                        put("personName", item.personName)
                        put("amount", item.amount)
                        put("reason", item.reason)
                        put("dateMillis", item.dateMillis)
                        put("isPaid", item.isPaid)
                        if (item.paidDateMillis != null) {
                            put("paidDateMillis", item.paidDateMillis)
                        } else {
                            put("paidDateMillis", JSONObject.NULL)
                        }
                        put("kind", item.kind)
                        if (item.linkedStockOutId != null) {
                            put("linkedStockOutId", item.linkedStockOutId)
                        } else {
                            put("linkedStockOutId", JSONObject.NULL)
                        }
                    },
                )
            }
        }
    }

    private fun serializeExpenses(items: List<ExpenseEntity>): JSONArray {
        return JSONArray().apply {
            items.forEach { item ->
                put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("dateMillis", item.dateMillis)
                        put("description", item.description)
                        put("amount", item.amount)
                    },
                )
            }
        }
    }

    private fun serializeOtherProfits(items: List<OtherProfitEntity>): JSONArray {
        return JSONArray().apply {
            items.forEach { item ->
                put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("dateMillis", item.dateMillis)
                        put("source", item.source)
                        put("amount", item.amount)
                    },
                )
            }
        }
    }

    private fun requireFiniteNonNegative(obj: JSONObject, key: String, defaultZero: Boolean = false): Double {
        if (defaultZero && (!obj.has(key) || obj.isNull(key))) return 0.0
        val value = obj.getDouble(key)
        if (!value.isFinite() || value < 0.0) {
            throw IllegalArgumentException("يوجد رقم غير صالح في الحقل ($key).")
        }
        return value
    }

    private fun parseStockIn(array: JSONArray?): List<StockInEntity> {
        if (array == null) return emptyList()
        return buildList(array.length()) {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    StockInEntity(
                        id = obj.optLong("id", 0L),
                        dateMillis = obj.getLong("dateMillis"),
                        quantityKg = requireFiniteNonNegative(obj, "quantityKg"),
                        pricePerKg = requireFiniteNonNegative(obj, "pricePerKg"),
                        supplierName = obj.optString("supplierName", "").trim(),
                        notes = obj.optString("notes", ""),
                        category = obj.optString("category", "شوي").trim().ifEmpty { "شوي" },
                        extraFees = requireFiniteNonNegative(obj, "extraFees", defaultZero = true),
                    ),
                )
            }
        }
    }

    private fun parseStockOut(array: JSONArray?): List<StockOutEntity> {
        if (array == null) return emptyList()
        return buildList(array.length()) {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val method = obj.optString("paymentMethod", PaymentMethod.CASH)
                if (method != PaymentMethod.CASH && method != PaymentMethod.DEBT) {
                    throw IllegalArgumentException("طريقة دفع غير صالحة في سجل إخراج الفحم.")
                }
                add(
                    StockOutEntity(
                        id = obj.optLong("id", 0L),
                        dateMillis = obj.getLong("dateMillis"),
                        quantityKg = requireFiniteNonNegative(obj, "quantityKg"),
                        salePricePerKg = requireFiniteNonNegative(obj, "salePricePerKg"),
                        customerName = obj.optString("customerName", "").trim(),
                        notes = obj.optString("notes", ""),
                        category = obj.optString("category", "شوي").trim().ifEmpty { "شوي" },
                        paymentMethod = method,
                        extraFees = requireFiniteNonNegative(obj, "extraFees", defaultZero = true),
                    ),
                )
            }
        }
    }

    private fun parseDebts(array: JSONArray?): List<DebtEntity> {
        if (array == null) return emptyList()
        return buildList(array.length()) {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val type = obj.getString("type")
                if (type != DebtType.FOR_ME && type != DebtType.ON_ME) {
                    throw IllegalArgumentException("نوع دين غير صالح في النسخة الاحتياطية.")
                }
                val kind = obj.optString("kind", DebtTransactionKind.CHARGE)
                if (kind != DebtTransactionKind.CHARGE && kind != DebtTransactionKind.PAYMENT) {
                    throw IllegalArgumentException("نوع عملية دين غير صالح في النسخة الاحتياطية.")
                }
                val paidDateMillis = if (obj.has("paidDateMillis") && !obj.isNull("paidDateMillis")) {
                    obj.getLong("paidDateMillis")
                } else {
                    null
                }
                val linkedStockOutId = if (obj.has("linkedStockOutId") && !obj.isNull("linkedStockOutId")) {
                    obj.getLong("linkedStockOutId")
                } else {
                    null
                }
                add(
                    DebtEntity(
                        id = obj.optLong("id", 0L),
                        type = type,
                        personName = obj.optString("personName", "").trim(),
                        amount = requireFiniteNonNegative(obj, "amount"),
                        reason = obj.optString("reason", "").trim(),
                        dateMillis = obj.getLong("dateMillis"),
                        isPaid = obj.optBoolean("isPaid", false),
                        paidDateMillis = paidDateMillis,
                        kind = kind,
                        linkedStockOutId = linkedStockOutId,
                    ),
                )
            }
        }
    }

    private fun parseExpenses(array: JSONArray?): List<ExpenseEntity> {
        if (array == null) return emptyList()
        return buildList(array.length()) {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    ExpenseEntity(
                        id = obj.optLong("id", 0L),
                        dateMillis = obj.getLong("dateMillis"),
                        description = obj.optString("description", "").trim(),
                        amount = requireFiniteNonNegative(obj, "amount"),
                    ),
                )
            }
        }
    }

    private fun parseOtherProfits(array: JSONArray?): List<OtherProfitEntity> {
        if (array == null) return emptyList()
        return buildList(array.length()) {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    OtherProfitEntity(
                        id = obj.optLong("id", 0L),
                        dateMillis = obj.getLong("dateMillis"),
                        source = obj.optString("source", "").trim(),
                        amount = requireFiniteNonNegative(obj, "amount"),
                    ),
                )
            }
        }
    }

    private fun parseCategories(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        return buildList(array.length()) {
            for (i in 0 until array.length()) {
                val name = array.optString(i, "").trim()
                if (name.isNotEmpty()) add(name)
            }
        }
    }
}
