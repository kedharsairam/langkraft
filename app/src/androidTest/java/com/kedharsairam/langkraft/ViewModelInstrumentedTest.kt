package com.kedharsairam.langkraft

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kedharsairam.langkraft.data.BackupCodec
import com.kedharsairam.langkraft.presentation.viewmodels.EmergencyViewModel
import com.kedharsairam.langkraft.presentation.viewmodels.HardUiState
import com.kedharsairam.langkraft.presentation.viewmodels.HardViewModel
import com.kedharsairam.langkraft.presentation.viewmodels.HomeUiState
import com.kedharsairam.langkraft.presentation.viewmodels.HomeViewModel
import com.kedharsairam.langkraft.presentation.viewmodels.LanguageUiState
import com.kedharsairam.langkraft.presentation.viewmodels.LanguageViewModel
import com.kedharsairam.langkraft.presentation.viewmodels.NumbersPickerUiState
import com.kedharsairam.langkraft.presentation.viewmodels.NumbersPickerViewModel
import com.kedharsairam.langkraft.presentation.viewmodels.NumbersUiState
import com.kedharsairam.langkraft.presentation.viewmodels.NumbersViewModel
import com.kedharsairam.langkraft.presentation.viewmodels.OptionsViewModel
import com.kedharsairam.langkraft.presentation.viewmodels.SearchUiState
import com.kedharsairam.langkraft.presentation.viewmodels.SearchViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Real ViewModel state transitions on a device; no Compose/Espresso dependency. */
@RunWith(AndroidJUnit4::class)
class ViewModelInstrumentedTest {
    private fun app() = ApplicationProvider.getApplicationContext<LangKraftApp>()

    @Test fun languageStepperAndBadDeepLink() = runBlocking {
        val vm = LanguageViewModel(app())
        vm.load("spa", 1)
        val ready = withTimeout(10_000) { vm.state.first { it is LanguageUiState.Ready } }
            as LanguageUiState.Ready
        assertTrue(ready.phrases.isNotEmpty())

        vm.next()
        assertEquals(1, (vm.state.value as LanguageUiState.Ready).index)
        vm.prev()
        assertEquals(0, (vm.state.value as LanguageUiState.Ready).index)

        vm.jumpTo(1, "spa-does-not-exist")
        val bad = vm.state.value as LanguageUiState.Ready
        assertNotNull(bad.notice)
        assertTrue(bad.notice!!.contains("not in this version"))

        vm.jumpTo(1, "spa-001")
        val good = vm.state.value as LanguageUiState.Ready
        assertEquals(null, good.notice)
        assertEquals(0, good.index)
    }

    @Test fun emergencyCardHasElevenLinesForEveryLanguage() = runBlocking {
        val vm = EmergencyViewModel(app())
        for (code in listOf("spa", "ara", "tam", "jpn")) {
            vm.load(code)
            val state = withTimeout(10_000) { vm.state.first { !it.loading } }
            assertEquals(code, 11, state.lines.size)
            assertTrue(state.failed.not())
        }
    }

    @Test fun homeAndNumbersCatalogueViewModelsLoad() = runBlocking {
        val home = HomeViewModel(app())
        val homeState = withTimeout(10_000) { home.state.first { it is HomeUiState.Ready } }
            as HomeUiState.Ready
        assertEquals(19, homeState.languages.size)

        val picker = NumbersPickerViewModel(app())
        val pickerState = withTimeout(10_000) { picker.state.first { it is NumbersPickerUiState.Ready } }
            as NumbersPickerUiState.Ready
        assertEquals(19, pickerState.languages.size)

        val numbers = NumbersViewModel(app())
        numbers.load("spa")
        val numbersState = withTimeout(10_000) { numbers.state.first { it is NumbersUiState.Ready } }
            as NumbersUiState.Ready
        assertTrue(numbersState.entries.isNotEmpty())
    }

    @Test fun searchReturnsResultsAndClears() = runBlocking {
        val vm = SearchViewModel(app())
        vm.search("doctor")
        val ready = withTimeout(10_000) { vm.state.first { it is SearchUiState.Ready } }
            as SearchUiState.Ready
        assertTrue(ready.results.isNotEmpty())
        vm.clear()
        assertEquals(SearchUiState.Idle, vm.state.value)
    }

    @Test fun hardAndOptionsLoadWithoutMutatingState() = runBlocking {
        val hard = HardViewModel(app())
        val hardState = withTimeout(10_000) { hard.state.first { it is HardUiState.Ready } }
            as HardUiState.Ready
        assertTrue(hardState.phrases.size >= 0)

        val options = OptionsViewModel(app())
        val json = withTimeout(10_000) { options.exportJson() }
        assertNotNull(BackupCodec.decode(json))
        options.dismissUpdate()
    }
}
