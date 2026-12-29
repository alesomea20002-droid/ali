package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FormatUtils
import com.example.data.local.DebtEntity
import com.example.data.local.DebtTransactionKind
import com.example.data.local.DebtType
import com.example.ui.components.LuxuryEmptyState
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldOutline
import com.example.ui.theme.GoldOutlineSubtle
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.WarmIvory
import com.example.ui.viewmodel.DebtTab
import com.example.ui.viewmodel.HisabatiUiState
import com.example.ui.viewmodel.PersonDebtSummary
import java.util.Locale

@Composable
fun DebtsScreen(
    state: HisabatiUiState,
    selectedTab: DebtTab,
    onSelectTab: (DebtTab) -> Unit,
    onAddNewDebt: (String) -> Unit,
    onAddAmountToPerson: (PersonDebtSummary) -> Unit,
    onPayPerson: (PersonDebtSummary) -> Unit,
    onEditTransaction: (DebtEntity, Double) -> Unit,
    onDeleteTransaction: (DebtEntity) -> Unit,
    initialSelectedPersonKey: String? = null,
    onInitialPersonConsumed: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedPersonKey by rememberSaveable { mutableStateOf<String?>(null) }

    val activePersons = if (selectedTab == DebtTab.FOR_ME) state.personsForMe else state.personsOnMe
    val activeType = if (selectedTab == DebtTab.FOR_ME) DebtType.FOR_ME else DebtType.ON_ME
    val accentColor = if (selectedTab == DebtTab.FOR_ME) EmeraldAccent else CrimsonAccent
    val activeContainer = if (selectedTab == DebtTab.FOR_ME) EmeraldContainer else CrimsonContainer

    // Open a specific person's full history when navigated from another screen (e.g., category detail)
    LaunchedEffect(initialSelectedPersonKey, activePersons) {
        val target = initialSelectedPersonKey
        if (target != null && activePersons.any { it.personKey == target }) {
            selectedPersonKey = target
            onInitialPersonConsumed()
        }
    }

    // Reset open detail view if tab changes externally
    LaunchedEffect(selectedTab) {
        if (selectedPersonKey != null && initialSelectedPersonKey == null && activePersons.none { it.personKey == selectedPersonKey }) {
            selectedPersonKey = null
        }
    }

    val selectedPerson = remember(selectedPersonKey, activePersons) {
        selectedPersonKey?.let { key -> activePersons.find { it.personKey == key } }
    }

    LaunchedEffect(selectedPersonKey, selectedPerson, initialSelectedPersonKey) {
        if (selectedPersonKey != null && selectedPerson == null && initialSelectedPersonKey == null) {
            selectedPersonKey = null
        }
    }

    BackHandler(enabled = selectedPerson != null) {
        selectedPersonKey = null
    }

    val normalizedQuery = remember(searchQuery) { normalizeArabicSearch(searchQuery) }
    val filteredPersons = remember(activePersons, normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            activePersons
        } else {
            activePersons.filter { normalizeArabicSearch(it.displayName).contains(normalizedQuery) }
        }
    }

    val totalForMeRemaining = remember(state.personsForMe) {
        state.personsForMe.filter { it.remainingBalance > 0.0 }.sumOf { it.remainingBalance }
    }
    val totalOnMeRemaining = remember(state.personsOnMe) {
        state.personsOnMe.filter { it.remainingBalance > 0.0 }.sumOf { it.remainingBalance }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentAlignment = Alignment.TopCenter,
    ) {
        AnimatedContent(
            targetState = selectedPerson,
            transitionSpec = {
                fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(140))
            },
            contentKey = { it?.let { p -> "${activeType}_${p.personKey}" } ?: "list_$activeType" },
            label = "debts_view_transition",
        ) { personDetail ->
            if (personDetail != null) {
                PersonHistoryView(
                    person = personDetail,
                    accentColor = accentColor,
                    activeContainer = activeContainer,
                    onBack = { selectedPersonKey = null },
                    onAddAmount = { onAddAmountToPerson(personDetail) },
                    onPay = { onPayPerson(personDetail) },
                    onEditTransaction = { tx -> onEditTransaction(tx, personDetail.remainingBalance) },
                    onDeleteTransaction = onDeleteTransaction,
                )
            } else {
                DebtsListView(
                    selectedTab = selectedTab,
                    totalForMeRemaining = totalForMeRemaining,
                    totalOnMeRemaining = totalOnMeRemaining,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    activePersonsCount = activePersons.size,
                    filteredPersons = filteredPersons,
                    activeType = activeType,
                    onSelectTab = { tab ->
                        selectedPersonKey = null
                        onSelectTab(tab)
                    },
                    onAddNewDebt = onAddNewDebt,
                    onOpenPerson = { person -> selectedPersonKey = person.personKey },
                    onAddAmountToPerson = onAddAmountToPerson,
                    onPayPerson = onPayPerson,
                )
            }
        }
    }
}

