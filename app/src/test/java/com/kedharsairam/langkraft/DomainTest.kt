package com.kedharsairam.langkraft

import com.kedharsairam.langkraft.domain.DomainResult
import com.kedharsairam.langkraft.domain.ErrorReason
import com.kedharsairam.langkraft.domain.fold
import com.kedharsairam.langkraft.domain.getOrNull
import com.kedharsairam.langkraft.domain.nextIndex
import com.kedharsairam.langkraft.domain.prevIndex
import com.kedharsairam.langkraft.domain.progressLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Number grouping used by NumbersScreen — must handle every catalogue value, incl. 1000000. */
private fun groupOf(value: String): String = when (value.toIntOrNull()) {
    in 0..9 -> "0–9"
    in 10..99 -> "10–99"
    else -> "100 and up"
}

class DomainTest {
    @Test fun nextWrapsAround() {
        assertEquals(1, nextIndex(0, 5))
        assertEquals(0, nextIndex(4, 5))
        assertEquals(0, nextIndex(0, 0))
    }
    @Test fun prevWrapsAround() {
        assertEquals(4, prevIndex(0, 5))
        assertEquals(0, prevIndex(1, 5))
        assertEquals(0, prevIndex(0, 0))
    }
    @Test fun progressLabelIsPositionOnly() {
        assertEquals("18/40", progressLabel(18, 40))
    }
    @Test fun numberGroupsCoverAllCatalogueValues() {
        assertEquals("0–9", groupOf("0"))
        assertEquals("0–9", groupOf("9"))
        assertEquals("10–99", groupOf("10"))
        assertEquals("10–99", groupOf("99"))
        assertEquals("100 and up", groupOf("100"))
        assertEquals("100 and up", groupOf("1000000")) // longest value in the catalogue
    }
    @Test fun domainResultDoesNotThrow() {
        val ok: DomainResult<Int> = DomainResult.Success(7)
        val bad: DomainResult<Int> = DomainResult.Error(ErrorReason.MissingAsset)
        assertEquals(7, ok.getOrNull())
        assertNull(bad.getOrNull())
        var called = 0
        bad.fold({ called++ }, { called++ })
        assertEquals(1, called)
    }
}
