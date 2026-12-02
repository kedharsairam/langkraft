package com.kedharsairam.langkraft.presentation.screens

import com.kedharsairam.langkraft.presentation.theme.bottomBarReserve

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.kedharsairam.langkraft.presentation.components.KTopBar
import com.kedharsairam.langkraft.presentation.theme.LocalPalette
import com.kedharsairam.langkraft.presentation.theme.LgBody
import com.kedharsairam.langkraft.presentation.theme.Spacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Full content attribution, read from the bundled asset — no network. */
@Composable
fun CreditsScreen(onBack: () -> Unit) {
    val C = LocalPalette.current
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }
    var failed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val result = withContext(Dispatchers.IO) {
            try { context.assets.open("ATTRIBUTION.txt").bufferedReader().use { it.readText() } }
            catch (e: Exception) { null }
        }
        if (result == null) failed = true else text = result
    }
    Column(Modifier.fillMaxSize().background(C.Ground)) {
        KTopBar("Credits", onBack = onBack)
        if (failed) {
            Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                Text("Credits could not be loaded.", style = LgBody, color = C.Muted)
            }
        } else if (text.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                CircularProgressIndicator(color = C.Accent)
            }
        } else {
            Text(text, style = LgBody, color = C.Muted,
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.Screen, vertical = Spacing.M).bottomBarReserve())
        }
    }
}
