package com.example.weblocklite.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.weblocklite.data.SiteStore
import com.example.weblocklite.ui.components.AppDropdown
import com.example.weblocklite.ui.components.AppTextField
import com.example.weblocklite.ui.components.AppTopBar
import com.example.weblocklite.ui.components.PrimaryButton
import com.example.weblocklite.ui.components.SecondaryButton
import com.example.weblocklite.ui.components.SwitchCard
import com.example.weblocklite.ui.theme.Dimens
import com.example.weblocklite.ui.theme.ScreenBackground

private val DomainPattern = Regex("^[a-z0-9-]+(\\.[a-z0-9-]+)+$")

// Screen 5: Add / Edit Site (siteId = -1 means a new site)
@Composable
fun SiteFormScreen(
    siteId: Int,
    onBack: () -> Unit
) {
    val existing = remember(siteId) { SiteStore.find(siteId) }
    val isEdit = existing != null

    var domain by rememberSaveable(siteId) { mutableStateOf(existing?.domain ?: "") }
    var category by rememberSaveable(siteId) {
        mutableStateOf(existing?.category ?: SiteStore.categories.first())
    }
    var note by rememberSaveable(siteId) { mutableStateOf(existing?.note ?: "") }
    var active by rememberSaveable(siteId) { mutableStateOf(existing?.active ?: true) }
    var domainError by remember { mutableStateOf<String?>(null) }

    // Check the form. If it is OK, update the list and go back.
    val onSave: () -> Unit = {
        val clean = domain.trim().lowercase()
        val error: String? = when {
            clean.isEmpty() -> "Domain cannot be empty"
            !DomainPattern.matches(clean) -> "Enter a valid domain, for example youtube.com"
            SiteStore.sites.any { it.domain == clean && it.id != existing?.id } ->
                "This site is already in the list"
            else -> null
        }
        if (error != null) {
            domainError = error
        } else {
            if (existing != null) {
                SiteStore.update(
                    existing.copy(
                        domain = clean,
                        category = category,
                        note = note.trim(),
                        active = active
                    )
                )
            } else {
                SiteStore.add(clean, category, note.trim(), active)
            }
            onBack()
        }
    }

    Scaffold(
        containerColor = ScreenBackground,
        topBar = { AppTopBar(if (isEdit) "Edit Site" else "Add Site", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Dimens.Medium),
            verticalArrangement = Arrangement.spacedBy(Dimens.Medium)
        ) {
            AppTextField(
                label = "Domain",
                value = domain,
                onValueChange = {
                    domain = it
                    domainError = null
                },
                hint = "Example: youtube.com",
                errorText = domainError
            )
            AppDropdown(
                label = "Category",
                selected = category,
                options = SiteStore.categories,
                onSelected = { category = it }
            )
            AppTextField(
                label = "Note (optional)",
                value = note,
                onValueChange = { note = it },
                singleLine = false,
                minLines = 3
            )
            SwitchCard(
                title = "Block this site",
                subtitle = "Turn off to keep it in the list without blocking",
                checked = active,
                onCheckedChange = { active = it }
            )
            PrimaryButton("Save", onClick = onSave)
            SecondaryButton("Cancel", onClick = onBack)
        }
    }
}
