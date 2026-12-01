package com.kedharsairam.langkraft

import com.kedharsairam.langkraft.domain.orderRecent
import org.junit.Assert.assertEquals
import org.junit.Test

/** Home's Recently used section: pure ordering rules, no Android runtime. */
class RecentsTest {
    private val catalog = listOf("spa", "fra", "hin", "jpn", "ara")

    @Test fun newestFirstIsPreserved() {
        assertEquals(listOf("fra", "hin", "jpn"),
            orderRecent(listOf("fra", "hin", "jpn"), null, catalog))
    }

    @Test fun continuingLanguageIsExcludedButDoesNotShiftTheOthers() {
        assertEquals(listOf("fra", "hin"),
            orderRecent(listOf("spa", "fra", "hin"), "spa", catalog))
    }

    @Test fun unknownCodesAreDropped() {
        assertEquals(listOf("fra", "jpn"),
            orderRecent(listOf("fra", "zzz", "jpn"), null, catalog))
    }

    @Test fun duplicatesCollapseWithoutFillingTheLimitWithRepeatRows() {
        assertEquals(listOf("fra", "hin"),
            orderRecent(listOf("fra", "fra", "hin"), null, catalog))
    }

    @Test fun hardCapIsThree() {
        assertEquals(listOf("spa", "fra", "hin"),
            orderRecent(listOf("spa", "fra", "hin", "jpn", "ara"), null, catalog))
    }

    @Test fun emptyInputsStayEmpty() {
        assertEquals(emptyList<String>(), orderRecent(emptyList(), null, catalog))
        assertEquals(emptyList<String>(), orderRecent(listOf("spa"), "spa", catalog))
    }
}
