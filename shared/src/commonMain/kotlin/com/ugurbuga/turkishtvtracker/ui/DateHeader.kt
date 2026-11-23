package com.ugurbuga.turkishtvtracker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ugurbuga.turkishtvtracker.domain.DayGroup
import com.ugurbuga.turkishtvtracker.ui.theme.TvTrackerTheme
import org.jetbrains.compose.resources.stringResource
import turkishtvtracker.shared.generated.resources.Res
import turkishtvtracker.shared.generated.resources.series_count
import turkishtvtracker.shared.generated.resources.today_badge

@Composable
fun DateHeader(
    dayGroup: DayGroup,
    modifier: Modifier = Modifier
) {
    val isToday = dayGroup.isToday

    val titleColor = if (isToday) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    val subtitleColor = if (isToday) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left Side: 2 Lines (Line 1: Date, Line 2: Series Count)
        Column(
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = dayGroup.formattedDate,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Bold,
                color = titleColor
            )

            if (dayGroup.series.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(Res.string.series_count, dayGroup.series.size),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = subtitleColor
                )
            }
        }

        // Right Side: BUGÜN Badge
        if (isToday) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(4.dp),
                shadowElevation = 2.dp
            ) {
                Text(
                    text = stringResource(Res.string.today_badge),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Preview(name = "[Components] [1] [DateHeader] [Light Mode]")
@Composable
fun DateHeaderLightPreview() {
    TvTrackerTheme(darkTheme = false) {
        DateHeader(
            dayGroup = DayGroup(
                date = "2026-11-09",
                dayName = "Pazartesi",
                formattedDate = "9 Kasım 2026, Pazartesi",
                isToday = true,
                series = listOf(
                    com.ugurbuga.turkishtvtracker.data.SeriesItem(
                        name = "Dizi 1",
                        channel = "atv",
                        day = "Pazartesi",
                        date = "2026-11-09"
                    )
                )
            )
        )
    }
}

@Preview(name = "[Components] [2] [DateHeader] [Dark Mode]")
@Composable
fun DateHeaderDarkPreview() {
    TvTrackerTheme(darkTheme = true) {
        DateHeader(
            dayGroup = DayGroup(
                date = "2026-11-10",
                dayName = "Salı",
                formattedDate = "10 Kasım 2026, Salı",
                isToday = false,
                series = emptyList()
            )
        )
    }
}
