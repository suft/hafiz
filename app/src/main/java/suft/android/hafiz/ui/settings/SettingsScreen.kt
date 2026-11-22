package suft.android.hafiz.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import suft.android.hafiz.AppContainer
import suft.android.hafiz.audio.Reciter
import suft.android.hafiz.audio.Reciters
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.MushafEdition
import suft.android.hafiz.domain.ThemeMode
import suft.android.hafiz.ui.components.AppTopBar
import suft.android.hafiz.ui.i18n.LocalStrings
import suft.android.hafiz.ui.i18n.SystemAppLanguage
import suft.android.hafiz.ui.icons.HafizIcons
import suft.android.hafiz.ui.theme.InterFont
import suft.android.hafiz.ui.theme.NaskhFont
import suft.android.hafiz.ui.theme.quranTextStyle

private enum class SettingsPicker { Language, Theme, Edition, Reciter }

/**
 * Settings page, opened from the gear on the main menu: three section cards (App: language and theme; Quran text:
 * size with a live preview and the mushaf print for Where's the Ayah?; Quiz: auto-advance, reciter and auto-play).
 * Pickers open a radio-list dialog; every change applies immediately.
 */
@Composable
fun SettingsScreen(container: AppContainer, progress: Progress, quranPreview: String, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var picker by rememberSaveable { mutableStateOf<SettingsPicker?>(null) }
    val chevron: @Composable () -> Unit = {
        Icon(HafizIcons.Chevron, contentDescription = null, modifier = Modifier.size(20.dp), tint = scheme.onSurfaceVariant)
    }
    val language = strings.language
    val themeMode = progress.themeMode
    val edition = progress.mushafEdition
    val reciter = Reciters.byFolder(progress.reciterFolder)

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { AppTopBar(title = strings.settings, onBack = onBack) },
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
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp + padding.calculateBottomPadding()),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                SettingsSection(strings.settingsAppSection) {
                    SettingsRow(
                        HafizIcons.Language,
                        strings.languageLabel,
                        language.endonym,
                        Modifier.clickable(role = Role.Button) { picker = SettingsPicker.Language },
                        chevron,
                    )
                    SettingsDivider()
                    SettingsRow(
                        HafizIcons.Theme,
                        strings.themeLabel,
                        strings.themeName(themeMode),
                        Modifier.clickable(role = Role.Button) { picker = SettingsPicker.Theme },
                        chevron,
                    )
                }
                SettingsSection(strings.settingsQuranTextSection) {
                    FontSizeStepper(
                        progress.quranFontSize,
                        { delta -> scope.launch { container.progress.adjustQuranFontSize(delta) } },
                        quranPreview,
                    )
                    SettingsDivider()
                    SettingsRow(
                        HafizIcons.Mushaf,
                        strings.mushafEditionLabel,
                        strings.mushafEditionName(edition),
                        Modifier.clickable(role = Role.Button) { picker = SettingsPicker.Edition },
                        chevron,
                    )
                }
                SettingsSection(strings.settingsQuizSection) {
                    SettingsRow(
                        HafizIcons.AutoAdvance,
                        strings.autoAdvanceLabel,
                        strings.autoAdvanceNote,
                        Modifier.toggleable(
                            value = progress.autoAdvance,
                            role = Role.Switch,
                            onValueChange = { scope.launch { container.progress.setAutoAdvance(it) } },
                        ),
                        { Switch(checked = progress.autoAdvance, onCheckedChange = null) },
                    )
                    SettingsDivider()
                    SettingsRow(
                        HafizIcons.Reciter,
                        strings.reciterLabel,
                        reciter.name(strings.language),
                        Modifier.clickable(role = Role.Button) { picker = SettingsPicker.Reciter },
                        chevron,
                    )
                    SettingsDivider()
                    SettingsRow(
                        HafizIcons.AutoPlay,
                        strings.autoPlayDescription,
                        null,
                        Modifier.toggleable(
                            value = progress.autoPlay,
                            role = Role.Switch,
                            onValueChange = { scope.launch { container.progress.setAutoPlay(it) } },
                        ),
                        { Switch(checked = progress.autoPlay, onCheckedChange = null) },
                    )
                }
            }
        }
    }

    val dismiss = { picker = null }
    when (picker) {
        SettingsPicker.Language -> ChoiceDialog(
            strings.languageLabel,
            AppLanguage.entries,
            language,
            onSelect = {
                if (it != language) scope.launch { container.progress.setLanguage(it); SystemAppLanguage.set(context, it) }
            },
            onDismiss = dismiss,
        ) { lang ->
            // The endonym is read in its own language's voice, whatever the UI language is.
            Text(
                lang.endonym,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = if (lang == AppLanguage.Arabic) NaskhFont else InterFont,
                ),
                modifier = Modifier.semantics {
                    text = AnnotatedString(lang.endonym, SpanStyle(localeList = LocaleList(lang.tag)))
                },
            )
        }
        SettingsPicker.Theme -> ChoiceDialog(
            strings.themeLabel,
            ThemeMode.entries,
            themeMode,
            onSelect = { if (it != themeMode) scope.launch { container.progress.setThemeMode(it) } },
            onDismiss = dismiss,
        ) { Text(strings.themeName(it), style = MaterialTheme.typography.bodyLarge) }
        SettingsPicker.Edition -> ChoiceDialog(
            strings.mushafEditionLabel,
            MushafEdition.entries,
            edition,
            onSelect = { if (it != edition) scope.launch { container.progress.setMushafEdition(it) } },
            onDismiss = dismiss,
        ) {
            Column {
                Text(strings.mushafEditionName(it), style = MaterialTheme.typography.bodyLarge)
                Text(
                    strings.mushafEditionNote(it),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
        SettingsPicker.Reciter -> ChoiceDialog(
            strings.reciterLabel,
            Reciters.all,
            reciter,
            onSelect = { if (it != reciter) scope.launch { container.progress.setReciter(it.folder) } },
            onDismiss = dismiss,
        ) { Text(it.name(strings.language), style = MaterialTheme.typography.bodyLarge) }
        null -> Unit
    }
}

/** Endonyms, shown in the language row and dialog and read by TalkBack: they do not change with the UI language. */
private val AppLanguage.endonym: String
    get() = when (this) {
        AppLanguage.Arabic -> "العربية"
        AppLanguage.English -> "English"
        AppLanguage.German -> "Deutsch"
        AppLanguage.Spanish -> "Español"
        AppLanguage.French -> "Français"
        AppLanguage.Italian -> "Italiano"
        AppLanguage.Portuguese -> "Português"
    }

/** A heading above a rounded card that holds one group of settings rows. */
@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth()) {
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            color = scheme.primary,
            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp).semantics { heading() },
        )
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = scheme.surfaceContainerLow) {
            Column(content = content)
        }
    }
}

