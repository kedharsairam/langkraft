package com.kedharsairam.langkraft

import com.kedharsairam.langkraft.domain.SITUATIONS
import com.kedharsairam.langkraft.domain.chunkRows
import com.kedharsairam.langkraft.domain.sourceLabel
import com.kedharsairam.langkraft.domain.stressChunks
import org.junit.Assert.assertEquals
import org.junit.Test

class ReadingTest {
    @Test fun stressChunksMarkCapsOnly() {
        assertEquals(listOf("OH" to true, "lah" to false), stressChunks("OH-lah"))
        assertEquals(listOf("nee" to false, "ngeh" to false, "PEH" to true),
            stressChunks("nee-ngeh-PEH"))
    }

    @Test fun stressChunksIgnoreEmptyPieces() {
        assertEquals(listOf("HOLA" to true), stressChunks("HOLA-"))
    }

    @Test fun provenanceLabelsAreHonest() {
        assertEquals("Wikivoyage", sourceLabel("Wikivoyage: Spanish phrasebook (CC BY-SA 4.0)"))
        assertEquals("LangKraft authored", sourceLabel("LangKraft authored"))
    }

    @Test fun situationsCoverTheLockedLessonSet() {
        assertEquals(7, SITUATIONS.size)
        val all = SITUATIONS.flatMap { it.lessonIds }
        assertEquals(all.size, all.toSet().size)
        assertEquals(35, all.size)
    }

    @Test fun gridRowsKeepOrderAndHandleRemainder() {
        val rows = chunkRows(('a'..'f').toList(), 2)
        assertEquals(listOf(listOf('a', 'b'), listOf('c', 'd'), listOf('e', 'f')), rows)
        assertEquals(listOf(listOf('a', 'b', 'c'), listOf('d', 'e', 'f')),
            chunkRows(('a'..'f').toList(), 3))
        assertEquals(emptyList<List<Char>>(), chunkRows(emptyList<Char>(), 2))
    }
}
