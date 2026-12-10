package com.example.weblocklite.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.weblocklite.navigation.Routes
import com.example.weblocklite.ui.theme.Primary
import com.example.weblocklite.ui.theme.TextGrey
import com.example.weblocklite.ui.theme.White

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem(Routes.HOME, "Home", Icons.Outlined.Home),
    TabItem(Routes.SEARCH, "Search", Icons.Outlined.Search),
    TabItem(Routes.STATS, "Stats", Icons.Outlined.BarChart),
    TabItem(Routes.SETTINGS, "Settings", Icons.Outlined.Settings)
)

// Bottom tab bar (main navigation) shown on the 4 tab screens
@Composable
fun AppBottomBar(currentRoute: String, onTabClick: (String) -> Unit) {
    NavigationBar(containerColor = White) {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = { onTabClick(tab.route) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = White,
                    selectedTextColor = Primary,
                    indicatorColor = Primary,
                    unselectedIconColor = TextGrey,
                    unselectedTextColor = TextGrey
                )
            )
        }
    }
}
