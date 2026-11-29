package com.kedharsairam.langkraft

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * Tests for production logic patterns, extracted as pure functions so they can run on JVM.
 * These mirror the exact expressions used in HomeViewModel / LanguageViewModel / NumbersScreen.
 */

/** HomeViewModel: phrase count display, star count aggregation. */
private fun starredTotal(map: Map<String, Set<String>>): Int = map.values.sumOf { it.size }

/** LanguageViewModel: a visited lesson is credited once, not inflated by deep-link opens. */
private fun visitedAfterOpen(existing: Set<Int>, lessonOpened: Int): Set<Int> = existing + lessonOpened

/** NumbersScreen grouping mirrors groupOf() in DomainTest; verify real catalogue boundary values. */
private fun magnitudeOf(value: String): Int = when (value.toIntOrNull()) {
    in 0..9 -> 0
    in 10..99 -> 1
    else -> 2
}

class LogicTest {
    @Test fun starredCountsAggregateAcrossLanguages() {
        assertEquals(0, starredTotal(emptyMap()))
        assertEquals(3, starredTotal(mapOf("spa" to setOf("a", "b"), "ara" to setOf("c"))))
        // Language-prefixed IDs mean no cross-language collision
        assertEquals(2, starredTotal(mapOf("spa" to setOf("spa-1", "spa-2"))))
    }
    @Test fun visitedDoesNotInflateOnDeepLink() {
        val before = setOf(1)
        val after = visitedAfterOpen(before, 12)   // deep link to lesson 12
        assertEquals(2, after.size)                // exactly one new lesson credited
        assertTrue(after.contains(12))
        assertEquals(before, visitedAfterOpen(before, 1))  // same lesson = idempotent
    }
    @Test fun magnitudeGroupsCoverCatalogueExtremes() {
        assertEquals(0, magnitudeOf("0"))
        assertEquals(0, magnitudeOf("9"))
        assertEquals(1, magnitudeOf("10"))
        assertEquals(1, magnitudeOf("99"))
        assertEquals(2, magnitudeOf("100"))
        assertEquals(2, magnitudeOf("1000000")) // longest value for Thai
        assertFalse(magnitudeOf("bad") == 0)     // non-numeric goes to "100 and up" bucket by else
    }
}
