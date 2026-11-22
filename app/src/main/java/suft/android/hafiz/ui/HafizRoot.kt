package suft.android.hafiz.ui

import android.os.SystemClock
import android.app.Activity
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import suft.android.hafiz.Asset
import suft.android.hafiz.domain.Stats
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import suft.android.hafiz.AppContainer
import suft.android.hafiz.R
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.CustomLevel
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.Levels
import suft.android.hafiz.domain.Quran
import suft.android.hafiz.domain.ThemeMode
import suft.android.hafiz.ui.components.AppBackground
import suft.android.hafiz.ui.components.AppTitle
import suft.android.hafiz.ui.guide.GuideScreen
import suft.android.hafiz.ui.credits.BundledLicence
import suft.android.hafiz.ui.credits.CreditsScreen
import suft.android.hafiz.ui.credits.LicenceScreen
import suft.android.hafiz.ui.home.HomeScreen
import suft.android.hafiz.ui.levels.CustomLevelScreen
import suft.android.hafiz.ui.levels.LevelsScreen
import suft.android.hafiz.ui.modes.ModesScreen
import suft.android.hafiz.ui.order.SurahOrderScreen
import suft.android.hafiz.ui.quiz.QuizScreen
import suft.android.hafiz.ui.revelation.RevelationScreen
import suft.android.hafiz.ui.stats.StatsScreen
import suft.android.hafiz.ui.styles.StylesScreen
import suft.android.hafiz.ui.settings.SettingsScreen
import suft.android.hafiz.ui.i18n.LocalStrings
import suft.android.hafiz.ui.theme.HafizTheme

// ---------------------------------------------------------------- routes

@Serializable
object HomeRoute

/** Game-mode picker, opened by Play on Home. */
@Serializable
object ModesRoute

/** "How to play" guide. */
@Serializable
object GuideRoute

/** Question-style picker for one [GameMode.key], opened from [ModesRoute]. */
@Serializable
data class StylesRoute(val mode: String)

@Serializable
data class LevelsRoute(val mode: String, val style: String)

@Serializable
data class QuizRoute(val mode: String, val style: String, val level: Int)

/** A player's custom level of one style and mode, by [CustomLevel.key]. */
@Serializable
data class CustomQuizRoute(val mode: String, val style: String, val key: String)

/** The custom-level editor; [edit] is the [CustomLevel.key] to change, or empty for a new level. */
@Serializable
data class CustomLevelRoute(val edit: String = "")

/** Next-ayah review round for one 0-based surah, opened from Statistics. */
@Serializable
data class PracticeRoute(val surah: Int)

/** Review round over several weak surahs (comma-separated 0-based indices), opened from Statistics. */
@Serializable
data class ReviewRoute(val surahs: String)

/** Makki-or-Madani game, opened from [ModesRoute]. */
@Serializable
object RevelationRoute

/** Surah-order game, opened from [ModesRoute]. */
@Serializable
object SurahOrderRoute

@Serializable
object StatsRoute

/** Settings page, opened by the gear on Home. */
@Serializable
object SettingsRoute

/** Credits page, opened by the info button on Home. */
@Serializable
object CreditsRoute

/** One bundled licence text, by [BundledLicence] name, opened from Credits. */
@Serializable
data class LicenceRoute(val licence: String)

// ---------------------------------------------------------------- root

/** The load screen is the cold-start intro: it stays up at least this long so the tagline can be read. */
private const val MIN_LOAD_SCREEN_MILLIS = 1_500L

/** Uptime at which this process first showed the load screen (0 = not yet), so a recreated activity does not replay it. */
private var loadScreenStartedAt = 0L

