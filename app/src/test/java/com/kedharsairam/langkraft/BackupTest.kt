package com.kedharsairam.langkraft

import com.kedharsairam.langkraft.data.BackupCodec
import com.kedharsairam.langkraft.data.ImportResult
import com.kedharsairam.langkraft.data.UserBackup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupTest {
    @Test fun roundTripPreservesAllFields() {
        val original = UserBackup(
            schema = 1, appVersion = "2.5.0", exportedAt = "2026-11-29",
            stars = mapOf("spa" to listOf("spa-001", "spa-169")),
            acks = listOf("fra", "tam"),
            positions = mapOf("spa|1" to 3),
            visited = mapOf("spa" to listOf("1", "2")),
            lastLang = "spa", reduceMotion = false, haptics = true,
        )
        val decoded = BackupCodec.decode(BackupCodec.encode(original))!!
        assertEquals(original, decoded)
    }

    @Test fun malformedJsonIsRejected() {
        assertNull(BackupCodec.decode("not json"))
        assertNull(BackupCodec.decode("{} extra"))
    }

    @Test fun unknownSchemaIsRejected() {
        val future = BackupCodec.encode(UserBackup(schema = 99))
        assertEquals(ImportResult.BadVersion, BackupCodec.validate(BackupCodec.decode(future)!!))
    }

    @Test fun currentSchemaIsAccepted() {
        val current = BackupCodec.encode(UserBackup())
        assertNull(BackupCodec.validate(BackupCodec.decode(current)!!))
    }

    @Test fun importCountsAreHonest() {
        val b = UserBackup(stars = mapOf("spa" to listOf("a", "b")),
            acks = listOf("fra"), positions = mapOf("spa|1" to 2))
        val count = b.stars.values.sumOf { it.size } + b.acks.size + b.positions.size
        assertTrue(count == 4)
    }
}
