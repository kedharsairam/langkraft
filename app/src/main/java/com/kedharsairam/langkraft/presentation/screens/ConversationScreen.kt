package com.kedharsairam.langkraft.presentation.screens

import com.kedharsairam.langkraft.presentation.theme.LocalBottomBarReserve
import com.kedharsairam.langkraft.presentation.theme.bottomBarReserve

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kedharsairam.langkraft.domain.SITUATIONS
import com.kedharsairam.langkraft.domain.sourceLabel
import com.kedharsairam.langkraft.presentation.components.KStepper
import com.kedharsairam.langkraft.presentation.components.KTopBar
import com.kedharsairam.langkraft.presentation.components.SignalRow
import com.kedharsairam.langkraft.presentation.components.StarToggle
import com.kedharsairam.langkraft.presentation.theme.LocalPalette
import com.kedharsairam.langkraft.presentation.theme.Spacing
import com.kedharsairam.langkraft.presentation.viewmodels.LanguageUiState
import com.kedharsairam.langkraft.presentation.viewmodels.LanguageViewModel

/**
 * Read-only conversation kit: a short ordered sequence drawn from the situation's existing phrases.
 * Nothing is generated and nothing asks the learner to retrieve anything.
 */
@Composable
fun ConversationScreen(
    code: String,
    situation: String,
    onBack: () -> Unit,
    vm: LanguageViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val C = LocalPalette.current
    LaunchedEffect(code) { vm.load(code, 1) }
    var index by rememberSaveable(code + situation) { mutableIntStateOf(0) }

    when (val s = state) {
        LanguageUiState.Loading -> Box(Modifier.fillMaxSize().background(C.Ground), Alignment.Center) {
            CircularProgressIndicator(color = C.Accent)
        }
        else -> {
            val phrases = (s as? LanguageUiState.Ready)?.phrases.orEmpty()
            val lessons = SITUATIONS.firstOrNull { it.name == situation }?.lessonIds.orEmpty().sorted()
            val steps = lessons.flatMap { theme -> phrases.filter { it.theme == theme }.take(3) }
            val safe = index.coerceIn(0, (steps.size - 1).coerceAtLeast(0))
            val phrase = steps.getOrNull(safe)

            Column(Modifier.fillMaxSize().background(C.Ground)) {
                KTopBar("Conversation · $situation", onBack,
                    actions = {
                        if (phrase != null) StarToggle(phrase.id in (s as LanguageUiState.Ready).starred,
                            { vm.toggleStar(phrase.id) })
                    })
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    if (phrase == null) {
                        Text("No phrases in this kit yet.", style = com.kedharsairam.langkraft.presentation.theme.LgBody,
                            color = C.Muted, modifier = Modifier.padding(Spacing.Screen))
                    } else {
                        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                            .padding(horizontal = Spacing.Screen)
                            .bottomBarReserve()) {
                            Text("${safe + 1} / ${steps.size}",
                                style = com.kedharsairam.langkraft.presentation.theme.LgFootnote, color = C.Accent)
                            Spacer(Modifier.height(Spacing.M))
                            SignalRow(
                                english = phrase.english,
                                romanization = phrase.romanization,
                                youSay = phrase.youSay,
                                tip = phrase.soundTip,
                                note = phrase.note,
                                meta = "${sourceLabel(phrase.source)} · ${phrase.checked}"
                            )
                        }
                    }
                }
                KStepper(safe + 1, steps.size.coerceAtLeast(1),
                    { if (safe > 0) index = safe - 1 },
                    { if (safe < steps.lastIndex) index = safe + 1 },
                    Modifier.padding(horizontal = Spacing.Screen))
                Spacer(Modifier.height(LocalBottomBarReserve.current + Spacing.S))
            }
        }
    }
}
