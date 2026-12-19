package com.example.weblocklite.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// SQLite database (stored on the phone). Two tables:
//   sites        - the blocked websites
//   block_events - one row each time a blocked website was stopped
class SiteDatabase(context: Context) :
    SQLiteOpenHelper(context, "weblock.db", null, 1) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        // needed so ON DELETE CASCADE works
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE sites (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                domain TEXT NOT NULL UNIQUE,
                category TEXT NOT NULL,
                note TEXT NOT NULL DEFAULT '',
                date_added INTEGER NOT NULL,
                active INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE block_events (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                site_id INTEGER NOT NULL,
                blocked_at INTEGER NOT NULL,
                FOREIGN KEY (site_id) REFERENCES sites(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_events_site ON block_events(site_id)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Version 1 only. If the schema changes later, add migration steps here.
        db.execSQL("DROP TABLE IF EXISTS block_events")
        db.execSQL("DROP TABLE IF EXISTS sites")
        onCreate(db)
    }
}
