package com.nutrilearn.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.i18n.tr
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun DateStripSelector(
    selectedEpochDay: Long,
    onSelectEpochDay: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = remember { LocalDate.now() }
    val days = remember(today) { (-10L..3L).map { offset -> today.plusDays(offset) } }
    val selectedDate = LocalDate.ofEpochDay(selectedEpochDay)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = 7)

    LaunchedEffect(selectedEpochDay) {
        val index = days.indexOfFirst { it.toEpochDay() == selectedEpochDay }
        if (index >= 0) {
            listState.animateScrollToItem((index - 2).coerceAtLeast(0))
        }
    }

    val lang = LocalAppLanguage.current
    val locale = if (lang == AppLanguage.GERMAN) Locale.GERMAN else Locale.ENGLISH
    val headerFormatter = remember(lang) {
        val pattern = if (lang == AppLanguage.GERMAN) "EEEE, d. MMM" else "EEEE, MMM d"
        DateTimeFormatter.ofPattern(pattern, locale)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (selectedDate == today) "${tr("Today", "Heute")} • ${selectedDate.format(headerFormatter)}"
                else selectedDate.format(headerFormatter),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (selectedDate != today) {
                TextButton(onClick = { onSelectEpochDay(today.toEpochDay()) }) {
                    Text(tr("Jump to Today", "Zu Heute"))
                }
            }
        }

        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(days, key = { it.toEpochDay() }) { date ->
                val isSelected = date.toEpochDay() == selectedEpochDay
                val isToday = date == today

                Surface(
                    modifier = Modifier
                        .width(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectEpochDay(date.toEpochDay()) },
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        isSelected -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    },
                    border = if (isToday && !isSelected) {
                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                    } else null
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = date.dayOfMonth.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
