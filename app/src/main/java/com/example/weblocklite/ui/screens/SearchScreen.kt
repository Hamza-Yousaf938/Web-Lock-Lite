package com.example.weblocklite.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.weblocklite.data.SiteStore
import com.example.weblocklite.navigation.Routes
import com.example.weblocklite.ui.components.AppBottomBar
import com.example.weblocklite.ui.components.AppDropdown
import com.example.weblocklite.ui.components.AppTextField
import com.example.weblocklite.ui.components.AppTopBar
import com.example.weblocklite.ui.components.CategoryChip
import com.example.weblocklite.ui.components.EmptyState
import com.example.weblocklite.ui.components.SiteCard
import com.example.weblocklite.ui.theme.Dimens
import com.example.weblocklite.ui.theme.ScreenBackground
import com.example.weblocklite.ui.theme.TextGrey

private val sortOptions = listOf("Newest first", "Name A-Z")

// Screen 2: Search and Filter
@Composable
fun SearchScreen(
    onTabClick: (String) -> Unit,
    onSiteClick: (Int) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("All") }
    var status by rememberSaveable { mutableStateOf("Any") }
    var sort by rememberSaveable { mutableStateOf(sortOptions.first()) }

    val filtered = SiteStore.sites
        .filter { it.domain.contains(query.trim(), ignoreCase = true) }
        .filter { category == "All" || it.category == category }
        .filter {
            when (status) {
                "Active" -> it.active
                "Inactive" -> !it.active
                else -> true
            }
        }
    val results = if (sort == "Name A-Z") {
        filtered.sortedBy { it.domain }
    } else {
        filtered.sortedByDescending { it.id }
    }

    // Small X button inside the search box, shown only when there is text
    val clearIcon: @Composable () -> Unit = {
        IconButton(onClick = { query = "" }) {
            Icon(Icons.Outlined.Close, contentDescription = "Clear search")
        }
    }

    Scaffold(
        containerColor = ScreenBackground,
        topBar = { AppTopBar("Search") },
        bottomBar = { AppBottomBar(Routes.SEARCH, onTabClick) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(Dimens.Medium),
            verticalArrangement = Arrangement.spacedBy(Dimens.Small)
        ) {
            item {
                AppTextField(
                    label = "Search by domain",
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = Icons.Outlined.Search,
                    trailingIcon = if (query.isNotEmpty()) clearIcon else null
                )
            }
            item {
                Text("Category", style = MaterialTheme.typography.labelSmall, color = TextGrey)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Small)
                ) {
                    (listOf("All") + SiteStore.categories).forEach { name ->
                        CategoryChip(
                            label = name,
                            selected = category == name,
                            onClick = { category = name }
                        )
                    }
                }
            }
            item {
                Text("Status", style = MaterialTheme.typography.labelSmall, color = TextGrey)
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Small)) {
                    listOf("Active", "Inactive").forEach { name ->
                        CategoryChip(
                            label = name,
                            selected = status == name,
                            onClick = { status = if (status == name) "Any" else name }
                        )
                    }
                }
            }
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Medium)
                ) {
                    AppDropdown(
                        label = "Sort by",
                        selected = sort,
                        options = sortOptions,
                        onSelected = { sort = it },
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${results.size} results",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextGrey
                    )
                }
            }
            if (results.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Outlined.Info,
                        title = "No sites found",
                        message = "Try a different search or filter."
                    )
                }
            } else {
                items(results, key = { it.id }) { site ->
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
