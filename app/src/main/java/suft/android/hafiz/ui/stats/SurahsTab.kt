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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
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
        item { SurahMap(scores, quran, selected, onSelect, onPractice) }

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
            item {
                Text(
                    strings.noMistakes,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                )
            }
        } else {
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SurahMap(
    scores: Map<Int, Score>,
    quran: Quran,
    selected: Int?,
    onSelect: (Int) -> Unit,
    onPractice: (Int) -> Unit,
) {
    val strings = LocalStrings.current
    val quizColors = LocalQuizColors.current
    val scheme = MaterialTheme.colorScheme

    fun tierColor(tier: SurahTier): Color = when (tier) {
        SurahTier.NotPractised -> scheme.surfaceContainerHigh
        SurahTier.Weak -> quizColors.wrong.copy(alpha = 0.30f)
        SurahTier.Fair -> quizColors.gold.copy(alpha = 0.40f)
        SurahTier.Strong -> quizColors.correct.copy(alpha = 0.35f)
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
                                SurahTier.Weak -> strings.tierWeak
                                SurahTier.Fair -> strings.tierFair
                                SurahTier.Strong -> strings.tierStrong
                            }
                            // The tier is not told by colour alone: Weak cells are outlined, Strong cells carry a check.
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .then(
                                        if (selected == i) Modifier.border(2.dp, scheme.primary, CellShape).padding(3.dp) else Modifier,
                                    )
                                    .clip(CellShape)
                                    .background(tierColor(tier))
                                    .then(if (tier == SurahTier.Weak) Modifier.border(2.dp, quizColors.wrong, CellShape) else Modifier)
                                    .clickable { onSelect(i) }
                                    .semantics {
                                        contentDescription = strings.surahCell(name, tierLabel, scores[i]?.takeIf { it.total > 0 }?.percent)
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    strings.number(i + 1),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onSurface,
                                )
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
            LegendEntry(tierColor(SurahTier.Weak), strings.tierWeak, LegendMarker.OutlinedSwatch, accent = quizColors.wrong)
            LegendEntry(tierColor(SurahTier.Fair), strings.tierFair)
            LegendEntry(tierColor(SurahTier.Strong), strings.tierStrong, LegendMarker.CheckedSwatch, accent = quizColors.correct)
        }

        selected?.let { index ->
            val score = scores[index]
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
                            if (score != null && score.total > 0) {
                                strings.surahCounts(score.correct, score.wrong)
                            } else {
                                strings.notPractisedYet
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = { onPractice(index) }) { Text(strings.practice) }
                }
            }
        }
    }
}

/** How a [LegendEntry] draws its marker; the map and the chart say more than colour alone. */
internal enum class LegendMarker { Swatch, OutlinedSwatch, CheckedSwatch, Dot, Ring }

@Composable
internal fun LegendEntry(color: Color, label: String, marker: LegendMarker = LegendMarker.Swatch, accent: Color = color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        when (marker) {
            LegendMarker.Swatch, LegendMarker.OutlinedSwatch, LegendMarker.CheckedSwatch -> Box(
                Modifier
                    .size(12.dp)
                    .clip(CellShape)
                    .background(color)
                    .then(if (marker == LegendMarker.OutlinedSwatch) Modifier.border(2.dp, accent, CellShape) else Modifier),
                contentAlignment = Alignment.Center,
            ) {
                if (marker == LegendMarker.CheckedSwatch) {
                    Icon(HafizIcons.Check, contentDescription = null, tint = accent, modifier = Modifier.size(8.dp))
                }
            }
            LegendMarker.Dot -> Box(Modifier.size(10.dp).clip(CircleShape).background(color))
            LegendMarker.Ring -> Box(Modifier.size(10.dp).border(2.dp, color, CircleShape))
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
                    color = if (score.percent >= Stats.FAIR_PERCENT) quizColors.correct else quizColors.wrong,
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
