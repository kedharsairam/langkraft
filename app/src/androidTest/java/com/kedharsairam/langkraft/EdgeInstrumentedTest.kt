package com.kedharsairam.langkraft

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kedharsairam.langkraft.domain.DomainResult
import com.kedharsairam.langkraft.presentation.viewmodels.EmergencyViewModel
import com.kedharsairam.langkraft.presentation.viewmodels.NumbersUiState
import com.kedharsairam.langkraft.presentation.viewmodels.NumbersViewModel
import com.kedharsairam.langkraft.presentation.viewmodels.SearchUiState
import com.kedharsairam.langkraft.presentation.viewmodels.SearchViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Defined outcomes for bad input — no blank screens, no crashes. */
@RunWith(AndroidJUnit4::class)
class EdgeInstrumentedTest {
    private fun app() = ApplicationProvider.getApplicationContext<LangKraftApp>()

    @Test fun unknownEmergencyCodeFailsVisibly() = runBlocking {
        val vm = EmergencyViewModel(app())
        vm.load("zzz")
        val state = withTimeout(10_000) { vm.state.first { !it.loading } }
        assertTrue(state.failed)
        assertTrue(state.lines.isEmpty())
    }

    @Test fun unknownNumbersCodeFailsVisibly() = runBlocking {
        val vm = NumbersViewModel(app())
        vm.load("zzz")
        val state = withTimeout(10_000) { vm.state.first { it !is NumbersUiState.Loading } }
        assertTrue(state is NumbersUiState.Failed)
    }

    @Test fun compareModeReturnsOnePhrasePerLanguage() = runBlocking {
        val vm = SearchViewModel(app())
        vm.search("Hello", compare = true)
        val ready = withTimeout(10_000) { vm.state.first { it is SearchUiState.Ready } }
            as SearchUiState.Ready
        assertTrue(ready.results.isNotEmpty())
        assertTrue(ready.results.all { it.english.equals("Hello", ignoreCase = true) })
        assertEquals(ready.results.size, ready.results.map { it.lang }.distinct().size)
    }
}
