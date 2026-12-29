package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FormatUtils
import com.example.data.YearMonthKey
import com.example.data.local.ExpenseEntity
import com.example.ui.components.LuxuryEmptyState
import com.example.ui.components.LuxurySectionCard
import com.example.ui.components.RecordActionButtons
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.GoldOutlineSubtle
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.WarmIvory
import com.example.ui.viewmodel.HisabatiUiState

@Composable
fun ExpensesScreen(
    state: HisabatiUiState,
    onAddExpense: () -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentMonth = YearMonthKey.current()
    val monthStart = currentMonth.startMillis()
    val monthEnd = currentMonth.endMillis()
    val monthExpensesTotal = state.expensesList
        .filter { it.dateMillis in monthStart..monthEnd }
        .sumOf { it.amount }
    val allExpensesTotal = state.expensesList.sumOf { it.amount }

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
                text = "المصروفات",
                color = BrightGold,
                style = MaterialTheme.typography.headlineLarge,
            )
            Text(
                text = "تتبع مصاريف النقل، الإيجار، العمالة والمصاريف التشغيلية",
                color = MutedSand,
                style = MaterialTheme.typography.bodySmall,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Summary Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = CrimsonContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, CrimsonAccent.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "مصروفات هذا الشهر",
                            color = WarmIvory,
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(
                            text = FormatUtils.formatMoney(monthExpensesTotal),
                            color = CrimsonAccent,
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp),
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "إجمالي المصروفات",
                            color = MutedSand,
                            style = MaterialTheme.typography.labelSmall,
                        )
                        Text(
                            text = FormatUtils.formatMoney(allExpensesTotal),
                            color = BrightGold,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (state.expensesList.isEmpty()) {
                LuxuryEmptyState(
                    icon = Icons.Rounded.ReceiptLong,
                    title = "لا توجد مصروفات مسجلة بعد",
                    hint = "سجّل مصاريف المستودع للمتابعة فقط (لا تُخصم من الأرباح)",
                    actionLabel = "إضافة مصروف",
                    onAction = onAddExpense,
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.expensesList, key = { "exp_${it.id}" }) { entry ->
                        ExpenseRecordCard(
                            entry = entry,
                            onEdit = { onEditExpense(entry) },
                            onDelete = { onDeleteExpense(entry) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpenseRecordCard(
    entry: ExpenseEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    LuxurySectionCard(borderColor = GoldOutlineSubtle) {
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
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(CrimsonContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = CrimsonAccent,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = entry.description,
                        color = WarmIvory,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MutedSand,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = FormatUtils.formatDate(entry.dateMillis),
                            color = MutedSand,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
            RecordActionButtons(
                onEdit = onEdit,
                onDelete = onDelete,
                editTag = "edit_expense_${entry.id}",
                deleteTag = "delete_expense_${entry.id}",
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            Text(
                text = FormatUtils.formatMoney(entry.amount),
                color = BrightGold,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
            )
        }
    }
}
