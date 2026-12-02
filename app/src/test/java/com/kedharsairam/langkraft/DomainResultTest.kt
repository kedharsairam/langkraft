package com.kedharsairam.langkraft

import com.kedharsairam.langkraft.domain.DomainResult
import com.kedharsairam.langkraft.domain.ErrorReason
import com.kedharsairam.langkraft.domain.fold
import com.kedharsairam.langkraft.domain.getOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Result pattern: UI never receives an exception, only Success or a typed Error. */
class DomainResultTest {
    @Test fun successExposesData() {
        assertEquals("ok", DomainResult.Success("ok").getOrNull())
    }

    @Test fun errorHasNoData() {
        assertNull(DomainResult.Error(ErrorReason.MissingAsset).getOrNull())
    }

    @Test fun foldCallsSuccessOnly() {
        var success = 0; var error = 0
        DomainResult.Success(1).fold({ success += it }, { error++ })
        assertEquals(1, success); assertEquals(0, error)
    }

    @Test fun foldCallsErrorOnly() {
        var success = 0; var error = 0
        DomainResult.Error(ErrorReason.Empty("nothing")).fold({ success++ }, { error++ })
        assertEquals(0, success); assertEquals(1, error)
    }

    @Test fun malformedCarriesDetail() {
        val reason = ErrorReason.MalformedJson("bad line 4")
        assertEquals("bad line 4", (reason as ErrorReason.MalformedJson).detail)
    }

    @Test fun unknownCarriesDetail() {
        val reason = ErrorReason.Unknown("zzz")
        assertEquals("zzz", (reason as ErrorReason.Unknown).detail)
    }

    @Test fun emptyCarriesWhat() {
        val reason = ErrorReason.Empty("catalog")
        assertEquals("catalog", (reason as ErrorReason.Empty).what)
    }

    @Test fun missingAssetIsSingleton() {
        assertEquals(ErrorReason.MissingAsset, ErrorReason.MissingAsset)
    }
}
