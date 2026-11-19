package suft.android.hafiz.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import suft.android.hafiz.AppContainer
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.MushafEdition
import suft.android.hafiz.ui.components.AppTitle
import suft.android.hafiz.ui.components.hafizCardColors
import suft.android.hafiz.ui.components.pressScale
import suft.android.hafiz.ui.components.rememberToday
import suft.android.hafiz.ui.i18n.LocalStrings
import suft.android.hafiz.ui.i18n.SystemAppLanguage
import suft.android.hafiz.ui.icons.HafizIcons
import suft.android.hafiz.ui.theme.InterFont
import suft.android.hafiz.ui.theme.NaskhFont
import suft.android.hafiz.ui.theme.quranTextStyle
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.text
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.delay
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.Level
import suft.android.hafiz.domain.Stats

@Composable
fun HomeScreen(
    container: AppContainer,
    progress: Progress,
    quranPreview: String,
    onOpenPlay: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenStats: () -> Unit,
    continueTo: Pair<GameMode, Level>?,
    onContinue: () -> Unit,
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showCredits by rememberSaveable { mutableStateOf(false) }
    val today = rememberToday()
    // While an overlay covers the menu, screen readers must not reach it.
    val hideMenu = if (showSettings || showCredits) Modifier.clearAndSetSemantics {} else Modifier

    Box(Modifier.fillMaxSize()) {
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .then(hideMenu),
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
            Box(Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp).then(hideMenu)) {
                CornerButton(
                    strings.credits,
                    onClick = { showCredits = true },
                    modifier = Modifier.align(Alignment.TopStart),
                ) {
                    Icon(HafizIcons.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                CornerButton(
                    strings.settings,
                    onClick = { showSettings = true },
                    modifier = Modifier.align(Alignment.TopEnd),
                ) {
                    Icon(HafizIcons.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        SettingsOverlay(
            visible = showSettings,
            language = strings.language,
            onLanguage = { scope.launch { container.progress.setLanguage(it); SystemAppLanguage.set(context, it) } },
            edition = progress.mushafEdition,
            onEdition = { scope.launch { container.progress.setMushafEdition(it) } },
            quranFontSize = progress.quranFontSize,
            onQuranFontSizeStep = { delta -> scope.launch { container.progress.adjustQuranFontSize(delta) } },
            quranPreview = quranPreview,
            autoAdvance = progress.autoAdvance,
            onAutoAdvance = { scope.launch { container.progress.setAutoAdvance(it) } },
            onClose = { showSettings = false },
        )
        CreditsOverlay(visible = showCredits, onClose = { showCredits = false })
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

/** Endonyms, shown on the language tiles and read by TalkBack: they do not change with the UI language. */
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

/**
 * Opaque full-screen overlay over the main menu: fades in/out, Back or × closes it; [content] is centred and scrolls.
 * [title] names the pane for screen readers, which also skip the (hidden) menu underneath.
 */
@Composable
private fun FullScreenOverlay(
    visible: Boolean,
    title: String,
    onClose: () -> Unit,
    closeAlignment: Alignment,
    content: @Composable ColumnScope.() -> Unit,
) {
    val strings = LocalStrings.current
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
        BackHandler(onBack = onClose)
        Surface(
            Modifier.fillMaxSize().semantics { paneTitle = title },
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(Modifier.fillMaxSize().safeDrawingPadding().semantics { isTraversalGroup = true }) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .widthIn(max = 360.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 64.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    content = content,
                )
                // Declared last so it stays on top: a content column taller than the screen would otherwise swallow its taps.
                // Read first by screen readers although it comes last.
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.align(closeAlignment).padding(8.dp).semantics { traversalIndex = -1f },
                ) {
                    Icon(HafizIcons.Close, contentDescription = strings.close)
                }
            }
        }
    }
}

/** A small heading above a group of settings. */
@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.semantics { heading() },
    )
}

/**
 * Full-screen, opaque settings page: the app language (two per row, each in its own name), the mushaf edition
 * that Where's the Ayah? uses, the size of all Quran text (question prompts and Next Ayah answers) and whether
 * answers advance by themselves. Choices apply immediately and the page stays open until × or Back.
 */
@Composable
private fun SettingsOverlay(
    visible: Boolean,
    language: AppLanguage,
    onLanguage: (AppLanguage) -> Unit,
    edition: MushafEdition,
    onEdition: (MushafEdition) -> Unit,
    quranFontSize: Int,
    onQuranFontSizeStep: (Int) -> Unit,
    quranPreview: String,
    autoAdvance: Boolean,
    onAutoAdvance: (Boolean) -> Unit,
    onClose: () -> Unit,
) {
    val strings = LocalStrings.current
    val bigText = LocalDensity.current.fontScale >= 1.15f
    FullScreenOverlay(visible, strings.settings, onClose, closeAlignment = AbsoluteAlignment.TopRight) {
        Icon(
            HafizIcons.Settings,
            contentDescription = null,
            modifier = Modifier.size(40.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            strings.settings,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
        SectionLabel(strings.languageLabel)
        Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val choose = { lang: AppLanguage -> if (lang != language) onLanguage(lang) }
            if (bigText) {
                AppLanguage.entries.forEach { lang ->
                    LanguageOption(lang, lang == language, Modifier.fillMaxWidth()) { choose(lang) }
                }
            } else {
                AppLanguage.entries.chunked(2).forEach { pair ->
                    Row(
                        Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        pair.forEach { lang ->
                            LanguageOption(lang, lang == language, Modifier.weight(1f).fillMaxHeight()) { choose(lang) }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        SectionLabel(strings.mushafEditionLabel)
        Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MushafEdition.entries.forEach { e ->
                EditionOption(e, e == edition) { if (e != edition) onEdition(e) }
            }
        }
        SectionLabel(strings.quranFontSizeLabel)
        FontSizeStepper(quranFontSize, onQuranFontSizeStep, quranPreview)
        SectionLabel(strings.autoAdvanceLabel)
        AutoAdvanceOption(autoAdvance, onAutoAdvance)
    }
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
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = scheme.surfaceContainerLow,
    ) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                StepButton(-1, size > Progress.QURAN_FONT_MIN, onStep, HafizIcons.Decrease, strings.decreaseFontSize)
                Text(
                    strings.number(size),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
                StepButton(+1, size < Progress.QURAN_FONT_MAX, onStep, HafizIcons.Increase, strings.increaseFontSize)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                preview,
                style = quranTextStyle(size, LocalDensity.current.fontScale),
                textAlign = TextAlign.Center,
                color = scheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun LanguageOption(language: AppLanguage, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    val source = remember { MutableInteractionSource() }
    // The endonym is read in its own language's voice, whatever the UI language is.
    val spoken = remember(language) { AnnotatedString(language.endonym, SpanStyle(localeList = LocaleList(language.tag))) }
    Surface(
        modifier = modifier
            .heightIn(min = 56.dp)
            .pressScale(source)
            .clip(shape)
            .selectable(
                selected = selected,
                interactionSource = source,
                indication = ripple(),
                role = Role.RadioButton,
                onClick = onClick,
            )
            .semantics { text = spoken },
        shape = shape,
        color = if (selected) scheme.primaryContainer else scheme.surfaceContainerLow,
        border = if (selected) BorderStroke(2.dp, scheme.primary) else null,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                language.endonym,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = if (language == AppLanguage.Arabic) NaskhFont else InterFont,
                    fontWeight = FontWeight.Bold,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp).clearAndSetSemantics {},
            )
        }
    }
}

@Composable
private fun EditionOption(edition: MushafEdition, selected: Boolean, onClick: () -> Unit) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    val source = remember { MutableInteractionSource() }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .pressScale(source)
            .clip(shape)
            .selectable(
                selected = selected,
                interactionSource = source,
                indication = ripple(),
                role = Role.RadioButton,
                onClick = onClick,
            ),
        shape = shape,
        color = if (selected) scheme.primaryContainer else scheme.surfaceContainerLow,
        border = if (selected) BorderStroke(2.dp, scheme.primary) else null,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                strings.mushafEditionName(edition),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                strings.mushafEditionNote(edition),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** The auto-advance switch: one row, the whole of it toggles. */
@Composable
private fun AutoAdvanceOption(checked: Boolean, onChange: (Boolean) -> Unit) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
        shape = shape,
        color = scheme.surfaceContainerLow,
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(strings.autoAdvanceNote, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Switch(checked = checked, onCheckedChange = null)
        }
    }
}

private const val PRIVACY_POLICY_URL = "https://suft.github.io/hafiz/privacy-policy.html"

/**
 * Credits as cards in three groups: the sources (Tanzil's licence asks for a link; the mutashabihat come from
 * Aswaatul Qurraa; the ayah positions of both mushaf prints come from quran.com), the people, and the privacy
 * policy. A card with a link is one tap target that opens it in the browser.
 */
@Composable
private fun CreditsOverlay(visible: Boolean, onClose: () -> Unit) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val version = remember(context) {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull()
    }
    FullScreenOverlay(visible, strings.credits, onClose, closeAlignment = AbsoluteAlignment.TopLeft) {
        Icon(
            HafizIcons.Info,
            contentDescription = null,
            modifier = Modifier.size(40.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            strings.credits,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
        if (!version.isNullOrBlank()) {
            Text(
                "${strings.appName} · ${strings.versionLabel(version)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        CreditGroup(strings.creditsSourcesHeading) {
            CreditCard(
                strings.creditsQuranText,
                strings.creditsTanzil,
                note = strings.creditsTanzilLicence,
                url = "https://tanzil.net",
            )
            CreditCard(strings.creditsRecitations, "everyayah.com", url = "https://everyayah.com")
            CreditCard(
                strings.creditsMutashabihat,
                strings.creditsAswaatulQurraa,
                url = "https://www.aswaatulqurraa.com/mutashabihat/",
            )
            CreditCard(
                strings.creditsMushafLayout,
                "quran.com",
                note = strings.creditsMushafEditions,
                url = "https://quran.com",
            )
            CreditCard(
                strings.creditsIcons,
                "Phosphor Icons · Hugeicons",
                note = strings.creditsIconsLicence,
                url = "https://phosphoricons.com",
            )
        }
        CreditGroup(strings.creditsPeopleHeading) {
            CreditCard(strings.creditsInspiredBy, "AlrazyLabs")
            CreditCard(strings.creditsDeveloper, strings.developerName)
        }
        CreditGroup(strings.creditsLegalHeading) {
            CreditCard(strings.privacyPolicy, "suft.github.io/hafiz", url = PRIVACY_POLICY_URL)
        }
    }
}

/** A heading above its cards. */
@Composable
private fun CreditGroup(label: String, cards: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() },
        )
        cards()
    }
}

/** One credit: label, source and an optional note, centred; with a [url] the whole card opens it. */
@Composable
private fun CreditCard(label: String, source: String, note: String? = null, url: String? = null) {
    val strings = LocalStrings.current
    val uriHandler = LocalUriHandler.current
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    val interaction = remember { MutableInteractionSource() }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .then(if (url == null) Modifier else Modifier.pressScale(interaction))
            .clip(shape)
            .then(
                if (url == null) {
                    Modifier
                } else {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = ripple(),
                        onClickLabel = strings.opensInBrowser,
                        role = Role.Button,
                    ) {
                        try {
                            uriHandler.openUri(url)
                        } catch (e: IllegalArgumentException) {
                            // AndroidUriHandler throws this when no app can open https links.
                        }
                    }
                },
            ),
        shape = shape,
        color = scheme.surfaceContainerLow,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(
                Modifier.padding(horizontal = 44.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = scheme.onSurfaceVariant)
                Text(
                    source,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (url != null) scheme.primary else scheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                if (note != null) {
                    Text(
                        note,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            if (url != null) {
                Icon(
                    HafizIcons.OpenExternal,
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 14.dp).size(20.dp),
                    tint = scheme.primary,
                )
            }
        }
    }
}
