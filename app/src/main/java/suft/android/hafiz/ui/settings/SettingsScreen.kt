package suft.android.hafiz.ui.settings

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import suft.android.hafiz.AppContainer
import suft.android.hafiz.audio.Reciter
import suft.android.hafiz.audio.Reciters
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.MushafEdition
import suft.android.hafiz.domain.ThemeMode
import suft.android.hafiz.domain.Weekday
import suft.android.hafiz.ui.components.AppTopBar
import suft.android.hafiz.ui.components.ChoiceSheet
import suft.android.hafiz.ui.components.ListRow
import suft.android.hafiz.ui.components.ListRowDivider
import suft.android.hafiz.ui.components.SectionCard
import suft.android.hafiz.ui.i18n.LocalStrings
import suft.android.hafiz.ui.i18n.SystemAppLanguage
import suft.android.hafiz.ui.icons.HafizIcons
import suft.android.hafiz.ui.theme.InterFont
import suft.android.hafiz.ui.theme.NaskhFont
import suft.android.hafiz.ui.theme.quranTextStyle

private enum class SettingsPicker { Language, Theme, Edition, Reciter, ReminderTime, StreakReminderTime }

/**
 * Settings page, opened from the gear on the main menu: four section cards (App: language and theme; Quran text:
 * size with a live preview and the mushaf print for Where's the Ayah?; Quiz: auto-advance with its two delays,
 * reciter and auto-play; Reminders: the daily reminder with its time and days, and the streak reminder with its time).
 * Pickers open a [ChoiceSheet] or a time dialog: a choice applies when it is saved; the switches and the text size
 * apply immediately.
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
    val is24Hour = DateFormat.is24HourFormat(context)
    var notificationsAllowed by remember { mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled()) }
    LifecycleResumeEffect(Unit) {
        notificationsAllowed = NotificationManagerCompat.from(context).areNotificationsEnabled()
        onPauseOrDispose { }
    }
    var pendingEnable by remember { mutableStateOf<(suspend () -> Unit)?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val write = pendingEnable
        pendingEnable = null
        notificationsAllowed = NotificationManagerCompat.from(context).areNotificationsEnabled()
        if (granted && write != null) scope.launch { write() }
    }
    // Turning a reminder on asks for the notification permission first (Android 13+); a denial leaves it off.
    fun turnOn(enabled: Boolean, write: suspend () -> Unit) {
        val allowed = !enabled || Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (allowed) {
            scope.launch { write() }
        } else {
            pendingEnable = write
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    fun openNotificationSettings() {
        val intent = if (Build.VERSION.SDK_INT >= 26) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
        }
    }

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
                // Every card here carries the "settings.section" tag: the screenshot test takes one shot per tagged card.
                SectionCard(strings.settingsAppSection, modifier = Modifier.testTag("settings.section")) {
                    ListRow(
                        HafizIcons.Language,
                        strings.languageLabel,
                        language.endonym,
                        Modifier.clickable(role = Role.Button) { picker = SettingsPicker.Language },
                        chevron,
                    )
                    ListRowDivider()
                    ListRow(
                        HafizIcons.Theme,
                        strings.themeLabel,
                        strings.themeName(themeMode),
                        Modifier.clickable(role = Role.Button) { picker = SettingsPicker.Theme },
                        chevron,
                    )
                }
                SectionCard(strings.settingsQuranTextSection, modifier = Modifier.testTag("settings.section")) {
                    FontSizeStepper(
                        progress.quranFontSize,
                        { delta -> scope.launch { container.progress.adjustQuranFontSize(delta) } },
                        quranPreview,
                    )
                    ListRowDivider()
                    ListRow(
                        HafizIcons.Mushaf,
                        strings.mushafEditionLabel,
                        strings.mushafEditionName(edition),
                        Modifier.clickable(role = Role.Button) { picker = SettingsPicker.Edition },
                        chevron,
                    )
                }
                SectionCard(strings.settingsQuizSection, modifier = Modifier.testTag("settings.section")) {
                    ListRow(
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
                    ListRowDivider()
                    DelaySlider(
                        strings.correctDelayLabel,
                        progress.correctDelayTenths.coerceIn(Progress.DELAY_MIN, Progress.DELAY_MAX),
                        enabled = progress.autoAdvance,
                        tag = "settings.correctDelay",
                    ) { scope.launch { container.progress.setCorrectDelay(it) } }
                    DelaySlider(
                        strings.wrongDelayLabel,
                        progress.wrongDelayTenths.coerceIn(Progress.DELAY_MIN, Progress.DELAY_MAX),
                        enabled = progress.autoAdvance,
                        tag = "settings.wrongDelay",
                    ) { scope.launch { container.progress.setWrongDelay(it) } }
                    ListRowDivider()
                    ListRow(
                        HafizIcons.HoldOnTouch,
                        strings.holdOnTouchLabel,
                        strings.holdOnTouchNote,
                        Modifier
                            .toggleable(
                                value = progress.holdOnTouch,
                                enabled = progress.autoAdvance,
                                role = Role.Switch,
                                onValueChange = { scope.launch { container.progress.setHoldOnTouch(it) } },
                            )
                            .testTag("settings.holdOnTouch"),
                        {
                            Switch(checked = progress.holdOnTouch, onCheckedChange = null, enabled = progress.autoAdvance)
                        },
                    )
                    ListRowDivider()
                    ListRow(
                        HafizIcons.Reciter,
                        strings.reciterLabel,
                        reciter.name(strings.language),
                        Modifier.clickable(role = Role.Button) { picker = SettingsPicker.Reciter },
                        chevron,
                    )
                    ListRowDivider()
                    ListRow(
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
                SectionCard(strings.settingsRemindersSection, modifier = Modifier.testTag("settings.section")) {
                    ListRow(
                        HafizIcons.Reminder,
                        strings.reminderLabel,
                        null,
                        Modifier
                            .toggleable(
                                value = progress.reminderEnabled,
                                role = Role.Switch,
                                onValueChange = { on -> turnOn(on) { container.progress.setReminder(on) } },
                            )
                            .testTag("settings.reminder"),
                        { Switch(checked = progress.reminderEnabled, onCheckedChange = null) },
                    )
                    if (progress.reminderEnabled) {
                        ListRowDivider()
                        ListRow(
                            HafizIcons.ReminderTime,
                            strings.reminderTimeLabel,
                            strings.timeOfDay(progress.reminderMinute, is24Hour),
                            Modifier
                                .clickable(role = Role.Button) { picker = SettingsPicker.ReminderTime }
                                .testTag("settings.reminderTime"),
                            chevron,
                        )
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            Modifier
                                .padding(start = 56.dp, end = 16.dp, bottom = 12.dp)
                                .semantics { contentDescription = strings.reminderDaysLabel },
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            for (day in Weekday.inLocaleOrder()) {
                                val selected = day in progress.reminderDays
                                FilterChip(
                                    selected = selected,
                                    onClick = { scope.launch { container.progress.setReminderDay(day, !selected) } },
                                    label = { Text(strings.weekdayShort(day)) },
                                    modifier = Modifier
                                        .testTag("settings.reminderDay.${day.name}")
                                        .semantics { contentDescription = strings.weekdayName(day) },
                                    enabled = !(selected && progress.reminderDays.size == 1),
                                )
                            }
                        }
                    }
                    ListRowDivider()
                    ListRow(
                        HafizIcons.Streak,
                        strings.streakReminderLabel,
                        strings.streakReminderNote,
                        Modifier
                            .toggleable(
                                value = progress.streakReminderEnabled,
                                role = Role.Switch,
                                onValueChange = { on -> turnOn(on) { container.progress.setStreakReminder(on) } },
                            )
                            .testTag("settings.streakReminder"),
                        { Switch(checked = progress.streakReminderEnabled, onCheckedChange = null) },
                    )
                    if (progress.streakReminderEnabled) {
                        ListRowDivider()
                        ListRow(
                            HafizIcons.ReminderTime,
                            strings.reminderTimeLabel,
                            strings.timeOfDay(progress.streakReminderMinute, is24Hour),
                            Modifier
                                .clickable(role = Role.Button) { picker = SettingsPicker.StreakReminderTime }
                                .testTag("settings.streakReminderTime"),
                            chevron,
                        )
                    }
                    if ((progress.reminderEnabled || progress.streakReminderEnabled) && !notificationsAllowed) {
                        Column(Modifier.padding(start = 56.dp, end = 16.dp, bottom = 8.dp)) {
                            Text(
                                strings.notificationsBlocked,
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.error,
                            )
                            TextButton(onClick = { openNotificationSettings() }) {
                                Text(strings.openNotificationSettings)
                            }
                        }
                    }
                }
            }
        }
    }

    val dismiss = { picker = null }
    when (picker) {
        SettingsPicker.Language -> ChoiceSheet(
            strings.languageLabel,
            AppLanguage.entries,
            language,
            onConfirm = {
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
        SettingsPicker.Theme -> ChoiceSheet(
            strings.themeLabel,
            ThemeMode.entries,
            themeMode,
            onConfirm = { if (it != themeMode) scope.launch { container.progress.setThemeMode(it) } },
            onDismiss = dismiss,
        ) { Text(strings.themeName(it), style = MaterialTheme.typography.bodyLarge) }
        SettingsPicker.Edition -> ChoiceSheet(
            strings.mushafEditionLabel,
            MushafEdition.entries,
            edition,
            onConfirm = { if (it != edition) scope.launch { container.progress.setMushafEdition(it) } },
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
        SettingsPicker.Reciter -> ChoiceSheet(
            strings.reciterLabel,
            Reciters.all,
            reciter,
            onConfirm = { if (it != reciter) scope.launch { container.progress.setReciter(it.folder) } },
            onDismiss = dismiss,
        ) { Text(it.name(strings.language), style = MaterialTheme.typography.bodyLarge) }
        SettingsPicker.ReminderTime -> ReminderTimeDialog(
            progress.reminderMinute,
            is24Hour,
            onConfirm = { m -> scope.launch { container.progress.setReminderTime(m) } },
            onDismiss = dismiss,
        )
        SettingsPicker.StreakReminderTime -> ReminderTimeDialog(
            progress.streakReminderMinute,
            is24Hour,
            onConfirm = { m -> scope.launch { container.progress.setStreakReminderTime(m) } },
            onDismiss = dismiss,
        )
        null -> Unit
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderTimeDialog(minute: Int, is24Hour: Boolean, onConfirm: (Int) -> Unit, onDismiss: () -> Unit) {
    val strings = LocalStrings.current
    val state = rememberTimePickerState(minute / 60, minute % 60, is24Hour)
    TimePickerDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.reminderTimeLabel) },
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour * 60 + state.minute); onDismiss() }) { Text(strings.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } },
    ) { TimePicker(state) }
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

/**
 * One feedback delay: its label and value above a slider of 0.5 to 8 s in 0.1 s steps. The value follows the thumb
 * while dragging and is saved when it is released.
 */
