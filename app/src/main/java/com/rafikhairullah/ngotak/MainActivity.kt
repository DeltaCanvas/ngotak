package com.rafikhairullah.ngotak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rafikhairullah.ngotak.data.AlgCase
import com.rafikhairullah.ngotak.data.AlgType
import com.rafikhairullah.ngotak.data.AppLang
import com.rafikhairullah.ngotak.data.CrossDirMode
import com.rafikhairullah.ngotak.data.CrossMode
import com.rafikhairullah.ngotak.data.CustomAlgMeta
import com.rafikhairullah.ngotak.data.PrefsStore
import com.rafikhairullah.ngotak.data.ProvideAppLang
import com.rafikhairullah.ngotak.data.ThemePresets
import com.rafikhairullah.ngotak.ui.components.EditAlgSheet
import com.rafikhairullah.ngotak.ui.components.FloatingGlassTabBar
import com.rafikhairullah.ngotak.ui.components.NavTab
import com.rafikhairullah.ngotak.ui.components.NotationGuideSheet
import com.rafikhairullah.ngotak.ui.screens.AlgListScreen
import com.rafikhairullah.ngotak.ui.screens.AlgTrainerScreen
import com.rafikhairullah.ngotak.ui.screens.CrossTrainerScreen
import com.rafikhairullah.ngotak.ui.screens.CubePlayerScreen
import com.rafikhairullah.ngotak.ui.screens.HomeScreen
import com.rafikhairullah.ngotak.ui.screens.SettingsScreen
import com.rafikhairullah.ngotak.ui.screens.SplashScreen
import com.rafikhairullah.ngotak.ui.screens.TrainerHubScreen
import com.rafikhairullah.ngotak.ui.theme.NgotakTheme
import com.rafikhairullah.ngotak.ui.theme.ProvideNgotakTheme

private sealed interface AppScreen {
    data object Splash : AppScreen
    data object Home : AppScreen
    data object Oll : AppScreen
    data object Pll : AppScreen
    data object TrainerHub : AppScreen
    data object CrossTrainer : AppScreen
    data class AlgTrainer(val type: AlgType) : AppScreen
    data class CubePlayer(val algCase: AlgCase) : AppScreen
    data object Settings : AppScreen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = PrefsStore(applicationContext)
        setContent {
            NgotakApp(store)
        }
    }
}

