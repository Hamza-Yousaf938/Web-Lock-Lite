package com.example.weblocklite.data

import android.content.ContentValues
import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// All database code is here (CRUD + statistics). The UI never talks to SQL directly.
class SiteRepository(context: Context) {

    private val helper = SiteDatabase(context)

    // ---------- Read ----------

    fun getAll(): List<Site> {
        val list = ArrayList<Site>()
        val sql = """
            SELECT s.id, s.domain, s.category, s.note, s.date_added, s.active,
                   (SELECT COUNT(*) FROM block_events e WHERE e.site_id = s.id) AS attempts,
                   (SELECT MAX(e.blocked_at) FROM block_events e WHERE e.site_id = s.id) AS last_blocked
            FROM sites s
            ORDER BY s.id DESC
        """.trimIndent()
        helper.readableDatabase.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Site(
                        id = c.getInt(0),
                        domain = c.getString(1),
                        category = c.getString(2),
                        note = c.getString(3),
                        dateAdded = formatDate(c.getLong(4)),
                        attempts = c.getInt(6),
                        lastBlocked = if (c.isNull(7)) "Never" else formatLast(c.getLong(7)),
                        active = c.getInt(5) == 1
                    )
                )
            }
        }
        return list
    }

    // ---------- Create / Update / Delete ----------

    // Returns false if the domain already exists or the insert failed
    fun insert(domain: String, category: String, note: String, active: Boolean): Boolean {
        val values = ContentValues().apply {
            put("domain", domain)
            put("category", category)
            put("note", note)
            put("date_added", System.currentTimeMillis())
            put("active", if (active) 1 else 0)
        }
        return helper.writableDatabase.insert("sites", null, values) != -1L
    }

    fun update(id: Int, domain: String, category: String, note: String, active: Boolean): Boolean {
        val values = ContentValues().apply {
            put("domain", domain)
            put("category", category)
            put("note", note)
            put("active", if (active) 1 else 0)
        }
        return try {
            helper.writableDatabase.update("sites", values, "id = ?", arrayOf(id.toString())) > 0
        } catch (e: Exception) {
            false
        }
    }

    fun delete(id: Int) {
        // block_events rows of this site are deleted too (ON DELETE CASCADE)
        helper.writableDatabase.delete("sites", "id = ?", arrayOf(id.toString()))
    }

    fun deleteAll() {
        val db = helper.writableDatabase
        db.delete("block_events", null, null)
        db.delete("sites", null, null)
    }

    // ---------- Blocked attempts ----------

    fun addBlockEvent(siteId: Int, time: Long) {
        val values = ContentValues().apply {
            put("site_id", siteId)
            put("blocked_at", time)
        }
        helper.writableDatabase.insert("block_events", null, values)
    }

    fun clearEvents() {
        helper.writableDatabase.delete("block_events", null, null)
    }

    // Number of blocked attempts for each of the last 7 days (oldest first, today last)
    fun last7Days(): Pair<List<String>, List<Int>> {
        val letters = listOf("S", "M", "T", "W", "T", "F", "S") // Calendar.SUNDAY = 1
        val starts = ArrayList<Long>()
        val days = ArrayList<String>()
        for (back in 6 downTo 0) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -back)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            starts.add(cal.timeInMillis)
            days.add(letters[cal.get(Calendar.DAY_OF_WEEK) - 1])
        }
        val counts = IntArray(7)
        helper.readableDatabase.rawQuery(
            "SELECT blocked_at FROM block_events WHERE blocked_at >= ?",
            arrayOf(starts[0].toString())
        ).use { c ->
            while (c.moveToNext()) {
                val t = c.getLong(0)
                for (i in 6 downTo 0) {
                    if (t >= starts[i]) {
                        counts[i]++
                        break
                    }
                }
            }
        }
        return Pair(days, counts.toList())
    }

    // ---------- Text formatting ----------

    private fun formatDate(time: Long): String =
        SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date(time))

    private fun formatLast(time: Long): String {
        val then = Calendar.getInstance().apply { timeInMillis = time }
        val today = Calendar.getInstance()
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val clock = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date(time))
        return when {
            sameDay(then, today) -> "Today, $clock"
            sameDay(then, yesterday) -> "Yesterday, $clock"
            else -> formatDate(time)
        }
    }

    private fun sameDay(a: Calendar, b: Calendar): Boolean =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
}