/** Separates two rows of a [SettingsSection]; indented to line up with the row text, past the icon. */
@Composable
private fun ColumnScope.SettingsDivider() {
    HorizontalDivider(Modifier.padding(start = 56.dp), color = MaterialTheme.colorScheme.outlineVariant)
}

/** One settings row: icon, title and optional current [value]. The caller's [modifier] makes it tappable. */
@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    value: String?,
    modifier: Modifier,
    trailing: @Composable (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp), tint = scheme.onSurfaceVariant)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = scheme.onSurface)
            if (value != null) {
                Text(value, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

/** A radio list in a dialog. Picking an option applies it and closes the dialog; the list scrolls for long sets. */
@Composable
private fun <T> ChoiceDialog(
    title: String,
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    option: @Composable (T) -> Unit,
) {
    val strings = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.selectableGroup().verticalScroll(rememberScrollState())) {
                options.forEach {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .selectable(
                                selected = it == selected,
                                role = Role.RadioButton,
                                onClick = { onSelect(it); onDismiss() },
                            )
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = it == selected, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        option(it)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } },
    )
}

/** A minus or plus button that keeps stepping while it is held: after 400 ms, every 80 ms. */
@Composable
private fun StepButton(
    delta: Int,
    enabled: Boolean,
    onStep: (Int) -> Unit,
    icon: ImageVector,
    description: String,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val currentStep by rememberUpdatedState(onStep)
    // The release of a hold still arrives as a click; it must not add one more step.
    var repeated by remember { mutableStateOf(false) }
    LaunchedEffect(pressed, enabled) {
        if (pressed && enabled) {
            repeated = false
            delay(400)
            repeated = true
            while (true) {
                currentStep(delta)
                delay(80)
            }
        }
    }
    IconButton(
        onClick = { if (repeated) repeated = false else onStep(delta) },
        enabled = enabled,
        interactionSource = source,
    ) {
        Icon(icon, contentDescription = description)
    }
}

@Composable
private fun FontSizeStepper(size: Int, onStep: (Int) -> Unit, preview: String) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(HafizIcons.TextSize, contentDescription = null, modifier = Modifier.size(24.dp), tint = scheme.onSurfaceVariant)
            Spacer(Modifier.width(16.dp))
            Text(
                strings.quranFontSizeLabel,
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            StepButton(-1, size > Progress.QURAN_FONT_MIN, onStep, HafizIcons.Decrease, strings.decreaseFontSize)
            Text(
                strings.number(size),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 32.dp).semantics { liveRegion = LiveRegionMode.Polite },
            )
            StepButton(+1, size < Progress.QURAN_FONT_MAX, onStep, HafizIcons.Increase, strings.increaseFontSize)
        }
        Text(
            preview,
            style = quranTextStyle(size, LocalDensity.current.fontScale),
            textAlign = TextAlign.Center,
            color = scheme.onSurface,
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        )
    }
}
