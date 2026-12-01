package com.kedharsairam.langkraft.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.kedharsairam.langkraft.presentation.components.KTopBar
import com.kedharsairam.langkraft.presentation.theme.*

/** Privacy, stated plainly. One opt-in network check; no data collected. */
@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    val C = LocalPalette.current
    Column(Modifier.fillMaxSize().background(C.Ground)) {
        KTopBar("Privacy", onBack = onBack)
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.Screen).padding(bottom = Spacing.BarReserve)) {
            Spacer(Modifier.height(Spacing.S))
            Text("LangKraft collects no data.", style = LgTitle2, color = C.Ink)
            Spacer(Modifier.height(Spacing.M))
            Text("Your languages, starred phrases and settings are stored only on this device, " +
                "in app-private storage. There are no accounts, analytics, ads or trackers, " +
                "and nothing is sent anywhere automatically.",
                style = LgBody, color = C.Muted)
            Spacer(Modifier.height(Spacing.L))
            Text("One network permission.", style = LgHeadline, color = C.Ink)
            Spacer(Modifier.height(Spacing.S))
            Text("The only permission is INTERNET, used solely when you tap “Check for updates” " +
                "in About. That request asks GitHub for the latest public release. No personal " +
                "or device data is sent. The language content works entirely offline.",
                style = LgBody, color = C.Muted)
            Spacer(Modifier.height(Spacing.L))
            Text("What is stored here.", style = LgHeadline, color = C.Ink)
            Spacer(Modifier.height(Spacing.S))
            Text("Your starred phrases, sound-check acknowledgements, last opened language, " +
                "lesson positions, and accessibility choices. All of it lives in app-private " +
                "storage on this device. There is no account and no server copy. You can " +
                "export it to a file or import it back from Options.",
                style = LgBody, color = C.Muted)
            Spacer(Modifier.height(Spacing.L))
            Text("App backups are disabled.", style = LgHeadline, color = C.Ink)
            Spacer(Modifier.height(Spacing.S))
            Text("Phrase content and the bundled fonts and icons ship inside the APK. " +
                "Credits and licenses are listed under About.",
                style = LgBody, color = C.Muted)
            Spacer(Modifier.height(Spacing.Xl))
        }
    }
}
