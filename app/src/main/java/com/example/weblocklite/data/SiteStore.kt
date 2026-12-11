
package com.example.weblocklite.data

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import org.json.JSONArray
import org.json.JSONObject

object SiteStore {

    private const val PREFS_NAME = "weblocklite_preferences"
    private const val KEY_SITES = "saved_sites"
    private const val KEY_BLOCKING = "blocking_enabled"
    private const val KEY_NEXT_ID = "next_id"

    private var preferences: android.content.SharedPreferences? = null
    private var initialized = false

    val categories = listOf("Social", "Video", "Games", "News")

    val weekDays = listOf("M", "T", "W", "T", "F", "S", "S")
    val weekValues = listOf(5, 8, 3, 9, 6, 10, 5)

    private val blockingState = mutableStateOf(true)

    var blockingEnabled: Boolean
        get() = blockingState.value
        set(value) {
            blockingState.value = value
            saveData()
        }

    val sites = mutableStateListOf<Site>()

    private var nextId = 9

    // Initialize saved data when the app starts
    fun initialize(context: Context) {
        if (initialized) return

        preferences = context.applicationContext.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val savedSites = preferences?.getString(KEY_SITES, null)

        if (savedSites == null) {
            sites.addAll(demoSites())
            blockingState.value = true
            nextId = 9
            saveData()
        } else {
            try {
                val array = JSONArray(savedSites)

                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)

                    sites.add(
                        Site(
                            id = item.getInt("id"),
                            domain = item.getString("domain"),
                            category = item.getString("category"),
                            note = item.getString("note"),
                            dateAdded = item.getString("dateAdded"),
                            attempts = item.getInt("attempts"),
                            lastBlocked = item.getString("lastBlocked"),
                            active = item.getBoolean("active")
                        )
                    )
                }

                blockingState.value =
                    preferences?.getBoolean(KEY_BLOCKING, true) ?: true

                nextId = preferences?.getInt(
                    KEY_NEXT_ID,
                    (sites.maxOfOrNull { it.id } ?: 0) + 1
                ) ?: 9

            } catch (e: Exception) {
                sites.clear()
                sites.addAll(demoSites())
                blockingState.value = true
                nextId = 9
                saveData()
            }
        }

        initialized = true
    }

    // Save all data permanently
    private fun saveData() {
        val array = JSONArray()

        sites.forEach { site ->
            val item = JSONObject().apply {
                put("id", site.id)
                put("domain", site.domain)
                put("category", site.category)
                put("note", site.note)
                put("dateAdded", site.dateAdded)
                put("attempts", site.attempts)
                put("lastBlocked", site.lastBlocked)
                put("active", site.active)
            }

            array.put(item)
        }

        preferences?.edit()
            ?.putString(KEY_SITES, array.toString())
            ?.putBoolean(KEY_BLOCKING, blockingState.value)
            ?.putInt(KEY_NEXT_ID, nextId)
            ?.apply()
    }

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

    fun find(id: Int): Site? =
        sites.firstOrNull { it.id == id }

    fun add(domain: String, category: String, note: String, active: Boolean) {
        sites.add(
            0,
            Site(nextId++, domain, category, note, "06 Dec 2026", 0, "Never", active)
        )
        saveData()
    }

    fun update(site: Site) {
        val index = sites.indexOfFirst { it.id == site.id }

        if (index >= 0) {
            sites[index] = site
            saveData()
        }
    }

    fun delete(id: Int) {
        sites.removeAll { it.id == id }
        saveData()
    }

    fun clearAll() {
        sites.clear()
        saveData()
    }

    fun resetStats() {
        for (i in sites.indices) {
            sites[i] = sites[i].copy(attempts = 0)
        }
        saveData()
    }

    fun resetDemoData() {
        sites.clear()
        sites.addAll(demoSites())
        nextId = 9
        blockingEnabled = true
        saveData()
    }

    fun totalAttempts(): Int =
        sites.sumOf { it.attempts }
}
