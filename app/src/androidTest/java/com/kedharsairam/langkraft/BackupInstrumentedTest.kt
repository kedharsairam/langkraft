package com.kedharsairam.langkraft

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kedharsairam.langkraft.data.ImportResult
import com.kedharsairam.langkraft.data.UserStateRepository
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Real DataStore round-trip on a device; restores the original state afterwards. */
@RunWith(AndroidJUnit4::class)
class BackupInstrumentedTest {
    @Test fun importThenExportRoundTrip() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val repo = UserStateRepository(ctx)
        val before = repo.exportBackup()

        val payload = """{"schema":1,"stars":{"spa":["spa-001","spa-169"]},""" +
            """"acks":["fra"],"positions":{"spa|1":4},"visited":{"spa":["1","2"]},""" +
            """"lastLang":"spa","haptics":true}"""
        val result = repo.importBackup(payload, false)
        assertTrue(result is ImportResult.Ok)

        val after = repo.exportBackup()
        assertTrue(after.contains("spa-001"))
        assertTrue(after.contains("spa-169"))
        assertTrue(after.contains("\"fra\""))
        assertTrue(after.contains("spa|1"))
        assertTrue(after.contains("\"lastLang\":\"spa\""))

        // Bad files must be rejected without touching state.
        assertTrue(repo.importBackup("not json", true) is ImportResult.BadFile)
        assertTrue(repo.importBackup("""{"schema":99}""", true) is ImportResult.BadVersion)

        // Restore exactly what was there before this test ran.
        repo.importBackup(before, false)
        assertTrue(repo.exportBackup() == before)
    }

    @Test fun recentsPersistNewestFirstAndSurviveExport() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val repo = UserStateRepository(ctx)
        val before = repo.exportBackup()
        repo.importBackup("""{"schema":1}""", false)   // clear leftover recents from manual device use
        repo.saveLastLang("spa")
        repo.saveLastLang("fra")
        val recent = repo.recentLangs().first()
        assertEquals("fra", recent.first())
        assertTrue("spa" in recent)
        assertTrue(repo.exportBackup().contains("\"recentLangs\":\"fra,spa\""))
        repo.importBackup(before, false)
        assertTrue(repo.exportBackup() == before)
    }

    @Test fun concurrentWritesKeepBothRecentLanguages() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val repo = UserStateRepository(ctx)
        val before = repo.exportBackup()
        repo.importBackup("""{"schema":1}""", false)
        coroutineScope {
            launch { repo.saveLastLang("spa") }
            launch { repo.saveLastLang("fra") }
        }
        val recent = repo.recentLangs().first()
        assertTrue(recent.containsAll(listOf("spa", "fra")))
        assertEquals(2, recent.size)
        repo.importBackup(before, false)
        assertTrue(repo.exportBackup() == before)
    }
}
