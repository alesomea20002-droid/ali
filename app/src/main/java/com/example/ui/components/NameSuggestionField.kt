package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FormatUtils
import com.example.data.local.DebtType
import com.example.data.local.StockOutEntity
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ChampagneGold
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
import com.example.ui.theme.WarmIvory
import com.example.ui.viewmodel.PersonDebtSummary
import java.util.Locale
import kotlin.math.abs

data class PersonNameSuggestion(
    val displayName: String,
    val normalizedKey: String,
    val compactKey: String,
    val subtitle: String,
    val badgeText: String,
    val badgeColor: Color,
    val badgeBg: Color,
    val latestDateMillis: Long,
    val isFromPreferredDebt: Boolean = false,
)

internal fun normalizeArabicName(raw: String): String {
    val cleaned = buildString(raw.length) {
        for (ch in raw) {
            when (ch) {
                in '\u064B'..'\u065F', '\u0670', '\u0640' -> Unit // Strip tashkeel & tatweel
                'أ', 'إ', 'آ', 'ٱ' -> append('ا')
                'ة' -> append('ه')
                'ى' -> append('ي')
                else -> append(ch)
            }
        }
    }
    return cleaned
        .trim()
        .replace(Regex("\\s+"), " ")
        .lowercase(Locale.ROOT)
}

internal fun isEditDistanceAtMostOne(a: String, b: String): Boolean {
    val lenDiff = abs(a.length - b.length)
    if (lenDiff > 1) return false
    if (a == b) return true
    var i = 0
    var j = 0
    var diffs = 0
    while (i < a.length && j < b.length) {
        if (a[i] == b[j]) {
            i++
            j++
        } else {
            diffs++
            if (diffs > 1) return false
            when {
                a.length > b.length -> i++
                b.length > a.length -> j++
                else -> {
                    i++
                    j++
                }
            }
        }
    }
    if (i < a.length || j < b.length) diffs++
    return diffs <= 1
}

fun buildPersonSuggestions(
    personsForMe: List<PersonDebtSummary>,
    personsOnMe: List<PersonDebtSummary>,
    stockOutList: List<StockOutEntity>,
    preferredDebtType: String? = null,
): List<PersonNameSuggestion> {
    val map = LinkedHashMap<String, PersonNameSuggestion>()

    fun addDebtList(list: List<PersonDebtSummary>, isForMe: Boolean, preferred: Boolean) {
        for (person in list) {
            val cleanName = person.displayName.trim()
            if (cleanName.isEmpty()) continue
            val normKey = normalizeArabicName(cleanName)
            if (normKey.isEmpty()) continue

            val isSettled = person.remainingBalance <= 0.0
            val badgeText = when {
                isSettled && isForMe -> "لي • مسدد"
                isSettled -> "علي • مسدد"
                isForMe -> "لي: ${FormatUtils.formatMoney(person.remainingBalance)}"
                else -> "علي: ${FormatUtils.formatMoney(person.remainingBalance)}"
            }
            val badgeColor = when {
                isSettled -> EmeraldAccent
                isForMe -> EmeraldAccent
                else -> CrimsonAccent
            }
            val badgeBg = when {
                isSettled -> EmeraldContainer
                isForMe -> EmeraldContainer
                else -> CrimsonContainer
            }
            val dateText = if (person.latestDateMillis > 0L) {
                "آخر حركة: ${FormatUtils.formatDate(person.latestDateMillis)}"
            } else {
                "${person.transactions.size} عمليات"
            }

            val existing = map[normKey]
            val shouldReplace = existing == null ||
                (preferred && !existing.isFromPreferredDebt) ||
                (preferred == existing.isFromPreferredDebt && person.latestDateMillis > existing.latestDateMillis)

            if (shouldReplace) {
                map[normKey] = PersonNameSuggestion(
                    displayName = cleanName,
                    normalizedKey = normKey,
                    compactKey = normKey.replace(" ", ""),
                    subtitle = dateText,
                    badgeText = badgeText,
                    badgeColor = badgeColor,
                    badgeBg = badgeBg,
                    latestDateMillis = person.latestDateMillis,
                    isFromPreferredDebt = preferred,
                )
            }
        }
    }

    if (preferredDebtType == DebtType.ON_ME) {
        addDebtList(personsOnMe, isForMe = false, preferred = true)
        addDebtList(personsForMe, isForMe = true, preferred = false)
    } else {
        addDebtList(personsForMe, isForMe = true, preferred = preferredDebtType == DebtType.FOR_ME)
        addDebtList(personsOnMe, isForMe = false, preferred = false)
    }

    // Add distinct customers from stock-out sales (excluding default cash label)
    val sortedSales = stockOutList.sortedWith(
        compareByDescending<StockOutEntity> { it.dateMillis }.thenByDescending { it.id },
    )
    for (sale in sortedSales) {
        val cleanName = sale.customerName.trim()
        if (cleanName.isEmpty() || cleanName == "زبون نقدي") continue
        val normKey = normalizeArabicName(cleanName)
        if (normKey.isEmpty() || map.containsKey(normKey)) continue

        map[normKey] = PersonNameSuggestion(
            displayName = cleanName,
            normalizedKey = normKey,
            compactKey = normKey.replace(" ", ""),
            subtitle = "آخر بيع: ${FormatUtils.formatDate(sale.dateMillis)} • ${FormatUtils.formatKg(sale.quantityKg)}",
            badgeText = "بيع فحم",
            badgeColor = BrightGold,
            badgeBg = GoldContainer,
            latestDateMillis = sale.dateMillis,
            isFromPreferredDebt = false,
        )
    }

    return map.values.sortedByDescending { it.latestDateMillis }
}

