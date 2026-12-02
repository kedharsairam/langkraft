package com.kedharsairam.langkraft

import compose.icons.TablerIcons
import compose.icons.tablericons.World
import compose.icons.tablericons.Search
import compose.icons.tablericons.Star
import compose.icons.tablericons.Settings

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import com.kedharsairam.langkraft.presentation.components.glass.GlassBox
import com.kedharsairam.langkraft.presentation.components.glass.GlassContainer
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.kedharsairam.langkraft.navigation.*
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.toRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kedharsairam.langkraft.data.UserStateRepository
import com.kedharsairam.langkraft.presentation.components.LangBottomBar
import com.kedharsairam.langkraft.presentation.components.LangTab
import com.kedharsairam.langkraft.presentation.screens.OptionsScreen
import com.kedharsairam.langkraft.presentation.screens.NumbersPickerScreen
import com.kedharsairam.langkraft.presentation.screens.EmergencyScreen
import com.kedharsairam.langkraft.presentation.screens.EmergencyLanguagesScreen
import com.kedharsairam.langkraft.presentation.screens.GuideScreen
import com.kedharsairam.langkraft.presentation.screens.PrivacyScreen
import com.kedharsairam.langkraft.presentation.screens.CreditsScreen
import com.kedharsairam.langkraft.presentation.screens.ConversationScreen
import com.kedharsairam.langkraft.presentation.screens.HardScreen
import com.kedharsairam.langkraft.presentation.screens.HomeScreen
import com.kedharsairam.langkraft.presentation.screens.LanguageScreen
import com.kedharsairam.langkraft.presentation.screens.NumbersScreen
import com.kedharsairam.langkraft.presentation.screens.SearchScreen
import com.kedharsairam.langkraft.presentation.theme.LangKraftTheme
import com.kedharsairam.langkraft.presentation.theme.LocalPalette
import com.kedharsairam.langkraft.presentation.theme.LangColors
import com.kedharsairam.langkraft.presentation.theme.LocalHighContrast
import com.kedharsairam.langkraft.presentation.theme.LgMotion
import com.kedharsairam.langkraft.presentation.theme.LocalBottomBarReserve
import com.kedharsairam.langkraft.presentation.theme.LocalReduceMotionOverride
import com.kedharsairam.langkraft.presentation.components.LocalHapticsEnabled
import com.kedharsairam.langkraft.presentation.viewmodels.PreferencesViewModel
import com.kedharsairam.langkraft.presentation.theme.enterHorizontal
import com.kedharsairam.langkraft.presentation.theme.exitHorizontal
import com.kedharsairam.langkraft.presentation.theme.rememberReduceMotion
import com.kedharsairam.langkraft.presentation.theme.rememberReduceMotionAsState
import kotlinx.coroutines.flow.first

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = androidx.activity.SystemBarStyle.dark(0xFF0A1220.toInt()),
            navigationBarStyle = androidx.activity.SystemBarStyle.dark(0xFF0A1220.toInt())
        )
        setContent {
            val prefs: PreferencesViewModel = viewModel()
            val prefState by prefs.state.collectAsStateWithLifecycle()
            val systemReduce = rememberReduceMotionAsState()
            val effectiveReduce = if (prefState.followSystemMotion) systemReduce else prefState.reduceMotion
            val context = androidx.compose.ui.platform.LocalContext.current
            val hc = android.provider.Settings.Secure.getString(
                context.contentResolver, "high_text_contrast_enabled") == "1"
            val palette: com.kedharsairam.langkraft.presentation.theme.KraftPalette =
                if (hc) LangColors.HighContrast else LangColors
            LangKraftTheme {
                androidx.compose.runtime.CompositionLocalProvider(
                    LocalReduceMotionOverride provides effectiveReduce,
                    LocalHapticsEnabled provides prefState.haptics,
                    LocalHighContrast provides hc,
                    LocalPalette provides palette
                ) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        LangKraftNav(onExit = { this@MainActivity.finishAffinity() })
                    }
                }
            }
        }
    }
}

/** Left-to-right position in the app, used to give every navigation a meaningful direction. */
private fun navOrder(route: Any?): Int = when (route) {
    is Home -> 0
    is Language -> 1
    is Search -> 2
    is Hard -> 3
    is NumbersLanguages, is Numbers -> 4
    is Options -> 5
    is Credits, is Guide -> 6
    else -> 6
}

