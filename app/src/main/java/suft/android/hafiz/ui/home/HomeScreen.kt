package suft.android.hafiz.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import suft.android.hafiz.AppContainer
import suft.android.hafiz.data.Progress
import suft.android.hafiz.ui.components.AppTitle
import suft.android.hafiz.ui.components.hafizCardColors
import suft.android.hafiz.ui.components.pressScale
import suft.android.hafiz.ui.components.rememberToday
import suft.android.hafiz.ui.i18n.LocalStrings
import suft.android.hafiz.ui.icons.HafizIcons
import androidx.compose.material3.TextButton
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.style.TextOverflow
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.Level
import suft.android.hafiz.domain.Stats

@Composable
fun HomeScreen(
    container: AppContainer,
    progress: Progress,
    onOpenPlay: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCredits: () -> Unit,
    continueTo: Pair<GameMode, Level>?,
    onContinue: () -> Unit,
) {
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    val today = rememberToday()

    Box(Modifier.fillMaxSize()) {
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(56.dp))
                AppTitle()
                Text(
                    strings.tagline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))

                if (!progress.welcomeDismissed && progress.overall.total == 0) {
                    WelcomeCard(onOpenGuide) { scope.launch { container.progress.dismissWelcome() } }
                    Spacer(Modifier.height(12.dp))
                }
                HomeHero(progress, today, continueTo, onOpenPlay, onContinue)
                Spacer(Modifier.height(12.dp))

                val overall = progress.overall
                val guideTitle = strings.howToPlay
                val statsSubtitle = when {
                    overall.total == 0 -> strings.statisticsHint
                    overall.total < Stats.OVERALL_MIN_ANSWERS -> strings.answersSoFar(overall.total)
                    else -> strings.statisticsSummary(overall.percent, overall.total)
                }
                if (LocalDensity.current.fontScale >= TEXT_STACK_SCALE) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        HomeTile(
                            HafizIcons.Help, guideTitle, strings.howToPlayHint, onOpenGuide,
                            Modifier.fillMaxWidth(),
                        )
                        HomeTile(
                            HafizIcons.Statistics, strings.statistics, statsSubtitle, onOpenStats,
                            Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    Row(
                        Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        HomeTile(
                            HafizIcons.Help, guideTitle, strings.howToPlayHint, onOpenGuide,
                            Modifier.weight(1f).fillMaxHeight(),
                        )
                        HomeTile(
                            HafizIcons.Statistics, strings.statistics, statsSubtitle, onOpenStats,
                            Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                }
            }
        }

        // Pinned to the same corners in both languages, so the buttons do not jump sides when the language changes.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp)) {
                CornerButton(
                    strings.credits,
                    onClick = onOpenCredits,
                    modifier = Modifier.align(Alignment.TopStart),
                ) {
                    Icon(HafizIcons.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                CornerButton(
                    strings.settings,
                    onClick = onOpenSettings,
                    modifier = Modifier.align(Alignment.TopEnd),
                ) {
                    Icon(HafizIcons.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/** From this text scale up, side-by-side Home blocks stack: two columns of large text no longer fit. */
private const val TEXT_STACK_SCALE = 1.15f

/** First-run hint above the hero: points at the guide until it is dismissed or the first answer is given. */
@Composable
private fun WelcomeCard(onOpenGuide: () -> Unit, onDismiss: () -> Unit) {
    val strings = LocalStrings.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = hafizCardColors(),
        shape = MaterialTheme.shapes.large,
    ) {
        Row(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp)) {
            Column(Modifier.weight(1f).padding(top = 8.dp)) {
                Text(
                    strings.welcomeTitle,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    strings.welcomeBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = onOpenGuide) { Text(strings.howToPlay) }
            }
            IconButton(onClick = onDismiss) {
                Icon(HafizIcons.Close, contentDescription = strings.close)
            }
        }
    }
}

/**
 * The Play entry: a large primary-coloured card. Play is its main row; below it, once something was played, a
 * Continue row that reopens the last level, and today's numbers once there are any.
 */
@Composable
private fun HomeHero(
    progress: Progress,
    today: Long,
    continueTo: Pair<GameMode, Level>?,
    onClick: () -> Unit,
    onContinue: () -> Unit,
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    val rowShape = RoundedCornerShape(16.dp)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = scheme.primary,
        contentColor = scheme.onPrimary,
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .pressScale(source)
                    .clip(rowShape)
                    .clickable(interactionSource = source, indication = ripple(), role = Role.Button, onClick = onClick),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(strings.play, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        strings.playHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = LocalContentColor.current.copy(alpha = 0.85f),
                    )
                }
                Box(Modifier.size(56.dp).background(scheme.onPrimary, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(HafizIcons.Play, contentDescription = null, modifier = Modifier.size(32.dp), tint = scheme.primary)
                }
            }
            if (continueTo != null) {
                val (mode, level) = continueTo
                val where = strings.styleTitle(level.style) + " · " + level.name(strings.language)
                Spacer(Modifier.height(12.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(rowShape)
                        .clickable(role = Role.Button, onClick = onContinue),
                    shape = rowShape,
                    color = scheme.onPrimary.copy(alpha = 0.12f),
                    contentColor = scheme.onPrimary,
                ) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Text(strings.continueLabel, style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (mode == GameMode.Regular) where else strings.gameModeTitle(mode) + " · " + where,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
            if (progress.overall.total > 0) {
                Spacer(Modifier.height(16.dp))
                val streak = progress.currentDayStreak(today)
                val stats = listOf(
                    strings.number(streak) to strings.currentStreak,
                    strings.number(progress.answersToday(today)) to strings.questionsToday,
                    (if (progress.overall.total < Stats.OVERALL_MIN_ANSWERS) "—" else strings.percent(progress.overall.percent)) to
                        strings.accuracy,
                )
                if (LocalDensity.current.fontScale >= TEXT_STACK_SCALE) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        stats.forEach { (value, label) -> HeroStat(value, label, Modifier.fillMaxWidth()) }
                    }
                } else {
                    Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        stats.forEach { (value, label) -> HeroStat(value, label, Modifier.weight(1f).fillMaxHeight()) }
                    }
                }
                if (streak > 0 && progress.lastStreakDay != today) {
                    val remaining = (Progress.STREAK_MIN_ANSWERS - progress.answersToday(today)).coerceAtLeast(1)
                    Spacer(Modifier.height(8.dp))
                    Text(strings.streakAtRisk(remaining), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

/** One number and its label on a translucent pill inside [HomeHero]; read as one item. */
@Composable
private fun HeroStat(value: String, label: String, modifier: Modifier) {
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    Surface(
        modifier = modifier.semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(16.dp),
        color = onPrimary.copy(alpha = 0.12f),
        contentColor = onPrimary,
    ) {
        Column(Modifier.padding(horizontal = 8.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge)
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** A small secondary entry on the main menu: icon, title and one line of hint. */
@Composable
private fun HomeTile(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        interactionSource = source,
        modifier = modifier.pressScale(source),
        colors = hafizCardColors(),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier.size(40.dp).background(scheme.primaryContainer, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = scheme.onPrimaryContainer)
            }
            WordSafeTitle(title)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
        }
    }
}

/**
 * Tile title that wraps between words only: when a line would break inside a word (a long translation in a narrow
 * tile), the text shrinks in 8% steps, down to 70%, until every break falls on a space.
 */
@Composable
private fun WordSafeTitle(title: String) {
    val style = MaterialTheme.typography.titleLarge
    var scale by remember(title, style) { mutableFloatStateOf(1f) }
    Text(
        title,
        style = style.copy(fontSize = style.fontSize * scale),
        onTextLayout = { layout ->
            val breaksWord = (0 until layout.lineCount - 1).any { line ->
                val last = title[layout.getLineEnd(line) - 1]
                !last.isWhitespace() && last != '-'
            }
            if (breaksWord && scale > 0.7f) scale *= 0.92f
        },
    )
}

/** 48 dp round button pinned to a top corner of the main menu. */
@Composable
private fun CornerButton(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = source,
        modifier = modifier.size(48.dp).pressScale(source),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Box(Modifier.semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
            content()
        }
    }
}
