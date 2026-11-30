package com.kedharsairam.langkraft

import com.kedharsairam.langkraft.data.compareVersions
import com.kedharsairam.langkraft.data.parseChecksum
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Version ordering is a pure function; mistakes here ship the wrong update prompt. */
class UpdateRepositoryTest {
    @Test fun numericNotLexical() {
        assertTrue(compareVersions("1.10.0", "1.9.2") > 0)
        assertTrue(compareVersions("2.2.0", "10.0.0") < 0)
    }

    @Test fun leadingVAndBuildMetadataAreIgnored() {
        assertEquals(0, compareVersions("v2.2.0", "V2.2.0+meta.7"))
        assertTrue(compareVersions("v2.3.0", "2.2.0") > 0)
    }

    @Test fun prereleaseRanksBelowItsRelease() {
        assertTrue(compareVersions("2.3.0-rc1", "2.3.0") < 0)
        assertTrue(compareVersions("2.3.0", "2.3.0-rc1") > 0)
        assertTrue(compareVersions("2.3.0-rc2", "2.3.0-rc1") > 0)
        // A prerelease of a future version must not be offered as an update.
        assertTrue(compareVersions("2.3.0-rc1", "2.2.0") > 0)
    }

    @Test fun equalVersionsCompareEqual() {
        for (v in listOf("2.2.0", "v2.2.0", "V2.2.0+1", "2.2", "2.2.0.0")) {
            assertEquals(v, 0, compareVersions(v, "2.2.0"))
        }
    }

    @Test fun orderingIsAntisymmetricAndTransitive() {
        val versions = listOf("1.9.9", "1.10.0", "2.0.0-rc1", "2.0.0", "2.0.1", "10.0.0")
        for (a in versions) {
            assertEquals(a, 0, compareVersions(a, a))
            for (b in versions) {
                val ab = compareVersions(a, b)
                val ba = compareVersions(b, a)
                assertTrue("$a vs $b", (ab == 0 && ba == 0) || ab == -ba)
                for (c in versions) {
                    if (ab < 0 && compareVersions(b, c) < 0) assertTrue(compareVersions(a, c) < 0)
                }
            }
        }
    }
    @Test fun checksumParsingReadsTheRightAsset() {
        val sums = "abc123  app-release.apk\ndef456  RELEASE-VERIFY.txt\n"
        assertEquals("abc123", parseChecksum(sums, "app-release.apk"))
        assertEquals("def456", parseChecksum(sums, "RELEASE-VERIFY.txt"))
        assertEquals("", parseChecksum(sums, "missing.apk"))
    }

}