private enum class MatchKind {
    NONE,
    EXACT_SAME_SPELLING,
    EXACT_NORMALIZED,
    CLOSE_SIMILAR,
}

private data class DuplicateMatch(
    val suggestion: PersonNameSuggestion,
    val kind: MatchKind,
)

private fun findBestMatches(
    query: String,
    allSuggestions: List<PersonNameSuggestion>,
    maxResults: Int = 5,
): List<PersonNameSuggestion> {
    val normQuery = normalizeArabicName(query)
    if (normQuery.isEmpty()) return emptyList()
    val compactQuery = normQuery.replace(" ", "")

    return allSuggestions
        .mapNotNull { item ->
            val rank = when {
                item.normalizedKey == normQuery -> 0
                item.compactKey == compactQuery -> 1
                item.normalizedKey.startsWith(normQuery) -> 2
                item.compactKey.startsWith(compactQuery) -> 3
                item.normalizedKey.contains(normQuery) -> 4
                item.compactKey.contains(compactQuery) -> 5
                compactQuery.length >= 4 &&
                    item.compactKey.length >= 4 &&
                    isEditDistanceAtMostOne(compactQuery, item.compactKey) -> 6
                else -> return@mapNotNull null
            }
            rank to item
        }
        .sortedWith(
            compareBy<Pair<Int, PersonNameSuggestion>> { it.first }
                .thenByDescending { it.second.isFromPreferredDebt }
                .thenByDescending { it.second.latestDateMillis },
        )
        .take(maxResults)
        .map { it.second }
}

private fun findDuplicateMatch(
    query: String,
    allSuggestions: List<PersonNameSuggestion>,
): DuplicateMatch? {
    val trimmed = query.trim()
    val normQuery = normalizeArabicName(trimmed)
    if (normQuery.isEmpty()) return null
    val compactQuery = normQuery.replace(" ", "")

    // 1. Exact same canonical spelling
    allSuggestions.firstOrNull { it.displayName == trimmed }?.let {
        return DuplicateMatch(it, MatchKind.EXACT_SAME_SPELLING)
    }

    // 2. Exact match after stripping spaces / hamzas / ta-marbuta
    allSuggestions.firstOrNull {
        it.normalizedKey == normQuery || (compactQuery.length >= 2 && it.compactKey == compactQuery)
    }?.let {
        return DuplicateMatch(it, MatchKind.EXACT_NORMALIZED)
    }

    // 3. Very close typo match (edit distance <= 1 for 4+ char names)
    if (compactQuery.length >= 4) {
        allSuggestions.firstOrNull {
            it.compactKey.length >= 4 && isEditDistanceAtMostOne(compactQuery, it.compactKey)
        }?.let {
            return DuplicateMatch(it, MatchKind.CLOSE_SIMILAR)
        }
    }

    return null
}

