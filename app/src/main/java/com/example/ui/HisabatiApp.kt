package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.YearMonthKey
import com.example.data.local.DebtTransactionKind
import com.example.data.local.DebtType
import com.example.data.local.PaymentMethod
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.HisabatiEditorSheet
import com.example.ui.screens.DebtsScreen
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.ProfitsScreen
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldOutlineSubtle
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianDeep
import com.example.ui.viewmodel.DebtTab
import com.example.ui.viewmodel.DeleteConfirmation
import com.example.ui.viewmodel.EditorSheet
import com.example.ui.viewmodel.HisabatiDestination
import com.example.ui.viewmodel.HisabatiViewModel
import com.example.ui.viewmodel.InventoryTab

private data class NavItemSpec(
    val destination: HisabatiDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val navItems = listOf(
    NavItemSpec(
        destination = HisabatiDestination.HOME,
        label = "الرئيسية",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home",
    ),
    NavItemSpec(
        destination = HisabatiDestination.INVENTORY,
        label = "المخزون",
        selectedIcon = Icons.Rounded.Inventory2,
        unselectedIcon = Icons.Outlined.Inventory2,
        testTag = "nav_inventory",
    ),
    NavItemSpec(
        destination = HisabatiDestination.DEBTS,
        label = "الديون",
        selectedIcon = Icons.Rounded.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet,
        testTag = "nav_debts",
    ),
    NavItemSpec(
        destination = HisabatiDestination.EXPENSES,
        label = "المصروفات",
        selectedIcon = Icons.Rounded.ReceiptLong,
        unselectedIcon = Icons.Outlined.ReceiptLong,
        testTag = "nav_expenses",
    ),
    NavItemSpec(
        destination = HisabatiDestination.PROFITS,
        label = "الأرباح",
        selectedIcon = Icons.Rounded.Assessment,
        unselectedIcon = Icons.Outlined.Assessment,
        testTag = "nav_profits",
    ),
)

@Composable
fun HisabatiApp(viewModel: HisabatiViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentDestination by rememberSaveable { mutableStateOf(HisabatiDestination.HOME) }
    var inventoryTab by rememberSaveable { mutableStateOf(InventoryTab.STOCK_IN) }
    var debtTab by rememberSaveable { mutableStateOf(DebtTab.FOR_ME) }

    var activeSheet by remember { mutableStateOf<EditorSheet?>(null) }
    var pendingDelete by remember { mutableStateOf<DeleteConfirmation?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.feedbackMessage.collect { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short,
            )
        }
    }

    BackHandler(enabled = currentDestination != HisabatiDestination.HOME) {
        currentDestination = HisabatiDestination.HOME
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        containerColor = CharcoalCard,
                        contentColor = BrightGold,
                        shape = RoundedCornerShape(16.dp),
                        actionContentColor = ChampagneGold,
                    ) {
                        Text(
                            text = data.visuals.message,
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    HisabatiBottomBar(
                        currentDestination = currentDestination,
                        onNavigate = { currentDestination = it },
                    )
                }
            },
            floatingActionButton = {
                when (currentDestination) {
                    HisabatiDestination.INVENTORY -> {
                        val isStockIn = inventoryTab == InventoryTab.STOCK_IN
                        ExtendedFloatingActionButton(
                            onClick = {
                                activeSheet = if (isStockIn) {
                                    EditorSheet.StockIn()
                                } else {
                                    EditorSheet.StockOut()
                                }
                            },
                            containerColor = ChampagneGold,
                            contentColor = ObsidianDeep,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.testTag("fab_add_inventory"),
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                )
                            },
                            text = {
                                Text(
                                    text = if (isStockIn) "إدخال فحم" else "إخراج فحم",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                        )
                    }

                    HisabatiDestination.DEBTS -> {
                        val defaultType = if (debtTab == DebtTab.FOR_ME) DebtType.FOR_ME else DebtType.ON_ME
                        ExtendedFloatingActionButton(
                            onClick = { activeSheet = EditorSheet.DebtCharge(defaultType = defaultType) },
                            containerColor = ChampagneGold,
                            contentColor = ObsidianDeep,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.testTag("fab_add_debt"),
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                )
                            },
                            text = {
                                Text(
                                    text = "إضافة دين",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                        )
                    }

                    HisabatiDestination.EXPENSES -> {
                        ExtendedFloatingActionButton(
                            onClick = { activeSheet = EditorSheet.Expense() },
                            containerColor = ChampagneGold,
                            contentColor = ObsidianDeep,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.testTag("fab_add_expense"),
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                )
                            },
                            text = {
                                Text(
                                    text = "إضافة مصروف",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                        )
                    }

                    HisabatiDestination.PROFITS -> {
                        ExtendedFloatingActionButton(
                            onClick = { activeSheet = EditorSheet.OtherProfit() },
                            containerColor = ChampagneGold,
                            contentColor = ObsidianDeep,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.testTag("fab_add_other_profit"),
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                )
                            },
                            text = {
                                Text(
                                    text = "إضافة ربح آخر",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                        )
                    }

                    else -> Unit
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    HisabatiNavRail(
                        currentDestination = currentDestination,
                        onNavigate = { currentDestination = it },
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    AnimatedContent(
                        targetState = currentDestination,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(200)) togetherWith
                                fadeOut(animationSpec = tween(150))
                        },
                        label = "screen_transition",
                    ) { destination ->
                        when (destination) {
                            HisabatiDestination.HOME -> HomeScreen(
                                state = uiState,
                                onQuickStockIn = { activeSheet = EditorSheet.StockIn() },
                                onQuickStockOut = { activeSheet = EditorSheet.StockOut() },
                                onQuickAddDebt = { activeSheet = EditorSheet.DebtCharge(defaultType = DebtType.FOR_ME) },
                                onQuickAddExpense = { activeSheet = EditorSheet.Expense() },
                                onQuickAddOtherProfit = { activeSheet = EditorSheet.OtherProfit() },
                                onNavigateInventory = { tab ->
                                    inventoryTab = tab
                                    currentDestination = HisabatiDestination.INVENTORY
                                },
                                onNavigateDebts = { tab ->
                                    debtTab = tab
                                    currentDestination = HisabatiDestination.DEBTS
                                },
                                onNavigateProfits = { currentDestination = HisabatiDestination.PROFITS },
                                onNavigateExpenses = { currentDestination = HisabatiDestination.EXPENSES },
                            )

                            HisabatiDestination.INVENTORY -> InventoryScreen(
                                state = uiState,
                                selectedTab = inventoryTab,
                                onSelectTab = { inventoryTab = it },
                                onAddStockIn = { activeSheet = EditorSheet.StockIn() },
                                onEditStockIn = { activeSheet = EditorSheet.StockIn(existing = it) },
                                onDeleteStockIn = { pendingDelete = DeleteConfirmation.StockIn(it) },
                                onAddStockOut = { activeSheet = EditorSheet.StockOut() },
                                onEditStockOut = { activeSheet = EditorSheet.StockOut(existing = it) },
                                onDeleteStockOut = { pendingDelete = DeleteConfirmation.StockOut(it) },
                            )

                            HisabatiDestination.DEBTS -> DebtsScreen(
                                state = uiState,
                                selectedTab = debtTab,
                                onSelectTab = { debtTab = it },
                                onAddNewDebt = { type ->
                                    activeSheet = EditorSheet.DebtCharge(defaultType = type)
                                },
                                onAddAmountToPerson = { person ->
                                    activeSheet = EditorSheet.DebtCharge(
                                        defaultType = person.type,
                                        lockedPersonName = person.displayName,
                                    )
                                },
                                onPayPerson = { person ->
                                    activeSheet = EditorSheet.DebtPayment(
                                        debtType = person.type,
                                        personName = person.displayName,
                                        currentRemaining = person.remainingBalance,
                                    )
                                },
                                onEditTransaction = { tx, remaining ->
                                    activeSheet = if (tx.kind == DebtTransactionKind.PAYMENT) {
                                        EditorSheet.DebtPayment(
                                            debtType = tx.type,
                                            personName = tx.personName,
                                            currentRemaining = remaining,
                                            existing = tx,
                                        )
                                    } else {
                                        EditorSheet.DebtCharge(
                                            existing = tx,
                                            defaultType = tx.type,
                                        )
                                    }
                                },
                                onDeleteTransaction = { tx ->
                                    pendingDelete = DeleteConfirmation.Debt(tx)
                                },
                            )

                            HisabatiDestination.EXPENSES -> ExpensesScreen(
                                state = uiState,
                                onAddExpense = { activeSheet = EditorSheet.Expense() },
                                onEditExpense = { activeSheet = EditorSheet.Expense(existing = it) },
                                onDeleteExpense = { pendingDelete = DeleteConfirmation.Expense(it) },
                            )

                            HisabatiDestination.PROFITS -> ProfitsScreen(
                                state = uiState,
                                onPrevMonth = { viewModel.selectPreviousMonth() },
                                onNextMonth = { viewModel.selectNextMonth() },
                                onResetCurrentMonth = { viewModel.selectMonth(YearMonthKey.current()) },
                                onAddOtherProfit = { activeSheet = EditorSheet.OtherProfit() },
                                onEditOtherProfit = { activeSheet = EditorSheet.OtherProfit(existing = it) },
                                onDeleteOtherProfit = { pendingDelete = DeleteConfirmation.OtherProfit(it) },
                            )
                        }
                    }
                }
            }
        }
    }

    activeSheet?.let { sheet ->
        HisabatiEditorSheet(
            sheet = sheet,
            categoryStocks = uiState.dashboard.categoryStocks,
            availableCategories = uiState.dashboard.allCategories,
            onDismiss = { activeSheet = null },
            onSaveStockIn = { entry ->
                viewModel.saveStockIn(entry)
                if (currentDestination == HisabatiDestination.INVENTORY) {
                    inventoryTab = InventoryTab.STOCK_IN
                }
            },
            onSaveStockOut = { entry ->
                viewModel.saveStockOut(entry)
                if (currentDestination == HisabatiDestination.INVENTORY) {
                    inventoryTab = InventoryTab.STOCK_OUT
                }
            },
            onSaveDebt = { entry ->
                viewModel.saveDebt(entry)
                if (currentDestination == HisabatiDestination.DEBTS) {
                    debtTab = if (entry.type == DebtType.FOR_ME) DebtTab.FOR_ME else DebtTab.ON_ME
                }
            },
            onSaveExpense = { entry -> viewModel.saveExpense(entry) },
            onSaveOtherProfit = { entry -> viewModel.saveOtherProfit(entry) },
        )
    }

    pendingDelete?.let { confirmation ->
        val (title, message) = when (confirmation) {
            is DeleteConfirmation.StockIn -> "حذف سجل إدخال الفحم" to
                "هل أنت متأكد من حذف شحنة المورد «${confirmation.entry.supplierName}»؟"
            is DeleteConfirmation.StockOut -> "حذف سجل إخراج الفحم" to
                if (confirmation.entry.paymentMethod == PaymentMethod.DEBT) {
                    "هل أنت متأكد من حذف عملية بيع «${confirmation.entry.customerName}»؟ سيتم حذف الدين المرتبط بها تلقائياً."
                } else {
                    "هل أنت متأكد من حذف عملية بيع الزبون «${confirmation.entry.customerName}»؟"
                }
            is DeleteConfirmation.Debt -> if (confirmation.entry.kind == DebtTransactionKind.PAYMENT) {
                "حذف الدفعة" to "هل أنت متأكد من حذف دفعة سداد «${confirmation.entry.personName}»؟"
            } else {
                "حذف عملية الدين" to "هل أنت متأكد من حذف مبلغ دين «${confirmation.entry.personName}»؟"
            }
            is DeleteConfirmation.Expense -> "حذف المصروف" to
                "هل أنت متأكد من حذف مصروف «${confirmation.entry.description}»؟"
            is DeleteConfirmation.OtherProfit -> "حذف الربح الآخر" to
                "هل أنت متأكد من حذف ربح «${confirmation.entry.source}»؟"
        }

        DeleteConfirmDialog(
            title = title,
            message = message,
            onConfirm = {
                when (confirmation) {
                    is DeleteConfirmation.StockIn -> viewModel.deleteStockIn(confirmation.entry)
                    is DeleteConfirmation.StockOut -> viewModel.deleteStockOut(confirmation.entry)
                    is DeleteConfirmation.Debt -> viewModel.deleteDebt(confirmation.entry)
                    is DeleteConfirmation.Expense -> viewModel.deleteExpense(confirmation.entry)
                    is DeleteConfirmation.OtherProfit -> viewModel.deleteOtherProfit(confirmation.entry)
                }
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun HisabatiBottomBar(
    currentDestination: HisabatiDestination,
    onNavigate: (HisabatiDestination) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(color = GoldOutlineSubtle, thickness = 1.dp)
        NavigationBar(
            containerColor = CharcoalSurface,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            navItems.forEach { item ->
                val selected = currentDestination == item.destination
                NavigationBarItem(
                    selected = selected,
                    onClick = { onNavigate(item.destination) },
                    modifier = Modifier.testTag(item.testTag),
                    icon = {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    label = {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrightGold,
                        selectedTextColor = BrightGold,
                        indicatorColor = GoldContainer,
                        unselectedIconColor = MutedSand,
                        unselectedTextColor = MutedSand,
                    ),
                )
            }
        }
    }
}

@Composable
private fun HisabatiNavRail(
    currentDestination: HisabatiDestination,
    onNavigate: (HisabatiDestination) -> Unit,
) {
    Surface(
        color = CharcoalSurface,
        border = BorderStroke(1.dp, GoldOutlineSubtle),
        modifier = Modifier.fillMaxHeight(),
    ) {
        NavigationRail(
            containerColor = CharcoalSurface,
            modifier = Modifier
                .fillMaxHeight()
                .padding(top = 12.dp),
        ) {
            navItems.forEach { item ->
                val selected = currentDestination == item.destination
                NavigationRailItem(
                    selected = selected,
                    onClick = { onNavigate(item.destination) },
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .testTag(item.testTag),
                    icon = {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                        )
                    },
                    label = {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                        )
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = BrightGold,
                        selectedTextColor = BrightGold,
                        indicatorColor = GoldContainer,
                        unselectedIconColor = MutedSand,
                        unselectedTextColor = MutedSand,
                    ),
                )
            }
        }
    }
}
