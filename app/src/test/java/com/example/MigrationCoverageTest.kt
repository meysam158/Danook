package com.example

import com.example.data.db.AppDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Release guard: registered migrations must form a contiguous chain from
 * schema v1 up to the current database version, so an upgrade can never
 * fall back to wiping child progress.
 */
class MigrationCoverageTest {

    @Test
    fun `migrations cover every version step from 1 to current`() {
        val currentVersion = 2 // keep in sync with @Database(version = ...)
        val steps = AppDatabase.ALL_MIGRATIONS.map { it.startVersion to it.endVersion }.toSet()
        for (v in 1 until currentVersion) {
            assertTrue("Missing migration $v -> ${v + 1}", (v to v + 1) in steps)
        }
        assertEquals(steps.size, AppDatabase.ALL_MIGRATIONS.size)
    }
}
