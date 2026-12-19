package com.example.weblocklite.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.weblocklite.data.SiteStore
import com.example.weblocklite.navigation.Routes
import com.example.weblocklite.ui.components.AppBottomBar
import com.example.weblocklite.ui.components.AppTopBar
import com.example.weblocklite.ui.components.ConfirmDialog
import com.example.weblocklite.ui.components.InfoCard
import com.example.weblocklite.ui.components.SecondaryButton
import com.example.weblocklite.ui.components.SwitchCard
import com.example.weblocklite.ui.theme.Accent
import com.example.weblocklite.ui.theme.Danger
import com.example.weblocklite.ui.theme.Dimens
import com.example.weblocklite.ui.theme.ScreenBackground
import com.example.weblocklite.vpn.BlockingController

// Screen 4: Settings
@Composable
fun SettingsScreen(onTabClick: (String) -> Unit) {
    var showDeleteAll by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ScreenBackground,
        topBar = { AppTopBar("Settings") },
        bottomBar = { AppBottomBar(Routes.SETTINGS, onTabClick) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Dimens.Medium),
            verticalArrangement = Arrangement.spacedBy(Dimens.Medium)
        ) {
            SwitchCard(
                title = "Website blocking (VPN)",
                subtitle = "Turn blocking on or off",
                checked = SiteStore.blockingActive,
                onCheckedChange = { BlockingController.setBlocking(it) }
            )
            InfoCard(
                title = "VPN permission",
                subtitle = "Needed to block websites",
                trailing = {
                    Text(
                        text = if (SiteStore.vpnPermissionGranted) "Granted" else "Not granted",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (SiteStore.vpnPermissionGranted) Accent else Danger
                    )
                }
            )
            SecondaryButton(
                text = "Clear blocked attempts history",
                onClick = { SiteStore.resetStats() }
            )
            SecondaryButton(
                text = "Delete all sites",
                color = Danger,
                onClick = { showDeleteAll = true }
            )
            InfoCard(title = "About", subtitle = "WebLock Lite v1.0")
        }
    }

    if (showDeleteAll) {
        ConfirmDialog(
            title = "Delete all sites?",
            message = "This removes every site from the list.",
            confirmText = "Delete all",
            onConfirm = {
                SiteStore.clearAll()
                showDeleteAll = false
            },
            onDismiss = { showDeleteAll = false }
        )
    }
}
