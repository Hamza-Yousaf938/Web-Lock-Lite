package com.example.weblocklite.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.example.weblocklite.data.SiteStore
import com.example.weblocklite.navigation.Routes
import com.example.weblocklite.ui.components.AppBottomBar
import com.example.weblocklite.ui.components.AppTopBar
import com.example.weblocklite.ui.components.EmptyState
import com.example.weblocklite.ui.components.SecondaryButton
import com.example.weblocklite.ui.components.StatCard
import com.example.weblocklite.ui.theme.Accent
import com.example.weblocklite.ui.theme.Dimens
import com.example.weblocklite.ui.theme.Primary
import com.example.weblocklite.ui.theme.ScreenBackground
import com.example.weblocklite.ui.theme.TextGrey

// Screen 3: Statistics (real numbers from the database)
@Composable
fun StatsScreen(onTabClick: (String) -> Unit) {
    val top = SiteStore.sites
        .filter { it.attempts > 0 }
        .sortedByDescending { it.attempts }
        .take(5)
    val maxAttempts = top.firstOrNull()?.attempts ?: 1

    Scaffold(
        containerColor = ScreenBackground,
        topBar = { AppTopBar("Statistics") },
        bottomBar = { AppBottomBar(Routes.STATS, onTabClick) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Dimens.Medium),
            verticalArrangement = Arrangement.spacedBy(Dimens.Medium)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Medium)) {
                StatCard(
                    value = SiteStore.totalAttempts().toString(),
                    label = "Blocked attempts",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = SiteStore.sites.size.toString(),
                    label = "Sites in list",
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Most blocked sites", style = MaterialTheme.typography.titleMedium)
            if (top.isEmpty()) {
                EmptyState(
                    icon = Icons.Outlined.Info,
                    title = "No blocked attempts yet",
                    message = "Blocked attempts will show here."
                )
            } else {
                top.forEach { site ->
                    BarRow(
                        label = site.domain,
                        value = site.attempts,
                        fraction = site.attempts / maxAttempts.toFloat()
                    )
                }
            }

            Text("Last 7 days", style = MaterialTheme.typography.titleMedium)
            WeekChart()

            SecondaryButton("Reset statistics", onClick = { SiteStore.resetStats() })
        }
    }
}

// One horizontal bar: site name, bar and number
@Composable
private fun BarRow(label: String, value: Int, fraction: Float) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(Dimens.BarLabelWidth)
        )
        Box(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(Dimens.BarHeight)
                    .background(Accent, RoundedCornerShape(Dimens.BarRadius))
            )
        }
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.bodyMedium,
            color = TextGrey,
            modifier = Modifier.padding(start = Dimens.Small)
        )
    }
}

// Column chart for the last 7 days
@Composable
private fun WeekChart() {
    val values = SiteStore.weekValues
    val biggest = (values.maxOrNull() ?: 0).coerceAtLeast(1)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(Dimens.ChartHeight),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        values.forEachIndexed { index, value ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextGrey
                )
                Box(
                    modifier = Modifier
                        .width(Dimens.ChartBarWidth)
                        .height(maxOf(Dimens.BarRadius, Dimens.ChartMaxBar * (value / biggest.toFloat())))
                        .background(Primary, RoundedCornerShape(Dimens.BarRadius))
                )
                Text(
                    text = SiteStore.weekDays.getOrElse(index) { "" },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextGrey
                )
            }
        }
    }
}
