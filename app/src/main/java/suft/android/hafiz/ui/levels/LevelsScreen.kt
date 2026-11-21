package suft.android.hafiz.ui.levels

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.CustomLevel
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.Level
import suft.android.hafiz.domain.Levels
import suft.android.hafiz.domain.Quran
import suft.android.hafiz.ui.components.AppTopBar
import suft.android.hafiz.ui.components.RoundedProgressBar
import suft.android.hafiz.ui.components.rememberToday
import suft.android.hafiz.ui.components.hafizCardColors
import suft.android.hafiz.ui.components.pressScale
import suft.android.hafiz.ui.i18n.LocalStrings
import suft.android.hafiz.ui.icons.HafizIcons
import suft.android.hafiz.ui.stats.SectionHeader
import suft.android.hafiz.ui.theme.LocalQuizColors

@Composable
fun LevelsScreen(
    progress: Progress,
    quran: Quran,
    mode: GameMode,
    style: GameStyle,
    onBack: () -> Unit,
    onPlay: (Level) -> Unit,
    onHelp: () -> Unit,
    onPlayCustom: (Level) -> Unit,
    onNewCustom: () -> Unit,
    onEditCustom: (CustomLevel) -> Unit,
    onDeleteCustom: (CustomLevel) -> Unit,
) {
    val strings = LocalStrings.current
    val levels = remember(style) { Levels.forStyle(style, quran) }
    val total = progress.points(levels)
    val mastered = progress.mastered(levels)
    val today = rememberToday()
    // The first level still to master; for endless modes there is nothing to work through.
    val nextIndex = if (mode.endless) -1 else levels.indexOfFirst { progress.best(it.id) < it.masteryScore }
    // Custom levels are not part of the summary, the next level or the points: only the built-in table counts.
    val customLevels = remember(progress.customLevels, style) {
        progress.customLevels.filter { it.offers(style) }.map { Levels.custom(style, it, quran) }
    }
    var pendingDelete by remember { mutableStateOf<Level?>(null) }
    val listState = rememberLazyListState()
    var scrolled by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        // Item 0 is the summary, so this leaves the row before the next level visible.
        if (!scrolled && nextIndex > 0) listState.scrollToItem(nextIndex)
        scrolled = true
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            AppTopBar(
                title = "${strings.gameModeTitle(mode)} · ${strings.styleTitle(style)}",
                onBack = onBack,
                actions = { IconButton(onClick = onHelp) { Icon(HafizIcons.Help, contentDescription = strings.howToPlay) } },
            )
        },
    ) { padding ->
        val direction = LocalLayoutDirection.current
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                state = listState,
                // The top bar is transparent, so the list must start below it (not scroll under it).
                modifier = Modifier.padding(top = padding.calculateTopPadding()).widthIn(max = 640.dp),
                contentPadding = PaddingValues(
                    // Side insets matter in landscape (cutouts, rounded corners).
                    start = padding.calculateStartPadding(direction) + 16.dp,
                    end = padding.calculateEndPadding(direction) + 16.dp,
                    top = 4.dp,
                    bottom = padding.calculateBottomPadding() + 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    if (mode.endless) {
                        EndlessSummary(
                            subtitle = strings.gameModeSubtitle(mode),
                            best = levels.maxOf { progress.runBest(mode, it.id) },
                        )
                    } else {
                        Summary(
                            subtitle = strings.styleSubtitle(style),
                            points = total,
                            maxPoints = levels.size * style.questionsPerRound,
                            mastered = mastered,
                            levelCount = levels.size,
                            style = style,
                        )
                    }
                }
                itemsIndexed(levels, key = { _, level -> level.id }) { position, level ->
                    val showsSurahs =
                        !level.openings && !(level.firstSurah == 0 && level.lastSurah == Quran.SURAH_COUNT - 1)
                    LevelRow(
                        level = level,
                        best = if (mode.endless) progress.runBest(mode, level.id) else progress.best(level.id),
                        endless = mode.endless,
                        lastDay = progress.levelLastDay[mode.key]?.get(level.id),
                        today = today,
                        isNext = position == nextIndex,
                        subtitle = if (showsSurahs) strings.surahNumbers(level.firstSurah + 1, level.lastSurah + 1) else null,
                        onClick = { onPlay(level) },
                    )
                }
                item { SectionHeader(strings.customLevels) }
                if (customLevels.isEmpty()) {
                    item {
                        Text(
                            strings.customLevelsHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(customLevels, key = { it.id }) { level ->
                    val custom = checkNotNull(level.custom)
                    LevelRow(
                        level = level,
                        best = if (mode.endless) progress.runBest(mode, level.id) else progress.best(level.id),
                        endless = mode.endless,
                        lastDay = progress.levelLastDay[mode.key]?.get(level.id),
                        today = today,
                        isNext = false,
                        // A typed name replaces the generated one, which then says what the level covers.
                        subtitle = if (custom.name != null) Levels.customName(custom, quran, strings.language) else null,
                        onClick = { onPlayCustom(level) },
                        onEdit = { onEditCustom(custom) },
                        onDelete = { pendingDelete = level },
                    )
                }
                item {
                    OutlinedButton(onClick = onNewCustom, modifier = Modifier.fillMaxWidth().testTag("custom.new")) {
                        Icon(HafizIcons.Increase, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.newCustomLevel)
                    }
                }
            }
        }
    }

    pendingDelete?.let { level ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(strings.deleteCustomLevelQuestion(level.name(strings.language))) },
            text = { Text(strings.deleteCustomLevelBody) },
            confirmButton = {
                TextButton(onClick = {
                    pendingDelete = null
                    onDeleteCustom(checkNotNull(level.custom))
                }) { Text(strings.delete) }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text(strings.cancel) } },
        )
    }
}

