package suft.android.hafiz.ui.levels

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.CustomLevel
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.Level
import suft.android.hafiz.domain.LevelSection
import suft.android.hafiz.domain.Levels
import suft.android.hafiz.domain.Quran
import suft.android.hafiz.domain.section
import suft.android.hafiz.ui.components.AppTopBar
import suft.android.hafiz.ui.components.ListRow
import suft.android.hafiz.ui.components.ListRowDivider
import suft.android.hafiz.ui.components.RoundedProgressBar
import suft.android.hafiz.ui.components.SectionCard
import suft.android.hafiz.ui.components.rememberToday
import suft.android.hafiz.ui.i18n.LocalStrings
import suft.android.hafiz.ui.icons.HafizIcons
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
    onSwapCustom: (CustomLevel, CustomLevel) -> Unit,
) {
    val strings = LocalStrings.current
    val levels = remember(style) { Levels.forStyle(style, quran) }
    val total = progress.points(levels)
    val mastered = progress.mastered(levels)
    val today = rememberToday()
    // The first level still to master; for endless modes there is nothing to work through.
    val nextIndex = if (mode.endless) -1 else levels.indexOfFirst { progress.best(it.id) < it.masteryScore }
    val nextLevel = levels.getOrNull(nextIndex)
    // Custom levels are not part of the summary, the next level or the points: only the built-in table counts.
    val customLevels = remember(progress.customLevels, style) {
        progress.customLevels.filter { it.offers(style) }.map { Levels.custom(style, it, quran) }
    }
    var pendingDelete by remember { mutableStateOf<Level?>(null) }
    var editing by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(customLevels.isEmpty()) { if (customLevels.isEmpty()) editing = false }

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
        // The top bar is transparent, so the page starts below it (not scrolled under it); the bottom inset goes
        // inside the scrolled column, so the content scrolls under the navigation bar.
        Box(
            Modifier
                .fillMaxSize()
                .padding(
                    top = padding.calculateTopPadding(),
                    // Side insets matter in landscape (cutouts, rounded corners).
                    start = padding.calculateStartPadding(direction),
                    end = padding.calculateEndPadding(direction),
                ),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 16.dp + padding.calculateBottomPadding()),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                if (mode.endless) {
                    EndlessSummary(
                        subtitle = strings.gameModeSubtitle(mode),
                        best = levels.maxOf { progress.runBest(mode, it.id) },
                    )
                } else {
                    Summary(
                        subtitle = strings.styleSubtitle(style),
                        points = total,
                        mastered = mastered,
                        levelCount = levels.size,
                        style = style,
                        next = nextLevel,
                        onPlayNext = { nextLevel?.let(onPlay) },
                    )
                }

                SectionCard(
                    strings.customLevels,
                    action = if (customLevels.isEmpty()) {
                        null
                    } else {
                        {
                            TextButton(onClick = { editing = !editing }, modifier = Modifier.testTag("custom.edit")) {
                                Text(if (editing) strings.done else strings.edit)
                            }
                        }
                    },
                ) {
                    customLevels.forEachIndexed { i, level ->
                        val custom = checkNotNull(level.custom)
                        if (i > 0) ListRowDivider(indent = 70.dp)
                        LevelItem(
                            level = level,
                            best = if (mode.endless) progress.runBest(mode, level.id) else progress.best(level.id),
                            endless = mode.endless,
                            lastDay = progress.levelLastDay[mode.key]?.get(level.id),
                            today = today,
                            isNext = false,
                            // A typed name replaces the generated one, which then says what the level covers.
                            subtitle = if (custom.name != null) Levels.customName(custom, quran, strings.language) else null,
                            tag = "custom.${custom.key}",
                            onClick = if (editing) {
                                { onEditCustom(custom) }
                            } else {
                                { onPlayCustom(level) }
                            },
                            editing = editing,
                            onMoveUp = if (i > 0) {
                                { onSwapCustom(custom, checkNotNull(customLevels[i - 1].custom)) }
                            } else {
                                null
                            },
                            onMoveDown = if (i < customLevels.lastIndex) {
                                { onSwapCustom(custom, checkNotNull(customLevels[i + 1].custom)) }
                            } else {
                                null
                            },
                            onDelete = { pendingDelete = level },
                        )
                    }
                    if (customLevels.isEmpty()) {
                        Text(
                            strings.customLevelsHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                    ListRowDivider()
                    ListRow(
                        HafizIcons.Increase,
                        strings.newCustomLevel,
                        null,
                        Modifier.clickable(role = Role.Button, onClick = onNewCustom).testTag("custom.new"),
                    )
                }

                for (section in LevelSection.entries) {
                    val inSection = levels.filter { it.section == section }
                    if (inSection.isEmpty()) continue
                    key(section) {
                        var expanded by rememberSaveable { mutableStateOf(false) }
                        val masteredCount =
                            if (mode.endless) 0 else inSection.count { progress.best(it.id) >= it.masteryScore }
                        val shown = if (expanded) {
                            inSection
                        } else {
                            inSection.filter { mode.endless || progress.best(it.id) < it.masteryScore }
                        }
                        SectionCard(strings.levelSection(section)) {
                            shown.forEachIndexed { i, level ->
                                if (i > 0) ListRowDivider(indent = 70.dp)
                                val showsSurahs = !level.openings &&
                                    !(level.firstSurah == 0 && level.lastSurah == Quran.SURAH_COUNT - 1)
                                LevelItem(
                                    level = level,
                                    best = if (mode.endless) progress.runBest(mode, level.id) else progress.best(level.id),
                                    endless = mode.endless,
                                    lastDay = progress.levelLastDay[mode.key]?.get(level.id),
                                    today = today,
                                    isNext = level.index == nextIndex,
                                    subtitle = if (showsSurahs) {
                                        strings.surahNumbers(level.firstSurah + 1, level.lastSurah + 1)
                                    } else {
                                        null
                                    },
                                    tag = "level.${level.index}",
                                    onClick = { onPlay(level) },
                                )
                            }
                            if (masteredCount > 0) {
                                if (shown.isNotEmpty()) ListRowDivider(indent = 16.dp)
                                val scheme = MaterialTheme.colorScheme
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable(role = Role.Button) { expanded = !expanded }
                                        .testTag("levels.mastered.${section.name}")
                                        .heightIn(min = 56.dp)
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        if (expanded) strings.hideMastered else strings.showMastered(masteredCount),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = scheme.primary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(
                                        HafizIcons.Dropdown,
                                        contentDescription = null,
                                        tint = scheme.primary,
                                        modifier = Modifier.rotate(if (expanded) 180f else 0f),
                                    )
                                }
                            }
                        }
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
private fun Summary(
    subtitle: String,
    points: Int,
    mastered: Int,
    levelCount: Int,
    style: GameStyle,
    next: Level?,
    onPlayNext: () -> Unit,
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = scheme.primaryContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(subtitle, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.size(64.dp).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { if (levelCount == 0) 0f else mastered / levelCount.toFloat() },
                        modifier = Modifier.fillMaxSize(),
                        color = scheme.primary,
                        strokeWidth = 6.dp,
                        trackColor = scheme.onPrimaryContainer.copy(alpha = 0.12f),
                        strokeCap = StrokeCap.Round,
                        gapSize = 0.dp,
                    )
                    Text(strings.number(mastered), style = MaterialTheme.typography.titleMedium)
                }
                Column(Modifier.weight(1f)) {
                    Text(strings.masteredCount(mastered, levelCount), style = MaterialTheme.typography.titleMedium)
                    Text(strings.totalPoints(points), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        strings.masteryRule(style.masteryScore, style.questionsPerRound),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
            if (next != null) {
                Spacer(Modifier.height(12.dp))
                Button(onClick = onPlayNext, modifier = Modifier.fillMaxWidth().testTag("levels.next")) {
                    Icon(HafizIcons.Play, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${strings.upNext}: ${next.name(strings.language)}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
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

/** One row of a levels card, for built-in and custom levels; in [editing] mode the custom ones show their actions. */
@Composable
private fun LevelItem(
    level: Level,
    best: Int,
    endless: Boolean,
    lastDay: Long?,
    today: Long,
    isNext: Boolean,
    subtitle: String?,
    tag: String,
    onClick: () -> Unit,
    editing: Boolean = false,
    onMoveUp: (() -> Unit)? = null,
    onMoveDown: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
) {
    val questions = level.questionsPerRound
    val mastered = !endless && best >= level.masteryScore
    val quizColors = LocalQuizColors.current
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme

    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClickLabel = if (editing) strings.edit else strings.start, onClick = onClick)
            .testTag(tag)
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        val tile = when {
            mastered -> quizColors.correctContainer
            level.custom != null -> scheme.secondaryContainer
            isNext -> scheme.primary
            else -> scheme.secondaryContainer
        }
        Box(Modifier.size(40.dp).background(tile, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            if (mastered) {
                Icon(HafizIcons.CheckCircle, contentDescription = strings.mastered, tint = quizColors.correct)
            } else if (level.custom != null) {
                Icon(HafizIcons.CustomLevel, contentDescription = null, tint = scheme.onSecondaryContainer)
            } else {
                Text(
                    strings.number(level.index + 1),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isNext) scheme.onPrimary else scheme.onSecondaryContainer,
                )
            }
        }
        Column(Modifier.weight(1f)) {
            Text(level.name(strings.language), style = MaterialTheme.typography.bodyLarge, color = scheme.onSurface)
            val meta = listOfNotNull(
                subtitle,
                lastDay?.let { strings.daysAgo((today - it).toInt().coerceAtLeast(0)) },
            ).joinToString(" · ")
            if (meta.isNotEmpty()) {
                Text(meta, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            }
            if (!endless && !mastered && best > 0) {
                Spacer(Modifier.height(6.dp))
                RoundedProgressBar(
                    progress = { best.toFloat() / questions },
                    color = scheme.secondary,
                    marker = level.masteryScore / questions.toFloat(),
                )
            }
        }
        if (editing) {
            IconButton(onClick = { onMoveUp?.invoke() }, enabled = onMoveUp != null, modifier = Modifier.testTag("$tag.up")) {
                Icon(HafizIcons.MoveUp, contentDescription = strings.moveUp)
            }
            IconButton(
                onClick = { onMoveDown?.invoke() },
                enabled = onMoveDown != null,
                modifier = Modifier.testTag("$tag.down"),
            ) {
                Icon(HafizIcons.MoveDown, contentDescription = strings.moveDown)
            }
            IconButton(onClick = { onDelete?.invoke() }, modifier = Modifier.testTag("$tag.delete")) {
                Icon(HafizIcons.Delete, contentDescription = strings.delete)
            }
        } else {
            Text(
                if (!endless) {
                    strings.fraction(best, questions)
                } else if (best > 0) {
                    strings.number(best)
                } else {
                    "—"
                },
                style = MaterialTheme.typography.labelLarge,
                color = if (mastered) quizColors.correct else scheme.onSurfaceVariant,
            )
        }
    }
}
