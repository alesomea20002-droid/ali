package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FormatUtils
import com.example.data.local.DebtEntity
import com.example.data.local.DebtTransactionKind
import com.example.data.local.DebtType
import com.example.ui.components.LuxuryEmptyState
import com.example.ui.components.LuxurySectionCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalCard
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
    modifier: Modifier = Modifier,
) {
    val activePersons = if (selectedTab == DebtTab.FOR_ME) state.personsForMe else state.personsOnMe
    val activeType = if (selectedTab == DebtTab.FOR_ME) DebtType.FOR_ME else DebtType.ON_ME
    val totalRemaining = activePersons.filter { it.remainingBalance > 0.0 }.sumOf { it.remainingBalance }
    val totalPaid = activePersons.sumOf { it.totalPaid }
    val accentColor = if (selectedTab == DebtTab.FOR_ME) EmeraldAccent else CrimsonAccent
    val activeContainer = if (selectedTab == DebtTab.FOR_ME) EmeraldContainer else CrimsonContainer

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(14.dp))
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

            Spacer(modifier = Modifier.height(14.dp))

            // Strictly TWO tabs: "لي" and "علي"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CharcoalCard)
                    .border(1.2.dp, GoldOutline, RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                DebtTabButton(
                    label = "لي (${state.personsForMe.size})",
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
                    label = "علي (${state.personsOnMe.size})",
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

            Spacer(modifier = Modifier.height(12.dp))

            // Summary Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = activeContainer.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = if (selectedTab == DebtTab.FOR_ME) "إجمالي المتبقي لي" else "إجمالي المتبقي علي",
                            color = WarmIvory,
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(
                            text = FormatUtils.formatMoney(totalRemaining),
                            color = accentColor,
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp),
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "إجمالي المسدد",
                            color = MutedSand,
                            style = MaterialTheme.typography.labelSmall,
                        )
                        Text(
                            text = FormatUtils.formatMoney(totalPaid),
                            color = WarmIvory.copy(alpha = 0.88f),
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (activePersons.isEmpty()) {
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
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(activePersons, key = { "${activeType}_${it.personKey}" }) { person ->
                        PersonDebtCard(
                            person = person,
                            accentColor = accentColor,
                            onAddAmount = { onAddAmountToPerson(person) },
                            onPay = { onPayPerson(person) },
                            onEditTransaction = { tx -> onEditTransaction(tx, person.remainingBalance) },
                            onDeleteTransaction = onDeleteTransaction,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DebtTabButton(
    label: String,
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
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) selectedText else MutedSand,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
private fun PersonDebtCard(
    person: PersonDebtSummary,
    accentColor: Color,
    onAddAmount: () -> Unit,
    onPay: () -> Unit,
    onEditTransaction: (DebtEntity) -> Unit,
    onDeleteTransaction: (DebtEntity) -> Unit,
) {
    val isSettled = person.remainingBalance <= 0.0

    LuxurySectionCard(
        borderColor = if (isSettled) GoldOutlineSubtle else ChampagneGold.copy(alpha = 0.65f),
        containerColor = CharcoalCard,
    ) {
        // Person Name & Net Total Balance
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(GoldContainer)
                        .border(1.2.dp, if (isSettled) GoldOutlineSubtle else ChampagneGold, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = BrightGold,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = person.displayName,
                        color = WarmIvory,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = if (isSettled) "الحساب مسدد بالكامل" else "المجموع: ${FormatUtils.formatMoney(person.totalCharged)} • المسدد: ${FormatUtils.formatMoney(person.totalPaid)}",
                        color = if (isSettled) EmeraldAccent else MutedSand,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isSettled) "مسدد" else "المتبقي",
                    color = MutedSand,
                    style = MaterialTheme.typography.labelSmall,
                )
                Text(
                    text = FormatUtils.formatMoney(person.remainingBalance),
                    color = when {
                        person.remainingBalance < 0.0 -> EmeraldAccent
                        isSettled -> EmeraldAccent
                        else -> BrightGold
                    },
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Action Buttons: "إضافة مبلغ" and "تسديد"
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onAddAmount,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("add_amount_person_${person.personKey}"),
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
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                )
            }

            Button(
                onClick = onPay,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("pay_person_${person.personKey}"),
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
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = GoldOutlineSubtle)
        Spacer(modifier = Modifier.height(10.dp))

        // Full Transactions History Under Person's Name
        Text(
            text = "سجل العمليات (${person.transactions.size})",
            color = BrightGold,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(bottom = 8.dp),
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            person.transactions.forEach { tx ->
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
            .background(ObsidianBlack.copy(alpha = 0.72f))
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