@Composable
private fun DelaySlider(label: String, tenths: Int, enabled: Boolean, tag: String, onChange: (Int) -> Unit) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    var value by remember(tenths) { mutableIntStateOf(tenths) }
    val textColor = if (enabled) scheme.onSurface else scheme.onSurface.copy(alpha = 0.38f)
    Column(Modifier.fillMaxWidth().padding(start = 56.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)) {
        // Read through the slider's own semantics below.
        Row(Modifier.clearAndSetSemantics {}, verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = textColor, modifier = Modifier.weight(1f))
            Text(
                strings.seconds(value),
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) scheme.primary else textColor,
            )
        }
        Slider(
            value = value / 10f,
            onValueChange = { value = (it * 10).roundToInt().coerceIn(Progress.DELAY_MIN, Progress.DELAY_MAX) },
            onValueChangeFinished = { if (value != tenths) onChange(value) },
            enabled = enabled,
            valueRange = Progress.DELAY_MIN / 10f..Progress.DELAY_MAX / 10f,
            steps = Progress.DELAY_MAX - Progress.DELAY_MIN - 1,
            // 74 steps: tick marks would form a solid line.
            colors = SliderDefaults.colors(activeTickColor = Color.Transparent, inactiveTickColor = Color.Transparent),
            modifier = Modifier.testTag(tag).semantics {
                contentDescription = label
                stateDescription = strings.seconds(value)
            },
        )
    }
}
