package com.example.weblocklite.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.weblocklite.data.SiteStore
import com.example.weblocklite.navigation.Routes
import com.example.weblocklite.ui.components.AppBottomBar
import com.example.weblocklite.ui.components.AppTopBar
import com.example.weblocklite.ui.components.EmptyState
import com.example.weblocklite.ui.components.SiteCard
import com.example.weblocklite.ui.components.SwitchCard
import com.example.weblocklite.ui.theme.Dimens
import com.example.weblocklite.ui.theme.Primary
import com.example.weblocklite.ui.theme.ScreenBackground
import com.example.weblocklite.ui.theme.White
import com.example.weblocklite.vpn.BlockingController

// Screen 1: Home (start screen). List of blocked sites.
@Composable
fun HomeScreen(
    onTabClick: (String) -> Unit,
    onSiteClick: (Int) -> Unit,
    onAddClick: () -> Unit
) {
    val sites = SiteStore.sites
    val activeCount = sites.count { it.active }
    val blocking = SiteStore.blockingActive

    Scaffold(
        containerColor = ScreenBackground,
        topBar = { AppTopBar("WebLock Lite") },
        bottomBar = { AppBottomBar(Routes.HOME, onTabClick) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = Primary,
                contentColor = White
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Add site")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = Dimens.Medium,
                top = Dimens.Medium,
                end = Dimens.Medium,
                bottom = Dimens.FabSpace   // space so the + button does not cover the last card
            ),
            verticalArrangement = Arrangement.spacedBy(Dimens.Small)
        ) {
            item {
                SwitchCard(
                    title = if (blocking) "Blocking is ON" else "Blocking is OFF",
                    subtitle = if (blocking) "$activeCount sites are being blocked" else "Blocking is paused",
                    checked = blocking,
                    onCheckedChange = { BlockingController.setBlocking(it) }
                )
            }
            if (sites.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Outlined.Info,
                        title = "No sites yet",
                        message = "Tap the + button to add your first website."
                    )
                }
            } else {
                items(sites, key = { it.id }) { site ->
                    SiteCard(
                        site = site,
                        onClick = { onSiteClick(site.id) },
                        onToggle = { SiteStore.update(site.copy(active = it)) }
                    )
                }
            }
        }
    }
}
