package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.YearMonthKey
import com.example.data.local.DebtEntity
import com.example.data.local.DebtTransactionKind
import com.example.data.local.DebtType
import com.example.data.local.ExpenseEntity
import com.example.data.local.OtherProfitEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.StockInEntity
import com.example.data.local.StockOutEntity
import com.example.data.repository.HisabatiRepository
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

class HisabatiViewModel(
    private val repository: HisabatiRepository,
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(YearMonthKey.current())
    val selectedMonth: StateFlow<YearMonthKey> = _selectedMonth.asStateFlow()

    private val _feedbackMessage = MutableSharedFlow<String>()
    val feedbackMessage: SharedFlow<String> = _feedbackMessage.asSharedFlow()

    private data class LedgerCore(
        val stockIn: List<StockInEntity>,
        val stockOut: List<StockOutEntity>,
        val debts: List<DebtEntity>,
        val expenses: List<ExpenseEntity>,
        val otherProfits: List<OtherProfitEntity>,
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

    val uiState: StateFlow<HisabatiUiState> = combine(
        ledgerCoreFlow,
        _selectedMonth,
    ) { core, month ->
        val personsForMe = ProfitCalculator.groupDebtsByPerson(core.debts, DebtType.FOR_ME)
        val personsOnMe = ProfitCalculator.groupDebtsByPerson(core.debts, DebtType.ON_ME)
        val dashboard = ProfitCalculator.calculateDashboard(
            stockInList = core.stockIn,
            stockOutList = core.stockOut,
            debtsList = core.debts,
            expensesList = core.expenses,
            otherProfitsList = core.otherProfits,
            currentMonth = YearMonthKey.current(),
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
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HisabatiUiState(),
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
}

class HisabatiViewModelFactory(
    private val repository: HisabatiRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HisabatiViewModel::class.java)) {
            return HisabatiViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
