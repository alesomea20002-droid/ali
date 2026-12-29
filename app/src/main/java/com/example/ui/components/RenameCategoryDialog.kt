package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.MutedSand
import com.example.ui.theme.WarmIvory
import java.util.Locale

@Composable
fun RenameCategoryDialog(
    currentName: String,
    existingCategories: List<String>,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var nameText by remember(currentName) { mutableStateOf(currentName) }
    var submitted by remember { mutableStateOf(false) }

    val cleanCurrentKey = currentName.trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)
    val cleanNew = nameText.trim()
    val cleanNewKey = cleanNew.replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)
    val isDuplicate = cleanNew.isNotEmpty() && existingCategories.any {
        val k = it.trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)
        k == cleanNewKey && k != cleanCurrentKey
    }
    val hasError = submitted && (cleanNew.isEmpty() || isDuplicate)
    val errorMsg = when {
        cleanNew.isEmpty() -> "يرجى إدخال اسم الصنف"
        isDuplicate -> "يوجد صنف آخر بهذا الاسم بالفعل"
        else -> ""
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("rename_category_dialog"),
            shape = RoundedCornerShape(26.dp),
            color = CharcoalCard,
            border = BorderStroke(1.4.dp, ChampagneGold),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "تعديل اسم الصنف",
                    color = BrightGold,
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = "سيتم تحديث اسم «$currentName» في المخزون وجميع السجلات المرتبطة به.",
                    color = WarmIvory.copy(alpha = 0.88f),
                    style = MaterialTheme.typography.bodySmall,
                )

                LuxuryTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = "الاسم الجديد",
                    placeholder = "مثال: أرجيلة",
                    leadingIcon = Icons.Rounded.Category,
                    isError = hasError,
                    errorMessage = errorMsg,
                    testTag = "rename_category_input",
                )

                Spacer(modifier = Modifier.height(4.dp))

                LuxuryGoldButton(
                    text = "حفظ التعديل",
                    icon = Icons.Rounded.Save,
                    testTag = "rename_category_save_button",
                    onClick = {
                        submitted = true
                        if (cleanNew.isNotEmpty() && !isDuplicate) {
                            onConfirm(cleanNew)
                        }
                    },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("rename_category_cancel_button"),
                    ) {
                        Text(
                            text = "إلغاء",
                            color = MutedSand,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}
