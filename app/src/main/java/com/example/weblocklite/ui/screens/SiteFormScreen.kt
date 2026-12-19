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

// Validation rules
private const val MAX_DOMAIN_LENGTH = 100
private const val MAX_NOTE_LENGTH = 200
// example: youtube.com, www.bbc.co.uk (letters, digits, hyphens, ends with a real extension)
private val DomainPattern = Regex("^([a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?\\.)+[a-z]{2,}$")

// Makes "https://www.YouTube.com/watch?v=1" become "youtube.com"
private fun cleanDomain(input: String): String {
    var d = input.trim().lowercase()
    d = d.removePrefix("https://").removePrefix("http://")
    d = d.substringBefore("/").substringBefore("?").substringBefore("#").substringBefore(":")
    d = d.removePrefix("www.")
    return d
}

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
    var noteError by remember { mutableStateOf<String?>(null) }

    // Check the form. If it is OK, save to the database and go back.
    val onSave: () -> Unit = {
        val clean = cleanDomain(domain)
        val problem: String? = when {
            clean.isEmpty() -> "Domain cannot be empty"
            clean.length > MAX_DOMAIN_LENGTH -> "Domain is too long (maximum $MAX_DOMAIN_LENGTH characters)"
            !DomainPattern.matches(clean) -> "Enter a valid domain, for example youtube.com"
            SiteStore.sites.any { it.domain == clean && it.id != existing?.id } ->
                "This site is already in the list"
            else -> null
        }
        val noteProblem: String? =
            if (note.trim().length > MAX_NOTE_LENGTH) {
                "Note is too long (maximum $MAX_NOTE_LENGTH characters)"
            } else null

        domainError = problem
        noteError = noteProblem

        if (problem == null && noteProblem == null) {
            val saved = if (existing != null) {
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
            if (saved) {
                onBack()
            } else {
                domainError = "Could not save this site. Please try again."
            }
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
                onValueChange = {
                    note = it
                    noteError = null
                },
                hint = "${note.length}/$MAX_NOTE_LENGTH",
                errorText = noteError,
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
