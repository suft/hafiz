package suft.android.hafiz.ui.levels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.CustomLevel
import suft.android.hafiz.domain.CustomLevelKind
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.Juz
import suft.android.hafiz.domain.Levels
import suft.android.hafiz.domain.Quran
import suft.android.hafiz.ui.components.AppTopBar
import suft.android.hafiz.ui.i18n.LocalStrings

private const val NAME_MAX = 40

/**
 * Creates a custom level, or edits the one keyed [editKey] ([CustomLevel.key]; empty or unknown: a new level).
 * The surah picks and the juz' picks are kept apart: only the active tab's picks are saved.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomLevelScreen(
    progress: Progress,
    quran: Quran,
    editKey: String,
    onBack: () -> Unit,
    onSave: (CustomLevel) -> Unit,
) {
    val strings = LocalStrings.current
    val language = strings.language
    val initial = remember { progress.customLevels.firstOrNull { it.key == editKey } }
    var kind by rememberSaveable { mutableStateOf(initial?.kind ?: CustomLevelKind.Surahs) }
    var surahPicks by rememberSaveable {
        mutableStateOf<List<Int>>(initial?.takeIf { it.kind == CustomLevelKind.Surahs }?.numbers.orEmpty())
    }
    var juzPicks by rememberSaveable {
        mutableStateOf<List<Int>>(initial?.takeIf { it.kind == CustomLevelKind.Juz }?.numbers.orEmpty())
    }
    var name by rememberSaveable { mutableStateOf(initial?.name.orEmpty()) }

    val picks = if (kind == CustomLevelKind.Surahs) surahPicks else juzPicks
    val draft = picks.takeIf { it.isNotEmpty() }?.let { CustomLevel(kind, it.sorted(), name.trim().ifEmpty { null }) }
    val duplicate = draft != null && progress.customLevels.any { it.key == draft.key && it.key != initial?.key }

    fun toggle(list: List<Int>, n: Int): List<Int> = if (n in list) list - n else (list + n).sorted()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            AppTopBar(
                title = if (initial == null) strings.newCustomLevel else strings.editCustomLevel,
                onBack = onBack,
            )
        },
        bottomBar = {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Column(
                    Modifier.widthIn(max = 640.dp).navigationBarsPadding().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (duplicate) {
                        Text(
                            strings.customLevelExists,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    } else if (draft?.surahs?.size == 1) {
                        Text(
                            strings.customLevelOneSurah(strings.styleTitle(GameStyle.GuessSurah)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = { draft?.let(onSave) },
                        enabled = draft != null && !duplicate,
                        modifier = Modifier.fillMaxWidth().testTag("custom.save"),
                    ) { Text(strings.save) }
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(NAME_MAX) },
                    label = { Text(strings.customLevelName) },
                    placeholder = draft?.let { { Text(Levels.customName(it, quran, language)) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("custom.name"),
                )
                PrimaryTabRow(
                    selectedTabIndex = kind.ordinal,
                    containerColor = Color.Transparent,
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    listOf(strings.tabSurahs, strings.juzTab).forEachIndexed { i, label ->
                        Tab(
                            selected = kind.ordinal == i,
                            onClick = { kind = CustomLevelKind.entries[i] },
                            text = { Text(label) },
                        )
                    }
                }
                LazyColumn(Modifier.weight(1f)) {
                    if (kind == CustomLevelKind.Surahs) {
                        items((1..Quran.SURAH_COUNT).toList(), key = { it }) { n ->
                            PickRow(
                                checked = n in surahPicks,
                                tag = "pick.s$n",
                                onToggle = { surahPicks = toggle(surahPicks, n) },
                            ) {
                                Text(strings.number(n), Modifier.width(40.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(quran.surahs[n - 1].displayName(language), style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    } else {
                        items((1..Juz.COUNT).toList(), key = { it }) { n ->
                            val start = Juz.firstAyah(n, quran)
                            PickRow(
                                checked = n in juzPicks,
                                tag = "pick.j$n",
                                onToggle = { juzPicks = toggle(juzPicks, n) },
                            ) {
                                Column {
                                    Text(
                                        Levels.customName(CustomLevel(CustomLevelKind.Juz, listOf(n)), quran, language),
                                        style = MaterialTheme.typography.bodyLarge,
                                    )
                                    Text(
                                        quran.reference(start..start, language),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PickRow(checked: Boolean, tag: String, onToggle: () -> Unit, label: @Composable () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .testTag(tag)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() })
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        label()
    }
}
