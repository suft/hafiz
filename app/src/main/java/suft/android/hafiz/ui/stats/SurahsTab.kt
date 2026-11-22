package suft.android.hafiz.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.Quran
import suft.android.hafiz.domain.Score
import suft.android.hafiz.domain.Stats
import suft.android.hafiz.domain.SurahTier
import suft.android.hafiz.ui.components.RoundedProgressBar
import suft.android.hafiz.ui.components.hafizCardColors
import suft.android.hafiz.ui.i18n.LocalStrings
import suft.android.hafiz.ui.icons.HafizIcons
import suft.android.hafiz.ui.theme.LocalQuizColors

@Composable
internal fun SurahsTab(
    progress: Progress,
    quran: Quran,
    selected: Int?,
    onSelect: (Int) -> Unit,
    onPractice: (Int) -> Unit,
    onReview: (List<Int>) -> Unit,
    onResetSurah: (Int) -> Unit,
    bottomPadding: Dp,
    listState: LazyListState = rememberLazyListState(),
) {
    val strings = LocalStrings.current
    val scores = remember(progress) { progress.surahScores() }
    val practisedCount = scores.count { it.value.total > 0 }
    val ranked = remember(progress) { Stats.weakestFirst(scores) }
    val strong = remember(progress) { Stats.strongestFirst(scores) }

    LazyColumn(
        state = listState,
        contentPadding = tabContentPadding(bottomPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item { SectionHeader(strings.surahMap) }
        item {
            Text(
                strings.surahsPractised(practisedCount, Quran.SURAH_COUNT),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item { SurahMap(scores, quran, selected, onSelect, onPractice, onResetSurah) }

        if (progress.overall.total == 0) {
            item {
                Text(
                    strings.statisticsEmpty,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                )
            }
            return@LazyColumn
        }

        if (ranked.isEmpty()) {
            // Nothing ranks as weak. "No mistakes" only when no surah ever had one (the lifetime counts include the window),
            // and only after enough answers to mean something; until then the page reads as still empty.
            val hadMistakes = progress.surahWrong.values.any { it > 0 }
            val enoughAnswers = scores.values.sumOf { it.total } >= Stats.NO_MISTAKES_MIN_ANSWERS
            val stillEmpty = !hadMistakes && !enoughAnswers
            item {
                Text(
                    when {
                        hadMistakes -> strings.nothingToReview(Stats.STRONG_PERCENT)
                        enoughAnswers -> strings.noMistakes
                        else -> strings.statisticsEmpty
                    },
                    style = if (stillEmpty) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                )
            }
        } else {
            item {
                Button(
                    onClick = { onReview(Stats.reviewSurahs(scores, progress.surahLastDay)) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(strings.reviewWeakSurahs) }
            }
            item { SectionHeader(strings.surahsToReview) }
            itemsIndexed(ranked, key = { _, entry -> "weak-${entry.surahIndex}" }) { i, item ->
                SurahRow(
                    rank = i + 1,
                    name = quran.surahs[item.surahIndex].displayName(strings.language),
                    score = item.score,
                    highlight = Stats.tier(item.score) == SurahTier.Weak,
                    onPractice = { onPractice(item.surahIndex) },
                )
            }
        }

        if (strong.isNotEmpty()) {
            item { SectionHeader(strings.strongestSurahs) }
            itemsIndexed(strong, key = { _, entry -> "strong-${entry.surahIndex}" }) { i, item ->
                SurahRow(
                    rank = i + 1,
                    name = quran.surahs[item.surahIndex].displayName(strings.language),
                    score = item.score,
                    highlight = false,
                    onPractice = null,
                )
            }
        }
    }
}

private const val MAX_MAP_COLUMNS = 10
private val MIN_CELL = 48.dp
private val CELL_GAP = 4.dp
private val CellShape = RoundedCornerShape(8.dp)

/** A dashed rounded outline drawn inside the bounds: the "too few answers" cell and its legend swatch. */
private fun Modifier.dashedOutline(color: Color, width: Dp = 1.5.dp, radius: Dp = 8.dp): Modifier = drawBehind {
    val stroke = width.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius(radius.toPx()),
        style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SurahMap(
    scores: Map<Int, Score>,
    quran: Quran,
    selected: Int?,
    onSelect: (Int) -> Unit,
    onPractice: (Int) -> Unit,
    onResetSurah: (Int) -> Unit,
) {
    val strings = LocalStrings.current
    val quizColors = LocalQuizColors.current
    val scheme = MaterialTheme.colorScheme
    var confirmReset by rememberSaveable(selected) { mutableStateOf(false) }

    fun tierColor(tier: SurahTier): Color = when (tier) {
        SurahTier.NotPractised, SurahTier.Few -> scheme.surfaceContainerHigh
        SurahTier.Weak -> quizColors.review.copy(alpha = 0.25f)
        SurahTier.Fair -> quizColors.gold.copy(alpha = 0.40f)
        SurahTier.Strong -> quizColors.correct.copy(alpha = STRONG_TINT_ALPHA)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columns = ((maxWidth + CELL_GAP) / (MIN_CELL + CELL_GAP)).toInt().coerceIn(1, MAX_MAP_COLUMNS)
            Column(verticalArrangement = Arrangement.spacedBy(CELL_GAP)) {
                for (row in (0 until Quran.SURAH_COUNT).chunked(columns)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(CELL_GAP)) {
                        for (i in row) {
                            val name = quran.surahs[i].displayName(strings.language)
                            val tier = Stats.tier(scores[i])
                            val tierLabel = when (tier) {
                                SurahTier.NotPractised -> strings.tierNotPractised
                                SurahTier.Few -> strings.tierFew
                                SurahTier.Weak -> strings.tierWeak
                                SurahTier.Fair -> strings.tierFair
                                SurahTier.Strong -> strings.tierStrong
                            }
                            val isSelected = selected == i
                            // The tier is not told by colour alone: Few cells are dashed, Weak cells outlined,
                            // Fair cells carry a dot and Strong cells a check.
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .then(
                                        if (isSelected) Modifier.border(2.dp, scheme.primary, CellShape).padding(3.dp) else Modifier,
                                    )
                                    .clip(CellShape)
                                    .background(tierColor(tier))
                                    .then(
                                        when (tier) {
                                            SurahTier.Weak -> Modifier.border(2.dp, quizColors.review, CellShape)
                                            SurahTier.Few -> Modifier.dashedOutline(scheme.onSurfaceVariant)
                                            else -> Modifier
                                        },
                                    )
                                    .clickable(role = Role.Button) { onSelect(i) }
                                    .semantics {
                                        this.selected = isSelected
                                        contentDescription = strings.surahCell(name, tierLabel, scores[i]?.takeIf { it.total > 0 }?.percent)
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    strings.number(i + 1),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onSurface,
                                )
                                if (tier == SurahTier.Fair) {
                                    Box(
                                        Modifier
                                            .align(Alignment.TopStart)
                                            .padding(3.dp)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(scheme.onSurfaceVariant),
                                    )
                                }
                                if (tier == SurahTier.Strong) {
                                    Icon(
                                        HafizIcons.Check,
                                        contentDescription = null,
                                        tint = quizColors.correct,
                                        modifier = Modifier.align(Alignment.TopEnd).padding(2.dp).size(10.dp),
                                    )
                                }
                            }
                        }
                        // Keep the last row's cells the same size as the full rows.
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            LegendEntry(tierColor(SurahTier.NotPractised), strings.tierNotPractised)
            LegendEntry(tierColor(SurahTier.Few), strings.tierFew, LegendMarker.DashedSwatch, accent = scheme.onSurfaceVariant)
            LegendEntry(tierColor(SurahTier.Weak), strings.tierWeak, LegendMarker.OutlinedSwatch, accent = quizColors.review)
            LegendEntry(tierColor(SurahTier.Fair), strings.tierFair, LegendMarker.DotSwatch, accent = scheme.onSurfaceVariant)
            LegendEntry(tierColor(SurahTier.Strong), strings.tierStrong, LegendMarker.CheckedSwatch, accent = quizColors.correct)
        }

        selected?.let { index ->
            val score = scores[index]
            val practised = score != null && score.total > 0
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = hafizCardColors(),
            ) {
                Row(
                    modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            strings.rankedSurah(index + 1, quran.surahs[index].displayName(strings.language)),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            if (score != null && practised) {
                                strings.surahCounts(score.correct, score.wrong)
                            } else {
                                strings.notPractisedYet
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        TextButton(onClick = { onPractice(index) }) { Text(strings.practice) }
                        if (practised) {
                            TextButton(onClick = { confirmReset = true }) { Text(strings.resetSurah) }
                        }
                    }
                }
            }
            if (confirmReset) {
                AlertDialog(
                    onDismissRequest = { confirmReset = false },
                    title = { Text(strings.resetSurahQuestion(quran.surahs[index].displayName(strings.language))) },
                    text = { Text(strings.resetSurahBody) },
                    confirmButton = {
                        TextButton(onClick = {
                            confirmReset = false
                            onResetSurah(index)
                        }) { Text(strings.reset) }
                    },
                    dismissButton = { TextButton(onClick = { confirmReset = false }) { Text(strings.cancel) } },
                )
            }
        }
    }
}

/** Tint of a Strong cell; the check in `correct` on top needs 3 : 1 against it (3.7 : 1 light, 7 : 1 dark on the page). */
private const val STRONG_TINT_ALPHA = 0.20f

/** How a [LegendEntry] draws its marker; the map and the chart say more than colour alone. */
internal enum class LegendMarker { Swatch, OutlinedSwatch, DashedSwatch, DotSwatch, CheckedSwatch, Dot, Ring, Dash }

@Composable
internal fun LegendEntry(color: Color, label: String, marker: LegendMarker = LegendMarker.Swatch, accent: Color = color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        when (marker) {
            LegendMarker.Swatch,
            LegendMarker.OutlinedSwatch,
            LegendMarker.DashedSwatch,
            LegendMarker.DotSwatch,
            LegendMarker.CheckedSwatch,
            -> Box(
                Modifier
                    .size(12.dp)
                    .clip(CellShape)
                    .background(color)
                    .then(
                        when (marker) {
                            LegendMarker.OutlinedSwatch -> Modifier.border(2.dp, accent, CellShape)
                            LegendMarker.DashedSwatch -> Modifier.dashedOutline(accent, width = 1.dp, radius = 4.dp)
                            else -> Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (marker == LegendMarker.CheckedSwatch) {
                    Icon(HafizIcons.Check, contentDescription = null, tint = accent, modifier = Modifier.size(8.dp))
                }
                if (marker == LegendMarker.DotSwatch) {
                    Box(Modifier.align(Alignment.TopStart).padding(1.dp).size(4.dp).clip(CircleShape).background(accent))
                }
            }
            LegendMarker.Dot -> Box(Modifier.size(10.dp).clip(CircleShape).background(color))
            LegendMarker.Ring -> Box(Modifier.size(10.dp).border(2.dp, color, CircleShape))
            LegendMarker.Dash -> Box(
                Modifier
                    .size(12.dp, 2.dp)
                    .drawBehind {
                        drawLine(
                            color,
                            Offset(0f, size.height / 2),
                            Offset(size.width, size.height / 2),
                            strokeWidth = size.height,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 2.dp.toPx())),
                        )
                    },
            )
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun SurahRow(rank: Int, name: String, score: Score, highlight: Boolean, onPractice: (() -> Unit)?) {
    val quizColors = LocalQuizColors.current
    val strings = LocalStrings.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = if (highlight) {
            CardDefaults.cardColors(containerColor = quizColors.wrongContainer.copy(alpha = 0.9f))
        } else {
            hafizCardColors()
        },
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    strings.rankedSurah(rank, name),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    strings.percent(score.percent),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (score.percent >= Stats.FAIR_PERCENT) quizColors.correct else quizColors.review,
                )
            }
            Spacer(Modifier.height(6.dp))
            RoundedProgressBar(
                progress = { score.accuracy.toFloat() },
                color = quizColors.correct,
                trackColor = quizColors.wrong.copy(alpha = 0.35f),
            )
            Spacer(Modifier.height(4.dp))
            val counts = strings.surahCounts(score.correct, score.wrong)
            if (onPractice == null) {
                Text(
                    counts,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        counts,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onPractice) { Text(strings.practice) }
                }
            }
        }
    }
}
