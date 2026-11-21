package suft.android.hafiz.ui.modes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import suft.android.hafiz.Asset
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.Levels
import suft.android.hafiz.domain.Quran
import suft.android.hafiz.domain.RevelationQuiz
import suft.android.hafiz.domain.SurahOrderQuiz
import suft.android.hafiz.ui.components.AppTopBar
import suft.android.hafiz.ui.components.MenuCard
import suft.android.hafiz.ui.i18n.LocalStrings
import suft.android.hafiz.ui.icons.HafizIcons

/** First step of Play: pick the game mode. */
@Composable
fun ModesScreen(
    progress: Progress,
    quran: Quran,
    onBack: () -> Unit,
    onPick: (GameMode) -> Unit,
    onPickRevelation: () -> Unit,
    onPickSurahOrder: () -> Unit,
    failedAssets: Set<Asset>,
    onRetryAssets: () -> Unit,
    onHelp: () -> Unit,
) {
    val strings = LocalStrings.current

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            AppTopBar(
                title = strings.gameModes,
                onBack = onBack,
                actions = { IconButton(onClick = onHelp) { Icon(HafizIcons.Help, contentDescription = strings.howToPlay) } },
            )
        },
    ) { padding ->
        val dir = LocalLayoutDirection.current
        // The bottom inset goes inside the scrolled column, so the content scrolls under the navigation bar.
        Box(
            Modifier
                .fillMaxSize()
                .padding(
                    top = padding.calculateTopPadding(),
                    start = padding.calculateStartPadding(dir),
                    end = padding.calculateEndPadding(dir),
                ),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + padding.calculateBottomPadding()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val styleLevels = remember { GameStyle.entries.map { Levels.forStyle(it, quran) } }
                GameMode.entries.forEach { mode ->
                    val badge: String?
                    val badgeLabel: String
                    if (mode.endless) {
                        val best = progress.runStats(mode).best
                        badge = if (best > 0) strings.number(best) else null
                        badgeLabel = strings.best
                    } else {
                        badge = strings.fraction(styleLevels.sumOf { progress.mastered(it) }, styleLevels.sumOf { it.size })
                        badgeLabel = strings.levelsMastered
                    }
                    val unavailable = mode == GameMode.Mutashabihat && Asset.Mutashabihat in failedAssets
                    MenuCard(
                        icon = mode.icon,
                        title = strings.gameModeTitle(mode),
                        subtitle = strings.gameModeSubtitle(mode),
                        badge = badge,
                        badgeLabel = badgeLabel,
                        onClick = if (unavailable) onRetryAssets else { { onPick(mode) } },
                        unavailable = unavailable,
                    )
                }
                Text(
                    strings.quickGame,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() },
                )
                val revelationBest = progress.best(RevelationQuiz.LEVEL_ID)
                MenuCard(
                    icon = RevelationIcon,
                    title = strings.revelationTitle,
                    subtitle = strings.revelationSubtitle,
                    badge = revelationBest.takeIf { it > 0 }
                        ?.let { strings.fraction(it, RevelationQuiz.QUESTIONS) },
                    badgeLabel = strings.best,
                    onClick = onPickRevelation,
                )
                val orderBest = progress.best(SurahOrderQuiz.LEVEL_ID)
                MenuCard(
                    icon = SurahOrderIcon,
                    title = strings.surahOrderTitle,
                    subtitle = strings.surahOrderSubtitle,
                    badge = orderBest.takeIf { it > 0 }?.let { strings.fraction(it, SurahOrderQuiz.QUESTIONS) },
                    badgeLabel = strings.best,
                    onClick = onPickSurahOrder,
                )
            }
        }
    }
}

/** The icon that stands for a game mode on the Play and How to play screens. */
val GameMode.icon: ImageVector
    @Composable get() = when (this) {
        GameMode.Regular -> HafizIcons.ModeRegular
        GameMode.Survival -> HafizIcons.ModeSurvival
        GameMode.Mutashabihat -> HafizIcons.ModeMutashabihat
    }

/** The icon of the Makki-or-Madani game on the Play and How to play screens. */
val RevelationIcon: ImageVector @Composable get() = HafizIcons.Mosque

/** The icon of the Surah-order game on the Play and How to play screens. */
val SurahOrderIcon: ImageVector @Composable get() = HafizIcons.SurahOrder