@Composable
fun NameAutocompleteField(
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: List<PersonNameSuggestion>,
    label: String,
    placeholder: String,
    leadingIcon: ImageVector = Icons.Rounded.Person,
    isError: Boolean = false,
    errorMessage: String? = null,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    var dropdownSuppressedForText by remember { mutableStateOf<String?>(null) }
    var keepNewForText by remember { mutableStateOf<String?>(null) }

    val matchingSuggestions = remember(value, suggestions) {
        findBestMatches(value, suggestions, maxResults = 5)
    }
    val duplicateMatch = remember(value, suggestions) {
        findDuplicateMatch(value, suggestions)
    }

    val showSimilarityWarning = duplicateMatch != null &&
        duplicateMatch.kind != MatchKind.EXACT_SAME_SPELLING &&
        keepNewForText != value &&
        dropdownSuppressedForText != value

    val dropdownSuggestions = remember(matchingSuggestions, showSimilarityWarning, duplicateMatch) {
        if (showSimilarityWarning && duplicateMatch != null) {
            matchingSuggestions.filterNot { it.normalizedKey == duplicateMatch.suggestion.normalizedKey }
        } else {
            matchingSuggestions
        }
    }

    val showDropdown = value.isNotBlank() &&
        dropdownSuggestions.isNotEmpty() &&
        dropdownSuppressedForText != value

    val showExactConfirmedHint = duplicateMatch != null &&
        duplicateMatch.kind == MatchKind.EXACT_SAME_SPELLING &&
        !showDropdown

    Column(modifier = modifier.fillMaxWidth()) {
        LuxuryTextField(
            value = value,
            onValueChange = { updated ->
                dropdownSuppressedForText = null
                if (keepNewForText != updated) {
                    keepNewForText = null
                }
                onValueChange(updated)
            },
            label = label,
            placeholder = placeholder,
            leadingIcon = leadingIcon,
            isError = isError,
            errorMessage = errorMessage,
            testTag = testTag,
        )

        // Warning / Prompt right under the field when typed name matches or closely resembles an existing person
        AnimatedVisibility(
            visible = showSimilarityWarning,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            duplicateMatch?.let { match ->
                val isExactNormalized = match.kind == MatchKind.EXACT_NORMALIZED
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .testTag("${testTag}_duplicate_warning")
                        .clip(RoundedCornerShape(14.dp))
                        .background(AmberContainer)
                        .border(1.dp, AmberWarning.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = AmberWarning,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isExactNormalized) {
                                    "هذا الاسم موجود مسبقاً باسم «${match.suggestion.displayName}»"
                                } else {
                                    "اسم مشابه موجود مسبقاً: «${match.suggestion.displayName}»"
                                },
                                color = WarmIvory,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = "${match.suggestion.badgeText} • ${match.suggestion.subtitle}",
                                color = AmberWarning.copy(alpha = 0.92f),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                onValueChange(match.suggestion.displayName)
                                dropdownSuppressedForText = match.suggestion.displayName
                                keepNewForText = null
                                focusManager.clearFocus()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("${testTag}_use_existing_button"),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ChampagneGold),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = ObsidianBlack.copy(alpha = 0.45f),
                                contentColor = BrightGold,
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = "استخدام الموجود",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                            )
                        }
                        TextButton(
                            onClick = {
                                keepNewForText = value
                                dropdownSuppressedForText = value
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("${testTag}_keep_new_button"),
                            colors = ButtonDefaults.textButtonColors(contentColor = MutedSand),
                        ) {
                            Text(
                                text = "إبقاء الجديد",
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Instant Matching Suggestions Dropdown
        AnimatedVisibility(
            visible = showDropdown,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .testTag("${testTag}_suggestions_list"),
                shape = RoundedCornerShape(16.dp),
                color = CharcoalElevated,
                border = BorderStroke(1.2.dp, GoldOutline),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    dropdownSuggestions.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("${testTag}_suggestion_$index")
                                .clickable {
                                    onValueChange(item.displayName)
                                    dropdownSuppressedForText = item.displayName
                                    keepNewForText = null
                                    focusManager.clearFocus()
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(GoldContainer)
                                    .border(1.dp, GoldOutlineSubtle, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = BrightGold,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.displayName,
                                    color = WarmIvory,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = item.subtitle,
                                    color = MutedSand,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = item.badgeBg,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(0.8.dp, item.badgeColor.copy(alpha = 0.45f)),
                            ) {
                                Text(
                                    text = item.badgeText,
                                    color = item.badgeColor,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                )
                            }
                        }
                        if (index < dropdownSuggestions.lastIndex) {
                            HorizontalDivider(
                                color = GoldOutlineSubtle.copy(alpha = 0.6f),
                                modifier = Modifier.padding(horizontal = 12.dp),
                            )
                        }
                    }
                }
            }
        }

        // Calm confirmation strip when the exact existing name is selected / entered
        AnimatedVisibility(
            visible = showExactConfirmedHint,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            duplicateMatch?.let { match ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .testTag("${testTag}_existing_selected_hint")
                        .clip(RoundedCornerShape(12.dp))
                        .background(EmeraldContainer.copy(alpha = 0.55f))
                        .border(1.dp, EmeraldAccent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircleOutline,
                        contentDescription = null,
                        tint = EmeraldAccent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "حساب موجود (${match.suggestion.badgeText})",
                        color = WarmIvory,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
