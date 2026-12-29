package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.YearMonthKey
import com.example.data.backup.BackupManager
import com.example.data.backup.BackupPrefs
import com.example.data.backup.HisabatiBackupData
import com.example.data.backup.LastBackupInfo
import com.example.data.backup.RestoreMode
import com.example.data.local.CategoryPrefs
import com.example.data.local.DebtEntity
import com.example.data.local.DebtTransactionKind
import com.example.data.local.DebtType
import com.example.data.local.DefaultCategories
import com.example.data.local.ExpenseEntity
import com.example.data.local.OtherProfitEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.StockInEntity
import com.example.data.local.StockOutEntity
import com.example.data.repository.HisabatiRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class HisabatiViewModel(
    private val repository: HisabatiRepository,
    private val backupPrefs: BackupPrefs? = null,
    private val categoryPrefs: CategoryPrefs? = null,
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(YearMonthKey.current())
    val selectedMonth: StateFlow<YearMonthKey> = _selectedMonth.asStateFlow()

    private val _feedbackMessage = MutableSharedFlow<String>()
    val feedbackMessage: SharedFlow<String> = _feedbackMessage.asSharedFlow()

    private val _lastBackupInfo = MutableStateFlow<LastBackupInfo?>(backupPrefs?.loadLastBackup())
    private val _isBackupBusy = MutableStateFlow(false)
    private val _presetCategories = MutableStateFlow(categoryPrefs?.loadPresets() ?: DefaultCategories.preset)

    private val _pendingRestore = MutableStateFlow<HisabatiBackupData?>(null)
    val pendingRestore: StateFlow<HisabatiBackupData?> = _pendingRestore.asStateFlow()

    private data class LedgerCore(
        val stockIn: List<StockInEntity>,
        val stockOut: List<StockOutEntity>,
        val debts: List<DebtEntity>,
        val expenses: List<ExpenseEntity>,
        val otherProfits: List<OtherProfitEntity>,
    )

    private data class UiMeta(
        val lastBackupInfo: LastBackupInfo?,
        val isBusy: Boolean,
        val presetCategories: List<String>,
    )

    private val ledgerCoreFlow = combine(
        repository.allStockIn,
        repository.allStockOut,
        repository.allDebts,
        repository.allExpenses,
        repository.allOtherProfits,
    ) { stockIn, stockOut, debts, expenses, otherProfits ->
        LedgerCore(
            stockIn = stockIn,
            stockOut = stockOut,
            debts = debts,
            expenses = expenses,
            otherProfits = otherProfits,
        )
    }

    private val uiMetaFlow = combine(
        _lastBackupInfo,
        _isBackupBusy,
        _presetCategories,
    ) { lastInfo, busy, presets ->
        UiMeta(
            lastBackupInfo = lastInfo,
            isBusy = busy,
            presetCategories = presets,
        )
    }

    val uiState: StateFlow<HisabatiUiState> = combine(
        ledgerCoreFlow,
        _selectedMonth,
        uiMetaFlow,
    ) { core, month, meta ->
        val personsForMe = ProfitCalculator.groupDebtsByPerson(core.debts, DebtType.FOR_ME)
        val personsOnMe = ProfitCalculator.groupDebtsByPerson(core.debts, DebtType.ON_ME)
        val dashboard = ProfitCalculator.calculateDashboard(
            stockInList = core.stockIn,
            stockOutList = core.stockOut,
            debtsList = core.debts,
            expensesList = core.expenses,
            otherProfitsList = core.otherProfits,
            currentMonth = YearMonthKey.current(),
            presetCategories = meta.presetCategories,
        )
        val monthlyProfit = ProfitCalculator.calculateMonthlyProfit(
            month = month,
            stockInList = core.stockIn,
            stockOutList = core.stockOut,
            expensesList = core.expenses,
            otherProfitsList = core.otherProfits,
        )
        val saleProfits = core.stockOut.associate { sale ->
            sale.id to ProfitCalculator.calculateSaleBatchProfit(
                sale = sale,
                stockInList = core.stockIn,
                upToMillis = null,
            )
        }
        val totalRecords = core.stockIn.size +
            core.stockOut.size +
            core.debts.size +
            core.expenses.size +
            core.otherProfits.size

        HisabatiUiState(
            stockInList = core.stockIn,
            stockOutList = core.stockOut,
            personsForMe = personsForMe,
            personsOnMe = personsOnMe,
            expensesList = core.expenses,
            otherProfitsList = core.otherProfits,
            selectedMonth = month,
            dashboard = dashboard,
            monthlyProfit = monthlyProfit,
            saleProfits = saleProfits,
            totalRecordCount = totalRecords,
            lastBackupInfo = meta.lastBackupInfo,
            isBackupBusy = meta.isBusy,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HisabatiUiState(lastBackupInfo = backupPrefs?.loadLastBackup()),
    )

    fun selectPreviousMonth() {
        _selectedMonth.value = _selectedMonth.value.previous()
    }

    fun selectNextMonth() {
        _selectedMonth.value = _selectedMonth.value.next()
    }

    fun selectMonth(month: YearMonthKey) {
        _selectedMonth.value = month
    }

    fun renameCategory(oldName: String, newName: String) {
        val cleanOld = oldName.trim()
        val cleanNew = newName.trim()
        if (cleanNew.isEmpty()) return
        if (cleanOld == cleanNew) return

        val oldKey = cleanOld.normKey()
        val newKey = cleanNew.normKey()
        val existingOther = uiState.value.dashboard.allCategories.any {
            val k = it.normKey()
            k == newKey && k != oldKey
        }
        if (existingOther) {
            viewModelScope.launch {
                _feedbackMessage.emit("يوجد صنف آخر باسم «$cleanNew» بالفعل")
            }
            return
        }

        viewModelScope.launch {
            val updatedPresets = categoryPrefs?.renamePreset(cleanOld, cleanNew)
                ?: _presetCategories.value.map { if (it.normKey() == oldKey) cleanNew else it }
            _presetCategories.value = updatedPresets
            repository.renameCategory(cleanOld, cleanNew)
            _feedbackMessage.emit("تم تعديل اسم الصنف إلى «$cleanNew»")
        }
    }

    fun saveStockIn(entry: StockInEntity) {
        viewModelScope.launch {
            repository.saveStockIn(entry)
            _feedbackMessage.emit(
                if (entry.id == 0L) "تم حفظ إدخال فحم (${entry.category}) بنجاح"
                else "تم تحديث سجل إدخال الفحم",
            )
        }
    }

    fun deleteStockIn(entry: StockInEntity) {
        viewModelScope.launch {
            repository.deleteStockIn(entry)
            _feedbackMessage.emit("تم حذف سجل إدخال الفحم")
        }
    }

    fun saveStockOut(entry: StockOutEntity) {
        viewModelScope.launch {
            repository.saveStockOut(entry)
            val msg = when {
                entry.id == 0L && entry.paymentMethod == PaymentMethod.DEBT ->
                    "تم البيع وتسجيل المبلغ تلقائياً في ديون لي على «${entry.customerName}»"
                entry.id == 0L -> "تم حفظ بيع الفحم (${entry.category}) بنجاح"
                entry.paymentMethod == PaymentMethod.DEBT -> "تم تحديث عملية البيع وسجل الدين المرتبط"
                else -> "تم تحديث سجل إخراج الفحم"
            }
            _feedbackMessage.emit(msg)
        }
    }

    fun deleteStockOut(entry: StockOutEntity) {
        viewModelScope.launch {
            repository.deleteStockOut(entry)
            val msg = if (entry.paymentMethod == PaymentMethod.DEBT) {
                "تم حذف عملية البيع وسجل الدين المرتبط بها"
            } else {
                "تم حذف سجل إخراج الفحم"
            }
            _feedbackMessage.emit(msg)
        }
    }

    fun saveDebt(entry: DebtEntity) {
        viewModelScope.launch {
            repository.saveDebt(entry)
            val msg = when {
                entry.kind == DebtTransactionKind.PAYMENT && entry.id == 0L -> "تم تسجيل الدفعة بنجاح"
                entry.kind == DebtTransactionKind.PAYMENT -> "تم تحديث الدفعة بنجاح"
                entry.id == 0L -> "تم إضافة المبلغ بنجاح"
                else -> "تم تحديث عملية الدين بنجاح"
            }
            _feedbackMessage.emit(msg)
        }
    }

    fun deleteDebt(entry: DebtEntity) {
        viewModelScope.launch {
            repository.deleteDebt(entry)
            val msg = if (entry.kind == DebtTransactionKind.PAYMENT) "تم حذف الدفعة" else "تم حذف عملية الدين"
            _feedbackMessage.emit(msg)
        }
    }

    fun saveExpense(entry: ExpenseEntity) {
        viewModelScope.launch {
            repository.saveExpense(entry)
            _feedbackMessage.emit(if (entry.id == 0L) "تم حفظ المصروف بنجاح" else "تم تحديث المصروف")
        }
    }

    fun deleteExpense(entry: ExpenseEntity) {
        viewModelScope.launch {
            repository.deleteExpense(entry)
            _feedbackMessage.emit("تم حذف المصروف")
        }
    }

    fun saveOtherProfit(entry: OtherProfitEntity) {
        viewModelScope.launch {
            repository.saveOtherProfit(entry)
            _feedbackMessage.emit(
                if (entry.id == 0L) "تم حفظ الربح الآخر بنجاح" else "تم تحديث الربح الآخر",
            )
        }
    }

    fun deleteOtherProfit(entry: OtherProfitEntity) {
        viewModelScope.launch {
            repository.deleteOtherProfit(entry)
            _feedbackMessage.emit("تم حذف سجل الربح الآخر")
        }
    }

    fun prepareBackupExport(onReady: (fileName: String, json: String, recordCount: Int) -> Unit) {
        if (_isBackupBusy.value) return
        viewModelScope.launch {
            _isBackupBusy.value = true
            try {
                val nowMillis = System.currentTimeMillis()
                val snapshot = repository.exportBackupSnapshot(
                    nowMillis = nowMillis,
                    presetCategories = _presetCategories.value,
                )
                val json = withContext(Dispatchers.Default) { BackupManager.serialize(snapshot) }
                val fileName = BackupManager.defaultFileName(nowMillis)
                onReady(fileName, json, snapshot.totalRecords)
            } catch (_: Exception) {
                _feedbackMessage.emit("تعذر تجهيز النسخة الاحتياطية")
            } finally {
                _isBackupBusy.value = false
            }
        }
    }

    fun markBackupSaved(recordCount: Int) {
        val nowMillis = System.currentTimeMillis()
        backupPrefs?.saveLastBackup(nowMillis, recordCount)
        _lastBackupInfo.value = LastBackupInfo(timestampMillis = nowMillis, recordCount = recordCount)
        viewModelScope.launch {
            _feedbackMessage.emit("تم حفظ النسخة الاحتياطية بنجاح ($recordCount سجل)")
        }
    }

    fun notifyBackupMessage(message: String) {
        viewModelScope.launch {
            _feedbackMessage.emit(message)
        }
    }

    fun parseBackupForRestore(rawJson: String) {
        if (_isBackupBusy.value) return
        viewModelScope.launch {
            _isBackupBusy.value = true
            try {
                val result = withContext(Dispatchers.Default) {
                    BackupManager.parseAndValidate(rawJson)
                }
                result.fold(
                    onSuccess = { data ->
                        _pendingRestore.value = data
                    },
                    onFailure = { error ->
                        _feedbackMessage.emit(error.message ?: "ملف النسخة الاحتياطية غير صالح")
                    },
                )
            } finally {
                _isBackupBusy.value = false
            }
        }
    }

    fun cancelRestore() {
        _pendingRestore.value = null
    }

    fun confirmRestore(mode: RestoreMode) {
        val backup = _pendingRestore.value ?: return
        _pendingRestore.value = null
        viewModelScope.launch {
            _isBackupBusy.value = true
            try {
                val result = repository.restoreBackup(backup, mode)
                if (mode == RestoreMode.REPLACE && backup.categories.isNotEmpty()) {
                    categoryPrefs?.savePresets(backup.categories)
                    _presetCategories.value = backup.categories
                }
                val message = when (result.mode) {
                    RestoreMode.REPLACE -> "تم استبدال البيانات بنجاح (${result.addedCount} سجل)"
                    RestoreMode.MERGE -> {
                        if (result.skippedCount > 0) {
                            "تم الدمج: أُضيف ${result.addedCount} سجل وتم تخطي ${result.skippedCount} مكرر"
                        } else {
                            "تم دمج البيانات بنجاح (${result.addedCount} سجل جديد)"
                        }
                    }
                }
                _feedbackMessage.emit(message)
            } catch (_: Exception) {
                _feedbackMessage.emit("تعذرت استعادة النسخة الاحتياطية، لم تتغير بياناتك الحالية")
            } finally {
                _isBackupBusy.value = false
            }
        }
    }

    private fun String.normKey(): String =
        trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)
}

class HisabatiViewModelFactory(
    private val repository: HisabatiRepository,
    private val backupPrefs: BackupPrefs? = null,
    private val categoryPrefs: CategoryPrefs? = null,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HisabatiViewModel::class.java)) {
            return HisabatiViewModel(repository, backupPrefs, categoryPrefs) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
