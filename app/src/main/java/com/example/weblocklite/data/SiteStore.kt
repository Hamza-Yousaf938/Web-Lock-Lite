package com.example.weblocklite.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// Hard-coded demo data kept in memory only.
// Nothing is saved: when the app closes, the list goes back to the demo list.
// In Assignment 3 this file is replaced by a Room database.
object SiteStore {

    val categories = listOf("Social", "Video", "Games", "News")

    // Last 7 days (Mon to Sun) for the Statistics screen
    val weekDays = listOf("M", "T", "W", "T", "F", "S", "S")
    val weekValues = listOf(5, 8, 3, 9, 6, 10, 5)

    var blockingEnabled by mutableStateOf(true)

    val sites = mutableStateListOf<Site>().apply { addAll(demoSites()) }

    private var nextId = 9

    private fun demoSites(): List<Site> = listOf(
        Site(1, "facebook.com", "Social", "Only after study hours", "05 Oct 2026", 12, "Today, 4:20 PM", true),
        Site(2, "youtube.com", "Video", "Only after study hours", "12 Oct 2026", 14, "Today, 4:20 PM", true),
        Site(3, "instagram.com", "Social", "", "13 Oct 2026", 9, "Yesterday, 9:10 PM", true),
        Site(4, "reddit.com", "Social", "Open only after 9 PM", "20 Oct 2026", 0, "Never", false),
        Site(5, "tiktok.com", "Video", "", "22 Oct 2026", 6, "2 days ago", true),
        Site(6, "roblox.com", "Games", "Distracts me in exam week", "28 Oct 2026", 3, "3 days ago", true),
        Site(7, "epicgames.com", "Games", "", "01 Nov 2026", 2, "Last week", false),
        Site(8, "geo.tv", "News", "Check news only at night", "05 Nov 2026", 0, "Never", true)
    )

    fun find(id: Int): Site? = sites.firstOrNull { it.id == id }

    fun add(domain: String, category: String, note: String, active: Boolean) {
        sites.add(
            0,
            Site(nextId++, domain, category, note, "06 Dec 2026", 0, "Never", active)
        )
    }

    fun update(site: Site) {
        val index = sites.indexOfFirst { it.id == site.id }
        if (index >= 0) sites[index] = site
    }

    fun delete(id: Int) {
        sites.removeAll { it.id == id }
    }

    fun clearAll() {
        sites.clear()
    }

    fun resetStats() {
        for (i in sites.indices) {
            sites[i] = sites[i].copy(attempts = 0)
        }
    }

    fun resetDemoData() {
        sites.clear()
        sites.addAll(demoSites())
        nextId = 9
        blockingEnabled = true
    }

    fun totalAttempts(): Int = sites.sumOf { it.attempts }
}