@Composable
fun HafizRoot(container: AppContainer) {
    val progress by container.progressState.collectAsStateWithLifecycle()
    val loaded = progress
    val dark = when (loaded?.themeMode ?: ThemeMode.System) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    // enableEdgeToEdge() picks the system bar icon colours from the system theme; follow a forced theme too.
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).run {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
    HafizTheme(darkTheme = dark, language = loaded?.language ?: AppLanguage.English) {
        // Exposes Compose test tags as uiautomator resource-ids, which tools/screenshots.py taps.
        AppBackground(Modifier.semantics { testTagsAsResourceId = true }) {
            val quran by container.quran.collectAsStateWithLifecycle()
            val loadedQuran = quran
            val failedAssets by container.failedAssets.collectAsStateWithLifecycle()
            val quranFailed = Asset.Quran in failedAssets
            // The settings read takes milliseconds; render nothing until the language is known, to avoid flashing the wrong one.
            if (loaded != null) {
                // The intro only plays for someone who has not answered anything yet.
                val remaining = remember {
                    if (loaded.overall.total != 0) {
                        0L
                    } else {
                        if (loadScreenStartedAt == 0L) loadScreenStartedAt = SystemClock.uptimeMillis()
                        MIN_LOAD_SCREEN_MILLIS - (SystemClock.uptimeMillis() - loadScreenStartedAt)
                    }
                }
                var minShown by remember { mutableStateOf(remaining <= 0) }
                LaunchedEffect(Unit) {
                    if (!minShown) {
                        delay(remaining)
                        minShown = true
                    }
                }
                AnimatedContent(
                    targetState = loadedQuran?.takeIf { minShown && !quranFailed },
                    contentKey = { it != null },
                    // Fade the load screen out before the menu fades in: both are transparent over the same app background.
                    transitionSpec = { fadeIn(tween(300, delayMillis = 150)) togetherWith fadeOut(tween(150)) },
                    label = "load",
                ) { readyQuran ->
                    if (readyQuran == null) {
                        LoadingScreen(failed = quranFailed, onRetry = container::retryAssets)
                    } else {
                        AppNavHost(container, loaded, readyQuran)
                    }
                }
            }
        }
    }
}

// A tap that lands while a screen is animating out (or a second tap on the same control) would navigate again
// from a screen that is already leaving: two pops empty the stack, two pushes stack a duplicate. Only the entry
// that is fully resumed may navigate.
private fun NavBackStackEntry.isResumed() = lifecycle.currentState == Lifecycle.State.RESUMED

private fun NavController.navigateFrom(entry: NavBackStackEntry, route: Any) {
    if (entry.isResumed()) navigate(route) { launchSingleTop = true }
}

private fun NavController.popFrom(entry: NavBackStackEntry) {
    if (entry.isResumed()) popBackStack()
}

// ---------------------------------------------------------------- transitions

// Material "shared axis X". The screens are transparent over one app background, so the outgoing screen fades
// out in the first 90 ms before the incoming one fades in (they never overlap); both drift 30 dp along the reading
// direction. Predictive back scrubs the same transition.
private const val SHARED_AXIS_MILLIS = 300
private const val SHARED_AXIS_FADE_OUT_MILLIS = 90
private val SharedAxisOffset = 30.dp

private fun sharedAxisEnter(fromX: Int): EnterTransition =
    slideInHorizontally(tween(SHARED_AXIS_MILLIS, easing = FastOutSlowInEasing)) { fromX } +
        fadeIn(
            tween(
                SHARED_AXIS_MILLIS - SHARED_AXIS_FADE_OUT_MILLIS,
                delayMillis = SHARED_AXIS_FADE_OUT_MILLIS,
                easing = LinearOutSlowInEasing,
            ),
        )

private fun sharedAxisExit(toX: Int): ExitTransition =
    slideOutHorizontally(tween(SHARED_AXIS_MILLIS, easing = FastOutSlowInEasing)) { toX } +
        fadeOut(tween(SHARED_AXIS_FADE_OUT_MILLIS, easing = FastOutLinearInEasing))