@Composable
private fun NgotakApp(store: PrefsStore) {
    var darkMode by remember { mutableStateOf(store.isDarkMode()) }
    var stickerless by remember { mutableStateOf(store.isStickerless()) }
    var lang by remember { mutableStateOf(store.getLang()) }
    var bgPreset by remember { mutableStateOf(store.getBgPreset()) }
    var bgHex by remember { mutableStateOf(store.getBgHex()) }
    var cuberName by remember { mutableStateOf(store.getCuberName()) }
    var masteredIds by remember { mutableStateOf(store.getMasteredIds()) }
    var customAlgs by remember { mutableStateOf(store.getCustomAlgs()) }
    var bestStreak by remember { mutableIntStateOf(store.getBestStreak()) }
    var crossTimesMs by remember { mutableStateOf(store.getCrossTimesMs()) }
    val avgTimeLabel = if (crossTimesMs.isEmpty()) "—" else String.format(java.util.Locale.US, "%.2fs", crossTimesMs.average() / 1000.0)

    var crossMode by remember { mutableStateOf(CrossMode.WHITE) }
    var crossDirMode by remember { mutableStateOf(CrossDirMode.LR) }

    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Splash) }
    var showNotation by remember { mutableStateOf(false) }
    var editingAlg by remember { mutableStateOf<AlgCase?>(null) }

    val appleEase = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }

    BackHandler(enabled = currentScreen != AppScreen.Splash && currentScreen != AppScreen.Home) {
        currentScreen = when (val s = currentScreen) {
            AppScreen.CrossTrainer, is AppScreen.AlgTrainer -> AppScreen.TrainerHub
            is AppScreen.CubePlayer -> if (s.algCase.type == AlgType.OLL) AppScreen.Oll else AppScreen.Pll
            AppScreen.Settings, AppScreen.Oll, AppScreen.Pll, AppScreen.TrainerHub -> AppScreen.Home
            else -> AppScreen.Home
        }
    }

    ProvideNgotakTheme(dark = darkMode) {
        ProvideAppLang(lang = lang) {
        val c = NgotakTheme.colors
        val themeColor = remember(bgHex) { ThemePresets.parseColor(bgHex) }
        val lum = (0.299f * themeColor.red + 0.587f * themeColor.green + 0.114f * themeColor.blue)
        val damp = if (darkMode) {
            if (lum > 0.72f) 0.55f else if (lum > 0.55f) 0.75f else 1f
        } else {
            if (lum < 0.25f) 0.52f else if (lum < 0.42f) 0.72f else 1f
        }
        val meshTop = themeColor.copy(alpha = (if (darkMode) 0.36f else 0.30f) * damp)
        val meshMid = Color(
            red = (themeColor.red * 0.72f + themeColor.blue * 0.35f).coerceIn(0f, 1f),
            green = (themeColor.green * 0.78f + themeColor.red * 0.16f).coerceIn(0f, 1f),
            blue = (themeColor.blue * 0.85f + themeColor.green * 0.25f).coerceIn(0f, 1f)
        ).copy(alpha = (if (darkMode) 0.24f else 0.20f) * damp)
        val showTabBar = currentScreen is AppScreen.Home ||
            currentScreen is AppScreen.Oll ||
            currentScreen is AppScreen.Pll ||
            currentScreen is AppScreen.TrainerHub

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(c.base)
        ) {
            // Live customizable ambient radial mesh behind Liquid Glass chrome
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(meshTop, Color.Transparent),
                        center = Offset(size.width * 0.18f, size.height * 0.08f),
                        radius = size.maxDimension * 0.62f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(meshMid, Color.Transparent),
                        center = Offset(size.width * 0.86f, size.height * 0.48f),
                        radius = size.maxDimension * 0.58f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(themeColor.copy(alpha = 0.18f * damp), Color.Transparent),
                        center = Offset(size.width * 0.22f, size.height * 0.92f),
                        radius = size.maxDimension * 0.58f
                    )
                )
            }

            // Screen transitions
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        val isPush = targetState is AppScreen.Settings ||
                            targetState is AppScreen.CrossTrainer ||
                            targetState is AppScreen.AlgTrainer ||
                            targetState is AppScreen.CubePlayer
                        val isPop = initialState is AppScreen.Settings ||
                            initialState is AppScreen.CrossTrainer ||
                            initialState is AppScreen.AlgTrainer ||
                            initialState is AppScreen.CubePlayer
                        when {
                            isPush -> (slideInHorizontally(tween(280, easing = appleEase)) { it / 4 } + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally(tween(260, easing = appleEase)) { -it / 8 } + fadeOut(tween(180)))
                            isPop -> (slideInHorizontally(tween(280, easing = appleEase)) { -it / 8 } + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally(tween(260, easing = appleEase)) { it / 4 } + fadeOut(tween(180)))
                            else -> (fadeIn(tween(240, easing = appleEase)) + scaleIn(tween(240, easing = appleEase), initialScale = 0.985f)) togetherWith
                                fadeOut(tween(160))
                        }
                    },
                    label = "ngotak_screen"
                ) { screen ->
                    when (screen) {
                        AppScreen.Splash -> SplashScreen(
                            onStart = { currentScreen = AppScreen.Home }
                        )
                        AppScreen.Home -> HomeScreen(
                            cuberName = cuberName,
                            masteredIds = masteredIds,
                            bestStreak = bestStreak,
                            avgTimeLabel = avgTimeLabel,
                            onOpenSettings = { currentScreen = AppScreen.Settings },
                            onStartCross = { currentScreen = AppScreen.CrossTrainer },
                            onOpenOll = { currentScreen = AppScreen.Oll },
                            onOpenPll = { currentScreen = AppScreen.Pll }
                        )
                        AppScreen.Oll -> AlgListScreen(
                            type = AlgType.OLL,
                            masteredIds = masteredIds,
                            customAlgs = customAlgs,
                            onToggleMastered = { id ->
                                masteredIds = if (id in masteredIds) masteredIds - id else masteredIds + id
                                store.setMasteredIds(masteredIds)
                            },
                            onEditAlg = { editingAlg = it },
                            onOpen3D = { currentScreen = AppScreen.CubePlayer(it) },
                            onOpenNotation = { showNotation = true }
                        )
                        AppScreen.Pll -> AlgListScreen(
                            type = AlgType.PLL,
                            masteredIds = masteredIds,
                            customAlgs = customAlgs,
                            onToggleMastered = { id ->
                                masteredIds = if (id in masteredIds) masteredIds - id else masteredIds + id
                                store.setMasteredIds(masteredIds)
                            },
                            onEditAlg = { editingAlg = it },
                            onOpen3D = { currentScreen = AppScreen.CubePlayer(it) },
                            onOpenNotation = { showNotation = true }
                        )
                        AppScreen.TrainerHub -> TrainerHubScreen(
                            crossMode = crossMode,
                            crossDirMode = crossDirMode,
                            onCrossModeChange = { crossMode = it },
                            onCrossDirChange = { crossDirMode = it },
                            onStartCross = { currentScreen = AppScreen.CrossTrainer },
                            onStartAlgQuiz = { currentScreen = AppScreen.AlgTrainer(it) }
                        )
                        AppScreen.CrossTrainer -> CrossTrainerScreen(
                            mode = crossMode,
                            dirMode = crossDirMode,
                            onBestStreakUpdated = { newStreak ->
                                if (newStreak > bestStreak) {
                                    bestStreak = newStreak
                                    store.setBestStreak(newStreak)
                                }
                            },
                            onSolveRecorded = { ms ->
                                crossTimesMs = store.addCrossTimeMs(ms)
                            },
                            onBack = { currentScreen = AppScreen.TrainerHub }
                        )
                        is AppScreen.AlgTrainer -> AlgTrainerScreen(
                            type = screen.type,
                            masteredIds = masteredIds,
                            customAlgs = customAlgs,
                            stickerless = stickerless,
                            onToggleMastered = { id ->
                                masteredIds = if (id in masteredIds) masteredIds - id else masteredIds + id
                                store.setMasteredIds(masteredIds)
                            },
                            onOpenNotation = { showNotation = true },
                            onBack = { currentScreen = AppScreen.TrainerHub }
                        )
                        is AppScreen.CubePlayer -> CubePlayerScreen(
                            algCase = screen.algCase,
                            customName = customAlgs[screen.algCase.id]?.customName ?: "",
                            customNote = customAlgs[screen.algCase.id]?.note ?: "",
                            isMastered = screen.algCase.id in masteredIds,
                            stickerless = stickerless,
                            onToggleMastered = {
                                val id = screen.algCase.id
                                masteredIds = if (id in masteredIds) masteredIds - id else masteredIds + id
                                store.setMasteredIds(masteredIds)
                            },
                            onOpenNotation = { showNotation = true },
                            onBack = {
                                currentScreen = if (screen.algCase.type == AlgType.OLL) AppScreen.Oll else AppScreen.Pll
                            }
                        )
                        AppScreen.Settings -> SettingsScreen(
                            cuberName = cuberName,
                            darkMode = darkMode,
                            stickerless = stickerless,
                            lang = lang,
                            bgPreset = bgPreset,
                            bgHex = bgHex,
                            onNameChange = {
                                cuberName = it
                                store.setCuberName(it)
                            },
                            onToggleDark = {
                                darkMode = !darkMode
                                store.setDarkMode(darkMode)
                            },
                            onStickerlessChange = {
                                stickerless = it
                                store.setStickerless(it)
                            },
                            onLangChange = {
                                lang = it
                                store.setLang(it)
                            },
                            onBgPresetChange = { id, hex ->
                                bgPreset = id
                                bgHex = hex
                                store.setBgPreset(id)
                                store.setBgHex(hex)
                            },
                            onBgHexChange = { hex ->
                                bgPreset = "custom"
                                bgHex = hex
                                store.setBgPreset("custom")
                                store.setBgHex(hex)
                            },
                            onOpenNotation = { showNotation = true },
                            onResetProgress = {
                                masteredIds = emptySet()
                                customAlgs = emptyMap()
                                bestStreak = 0
                                crossTimesMs = emptyList()
                                store.resetAll()
                            },
                            onBack = { currentScreen = AppScreen.Home }
                        )
                    }
                }
            }

            // Bottom Scroll Edge Dissolve + Floating Liquid Glass Tab Bar
            if (showTabBar) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(112.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    c.base.copy(alpha = 0.80f),
                                    c.base.copy(alpha = 0.96f)
                                )
                            )
                        )
                )

                val selectedTab = when (currentScreen) {
                    AppScreen.Home -> NavTab.HOME
                    AppScreen.Oll -> NavTab.OLL
                    AppScreen.Pll -> NavTab.PLL
                    else -> NavTab.TRAINER
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                ) {
                    FloatingGlassTabBar(
                        selectedTab = selectedTab,
                        onSelect = { tab ->
                            currentScreen = when (tab) {
                                NavTab.HOME -> AppScreen.Home
                                NavTab.OLL -> AppScreen.Oll
                                NavTab.PLL -> AppScreen.Pll
                                NavTab.TRAINER -> AppScreen.TrainerHub
                            }
                        }
                    )
                }
            }

            if (showNotation) {
                NotationGuideSheet(onDismiss = { showNotation = false })
            }

            editingAlg?.let { target ->
                EditAlgSheet(
                    algCase = target,
                    initial = customAlgs[target.id] ?: CustomAlgMeta(),
                    onDismiss = { editingAlg = null },
                    onSave = { meta ->
                        val next = customAlgs.toMutableMap()
                        if (meta.customName.isBlank() && meta.note.isBlank()) {
                            next.remove(target.id)
                        } else {
                            next[target.id] = meta
                        }
                        customAlgs = next
                        store.setCustomAlgs(next)
                        editingAlg = null
                    },
                    onClear = {
                        val next = customAlgs.toMutableMap()
                        next.remove(target.id)
                        customAlgs = next
                        store.setCustomAlgs(next)
                        editingAlg = null
                    }
                )
            }
        }
        }
    }
}
