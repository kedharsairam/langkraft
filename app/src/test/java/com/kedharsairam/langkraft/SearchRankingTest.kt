package com.kedharsairam.langkraft

import com.kedharsairam.langkraft.domain.matchingSituationThemes
import com.kedharsairam.langkraft.domain.phraseScore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchRankingTest {
    @Test fun exactEnglishBeatsPartialAndPronunciation() {
        val exact = phraseScore("doctor", "doktor", "DOK-tor", "", 1, "doctor")
        val partial = phraseScore("see a doctor", "see a doktor", "SEE", "", 1, "doctor")
        val spoken = phraseScore("hello", "doctor", "DOK-tor", "", 1, "doctor")
        assertTrue(exact > partial && partial > spoken && spoken > 0)
    }

    @Test fun lessonAndSituationNamesMatch() {
        assertTrue(phraseScore("Hello", "Hola", "OH-lah", "LingoHut L01: Meeting someone", 1, "meeting") > 0)
        assertEquals(4, matchingSituationThemes("Health").size)
    }

    @Test fun blankQueryNeverMatches() {
        assertEquals(0, phraseScore("doctor", "doktor", "DOK", "", 1, "   "))
        assertTrue(matchingSituationThemes("").isEmpty())
    }
}
