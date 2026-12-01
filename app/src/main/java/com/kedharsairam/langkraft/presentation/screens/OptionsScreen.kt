package com.kedharsairam.langkraft.presentation.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.net.Uri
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

/** Buy Me a Coffee button — centered, brand-width, with the app's own press language. */
@Composable
private fun BmcButton(onClick: () -> Unit) {
    val haptics = rememberKraftHaptics()
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = lgSpring(),
        label = "bmcScale",
    )
    LaunchedEffect(pressed) {
        if (pressed) { delay(150L); pressed = false }
    }
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(com.kedharsairam.langkraft.R.drawable.bmc_button),
            contentDescription = "Support",
            modifier = Modifier
                .width(182.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                    pressed = true
                    haptics.tick()
                    onClick()
                }
        )
    }
}

/** Options tab root: Reference, Guide, Your data, About, Accessibility, Exit. */
@Composable
fun OptionsScreen(
    languageLabel: String,
    onNumbers: () -> Unit,
    onGuide: () -> Unit,
    onCredits: () -> Unit,
    onExit: () -> Unit,
    onPrivacy: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onResetBriefings: () -> Unit,
    vm: OptionsViewModel = viewModel(),
    prefs: PreferencesViewModel = viewModel()
) {
    val C = LocalPalette.current
    val state by vm.state.collectAsStateWithLifecycle()
    val prefState by prefs.state.collectAsStateWithLifecycle()
    var confirmReset by rememberSaveable { mutableStateOf(false) }
    var pendingImport by rememberSaveable { mutableStateOf<String?>(null) }
    var importMessage by rememberSaveable { mutableStateOf("") }
    var expectedChecksum by rememberSaveable { mutableStateOf("") }
    var verifyMessage by rememberSaveable { mutableStateOf("") }
    val optionsHaptics = rememberKraftHaptics()
    val optionsContext = LocalContext.current
    val optionsScope = rememberCoroutineScope()
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) optionsScope.launch {
            val json = vm.exportJson()
            optionsContext.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) optionsScope.launch {
            pendingImport = optionsContext.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
        }
    }
    val verifyLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) optionsScope.launch {
            val actual = sha256Of(optionsContext, uri)
            verifyMessage = when {
                expectedChecksum.isBlank() -> "No checksum published for this release"
                actual == null -> "Could not read the selected file"
                actual.equals(expectedChecksum, true) -> "Checksum matches"
                else -> "Checksum does not match"
            }
        }
    }
    ReloadOnResume { vm.refresh() }

    Column(Modifier.fillMaxSize().background(C.Ground)) {
        KTopBar("Options")
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.Screen).padding(bottom = Spacing.BarReserve)) {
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
                    OptionRow(title = "Export data", subtitle = "Save stars and settings to a file",
                        onClick = { exportLauncher.launch("langkraft-backup.json") })
                },
                {
                    OptionRow(title = "Import data",
                        subtitle = if (importMessage.isNotBlank()) importMessage else "Restore from a saved file",
                        onClick = { importLauncher.launch(arrayOf("application/json")) })
                },
            ))
            Spacer(Modifier.height(Spacing.L))

            // Support — Buy Me a Coffee, same as WallKraft.
            OptionCard("Support", listOf {
                Column(Modifier.fillMaxWidth().padding(vertical = Spacing.S)) {
                    Text("If you enjoy LangKraft, buy me a coffee:",
                        style = LgFootnote, color = C.Muted,
                        modifier = Modifier.padding(bottom = Spacing.S))
                    BmcButton { onOpenUrl("https://buymeacoffee.com/kedhartech") }
                }
            })
            Spacer(Modifier.height(Spacing.L))

            // About at the end of the informational sections.
            OptionCard("About", listOf(
                {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = Spacing.Xs)) {
                        Image(painterResource(com.kedharsairam.langkraft.R.drawable.developer_avatar),
                            contentDescription = "Developer photo",
                            modifier = Modifier.size(44.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp)))
                        Spacer(Modifier.width(Spacing.S))
                        Column {
                            Text("Kedhar", style = LgHeadline, color = C.Ink)
                            Text("Developer & Designer", style = LgFootnote, color = C.Muted)
                        }
                    }
                },
                {
                    OptionItem(buildAnnotatedString {
                        withStyle(SpanStyle(color = C.Ink)) { append("LangKraft") }
                    }, "Version ${BuildConfig.VERSION_NAME} · 19 languages · 35 lessons")
                },
                {
                    OptionRow(title = "Check for updates",
                        subtitle = when {
                            state.checking -> "Checking…"
                            state.update != null -> "Update available"
                            state.noUpdate -> "Up to date"
                            state.noAsset -> "Release found, but no APK attached"
                            state.failure != null -> when (state.failure) {
                                com.kedharsairam.langkraft.data.UpdateCheckResult.Failure.Kind.OFFLINE ->
                                    "Offline — the app works without this check"
                                com.kedharsairam.langkraft.data.UpdateCheckResult.Failure.Kind.RATE_LIMITED ->
                                    "GitHub rate limit — try again later"
                                com.kedharsairam.langkraft.data.UpdateCheckResult.Failure.Kind.SERVER ->
                                    "GitHub unavailable — try again later"
                                com.kedharsairam.langkraft.data.UpdateCheckResult.Failure.Kind.MALFORMED ->
                                    "Unexpected release data"
                                else -> "Check failed. Try again."
                            }
                            else -> "Check GitHub for a newer version"
                        },
                        trailing = {
                            when {
                                state.checking -> CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = C.Accent)
                                state.update != null -> Box(Modifier.size(8.dp)
                                    .background(C.Accent, androidx.compose.foundation.shape.CircleShape))
                            }
                        },
                        onClick = { vm.checkForUpdates() }) },

                { OptionRow(title = "GitHub", subtitle = "kedharsairam/langkraft",
                    onClick = { onOpenUrl("https://github.com/kedharsairam/langkraft") }) },
                { OptionRow(title = "Privacy policy", subtitle = "What the app does with your data",
                    onClick = onPrivacy) },
                { OptionRow(title = "Open-source licenses", subtitle = "Sources, fonts and icons",
                    onClick = onCredits) }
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

    val currentUpdate = state.update
    if (currentUpdate != null) {
        val u = currentUpdate
        AlertDialog(
            onDismissRequest = { /* keep state; user can reopen */ },
            title = { Text("Update available", style = LgTitle2, color = C.Ink) },
            text = {
                Column {
                    Text("Version ${u.version} is available.${if (u.notes.isNotBlank()) "\n\n" + u.notes.take(400) else ""}",
                        style = LgBody, color = C.Muted)
                    if (verifyMessage.isNotBlank()) {
                        Spacer(Modifier.height(Spacing.S))
                        Text(verifyMessage, style = LgFootnote, color = C.Accent)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onOpenUrl(u.apkUrl)
                    vm.dismissUpdate()
                }) { Text("Download") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        expectedChecksum = u.checksum
                        verifyMessage = ""
                        verifyLauncher.launch(arrayOf("*/*"))
                    }) { Text("Verify file") }
                    TextButton(onClick = { vm.dismissUpdate() }) { Text("Later") }
                }
            }
        )
    }

    if (pendingImport != null) {
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text("Restore data", style = LgTitle2, color = C.Ink) },
            text = { Text("Merge keeps what is already here and adds the saved items. " +
                "Replace removes current stars, positions and settings first.",
                style = LgBody, color = C.Muted) },
            confirmButton = {
                TextButton(onClick = {
                    optionsScope.launch {
                        val payload = pendingImport ?: return@launch
                        val result = vm.importJson(payload, true)
                        importMessage = when (result) {
                            is com.kedharsairam.langkraft.data.ImportResult.Ok -> "Restored ${result.entries} items"
                            com.kedharsairam.langkraft.data.ImportResult.BadFile -> "Not a LangKraft backup"
                            com.kedharsairam.langkraft.data.ImportResult.BadVersion -> "Unsupported backup version"
                        }
                        pendingImport = null
                    }
                }) { Text("Merge") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        optionsScope.launch {
                            val payload = pendingImport ?: return@launch
                            val result = vm.importJson(payload, false)
                            importMessage = when (result) {
                                is com.kedharsairam.langkraft.data.ImportResult.Ok -> "Restored ${result.entries} items"
                                com.kedharsairam.langkraft.data.ImportResult.BadFile -> "Not a LangKraft backup"
                                com.kedharsairam.langkraft.data.ImportResult.BadVersion -> "Unsupported backup version"
                            }
                            pendingImport = null
                        }
                    }) { Text("Replace") }
                    TextButton(onClick = { pendingImport = null }) { Text("Cancel") }
                }
            }
        )
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset sound checks?", style = LgTitle2, color = C.Ink) },
            text = { Text("The pre-flight briefings will appear again for every language. " +
                "Nothing else is changed.", style = LgBody, color = C.Muted) },
            confirmButton = {
                TextButton(onClick = {
                    optionsHaptics.firm()
                    vm.resetSoundChecks()
                    onResetBriefings()
                    confirmReset = false
                }) {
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
            Text(title, style = LgBody, color = C.Ink, maxLines = 2)
            if (subtitle != null) Text(subtitle, style = LgFootnote, color = C.Muted, maxLines = 2)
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

private fun sha256Of(context: android.content.Context, uri: android.net.Uri): String? = try {
    val digest = java.security.MessageDigest.getInstance("SHA-256")
    val stream = context.contentResolver.openInputStream(uri) ?: return null
    stream.use { input ->
        val buffer = ByteArray(8192)
        var read = input.read(buffer)
        while (read > 0) {
            digest.update(buffer, 0, read)
            read = input.read(buffer)
        }
    }
    digest.digest().joinToString("") { "%02x".format(it) }
} catch (e: Exception) { null }
