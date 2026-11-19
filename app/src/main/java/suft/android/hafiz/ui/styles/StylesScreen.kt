package suft.android.hafiz.ui.styles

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
import androidx.compose.ui.unit.dp
import suft.android.hafiz.Asset
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.Levels
import suft.android.hafiz.domain.Quran
import suft.android.hafiz.ui.components.AppTopBar
import suft.android.hafiz.ui.components.MenuCard
import suft.android.hafiz.ui.i18n.LocalStrings
import suft.android.hafiz.ui.icons.HafizIcons

/** Second step of Play: pick the question style for the chosen [mode]. */
@Composable
fun StylesScreen(
    progress: Progress,
    quran: Quran,
    mode: GameMode,
    onBack: () -> Unit,
    onPick: (GameStyle) -> Unit,
    failedAssets: Set<Asset>,
    onRetryAssets: () -> Unit,
    onHelp: () -> Unit,
) {
    val strings = LocalStrings.current

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            AppTopBar(
                title = strings.gameModeTitle(mode),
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
                Text(strings.gameModeSubtitle(mode), style = MaterialTheme.typography.bodyLarge)
                Text(strings.chooseStyle, style = MaterialTheme.typography.titleMedium)
                GameStyle.entries.filter(mode::offers).forEach { style ->
                    val levels = remember(style, mode) { Levels.forMode(mode, style, quran) }
                    val badge: String?
                    val badgeLabel: String
                    if (mode.endless) {
                        val best = levels.maxOf { progress.runBest(mode, it.id) }
                        badge = if (best > 0) strings.number(best) else null
                        badgeLabel = strings.best
                    } else {
                        badge = strings.fraction(progress.mastered(levels), levels.size)
                        badgeLabel = strings.levelsMastered
                    }
                    val unavailable = style == GameStyle.AyahPosition && Asset.MushafLayout in failedAssets
                    MenuCard(
                        icon = style.icon,
                        title = strings.styleTitle(style),
                        subtitle = strings.styleSubtitle(style),
                        badge = badge,
                        badgeLabel = badgeLabel,
                        onClick = if (unavailable) onRetryAssets else { { onPick(style) } },
                        unavailable = unavailable,
                    )
                }
                if (GameStyle.entries.any { !mode.offers(it) }) {
                    Text(
                        strings.styleNotOffered(strings.styleTitle(GameStyle.AyahPosition)),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

/** The icon that stands for a question style on the Styles and How to play screens. */
val GameStyle.icon: ImageVector
    @Composable get() = when (this) {
        GameStyle.GuessSurah -> HafizIcons.StyleGuessSurah
        GameStyle.NextAyah -> HafizIcons.StyleNextAyah
        GameStyle.AyahPosition -> HafizIcons.StylePosition
    }