@Composable
private fun DebtsListView(
    selectedTab: DebtTab,
    totalForMeRemaining: Double,
    totalOnMeRemaining: Double,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    activePersonsCount: Int,
    filteredPersons: List<PersonDebtSummary>,
    activeType: String,
    onSelectTab: (DebtTab) -> Unit,
    onAddNewDebt: (String) -> Unit,
    onOpenPerson: (PersonDebtSummary) -> Unit,
    onAddAmountToPerson: (PersonDebtSummary) -> Unit,
    onPayPerson: (PersonDebtSummary) -> Unit,
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp)
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "الديون",
                    color = BrightGold,
                    style = MaterialTheme.typography.headlineLarge,
                )
                Text(
                    text = if (selectedTab == DebtTab.FOR_ME) {
                        "الناس اللي عليهم دين إلي"
                    } else {
                        "الناس اللي أنا مدين لهم"
                    },
                    color = MutedSand,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (searchQuery.isNotBlank()) {
                Surface(
                    color = GoldContainer,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, GoldOutline),
                ) {
                    Text(
                        text = "${filteredPersons.size} نتيجة",
                        color = BrightGold,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Compact Search Bar
        var searchFocused by remember { mutableStateOf(false) }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp),
            shape = RoundedCornerShape(13.dp),
            color = CharcoalCard,
            border = BorderStroke(
                width = if (searchFocused) 1.2.dp else 1.dp,
                color = if (searchFocused) BrightGold else GoldOutlineSubtle,
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = if (searchQuery.isNotEmpty()) 0.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "بحث",
                    tint = BrightGold,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "ابحث بالاسم...",
                            color = MutedSand,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp),
                            maxLines = 1,
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = WarmIvory,
                            fontSize = 14.sp,
                        ),
                        cursorBrush = SolidColor(BrightGold),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { searchFocused = it.isFocused }
                            .testTag("debts_search_input"),
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchQueryChange("") },
                        modifier = Modifier.testTag("debts_search_clear"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "مسح البحث",
                            tint = MutedSand,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Main Scrollable List Area
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                activePersonsCount == 0 -> {
                    LuxuryEmptyState(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        title = if (selectedTab == DebtTab.FOR_ME) {
                            "لا يوجد أشخاص عليهم دين لك حالياً"
                        } else {
                            "لا يوجد أشخاص أنت مدين لهم حالياً"
                        },
                        hint = "أضف ديناً جديداً أو اختر طريقة الدفع (دين) عند بيع الفحم",
                        actionLabel = "إضافة دين",
                        onAction = { onAddNewDebt(activeType) },
                    )
                }

                filteredPersons.isEmpty() -> {
                    LuxuryEmptyState(
                        icon = Icons.Rounded.SearchOff,
                        title = "لا توجد نتائج مطابقة للبحث",
                        hint = "لم يتم العثور على اسم يحتوي على «${searchQuery.trim()}»",
                        actionLabel = "مسح البحث",
                        onAction = { onSearchQueryChange("") },
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 2.dp, bottom = 84.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(filteredPersons, key = { "${activeType}_${it.personKey}" }) { person ->
                            PersonCompactDebtCard(
                                person = person,
                                onOpenHistory = { onOpenPerson(person) },
                                onAddAmount = { onAddAmountToPerson(person) },
                                onPay = { onPayPerson(person) },
                            )
                        }
                    }
                }
            }
        }

        // Bottom Docked Tabs: "لي" + green total & "علي" + red total
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 10.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CharcoalCard)
                .border(1.2.dp, GoldOutline, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            DebtTabButton(
                label = "لي",
                amountText = FormatUtils.formatMoney(totalForMeRemaining),
                amountColor = EmeraldAccent,
                selected = selectedTab == DebtTab.FOR_ME,
                selectedBg = EmeraldContainer,
                selectedText = EmeraldAccent,
                selectedBorder = EmeraldAccent,
                modifier = Modifier
                    .weight(1f)
                    .testTag("tab_debts_for_me"),
                onClick = { onSelectTab(DebtTab.FOR_ME) },
            )
            DebtTabButton(
                label = "علي",
                amountText = FormatUtils.formatMoney(totalOnMeRemaining),
                amountColor = CrimsonAccent,
                selected = selectedTab == DebtTab.ON_ME,
                selectedBg = CrimsonContainer,
                selectedText = CrimsonAccent,
                selectedBorder = CrimsonAccent,
                modifier = Modifier
                    .weight(1f)
                    .testTag("tab_debts_on_me"),
                onClick = { onSelectTab(DebtTab.ON_ME) },
            )
        }
    }
}

