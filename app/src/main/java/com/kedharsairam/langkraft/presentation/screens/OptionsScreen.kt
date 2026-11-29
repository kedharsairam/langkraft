package com.kedharsairam.langkraft.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kedharsairam.langkraft.BuildConfig
import com.kedharsairam.langkraft.presentation.components.*
import com.kedharsairam.langkraft.presentation.theme.*
import com.kedharsairam.langkraft.presentation.theme.LocalPalette
import com.kedharsairam.langkraft.presentation.viewmodels.OptionsViewModel
import com.kedharsairam.langkraft.presentation.viewmodels.PreferencesViewModel
import compose.icons.TablerIcons
import compose.icons.tablericons.Book
import compose.icons.tablericons.Calculator
import compose.icons.tablericons.Logout
import compose.icons.tablericons.Rotate

/** Options tab root: Reference, Guide, Your data, About, Accessibility, Exit. */
@Composable
fun OptionsScreen(
    languageLabel: String,
    onNumbers: () -> Unit,
    onGuide: () -> Unit,
    onCredits: () -> Unit,
    onExit: () -> Unit,
    vm: OptionsViewModel = viewModel(),
    prefs: PreferencesViewModel = viewModel()
) {
    val C = LocalPalette.current
    val state by vm.state.collectAsStateWithLifecycle()
    val prefState by prefs.state.collectAsStateWithLifecycle()
    var confirmReset by rememberSaveable { mutableStateOf(false) }
    val optionsHaptics = rememberKraftHaptics()

    Column(Modifier.fillMaxSize().background(C.Ground)) {
        KTopBar("Options")
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.Screen)) {
            Spacer(Modifier.height(Spacing.S))

            OptionCard("Reference", listOf(
                { OptionRow(TablerIcons.Calculator, "Numbers", languageLabel, onClick = onNumbers) },
                { OptionRow(TablerIcons.Book, "How to read phrases",
                    "Notation, hard phrases and app rules", onClick = onGuide) }
            ))
            Spacer(Modifier.height(Spacing.L))

            OptionCard("Your data", listOf(
                {
                    OptionRow(title = "Starred phrases", subtitle = "In your Hard pile",
                        trailing = { Text("${state.starredCount}", style = LgFootnote, color = C.Accent) },
                        navigational = false, onClick = {})
                },
                {
                    OptionRow(TablerIcons.Rotate, "Reset sound checks",
                        if (state.ackedCount == 0) "None acknowledged" else "${state.ackedCount} acknowledged",
                        onClick = { confirmReset = true })
                },
                {
                    OptionItem(buildAnnotatedString {
                        withStyle(SpanStyle(color = C.Accent)) { append("Privacy") }
                    }, "All data stays on this device. No network permission, no analytics, " +
                        "no backup. The APK requests no permissions at all.")
                }
            ))
            Spacer(Modifier.height(Spacing.L))

            // About at the end of the informational sections.
            OptionCard("About", listOf(
                {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = Spacing.Xs)) {
                        BrandMark(44.dp)
                        Spacer(Modifier.width(Spacing.S))
                        Text(buildAnnotatedString {
                            withStyle(SpanStyle(color = C.Ink)) { append("Lang") }
                            withStyle(SpanStyle(color = C.Accent)) { append("Kraft") }
                        }, style = LgWordmark)
                    }
                },
                {
                    OptionItem(buildAnnotatedString {
                        withStyle(SpanStyle(color = C.Ink)) {
                            append("19 languages · 35 lessons · Works offline")
                        }
                    }, "Version ${BuildConfig.VERSION_NAME}")
                },
                { OptionRow(title = "Credits", subtitle = "Sources and licenses", onClick = onCredits) }
            ))
            Spacer(Modifier.height(Spacing.L))

            // Accessibility — persisted preferences, not ad-hoc system reads (research P0).
            OptionCard("Accessibility", listOf(
                {
                    CycleRow(
                        title = "Reduce motion",
                        subtitle = when {
                            prefState.followSystemMotion -> "Follow system"
                            prefState.reduceMotion -> "On"
                            else -> "Off"
                        },
                        value = when {
                            prefState.followSystemMotion -> "System"
                            prefState.reduceMotion -> "On"
                            else -> "Off"
                        },
                        onClick = {
                            optionsHaptics.tick()
                            when {
                                prefState.followSystemMotion -> prefs.setReduceMotion(true)
                                prefState.reduceMotion -> prefs.setReduceMotion(false)
                                else -> prefs.followSystemMotion()
                            }
                        }
                    )
                },
                {
                    ToggleRow(
                        title = "Haptics",
                        checked = prefState.haptics,
                        onToggle = { prefs.setHaptics(!prefState.haptics) }
                    )
                }
            ))
            Spacer(Modifier.height(Spacing.L))

            OptionCard("Exit", listOf {
                OptionRow(TablerIcons.Logout, "Exit app", "Close LangKraft",
                    destructive = true, onClick = onExit)
            })
            Spacer(Modifier.height(Spacing.Xl))
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset sound checks?", style = LgTitle2, color = C.Ink) },
            text = { Text("The pre-flight briefings will appear again for every language. " +
                "Nothing else is changed.", style = LgBody, color = C.Muted) },
            confirmButton = {
                TextButton(onClick = { optionsHaptics.firm(); vm.resetSoundChecks(); confirmReset = false }) {
                    Text("Reset")
                }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String? = null, checked: Boolean, onToggle: () -> Unit) {
    val C = LocalPalette.current
    Row(Modifier.fillMaxWidth().heightIn(min = Spacing.MinTap)
        .clickable(role = androidx.compose.ui.semantics.Role.Switch, onClick = onToggle)
        .semantics { stateDescription = if (checked) "On" else "Off" }
        .padding(vertical = Spacing.Xs), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = LgBody, color = C.Ink, maxLines = 1)
            if (subtitle != null) Text(subtitle, style = LgFootnote, color = C.Muted, maxLines = 1)
        }
        Box(Modifier.size(48.dp, 28.dp).background(
            if (checked) C.Accent else C.Border, RoundedCornerShape(14.dp)),
            Alignment.CenterEnd) {
            Box(Modifier.padding(3.dp).size(22.dp).background(
                C.Surface, androidx.compose.foundation.shape.CircleShape))
        }
    }
}

@Composable
private fun CycleRow(title: String, subtitle: String, value: String, onClick: () -> Unit) {
    val C = LocalPalette.current
    OptionRow(title = title, subtitle = subtitle,
        trailing = { Text(value, style = LgFootnote, color = C.Accent) },
        onClick = onClick)
}
