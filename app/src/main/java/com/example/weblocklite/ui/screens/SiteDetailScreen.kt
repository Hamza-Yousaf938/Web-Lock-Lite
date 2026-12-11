package com.example.weblocklite.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.example.weblocklite.data.SiteStore
import com.example.weblocklite.ui.components.AppTopBar
import com.example.weblocklite.ui.components.CategoryTag
import com.example.weblocklite.ui.components.ConfirmDialog
import com.example.weblocklite.ui.components.DangerButton
import com.example.weblocklite.ui.components.EmptyState
import com.example.weblocklite.ui.components.SecondaryButton
import com.example.weblocklite.ui.components.appSwitchColors
import com.example.weblocklite.ui.theme.BorderGrey
import com.example.weblocklite.ui.theme.Dimens
import com.example.weblocklite.ui.theme.ScreenBackground
import com.example.weblocklite.ui.theme.TextGrey
import com.example.weblocklite.ui.theme.White

// Screen 6: Site Detail
@Composable
fun SiteDetailScreen(
    siteId: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val site = SiteStore.find(siteId)
    var showDelete by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ScreenBackground,
        topBar = { AppTopBar(site?.domain ?: "Site", onBack = onBack) }
    ) { padding ->
        if (site == null) {
            EmptyState(
                icon = Icons.Outlined.Info,
                title = "Site not found",
                message = "This site is not in the list.",
                modifier = Modifier.padding(padding)
            )
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(Dimens.Medium),
                verticalArrangement = Arrangement.spacedBy(Dimens.Medium)
            ) {
                // Top card: name, category and on/off switch
                DetailCard {
                    Text(site.domain, style = MaterialTheme.typography.headlineSmall)
                    CategoryTag(site.category)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = Dimens.MinTouch),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (site.active) "Blocked" else "Not blocked",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = site.active,
                            onCheckedChange = { SiteStore.update(site.copy(active = it)) },
                            colors = appSwitchColors()
                        )
                    }
                }

                // Information card
                DetailCard {
                    InfoRow("Added on", site.dateAdded)
                    InfoRow("Blocked attempts", site.attempts.toString())
                    InfoRow("Last blocked", site.lastBlocked)
                    Text("Note", style = MaterialTheme.typography.labelSmall, color = TextGrey)
                    Text(
                        text = site.note.ifEmpty { "No note" },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                SecondaryButton("Edit", onClick = onEdit)
                DangerButton("Delete", onClick = { showDelete = true })
            }
        }
    }

    if (showDelete && site != null) {
        ConfirmDialog(
            title = "Delete ${site.domain}?",
            message = "This site will be removed from your list.",
            confirmText = "Delete",
            onConfirm = {
                showDelete = false
                SiteStore.delete(site.id)
                onBack()
            },
            onDismiss = { showDelete = false }
        )
    }
}

// White card that stacks its content in a column
@Composable
private fun DetailCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.CornerRadius),
        color = White,
        border = BorderStroke(Dimens.BorderWidth, BorderGrey)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.Medium),
            verticalArrangement = Arrangement.spacedBy(Dimens.Small)
        ) {
            content()
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextGrey)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.End
        )
    }
}