@Composable
private fun DebtTabButton(
    label: String,
    amountText: String,
    amountColor: Color,
    selected: Boolean,
    selectedBg: Color,
    selectedText: Color,
    selectedBorder: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) selectedBg else Color.Transparent)
            .border(
                width = if (selected) 1.4.dp else 0.dp,
                color = if (selected) selectedBorder else Color.Transparent,
                shape = RoundedCornerShape(12.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = label,
                color = if (selected) selectedText else WarmIvory.copy(alpha = 0.85f),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
            )
            Text(
                text = amountText,
                color = amountColor,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PersonCompactDebtCard(
    person: PersonDebtSummary,
    onOpenHistory: () -> Unit,
    onAddAmount: () -> Unit,
    onPay: () -> Unit,
) {
    val isSettled = person.remainingBalance <= 0.0
    val shape = RoundedCornerShape(18.dp)
    val balanceColor = when {
        person.remainingBalance < 0.0 -> EmeraldAccent
        isSettled -> EmeraldAccent
        else -> BrightGold
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = CharcoalCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSettled) GoldOutlineSubtle else ChampagneGold.copy(alpha = 0.55f),
        ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Tappable header row: Name + concise remaining balance -> opens Person History screen
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .testTag("person_card_${person.personKey}")
                    .clickable(onClick = onOpenHistory)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(GoldContainer)
                            .border(1.dp, if (isSettled) GoldOutlineSubtle else ChampagneGold, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = BrightGold,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = person.displayName,
                            color = WarmIvory,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (isSettled) {
                                "مسدد بالكامل • ${person.transactions.size} عمليات"
                            } else {
                                "عرض السجل (${person.transactions.size})"
                            },
                            color = if (isSettled) EmeraldAccent else MutedSand,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (isSettled) "مسدد" else "المتبقي",
                            color = MutedSand,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        )
                        Text(
                            text = FormatUtils.formatMoney(person.remainingBalance),
                            color = balanceColor,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "عرض سجل ${person.displayName}",
                        tint = MutedSand,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            HorizontalDivider(
                color = GoldOutlineSubtle.copy(alpha = 0.7f),
                modifier = Modifier.padding(horizontal = 12.dp),
            )

            // Quick Actions directly under the name: "إضافة مبلغ" & "تسديد"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onAddAmount,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("add_amount_person_${person.personKey}"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.85f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrightGold),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "إضافة مبلغ",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                        maxLines = 1,
                    )
                }

                Button(
                    onClick = onPay,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("pay_person_${person.personKey}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldAccent,
                        contentColor = ObsidianDeep,
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Payments,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "تسديد",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun PersonHistoryView(
    person: PersonDebtSummary,
    accentColor: Color,
    activeContainer: Color,
    onBack: () -> Unit,
    onAddAmount: () -> Unit,
    onPay: () -> Unit,
    onEditTransaction: (DebtEntity) -> Unit,
    onDeleteTransaction: (DebtEntity) -> Unit,
) {
    val isSettled = person.remainingBalance <= 0.0
    val isForMe = person.type == DebtType.FOR_ME
    val balanceColor = if (isSettled) EmeraldAccent else BrightGold

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp)
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Top Bar with Back Button & Person Identity
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("person_history_back"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "رجوع إلى قائمة الديون",
                    tint = BrightGold,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(GoldContainer)
                    .border(1.2.dp, if (isSettled) GoldOutlineSubtle else ChampagneGold, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = BrightGold,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = person.displayName,
                    color = WarmIvory,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (isForMe) "سجل حساب • دين لي" else "سجل حساب • دين علي",
                    color = accentColor,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Current Balance & Totals Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = activeContainer.copy(alpha = 0.6f),
            border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.45f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = if (isSettled) "الرصيد الحالي (مسدد)" else "الرصيد المتبقي الحالي",
                            color = WarmIvory.copy(alpha = 0.88f),
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(
                            text = FormatUtils.formatMoney(person.remainingBalance),
                            color = balanceColor,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                    Surface(
                        color = CharcoalElevated.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, GoldOutlineSubtle),
                    ) {
                        Text(
                            text = "${person.transactions.size} عملية",
                            color = ChampagneGold,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HistoryStatPill(
                        label = "إجمالي الإضافات",
                        value = FormatUtils.formatMoney(person.totalCharged),
                        valueColor = WarmIvory,
                        modifier = Modifier.weight(1f),
                    )
                    HistoryStatPill(
                        label = "إجمالي المسدد",
                        value = FormatUtils.formatMoney(person.totalPaid),
                        valueColor = EmeraldAccent,
                        modifier = Modifier.weight(1f),
                    )
                }

                // Quick Actions inside Person History Screen
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onAddAmount,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("person_history_add_amount"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.3.dp, ChampagneGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrightGold),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "إضافة مبلغ",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                            maxLines = 1,
                        )
                    }

                    Button(
                        onClick = onPay,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("person_history_pay"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldAccent,
                            contentColor = ObsidianDeep,
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Payments,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "تسديد",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "سجل العمليات الكامل (${person.transactions.size})",
            color = BrightGold,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(bottom = 8.dp),
        )

        LazyColumn(
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(person.transactions, key = { "tx_${it.id}" }) { tx ->
                TransactionRow(
                    tx = tx,
                    chargeAccent = accentColor,
                    onEdit = { onEditTransaction(tx) },
                    onDelete = { onDeleteTransaction(tx) },
                )
            }
        }
    }
}

@Composable
private fun HistoryStatPill(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianBlack.copy(alpha = 0.55f))
            .border(1.dp, GoldOutlineSubtle, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            color = MutedSand,
            style = MaterialTheme.typography.labelSmall,
        )
        Text(
            text = value,
            color = valueColor,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TransactionRow(
    tx: DebtEntity,
    chargeAccent: Color,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val isPayment = tx.kind == DebtTransactionKind.PAYMENT
    val amountColor = if (isPayment) EmeraldAccent else chargeAccent
    val iconBg = if (isPayment) EmeraldContainer else GoldContainer

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CharcoalCard)
            .border(1.dp, GoldOutlineSubtle, RoundedCornerShape(14.dp))
            .padding(start = 10.dp, end = 2.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isPayment) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                contentDescription = null,
                tint = amountColor,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = if (isPayment) "تسديد" else "إضافة دين",
                    color = amountColor,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                )
                if (tx.linkedStockOutId != null) {
                    Surface(
                        color = GoldContainer,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "من بيع فحم",
                            color = BrightGold,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        )
                    }
                }
            }
            Text(
                text = tx.reason,
                color = WarmIvory,
                style = MaterialTheme.typography.bodySmall,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = MutedSand,
                    modifier = Modifier.size(12.dp),
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = FormatUtils.formatDate(tx.dateMillis),
                    color = MutedSand,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }

        Text(
            text = "${if (isPayment) "-" else "+"} ${FormatUtils.formatMoney(tx.amount)}",
            color = amountColor,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
            modifier = Modifier.padding(end = 2.dp),
        )

        IconButton(
            onClick = onEdit,
            modifier = Modifier.testTag("edit_debt_${tx.id}"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "تعديل العملية",
                tint = BrightGold,
                modifier = Modifier.size(18.dp),
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("delete_debt_${tx.id}"),
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "حذف العملية",
                tint = CrimsonAccent,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

private fun normalizeArabicSearch(raw: String): String {
    return raw
        .trim()
        .replace(Regex("\\s+"), " ")
        .lowercase(Locale.ROOT)
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace('ة', 'ه')
        .replace('ى', 'ي')
}
