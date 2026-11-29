package com.kedharsairam.langkraft.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import com.kedharsairam.langkraft.presentation.components.KTopBar
import com.kedharsairam.langkraft.presentation.components.OptionCard
import com.kedharsairam.langkraft.presentation.components.OptionItem
import com.kedharsairam.langkraft.presentation.theme.*
import com.kedharsairam.langkraft.presentation.theme.LocalPalette

/** Static guide — how to read a phrase and why the app is built this way. */
@Composable
fun GuideScreen(onBack: () -> Unit) {
    val C = LocalPalette.current
    Column(Modifier.fillMaxSize().background(C.Ground)) {
        KTopBar("Guide", onBack = onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.Screen)) {
            Spacer(Modifier.height(Spacing.S))

            OptionCard("Reading a phrase", listOf(
                { GuideItem("CAPITAL LETTERS", "Mark the syllable you should stress. " +
                    "OH-lah, not oh-LAH.") },
                { GuideItem("Hyphens", "Separate syllables so the rhythm is visible. " +
                    "Read each part evenly.") },
                { GuideItem("Gold italic line", "The you-say: a plain-English approximation of " +
                    "how the word sounds. Say it as written — it is not the target language's spelling.") },
                { GuideItem("The star", "Marks a phrase as hard. Starred phrases collect in the " +
                    "Hard tab, where you can review only those.") }
            ))
            Spacer(Modifier.height(Spacing.M))

            OptionCard("Why it works this way", listOf(
                { GuideItem("No audio", "Listening practice happens outside the app. Every phrase " +
                    "is written so you can read it aloud without sound.") },
                { GuideItem("No native scripts", "This is a romanization-only phrasebook. You read " +
                    "Latin letters, not the target language's writing system.") },
                { GuideItem("No quizzes or scores", "This is a reference, not a course. There are no " +
                    "streaks, points or badges.") },
                { GuideItem("Why languages are split", "Committed languages are ready to use. " +
                    "Bench languages are prepared but not yet verified to the same standard.") },
                { GuideItem("Why numbers use a language picker", "Numbers asks you to pick a " +
                    "language first, so the reference you open is always the one you meant — " +
                    "no ambiguity from a stale last-opened language.") }
            ))
            Spacer(Modifier.height(Spacing.Xl))
        }
    }
}

@Composable
private fun GuideItem(term: String, body: String) {
    val C = LocalPalette.current
    OptionItem(
        title = buildAnnotatedString {
            withStyle(SpanStyle(color = C.Accent, fontWeight = FontWeight.SemiBold)) { append(term) }
        },
        body = body
    )
}
