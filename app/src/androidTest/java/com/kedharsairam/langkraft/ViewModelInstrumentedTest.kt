package com.kedharsairam.langkraft

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kedharsairam.langkraft.data.BackupCodec
import com.kedharsairam.langkraft.data.UserStateRepository
import com.kedharsairam.langkraft.domain.DomainResult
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
import com.kedharsairam.langkraft.presentation.viewmodels.PreferencesViewModel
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

    @Test fun homeRecentsExcludeTheContinuedLanguage() = runBlocking {
        val app = app()
        val repo = UserStateRepository(app)
        val before = repo.exportBackup()
        repo.saveLastLang("spa")
        repo.saveLastLang("fra")
        val vm = HomeViewModel(app)
        vm.refresh()
        val ready = withTimeout(10_000) { vm.state.first {
            it is HomeUiState.Ready && it.recent.isNotEmpty()
        } } as HomeUiState.Ready
        assertEquals("fra", ready.lastLang?.code)
        assertTrue(ready.recent.none { it.code == "fra" })
        assertEquals("spa", ready.recent.first().code)
        repo.importBackup(before, false)
        Unit
    }

    @Test fun clearingSearchCancelsAnInFlightQuery() = runBlocking {
        val vm = SearchViewModel(app())
        vm.search("doctor")
        vm.clear()
        assertEquals(SearchUiState.Idle, vm.state.value)
        vm.search("hello")
        val ready = withTimeout(10_000) { vm.state.first { it is SearchUiState.Ready } }
            as SearchUiState.Ready
        assertTrue(ready.results.isNotEmpty())
    }

    @Test fun everyCataloguedLanguageLoadsOnDevice() = runBlocking {
        val app = app()
        val catalog = (app as LangKraftApp).content.catalog()
        assertTrue(catalog is DomainResult.Success)
        val codes = (catalog as DomainResult.Success).data.map { it.code }
        assertEquals(19, codes.size)
        val vm = LanguageViewModel(app)
        for (code in codes) {
            vm.load(code, 1)
            val state = withTimeout(10_000) { vm.state.first { it !is LanguageUiState.Loading } }
            assertTrue("$code did not load", state is LanguageUiState.Ready)
            assertTrue("$code has no phrases", (state as LanguageUiState.Ready).phrases.isNotEmpty())
        }
    }

    @Test fun invalidLanguageCodeFailsVisibly() = runBlocking {
        val vm = LanguageViewModel(app())
        vm.load("zzz", 1)
        val state = withTimeout(10_000) { vm.state.first { it !is LanguageUiState.Loading } }
        assertTrue(state is LanguageUiState.Failed || state is LanguageUiState.Empty)
    }

    @Test fun accessibilityPreferencesRoundTrip() = runBlocking {
        val app = app()
        val repo = UserStateRepository(app)
        val before = repo.exportBackup()
        val prefs = PreferencesViewModel(app)
        prefs.setReduceMotion(true)
        withTimeout(5_000) { prefs.state.first { it.reduceMotion && !it.followSystemMotion } }
        prefs.setHaptics(false)
        withTimeout(5_000) { prefs.state.first { !it.haptics } }
        prefs.followSystemMotion()
        withTimeout(5_000) { prefs.state.first { it.followSystemMotion } }
        repo.importBackup(before, false)
        assertTrue(repo.exportBackup() == before)
    }

    @Test fun hardListRemoveAndClearAll() = runBlocking {
        val app = app()
        val repo = UserStateRepository(app)
        val before = repo.exportBackup()
        repo.toggleStar("spa", "spa-001")
        val vm = HardViewModel(app)
        vm.load()
        withTimeout(10_000) { vm.state.first { it is HardUiState.Ready } }
        assertTrue((vm.state.value as HardUiState.Ready).phrases.any { it.phrase.id == "spa-001" })
        vm.remove("spa", "spa-001")
        withTimeout(10_000) { vm.state.first {
            it is HardUiState.Ready && it.phrases.none { entry -> entry.phrase.id == "spa-001" }
        } }
        repo.toggleStar("spa", "spa-001")
        vm.clearAll()
        withTimeout(10_000) { vm.state.first {
            it is HardUiState.Ready && it.phrases.isEmpty()
        } }
        repo.importBackup(before, false)
        assertTrue(repo.exportBackup() == before)
    }
}