/** Tab taps reset to their root so Back never loops through stale screens. */
private fun NavHostController.openTab(route: Any) {
    navigate(route) {
        // Official multi-back-stack tab pattern: each tab keeps its own stack.
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun LangKraftNav(onExit: () -> Unit) {
    val navContext = androidx.compose.ui.platform.LocalContext.current
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    var confirmExit by rememberSaveable { mutableStateOf(false) }
    val reduceMotion = rememberReduceMotion()  // reads the provided override
    var briefingDismissed by rememberSaveable { mutableStateOf(setOf<String>()) }
    val app = androidx.compose.ui.platform.LocalContext.current.applicationContext as LangKraftApp
    val repo = remember { UserStateRepository(app) }
    val wideNav = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp >= 600.dp
    val barDensity = androidx.compose.ui.platform.LocalDensity.current
    var barReserve by remember { mutableStateOf(112.dp) }
    val insetPadding = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
    val keyboardVisible = WindowInsets.ime.getBottom(barDensity) > 0
    val effectiveReserve = if (keyboardVisible) 0.dp else barReserve

    val dest = backStack?.destination
    val activeTab = when (dest?.route) {
        com.kedharsairam.langkraft.navigation.Search::class.qualifiedName -> LangTab.SEARCH
        com.kedharsairam.langkraft.navigation.Hard::class.qualifiedName -> LangTab.HARD
        com.kedharsairam.langkraft.navigation.Options::class.qualifiedName,
        com.kedharsairam.langkraft.navigation.Credits::class.qualifiedName,
        com.kedharsairam.langkraft.navigation.Guide::class.qualifiedName,
        com.kedharsairam.langkraft.navigation.Numbers::class.qualifiedName,
        com.kedharsairam.langkraft.navigation.NumbersLanguages::class.qualifiedName -> LangTab.OPTIONS
        else -> LangTab.LANGUAGES
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalBottomBarReserve provides effectiveReserve) {
    GlassContainer(
        modifier = Modifier.fillMaxSize(),
        content = {
    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
            .windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.systemBars.only(androidx.compose.foundation.layout.WindowInsetsSides.Top))
            .imePadding()
    ) {
    val wide = maxWidth >= 600.dp
    Row(modifier = Modifier.fillMaxSize()) {
        if (wide) LangNavRail(current = activeTab, onTab = { tab ->
            when (tab) {
                LangTab.LANGUAGES -> nav.openTab(Home)
                LangTab.SEARCH -> nav.openTab(Search)
                LangTab.HARD -> nav.openTab(Hard)
                LangTab.OPTIONS -> nav.openTab(Options)
            }
        })
        Column(modifier = Modifier.weight(1f)) {
        Box(Modifier.weight(1f)) {
        NavHost(
            navController = nav,
            startDestination = Home::class,
            enterTransition = {
                val forward = navOrder(targetState.destination.route) >= navOrder(initialState.destination.route)
                enterHorizontal(LgMotion.ROUTE, fromRight = forward, reduce = reduceMotion)
            },
            exitTransition = {
                val forward = navOrder(targetState.destination.route) >= navOrder(initialState.destination.route)
                exitHorizontal(LgMotion.CONTENT, toRight = !forward, reduce = reduceMotion)
            },
            popEnterTransition = {
                val forward = navOrder(targetState.destination.route) >= navOrder(initialState.destination.route)
                enterHorizontal(LgMotion.ROUTE, fromRight = forward, reduce = reduceMotion)
            },
            popExitTransition = {
                val forward = navOrder(targetState.destination.route) >= navOrder(initialState.destination.route)
                exitHorizontal(LgMotion.CONTENT, toRight = !forward, reduce = reduceMotion)
            }
        ) {
            composable<Home> {
                HomeScreen(
                    onLang = { code, lesson, phrase -> nav.navigate(Language(code, lesson, phrase)) },
                    onSituation = { code, lesson, section ->
                        nav.navigate(Language(code, lesson, null, section))
                    },
                    onEmergency = { nav.navigate(com.kedharsairam.langkraft.navigation.EmergencyLanguages) }
                )
            }
            composable<Search> {
                SearchScreen(
                    onOpenPhrase = { code, theme, phraseId ->
                        nav.navigate(Language(code, theme, phraseId))
                    },
                    onBack = { nav.popBackStack() }
                )
            }
            composable<Hard> {
                HardScreen(onBack = { nav.popBackStack() })
            }
            composable<Language> { entry ->
                val args = entry.toRoute<Language>()
                val code = args.code
                val lesson = args.lesson
                val phraseId = args.phrase
                LanguageScreen(
                    code = code,
                    onBack = { nav.popBackStack() },
                    onSearch = { nav.openTab(Search) },
                    onHard = { nav.openTab(Hard) },
                    initialLesson = lesson,
                    initialPhraseId = phraseId,
                    initialSection = args.section,
                    onOpenLesson = { theme -> nav.navigate(Language(code, theme)) },
                    onGuide = { nav.navigate(Guide) },
                    onConversation = { langCode, situation -> nav.navigate(Conversation(langCode, situation)) },
                    briefingDismissed = code in briefingDismissed,
                    onBriefingDismiss = { briefingDismissed = briefingDismissed + code }
                )
            }
            composable<Conversation> { entry ->
                val args = entry.toRoute<Conversation>()
                ConversationScreen(code = args.code, situation = args.situation,
                    onBack = { nav.popBackStack() })
            }
            composable<NumbersLanguages> {
                NumbersPickerScreen(
                    onBack = { nav.popBackStack() },
                    onLanguage = { code -> nav.navigate(Numbers(code)) { launchSingleTop = true } }
                )
            }
            composable<Numbers> { entry ->
                val code = entry.toRoute<Numbers>().code
                NumbersScreen(code = code, onBack = { nav.popBackStack() })
            }
            composable<Options> {
                OptionsScreen(
                    languageLabel = "Choose a language first",
                    onNumbers = { nav.navigate(NumbersLanguages) { launchSingleTop = true } },
                    onGuide = { nav.navigate(Guide) },
                    onCredits = { nav.navigate(Credits) },
                    onExit = { confirmExit = true },
                    onPrivacy = { nav.navigate(com.kedharsairam.langkraft.navigation.Privacy) },
                    onResetBriefings = { briefingDismissed = emptySet() },
                    onOpenUrl = { url ->
                        try {
                            navContext.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse(url)))
                        } catch (e: Exception) { /* no browser available */ }
                    }
                )
            }
            composable<Credits> {
                CreditsScreen(onBack = { nav.popBackStack() })
            }
            composable<Guide> {
                GuideScreen(onBack = { nav.popBackStack() })
            }
            composable<com.kedharsairam.langkraft.navigation.EmergencyLanguages> {
                EmergencyLanguagesScreen(
                    onBack = { nav.popBackStack() },
                    onLanguage = { code -> nav.navigate(com.kedharsairam.langkraft.navigation.Emergency(code)) })
            }
            composable<com.kedharsairam.langkraft.navigation.Emergency> { entry ->
                EmergencyScreen(
                    code = entry.toRoute<com.kedharsairam.langkraft.navigation.Emergency>().code,
                    onBack = { nav.popBackStack() })
            }
            composable<com.kedharsairam.langkraft.navigation.Privacy> {
                PrivacyScreen(onBack = { nav.popBackStack() })
            }
        }
        }
        if (confirmExit) {
            AlertDialog(
                onDismissRequest = { confirmExit = false },
                title = { Text("Close LangKraft?") },
                text = { Text("This closes the app. Your languages and starred phrases stay saved.") },
                confirmButton = {
                    TextButton(onClick = { confirmExit = false; onExit() }) { Text("Close app") }
                },
                dismissButton = {
                    TextButton(onClick = { confirmExit = false }) { Text("Cancel") }
                }
            )
        }
        } // Column (content)
        } // Row
    } // BoxWithConstraints
        },
        glassContent = {
        val glassScope = this
        if (!wideNav && !keyboardVisible) {
            Box(
                Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                    .onSizeChanged { size ->
                        barReserve = (size.height / barDensity.density).dp + 16.dp
                    }
                    .windowInsetsPadding(insetPadding)
                    .padding(bottom = 24.dp)
                    .padding(horizontal = 32.dp)
                    .fillMaxWidth()
            ) {
            glassScope.GlassBox(
                modifier = Modifier.fillMaxWidth(),
                blur = 0.95f,
                scale = 0.12f,
                centerDistortion = 0f,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(50.dp),
                elevation = 8.dp,
                tint = Color.White.copy(alpha = 0.38f),
                darkness = 0.12f,
                warpEdges = 0.22f,
            ) {
                LangBottomBar(
                    current = activeTab,
                    onTab = { tab ->
                        when (tab) {
                            LangTab.LANGUAGES -> nav.openTab(Home)
                            LangTab.SEARCH -> nav.openTab(Search)
                            LangTab.HARD -> nav.openTab(Hard)
                            LangTab.OPTIONS -> nav.openTab(Options)
                        }
                    },
                    onLanguagesLongPress = {
                        confirmExit = false
                        nav.navigate(Home) {
                            popUpTo<Home> { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }
            }
        }
        }
    )
    } // bar metrics

} // LangKraftNav

/** Left rail for wide windows — same four destinations as the bottom bar. */
@Composable
private fun LangNavRail(current: LangTab, onTab: (LangTab) -> Unit) {
    val C = LocalPalette.current
    val haptics = com.kedharsairam.langkraft.presentation.components.rememberKraftHaptics()
    Column(Modifier.fillMaxHeight().width(88.dp)
        .background(C.Surface),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(24.dp))
        listOf(LangTab.LANGUAGES, LangTab.SEARCH, LangTab.HARD, LangTab.OPTIONS).forEach { tab ->
            val tint = if (tab == current) C.Accent
                       else C.Muted
            Box(Modifier.size(64.dp, 56.dp)
                .clickable(role = androidx.compose.ui.semantics.Role.Tab,
                    onClick = { haptics.tick(); onTab(tab) })
                .semantics { selected = tab == current },
                Alignment.Center) {
                when (tab) {
                    LangTab.LANGUAGES -> androidx.compose.material3.Icon(TablerIcons.World,
                        contentDescription = "Languages", modifier = Modifier.size(24.dp), tint = tint)
                    LangTab.SEARCH -> androidx.compose.material3.Icon(TablerIcons.Search,
                        contentDescription = "Search", modifier = Modifier.size(24.dp), tint = tint)
                    LangTab.HARD -> androidx.compose.material3.Icon(TablerIcons.Star,
                        contentDescription = "Hard", modifier = Modifier.size(24.dp), tint = tint)
                    LangTab.OPTIONS -> androidx.compose.material3.Icon(TablerIcons.Settings,
                        contentDescription = "Options", modifier = Modifier.size(24.dp), tint = tint)
                }
            }
        }
    }
}