@Composable
private fun AppNavHost(
    container: AppContainer,
    progress: Progress,
    quran: Quran,
) {
    val failedAssets by container.failedAssets.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val offset = with(LocalDensity.current) { SharedAxisOffset.roundToPx() }
    // Forward = towards the end of the reading direction: new screens come from the right in English, the left in Arabic.
    val forward = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -offset else offset
    NavHost(
        navController = nav,
        startDestination = HomeRoute,
        enterTransition = { sharedAxisEnter(forward) },
        exitTransition = { sharedAxisExit(-forward) },
        popEnterTransition = { sharedAxisEnter(-forward) },
        popExitTransition = { sharedAxisExit(forward) },
        // System back (button or gesture) runs through the predictive-back path, which otherwise falls back to the
        // library's default scale+fade instead of the pop transition used by in-app back.
        predictivePopEnterTransition = { sharedAxisEnter(-forward) },
        predictivePopExitTransition = { sharedAxisExit(forward) },
    ) {
        composable<HomeRoute> { entry ->
            val continueTo = remember(progress.lastPlayed, progress.customLevels) {
                progress.lastPlayed?.let { last ->
                    val mode = GameMode.entries.firstOrNull { it.key == last.mode }
                    val level = Levels.byId(last.levelId, quran, progress.customLevels)?.takeIf { !it.practice }
                    if (mode != null && level != null) mode to level else null
                }
            }
            HomeScreen(
                container = container,
                progress = progress,
                onOpenPlay = { nav.navigateFrom(entry, ModesRoute) },
                onOpenGuide = { nav.navigateFrom(entry, GuideRoute) },
                onOpenStats = { nav.navigateFrom(entry, StatsRoute) },
                onOpenSettings = { nav.navigateFrom(entry, SettingsRoute) },
                onOpenCredits = { nav.navigateFrom(entry, CreditsRoute) },
                continueTo = continueTo,
                onContinue = {
                    continueTo?.let { (mode, level) ->
                        val custom = level.custom
                        nav.navigateFrom(
                            entry,
                            if (custom != null) {
                                CustomQuizRoute(mode.key, level.style.key, custom.key)
                            } else {
                                QuizRoute(mode.key, level.style.key, level.index)
                            },
                        )
                    }
                },
            )
        }
        composable<ModesRoute> { entry ->
            ModesScreen(
                progress = progress,
                quran = quran,
                onBack = { nav.popFrom(entry) },
                onPick = { mode -> nav.navigateFrom(entry, StylesRoute(mode.key)) },
                onPickRevelation = { nav.navigateFrom(entry, RevelationRoute) },
                onPickSurahOrder = { nav.navigateFrom(entry, SurahOrderRoute) },
                failedAssets = failedAssets,
                onRetryAssets = container::retryAssets,
                onHelp = { nav.navigateFrom(entry, GuideRoute) },
            )
        }
        composable<GuideRoute> { entry ->
            GuideScreen(onBack = { nav.popFrom(entry) })
        }
        composable<SettingsRoute> { entry ->
            SettingsScreen(
                container = container,
                progress = progress,
                quranPreview = (1..2).joinToString("  ۝  ") { quran.text(it) },
                onBack = { nav.popFrom(entry) },
            )
        }
        composable<CreditsRoute> { entry ->
            CreditsScreen(
                onBack = { nav.popFrom(entry) },
                onOpenLicence = { nav.navigateFrom(entry, LicenceRoute(it.name)) },
            )
        }
        composable<LicenceRoute> { entry ->
            LicenceScreen(BundledLicence.valueOf(entry.toRoute<LicenceRoute>().licence), onBack = { nav.popFrom(entry) })
        }
        composable<StylesRoute> { entry ->
            val mode = GameMode.fromKey(entry.toRoute<StylesRoute>().mode)
            StylesScreen(
                progress = progress,
                quran = quran,
                mode = mode,
                onBack = { nav.popFrom(entry) },
                onPick = { style ->
                    nav.navigateFrom(
                        entry,
                        if (mode.wholeQuranOnly) {
                            QuizRoute(mode.key, style.key, Levels.wholeQuran(style, quran).index)
                        } else {
                            LevelsRoute(mode.key, style.key)
                        },
                    )
                },
                failedAssets = failedAssets,
                onRetryAssets = container::retryAssets,
                onHelp = { nav.navigateFrom(entry, GuideRoute) },
            )
        }
        composable<LevelsRoute> { entry ->
            val route = entry.toRoute<LevelsRoute>()
            val mode = GameMode.fromKey(route.mode)
            val style = GameStyle.fromKey(route.style)
            LevelsScreen(
                progress = progress,
                quran = quran,
                mode = mode,
                style = style,
                onBack = { nav.popFrom(entry) },
                onPlay = { level -> nav.navigateFrom(entry, QuizRoute(mode.key, style.key, level.index)) },
                onHelp = { nav.navigateFrom(entry, GuideRoute) },
                onPlayCustom = { level ->
                    nav.navigateFrom(entry, CustomQuizRoute(mode.key, style.key, checkNotNull(level.custom).key))
                },
                onNewCustom = { nav.navigateFrom(entry, CustomLevelRoute("")) },
                onEditCustom = { nav.navigateFrom(entry, CustomLevelRoute(it.key)) },
                onDeleteCustom = { c -> container.appScope.launch { container.progress.deleteCustomLevel(c.key) } },
                onSwapCustom = { a, b -> container.appScope.launch { container.progress.swapCustomLevels(a.key, b.key) } },
            )
        }
        composable<CustomLevelRoute> { entry ->
            val route = entry.toRoute<CustomLevelRoute>()
            CustomLevelScreen(
                progress = progress,
                quran = quran,
                editKey = route.edit,
                onBack = { nav.popFrom(entry) },
                onSave = { c ->
                    container.appScope.launch { container.progress.saveCustomLevel(c, route.edit.ifEmpty { null }) }
                    nav.popFrom(entry)
                },
            )
        }
        composable<CustomQuizRoute> { entry ->
            val route = entry.toRoute<CustomQuizRoute>()
            val mode = GameMode.fromKey(route.mode)
            val style = GameStyle.fromKey(route.style)
            val level = remember(route) {
                val custom = progress.customLevels.firstOrNull { it.key == route.key }
                    ?: checkNotNull(CustomLevel.fromKey(route.key))
                Levels.custom(style, custom, quran)
            }
            QuizScreen(
                container = container,
                quran = quran,
                level = level,
                mode = mode,
                onBack = { nav.popFrom(entry) },
                onMainMenu = { if (entry.isResumed()) nav.popBackStack<HomeRoute>(inclusive = false) },
                onNextLevel = null,
            )
        }
        composable<QuizRoute> { entry ->
            val route = entry.toRoute<QuizRoute>()
            val mode = GameMode.fromKey(route.mode)
            val style = GameStyle.fromKey(route.style)
            val level = remember(route) { Levels.forStyle(style, quran)[route.level] }
            val hasNext = !mode.endless && route.level + 1 < Levels.forMode(mode, style, quran).size
            QuizScreen(
                container = container,
                quran = quran,
                level = level,
                mode = mode,
                onBack = { nav.popFrom(entry) },
                onMainMenu = { if (entry.isResumed()) nav.popBackStack<HomeRoute>(inclusive = false) },
                onNextLevel = if (hasNext) {
                    {
                        if (entry.isResumed()) {
                            nav.navigate(QuizRoute(mode.key, style.key, route.level + 1)) {
                                popUpTo<QuizRoute> { inclusive = true }
                            }
                        }
                    }
                } else {
                    null
                },
            )
        }
        composable<PracticeRoute> { entry ->
            val route = entry.toRoute<PracticeRoute>()
            val level = remember(route.surah) { Levels.surahPractice(route.surah, quran) }
            val next = remember(progress, route.surah) {
                Stats.weakestFirst(progress.surahScores()).firstOrNull { it.surahIndex != route.surah }?.surahIndex
            }
            QuizScreen(
                container = container,
                quran = quran,
                level = level,
                mode = GameMode.Regular,
                onBack = { nav.popFrom(entry) },
                onMainMenu = { if (entry.isResumed()) nav.popBackStack<HomeRoute>(inclusive = false) },
                onPractiseNext = next?.let { s ->
                    {
                        if (entry.isResumed()) {
                            nav.navigate(PracticeRoute(s)) { popUpTo<PracticeRoute> { inclusive = true } }
                        }
                    }
                },
            )
        }
        composable<ReviewRoute> { entry ->
            val route = entry.toRoute<ReviewRoute>()
            val level = remember(route.surahs) {
                Levels.review(route.surahs.split(',').filter { it.isNotEmpty() }.map(String::toInt), quran)
            }
            QuizScreen(
                container = container,
                quran = quran,
                level = level,
                mode = GameMode.Regular,
                onBack = { nav.popFrom(entry) },
                onMainMenu = { if (entry.isResumed()) nav.popBackStack<HomeRoute>(inclusive = false) },
            )
        }
        composable<RevelationRoute> { entry ->
            RevelationScreen(
                container = container,
                quran = quran,
                onBack = { nav.popFrom(entry) },
                onMainMenu = { if (entry.isResumed()) nav.popBackStack<HomeRoute>(inclusive = false) },
            )
        }
        composable<SurahOrderRoute> { entry ->
            SurahOrderScreen(
                container = container,
                quran = quran,
                onBack = { nav.popFrom(entry) },
                onMainMenu = { if (entry.isResumed()) nav.popBackStack<HomeRoute>(inclusive = false) },
            )
        }
        composable<StatsRoute> { entry ->
            StatsScreen(
                container = container,
                progress = progress,
                quran = quran,
                onBack = { nav.popFrom(entry) },
                onPractice = { surah -> nav.navigateFrom(entry, PracticeRoute(surah)) },
                onReview = { surahs -> nav.navigateFrom(entry, ReviewRoute(surahs.joinToString(","))) },
            )
        }
    }
}

@Composable
private fun LoadingScreen(failed: Boolean, onRetry: () -> Unit) {
    val strings = LocalStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.hafiz),
            contentDescription = null,
            modifier = Modifier.size(180.dp),
        )
        Spacer(Modifier.height(16.dp))
        AppTitle()
        Text(
            text = strings.tagline,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Icon(
            painterResource(R.drawable.ornament_rub_el_hizb),
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            tint = MaterialTheme.colorScheme.tertiary,
        )
        Spacer(Modifier.height(24.dp))
        if (failed) {
            Text(
                text = strings.loadFailed,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = onRetry) { Text(strings.retry) }
        } else {
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp).semantics { contentDescription = strings.loadingQuran },
                strokeWidth = 3.dp,
            )
        }
    }
}
