package com.mhyddnn.mubarokappmobile.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
    )

    /**
     * Antrean sinkron yang belum terkirim harus selamat melewati migration 3 → 4.
     */
    @Test
    fun migrate3To4_keepsSyncQueue_andCreatesVisitTables() {
        // 1. Buat DB versi 3, isi satu baris di sync_queue.
        helper.createDatabase(DB, 3).use { db ->
            db.execSQL(
                "INSERT INTO sync_queue (id, owner, kind, path, body, createdAt, status, method) " +
                        "VALUES ('k1', 'a', 'visit-create', 'visit', '{}', 0, 'PENDING', 'POST')",
            )
        }

        // 2. Jalankan migrasi 3 → 4, lalu validasi schema cocok dengan 4.json.
        helper.runMigrationsAndValidate(DB, 4, true, MIGRATION_3_4).use { db: SupportSQLiteDatabase ->
            // 3. Baris antrean lama harus tetap ada.
            db.query("SELECT COUNT(*) FROM sync_queue").use { c ->
                c.moveToFirst()
                assertEquals(1, c.getInt(0))
            }

            // 4. Tabel baru harus bisa ditulisi.
            db.execSQL(
                "INSERT INTO visit_cache (owner, id, position, json) " +
                        "VALUES ('a', 1, 0, '{}')",
            )
            db.execSQL(
                "INSERT INTO visit_master_cache (owner, json) VALUES ('a', '{}')",
            )
        }
    }

    private companion object {
        const val DB = "migration-test"
    }
}