@Composable
private fun Summary(subtitle: String, points: Int, maxPoints: Int, mastered: Int, levelCount: Int, style: GameStyle) {
    val strings = LocalStrings.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(subtitle, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    strings.totalPoints(points),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    strings.masteredCount(mastered, levelCount),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                strings.masteryRule(style.masteryScore, style.questionsPerRound),
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(Modifier.height(8.dp))
            RoundedProgressBar(
                progress = { if (maxPoints == 0) 0f else points.toFloat() / maxPoints },
                height = 8.dp,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
            )
        }
    }
}

@Composable
private fun EndlessSummary(subtitle: String, best: Int) {
    val strings = LocalStrings.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(subtitle, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(10.dp))
            Text(strings.bestScore(best), style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun LevelRow(
    level: Level,
    best: Int,
    endless: Boolean,
    lastDay: Long?,
    today: Long,
    isNext: Boolean,
    subtitle: String?,
    onClick: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
) {
    val questions = level.questionsPerRound
    val mastered = !endless && best >= level.masteryScore
    val quizColors = LocalQuizColors.current
    val strings = LocalStrings.current

    val source = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        interactionSource = source,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(if (level.custom != null) "custom.${level.custom.key}" else "level.${level.index}")
            .pressScale(source),
        colors = hafizCardColors(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (mastered) quizColors.correctContainer else MaterialTheme.colorScheme.secondaryContainer,
                        RoundedCornerShape(12.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (mastered) {
                    Icon(HafizIcons.CheckCircle, contentDescription = strings.mastered, tint = quizColors.correct)
                } else if (level.custom != null) {
                    Icon(
                        HafizIcons.CustomLevel,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                } else {
                    Text(
                        strings.number(level.index + 1),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
            Column(Modifier.weight(1f)) {
                if (isNext) {
                    Text(
                        strings.upNext,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                    Spacer(Modifier.height(4.dp))
                }
                Text(level.name(strings.language), style = MaterialTheme.typography.titleMedium)
                if (subtitle != null) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (lastDay != null) {
                    Text(
                        strings.daysAgo((today - lastDay).toInt().coerceAtLeast(0)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (!endless) {
                    Spacer(Modifier.height(6.dp))
                    RoundedProgressBar(
                        progress = { best.toFloat() / questions },
                        color = if (mastered) quizColors.correct else MaterialTheme.colorScheme.secondary,
                        marker = level.masteryScore / questions.toFloat(),
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    if (!endless) {
                        strings.fraction(best, questions)
                    } else if (best > 0) {
                        strings.number(best)
                    } else {
                        "—"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    strings.best,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (onEdit != null && onDelete != null) {
                var menuOpen by remember { mutableStateOf(false) }
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(HafizIcons.More, contentDescription = strings.moreOptions)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(strings.edit) },
                            leadingIcon = { Icon(HafizIcons.Edit, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onEdit()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(strings.delete) },
                            leadingIcon = { Icon(HafizIcons.Delete, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onDelete()
                            },
                        )
                    }
                }
            }
            Icon(HafizIcons.Play, contentDescription = strings.start, tint = MaterialTheme.colorScheme.primary)
        }
    }
}
