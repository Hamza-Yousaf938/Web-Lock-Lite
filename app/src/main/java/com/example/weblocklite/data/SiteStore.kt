package com.example.weblocklite.data

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// Holds the data the screens show. Every change is written to the SQLite database
// first (through SiteRepository), then the list on screen is reloaded from it.
// So the database is the single source of truth and data survives a restart.
object SiteStore {

    val categories = listOf("Social", "Video", "Games", "News")

    // State read by the screens
    val sites = mutableStateListOf<Site>()
    var weekDays by mutableStateOf(listOf<String>())
        private set
    var weekValues by mutableStateOf(listOf<Int>())
        private set
    var blockingActive by mutableStateOf(false)
        private set
    var vpnPermissionGranted by mutableStateOf(false)

    private lateinit var repo: SiteRepository
    private lateinit var prefs: SharedPreferences
    private val mainHandler = Handler(Looper.getMainLooper())

    // domain -> site id, only for sites that are switched on (read by the VPN thread)
    @Volatile
    private var blockedIds: Map<String, Int> = emptyMap()

    // Call once when the app (or the VPN service) starts
    @Synchronized
    fun init(context: Context) {
        if (::repo.isInitialized) return
        val app = context.applicationContext
        repo = SiteRepository(app)
        prefs = app.getSharedPreferences("weblock_settings", Context.MODE_PRIVATE)
        blockingActive = prefs.getBoolean("blocking_enabled", false)
        reload()
    }

    // Read everything from the database again
    fun reload() {
        sites.clear()
        sites.addAll(repo.getAll())
        blockedIds = sites.filter { it.active }.associate { it.domain to it.id }
        val (days, values) = repo.last7Days()
        weekDays = days
        weekValues = values
    }

    fun find(id: Int): Site? = sites.firstOrNull { it.id == id }

    // ---------- Create / Update / Delete ----------

    fun add(domain: String, category: String, note: String, active: Boolean): Boolean {
        val ok = repo.insert(domain, category, note, active)
        reload()
        return ok
    }

    fun update(site: Site): Boolean {
        val ok = repo.update(site.id, site.domain, site.category, site.note, site.active)
        reload()
        return ok
    }

    fun delete(id: Int) {
        repo.delete(id)
        reload()
    }

    fun clearAll() {
        repo.deleteAll()
        reload()
    }

    fun resetStats() {
        repo.clearEvents()
        reload()
    }

    fun totalAttempts(): Int = sites.sumOf { it.attempts }

    // ---------- Blocking setting ----------

    fun setBlockingEnabled(enabled: Boolean) {
        blockingActive = enabled
        prefs.edit().putBoolean("blocking_enabled", enabled).apply()
    }

    // ---------- Used by the VPN service (runs on another thread) ----------

    // Returns the id of the blocked site that matches this domain, or null.
    // "www.facebook.com" matches the site "facebook.com".
    fun matchBlockedSiteId(name: String): Int? {
        for ((domain, id) in blockedIds) {
            if (name == domain || name.endsWith(".$domain")) return id
        }
        return null
    }

    // Save one blocked attempt and refresh the screens
    fun recordBlock(siteId: Int) {
        repo.addBlockEvent(siteId, System.currentTimeMillis())
        mainHandler.post { reload() }
    }
}
