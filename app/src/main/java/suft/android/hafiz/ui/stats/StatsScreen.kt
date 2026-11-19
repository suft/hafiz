package suft.android.hafiz.ui.stats

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import suft.android.hafiz.AppContainer
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.Quran
import suft.android.hafiz.ui.components.AppTopBar
import suft.android.hafiz.ui.components.rememberToday
import suft.android.hafiz.ui.i18n.LocalStrings
import suft.android.hafiz.ui.icons.HafizIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    container: AppContainer,
    progress: Progress,
    quran: Quran,
    onBack: () -> Unit,
    onPractice: (Int) -> Unit,
    onReview: (List<Int>) -> Unit,
) {
    var confirmReset by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val strings = LocalStrings.current
    val today = rememberToday()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var selectedSurah by rememberSaveable { mutableStateOf<Int?>(null) }
    // Held here, so switching tabs keeps each tab's scroll position.
    val overviewState = rememberLazyListState()
    val surahsState = rememberLazyListState()
    val activityState = rememberLazyListState()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            AppTopBar(
                title = strings.statistics,
                onBack = onBack,
                actions = {
                    if (progress.afterStatisticsReset() != progress) {
                        IconButton(onClick = { confirmReset = true }) {
                            Icon(HafizIcons.ClearStats, contentDescription = strings.clearStatistics)
                        }
                    }
                },
            )
        },
    ) { padding ->
        val bottomPadding = padding.calculateBottomPadding()
        Column(Modifier.padding(top = padding.calculateTopPadding())) {
            PrimaryTabRow(selectedTabIndex = tab, containerColor = Color.Transparent) {
                listOf(strings.tabOverview, strings.tabSurahs, strings.tabActivity).forEachIndexed { i, label ->
                    Tab(selected = tab == i, onClick = { tab = i }, text = { Text(label) })
                }
            }
            when (tab) {
                0 -> OverviewTab(progress, quran, bottomPadding, overviewState)
                1 -> SurahsTab(
                    progress = progress,
                    quran = quran,
                    selected = selectedSurah,
                    onSelect = { selectedSurah = it },
                    onPractice = onPractice,
                    onReview = onReview,
                    onResetSurah = { index -> scope.launch { container.progress.resetSurah(index) } },
                    bottomPadding = bottomPadding,
                    listState = surahsState,
                )
                else -> ActivityTab(progress, quran, today, bottomPadding, activityState)
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text(strings.clearStatisticsQuestion) },
            text = { Text(strings.clearStatisticsBody) },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    scope.launch { container.progress.resetStatistics() }
                }) { Text(strings.clear) }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text(strings.cancel) } },
        )
    }
}

@Composable
internal fun SectionHeader(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = 8.dp).semantics { heading() },
    )
}
