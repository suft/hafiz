package suft.android.hafiz.ui.quiz

import android.content.Context
import android.os.Build
import android.content.Intent
import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.launch
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import suft.android.hafiz.AppContainer
import suft.android.hafiz.audio.PlaybackStatus
import suft.android.hafiz.audio.Reciter
import suft.android.hafiz.audio.Reciters
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.ArabicText
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.Level
import suft.android.hafiz.domain.PageSide
import suft.android.hafiz.domain.Question
import suft.android.hafiz.domain.Quran
import suft.android.hafiz.ui.components.AppTopBar
import suft.android.hafiz.ui.components.RoundedProgressBar
import suft.android.hafiz.ui.components.animatedCount
import suft.android.hafiz.ui.components.indicatedVerticalScroll
import suft.android.hafiz.ui.components.pressScale
import suft.android.hafiz.ui.components.questionSwap
import suft.android.hafiz.ui.components.rememberReduceMotion
import suft.android.hafiz.ui.i18n.LocalStrings
import suft.android.hafiz.ui.i18n.Strings
import suft.android.hafiz.ui.icons.HafizIcons
import suft.android.hafiz.ui.theme.LocalQuizColors
import suft.android.hafiz.ui.theme.NaskhFont
import suft.android.hafiz.ui.theme.nextAyahOptionStyle
import suft.android.hafiz.ui.theme.quranTextStyle

/** Share of the body height the options pane takes on portrait screens. */
private const val OPTIONS_HEIGHT_FRACTION = 0.45f

private const val PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=suft.android.hafiz"

@Composable
fun QuizScreen(
    container: AppContainer,
    quran: Quran,
    level: Level,
    mode: GameMode,
    onBack: () -> Unit,
    onMainMenu: () -> Unit,
    onNextLevel: (() -> Unit)? = null,
    onPractiseNext: (() -> Unit)? = null,
) {
    val strings = LocalStrings.current
    // A per-app language change from system settings does not recreate the activity (see `MainActivity`); the
    // ViewModel restarts the round in the new language itself, so the player and the screen-reader setting carry over.
    val vm: QuizViewModel = viewModel { QuizViewModel(container, quran, level, mode, strings.language) }
    LaunchedEffect(vm, strings.language) { vm.setLanguage(strings.language) }
    val state by vm.state.collectAsStateWithLifecycle()
    val playback by vm.playback.collectAsStateWithLifecycle()
    val progress by container.progressState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Leaving mid-round asks first; the answers given so far are kept either way.
    var confirmLeave by rememberSaveable { mutableStateOf(false) }
    val inRound = !state.finished && (state.answered || state.number > 1)
    // The handler stays enabled for the whole game and reads the live state when invoked: one that was enabled only
    // after an answer did not take the back press from the NavHost's own handler, which left the round without asking.
    BackHandler(enabled = !state.finished) {
        val now = vm.state.value
        if (!now.finished && (now.answered || now.number > 1)) confirmLeave = true else onBack()
    }

    // Audio and the feedback timer run only while the screen is resumed: not in the background, not behind
    // another screen, not while the activity is paused.
    LifecycleResumeEffect(vm) {
        vm.setForeground(true)
        onPauseOrDispose { vm.setForeground(false) }
    }
    val touchExploration = rememberTouchExplorationEnabled()
    val autoAdvance = progress?.autoAdvance ?: true
    LaunchedEffect(touchExploration, autoAdvance) { vm.setAutoAdvance(!touchExploration && autoAdvance) }
    val correctDelay = rememberAccessibleTimeout(QuizViewModel.CORRECT_DELAY_MS)
    val wrongDelay = rememberAccessibleTimeout(QuizViewModel.WRONG_DELAY_MS)
    LaunchedEffect(vm, correctDelay, wrongDelay) { vm.setFeedbackDelays(correctDelay, wrongDelay) }
    LaunchedEffect(state.playbackError) {
        val error = state.playbackError ?: return@LaunchedEffect
        snackbar.showSnackbar(
            if (error == PlaybackError.LoadFailedAutoPlayOff) strings.playbackFailedAutoPlayOff else strings.playbackFailed,
        )
        vm.playbackErrorShown()
    }
    // Once, the first time a round starts with the recitation playing by itself: say so, and offer to turn it off.
    // Keyed on the first question only, so marking the notice as shown does not cancel the snackbar.
    val firstQuestionShown = state.number == 1 && state.question != null
    LaunchedEffect(firstQuestionShown) {
        if (!firstQuestionShown) return@LaunchedEffect
        if (vm.state.value.autoPlay && container.progressState.value?.autoPlayNoticeShown == false) {
            container.appScope.launch { container.progress.markAutoPlayNoticeShown() }
            val result = snackbar.showSnackbar(
                strings.autoPlayNotice,
                actionLabel = strings.turnOff,
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) vm.setAutoPlay(false)
        }
    }

    QuizContent(
        state = state,
        playback = playback,
        snackbar = snackbar,
        onBack = { if (inRound) confirmLeave = true else onBack() },
        onMainMenu = onMainMenu,
        onSelect = vm::select,
        onNext = vm::advanceNow,
        onHoldFeedback = vm::holdFeedback,
        onTogglePlayback = vm::togglePlayback,
        onReciter = vm::setReciter,
        onAutoPlay = vm::setAutoPlay,
        onRestart = vm::restart,
        onShareResult = { shareScore(context, state, strings) },
        onRetryAssets = container::retryAssets,
        onNextLevel = onNextLevel,
        onPractiseNext = onPractiseNext,
    )

    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            title = { Text(strings.leaveRoundTitle) },
            text = { Text(strings.leaveRoundBody) },
            confirmButton = {
                TextButton(onClick = {
                    confirmLeave = false
                    onBack()
                }) { Text(strings.leave) }
            },
            dismissButton = { TextButton(onClick = { confirmLeave = false }) { Text(strings.keepPlaying) } },
        )
    }
}

/** True while a screen reader with touch exploration (TalkBack) is on. */
@Composable
internal fun rememberTouchExplorationEnabled(): Boolean {
    val context = LocalContext.current
    val manager = remember(context) { context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager }
    var enabled by remember(manager) { mutableStateOf(manager.isTouchExplorationEnabled) }
    DisposableEffect(manager) {
        val listener = AccessibilityManager.TouchExplorationStateChangeListener { enabled = it }
        manager.addTouchExplorationStateChangeListener(listener)
        onDispose { manager.removeTouchExplorationStateChangeListener(listener) }
    }
    return enabled
}

/** [millis] stretched to the user's accessibility "time to take action" (API 29+); unchanged below. */
@Composable
internal fun rememberAccessibleTimeout(millis: Long): Long {
    val context = LocalContext.current
    val manager = remember(context) { context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager }
    fun recommended() =
        if (Build.VERSION.SDK_INT >= 29) {
            manager.getRecommendedTimeoutMillis(
                millis.toInt(),
                AccessibilityManager.FLAG_CONTENT_ICONS or AccessibilityManager.FLAG_CONTENT_TEXT,
            ).toLong()
        } else {
            millis
        }
    var timeout by remember(manager, millis) { mutableLongStateOf(recommended()) }
    // The setting is changed in system settings, away from this screen.
    LifecycleResumeEffect(manager, millis) {
        timeout = recommended()
        onPauseOrDispose {}
    }
    return timeout
}

/** Test tags for the quiz body. */
internal object QuizTestTags {
    const val PROMPT = "quiz.prompt"
    fun option(i: Int) = "quiz.option.$i"
}

@Composable
internal fun QuizContent(
    state: QuizUiState,
    playback: PlaybackStatus,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onMainMenu: () -> Unit,
    onSelect: (Int) -> Unit,
    onNext: () -> Unit,
    onHoldFeedback: () -> Unit,
    onTogglePlayback: () -> Unit,
    onReciter: (Reciter) -> Unit,
    onAutoPlay: (Boolean) -> Unit,
    onRestart: () -> Unit,
    onShareResult: () -> Unit,
    onRetryAssets: () -> Unit,
    onNextLevel: (() -> Unit)? = null,
    onPractiseNext: (() -> Unit)? = null,
) {
    val strings = LocalStrings.current

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            AppTopBar(
                title = state.level.name(strings.language),
                onBack = onBack,
            )
        },
    ) { padding ->
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val q = state.question
            val reduce = rememberReduceMotion()
            val haptics = LocalHapticFeedback.current
            // One scroll state for the options pane, so it starts at the top on every question.
            val optionsScroll = rememberScrollState()
            LaunchedEffect(state.number) { optionsScroll.scrollTo(0) }
            // A touch anywhere on the options while the answer is shown stops the feedback timer; "Next" moves on.
            val holdFeedback = Modifier.pointerInput(onHoldFeedback) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    onHoldFeedback()
                }
            }
            if (state.unavailable) {
                Box(
                    Modifier.fillMaxSize().clickable(role = Role.Button, onClick = onRetryAssets).padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        strings.unavailableTapToRetry,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                }
            } else if (q != null) {
                // Room for the snackbar, so the last option can be scrolled above it.
                val snackbarSpace = if (snackbar.currentSnackbarData != null) 80.dp else 0.dp
                val audio: @Composable () -> Unit = {
                    AudioBar(
                        status = playback,
                        reciter = state.reciter,
                        autoPlay = state.autoPlay,
                        onToggle = onTogglePlayback,
                        onReciter = onReciter,
                        onAutoPlay = onAutoPlay,
                    )
                }
                val select: (Int) -> Unit = { i ->
                    // Fired on the tap rather than from an effect on `selected`, so recreation never replays it.
                    if (state.selected == null && !state.finished) haptics.answer(i == q.correctOption)
                    onSelect(i)
                }
                val options: @Composable () -> Unit = {
                    // Keyed by the question number, so selecting an answer or swapping the prompt within a question
                    // does not animate; the outgoing options keep their own selection and stay disabled while they fade.
                    AnimatedContent(
                        targetState = OptionsSlot(state.number, q, state.selected),
                        modifier = Modifier.fillMaxWidth(),
                        contentKey = { it.number },
                        transitionSpec = { questionSwap(reduce) },
                        label = "options",
                    ) { slot ->
                        Column(Modifier.fillMaxWidth()) {
                            if (slot.question.style == GameStyle.AyahPosition) {
                                PageSideOptions(slot.question, slot.selected, select)
                                val page = slot.question.page
                                if (slot.selected != null && page != null) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        strings.pageInEdition(page, strings.mushafEditionName(state.mushafEdition)),
                                        style = MaterialTheme.typography.labelLarge,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                            } else {
                                slot.question.options.forEachIndexed { i, text ->
                                    // The correct option is scrolled into view when the answer is given, so it is
                                    // never left off-screen in a long list or at large text sizes.
                                    val requester = remember { BringIntoViewRequester() }
                                    if (i == slot.question.correctOption) {
                                        LaunchedEffect(slot.selected) {
                                            if (slot.selected != null) requester.bringIntoView()
                                        }
                                    }
                                    OptionButton(
                                        text = text,
                                        tintIndex = i,
                                        quranTextSize = if (slot.question.style == GameStyle.NextAyah) {
                                            state.quranFontSize
                                        } else {
                                            null
                                        },
                                        state = optionState(i, slot.question, slot.selected),
                                        onClick = { select(i) },
                                        marker = OptionMarker.Letter(strings.optionMarker(i)),
                                        modifier = Modifier
                                            .bringIntoViewRequester(requester)
                                            .testTag(QuizTestTags.option(i)),
                                    )
                                    Spacer(Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }
                if (maxWidth >= 560.dp && maxWidth > maxHeight) {
                    // Landscape: the prompt on one side, the controls on the other, so neither is squeezed.
                    Row(
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Column(Modifier.weight(1f).fillMaxHeight()) {
                            ProgressHeader(state, onNext = onNext)
                            Spacer(Modifier.height(10.dp))
                            PromptCard(
                                q,
                                state.number,
                                state.quranFontSize,
                                Modifier.weight(1f).padding(bottom = 8.dp).testTag(QuizTestTags.PROMPT),
                            )
                        }
                        Column(Modifier.weight(1f).fillMaxHeight()) {
                            audio()
                            Spacer(Modifier.height(8.dp))
                            Column(Modifier.weight(1f).fillMaxWidth().then(holdFeedback).indicatedVerticalScroll(optionsScroll).padding(end = 8.dp)) {
                                options()
                                Spacer(Modifier.height(4.dp + snackbarSpace))
                            }
                        }
                    }
                } else {
                    // Nothing moves between questions: the header and audio bar are fixed, the options sit in a pane
                    // of fixed size at the bottom, and the prompt takes the rest. A prompt or an option that does not
                    // fit scrolls inside its own pane.
                    val optionsMaxHeight = this@BoxWithConstraints.maxHeight * OPTIONS_HEIGHT_FRACTION
                    Column(
                        Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                    ) {
                        ProgressHeader(state, onNext = onNext)
                        Spacer(Modifier.height(10.dp))
                        PromptCard(
                            q,
                            state.number,
                            state.quranFontSize,
                            Modifier
                                .weight(1f)
                                .heightIn(min = 120.dp)
                                .testTag(QuizTestTags.PROMPT),
                        )
                        Spacer(Modifier.height(8.dp))
                        audio()
                        Spacer(Modifier.height(8.dp))
                        // Full ayahs vary in length, so next-ayah options get a pane of constant height; guess-surah
                        // options are all one line and size the pane themselves.
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .then(
                                    if (q.style == GameStyle.NextAyah) {
                                        Modifier.height(optionsMaxHeight)
                                    } else {
                                        Modifier.heightIn(max = optionsMaxHeight)
                                    },
                                )
                                .then(holdFeedback)
                                .indicatedVerticalScroll(optionsScroll)
                                .padding(end = 8.dp),
                        ) {
                            options()
                            Spacer(Modifier.height(4.dp + snackbarSpace))
                        }
                    }
                }
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.semantics { contentDescription = strings.loadingQuran })
                }
            }
        }
    }

    if (state.finished) {
        ResultDialog(
            state = state,
            onRestart = onRestart,
            onShare = onShareResult,
            onBack = onBack,
            onMainMenu = onMainMenu,
            onNextLevel = onNextLevel,
            onPractiseNext = onPractiseNext,
        )
    }
}

private data class OptionsSlot(val number: Int, val question: Question, val selected: Int?)

internal fun HapticFeedback.answer(correct: Boolean) =
    performHapticFeedback(if (correct) HapticFeedbackType.Confirm else HapticFeedbackType.Reject)

// ---------------------------------------------------------------- header

@Composable
private fun ProgressHeader(state: QuizUiState, onNext: () -> Unit) {
    val strings = LocalStrings.current
    val q = state.question
    val progressLabel =
        if (state.mode.endless) strings.questionNumber(state.number) else strings.questionProgress(state.number, state.total)
    val correct = state.selected != null && state.selected == q?.correctOption
    val lives: (@Composable () -> Unit)? = if (state.mode.endless) {
        { LivesRow(state) }
    } else {
        null
    }
    RoundHeader(
        label = progressLabel,
        answered = state.answered,
        correct = correct,
        correctAnswerText = if (state.answered && q != null) q.options[q.correctOption] else null,
        finished = state.finished,
        score = state.score,
        onNext = onNext,
        lives = lives,
    )
    Spacer(Modifier.height(8.dp))
    if (!state.mode.endless) {
        val reduce = rememberReduceMotion()
        val done = state.number - 1 + if (state.answered) 1 else 0
        val animated by animateFloatAsState(
            done.toFloat() / state.total,
            tween(if (reduce) 0 else 400),
            label = "progress",
        )
        RoundedProgressBar(progress = { animated }, height = 8.dp)
    }
}

@Composable
private fun LivesRow(state: QuizUiState) {
    val strings = LocalStrings.current
    val livesLeft = state.livesLeft.coerceAtLeast(0)
    Row(
        modifier = Modifier
            .padding(end = 8.dp)
            .semantics { contentDescription = strings.livesLeft(livesLeft) },
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        repeat(state.mode.lives!!) { i ->
            if (i < livesLeft) {
                Icon(
                    HafizIcons.LifeFull,
                    contentDescription = null,
                    tint = LocalQuizColors.current.wrong,
                    modifier = Modifier.size(20.dp),
                )
            } else {
                Icon(
                    HafizIcons.LifeLost,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/**
 * The header row shared by the quiz games: the progress label (announced politely when the answer is given: the
 * question, whether it was right and, if not, the right answer), "Next" once answered, the optional [lives], and the
 * running score. At large text "Next" gets a row of its own.
 */
@Composable
internal fun RoundHeader(
    label: String,
    answered: Boolean,
    correct: Boolean,
    correctAnswerText: String?,
    finished: Boolean,
    score: Int,
    onNext: () -> Unit,
    lives: (@Composable () -> Unit)? = null,
) {
    val strings = LocalStrings.current
    val largeText = LocalDensity.current.fontScale >= 1.5f
    // The "next" TextButton's 48dp touch target must not grow the row when it appears.
    Row(modifier = Modifier.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .weight(1f)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                    if (answered) {
                        contentDescription = if (correct) {
                            "$label, ${strings.correctAnswer}"
                        } else {
                            "$label, ${strings.wrongAnswer}" +
                                (correctAnswerText?.let { ", ${strings.correctAnswerIs(it)}" } ?: "")
                        }
                    }
                },
        )
        if (!largeText && answered && !finished) NextButton(onNext)
        lives?.invoke()
        PointsChip(score)
    }
    if (largeText) {
        // At large text the row has no room for "Next"; it gets a row of its own. The button is always laid out (but
        // invisible, inert and hidden from screen readers until an answer is given), so the row keeps its height and
        // nothing moves when it appears.
        val visible = answered && !finished
        Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.CenterEnd) {
            NextButton(
                onNext,
                modifier = if (visible) Modifier else Modifier.alpha(0f).clearAndSetSemantics {},
                enabled = visible,
            )
        }
    }
}

@Composable
private fun NextButton(onNext: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val strings = LocalStrings.current
    TextButton(onClick = onNext, modifier = modifier, enabled = enabled) {
        Text(strings.next)
        Spacer(Modifier.width(4.dp))
        // Auto-mirrored: points left (forward) in RTL.
        Icon(HafizIcons.Forward, contentDescription = null, modifier = Modifier.size(18.dp))
    }
}

/** The running score in a gold-tinted pill; the number rolls up when it changes. */
@Composable
internal fun PointsChip(score: Int) {
    val strings = LocalStrings.current
    val reduce = rememberReduceMotion()
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(HafizIcons.Points, contentDescription = null, modifier = Modifier.size(16.dp))
            AnimatedContent(
                targetState = score,
                transitionSpec = {
                    if (reduce) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut())
                    }
                },
                label = "points",
            ) { Text(strings.points(it), style = MaterialTheme.typography.labelLarge) }
        }
    }
}

// ---------------------------------------------------------------- prompt

@Composable
private fun PromptCard(q: Question, number: Int, size: Int, modifier: Modifier = Modifier) {
    val reduce = rememberReduceMotion()
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Box(contentAlignment = Alignment.Center) {
            AnimatedContent(
                targetState = number to q,
                contentKey = { it.first },
                transitionSpec = { questionSwap(reduce) },
                contentAlignment = Alignment.Center,
                label = "prompt",
            ) { (_, shown) -> PromptBody(shown, size) }
        }
    }
}

@Composable
private fun PromptBody(q: Question, size: Int) {
    val strings = LocalStrings.current
    val prompt = formatPrompt(q)
    // Each question gets its own scroll state, so it starts at the top.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .indicatedVerticalScroll(rememberScrollState(), inset = 8.dp)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = when (q.style) {
                GameStyle.GuessSurah -> strings.whichSurah
                GameStyle.AyahPosition -> strings.whereIsAyah
                GameStyle.NextAyah -> strings.whatIsNextAyah
            },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = prompt,
            style = quranTextStyle(size, LocalDensity.current.fontScale),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth(),
        )
        q.reference?.let {
            Spacer(Modifier.height(10.dp))
            Text(
                it,
                style = if (strings.language == AppLanguage.Arabic) {
                    MaterialTheme.typography.titleSmall.copy(fontFamily = NaskhFont)
                } else {
                    MaterialTheme.typography.titleSmall
                },
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

/** Guess-the-surah and where's-the-ayah hide ayah numbers (they would give hints); next-ayah shows them. */
private fun formatPrompt(q: Question): String = when (q.style) {
    GameStyle.GuessSurah, GameStyle.AyahPosition -> q.promptAyahs.joinToString("  ۝  ")
    GameStyle.NextAyah -> q.promptAyahs.indices.joinToString(" ") {
        q.promptAyahs[it] + " " + ArabicText.ayahMarker(q.promptAyahNumbers[it])
    }
}

// ---------------------------------------------------------------- audio

@Composable
private fun AudioBar(
    status: PlaybackStatus,
    reciter: Reciter,
    autoPlay: Boolean,
    onToggle: () -> Unit,
    onReciter: (Reciter) -> Unit,
    onAutoPlay: (Boolean) -> Unit,
) {
    val strings = LocalStrings.current
    // Buffering still shows Pause: the recitation is on its way, and a tap stops it.
    val pausable = status == PlaybackStatus.Playing || status == PlaybackStatus.Buffering
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(Modifier.heightIn(min = 56.dp).padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                FilledIconButton(onClick = onToggle) {
                    Icon(
                        if (pausable) HafizIcons.Pause else HafizIcons.Play,
                        contentDescription = if (pausable) strings.pause else strings.listen,
                    )
                }
                if (status == PlaybackStatus.Buffering) {
                    CircularProgressIndicator(Modifier.size(44.dp), strokeWidth = 2.dp)
                }
            }
            Spacer(Modifier.width(4.dp))

            var menuOpen by remember { mutableStateOf(false) }
            Box(Modifier.weight(1f)) {
                TextButton(onClick = { menuOpen = true }) {
                    // A long name shortens; the arrow that shows this is a menu always stays.
                    Text(
                        reciter.name(strings.language),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Icon(HafizIcons.Dropdown, contentDescription = strings.chooseReciter)
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    Reciters.all.forEach { r ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    r.name(strings.language),
                                    fontWeight = if (r == reciter) FontWeight.Bold else FontWeight.Normal,
                                    color = if (r == reciter) MaterialTheme.colorScheme.primary else Color.Unspecified,
                                )
                            },
                            onClick = {
                                menuOpen = false
                                onReciter(r)
                            },
                        )
                    }
                }
            }

            // The label is part of the switch, so a screen reader announces "Auto, switch, on".
            Row(
                Modifier
                    .heightIn(min = 48.dp)
                    .toggleable(value = autoPlay, role = Role.Switch, onValueChange = onAutoPlay)
                    .semantics { contentDescription = strings.autoPlayDescription }
                    .padding(end = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(strings.autoPlay, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clearAndSetSemantics {})
                Spacer(Modifier.width(4.dp))
                Switch(checked = autoPlay, onCheckedChange = null)
            }
        }
    }
}

// ---------------------------------------------------------------- options

internal enum class OptionState { Open, Correct, Wrong, Dimmed }

private fun optionState(index: Int, q: Question, selected: Int?): OptionState = when {
    selected == null -> OptionState.Open
    index == q.correctOption -> OptionState.Correct
    index == selected -> OptionState.Wrong
    else -> OptionState.Dimmed
}

/** The two options as an open mushaf: the right page on the right in every language. */
@Composable
private fun PageSideOptions(q: Question, selected: Int?, onSelect: (Int) -> Unit) {
    val appDirection = LocalLayoutDirection.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (side in listOf(PageSide.Left, PageSide.Right)) {
                val i = side.ordinal
                // Text and icons keep the app's direction; only the placement of the pages is fixed.
                CompositionLocalProvider(LocalLayoutDirection provides appDirection) {
                    OptionButton(
                        text = q.options[i],
                        tintIndex = i,
                        quranTextSize = null,
                        state = optionState(i, q, selected),
                        onClick = { onSelect(i) },
                        marker = OptionMarker.Glyph(if (side == PageSide.Left) HafizIcons.PageLeft else HafizIcons.PageRight),
                        modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 128.dp).testTag(QuizTestTags.option(i)),
                        stacked = true,
                    )
                }
            }
        }
    }
}

/** What the leading slot of an answer tile shows while the question is open. */
internal sealed interface OptionMarker {
    data class Letter(val text: String) : OptionMarker
    data class Glyph(val icon: ImageVector) : OptionMarker
}

@Composable
internal fun OptionButton(
    text: String,
    /** Which of the option tints the idle button takes: the option's index. */
    tintIndex: Int,
    /** Quran-text font size in sp, or null for UI text. */
    quranTextSize: Int?,
    state: OptionState,
    onClick: () -> Unit,
    marker: OptionMarker?,
    modifier: Modifier = Modifier,
    /** Marker above the text instead of before it, for tall tiles. */
    stacked: Boolean = false,
) {
    val quizColors = LocalQuizColors.current
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    val container by animateColorAsState(
        when (state) {
            OptionState.Correct -> quizColors.correctContainer
            // Quran text keeps its normal background when wrong: a red wash behind the script hurts legibility.
            OptionState.Wrong -> if (quranTextSize != null) {
                quizColors.optionTints[tintIndex % quizColors.optionTints.size]
            } else {
                quizColors.wrongContainer
            }
            else -> quizColors.optionTints[tintIndex % quizColors.optionTints.size]
        },
        label = "optionContainer",
    )
    // The original blinked the correct answer; the border pulses three times, unless animations are off. The text
    // never fades.
    val reduceMotion = rememberReduceMotion()
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(state) {
        if (state == OptionState.Correct && !reduceMotion) {
            repeat(3) {
                pulse.animateTo(0.25f, tween(260))
                pulse.animateTo(1f, tween(260))
            }
        }
    }
    Button(
        onClick = onClick,
        enabled = state == OptionState.Open,
        interactionSource = source,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .pressScale(source)
            .alpha(if (state == OptionState.Dimmed) 0.7f else 1f),
        shape = RoundedCornerShape(18.dp),
        border = when (state) {
            OptionState.Correct -> BorderStroke(2.dp, quizColors.correct.copy(alpha = pulse.value))
            OptionState.Wrong -> BorderStroke(2.dp, quizColors.wrong)
            else -> null
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = scheme.onSurface,
            disabledContainerColor = container,
            disabledContentColor = scheme.onSurface,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    ) {
        val markerSlot: @Composable () -> Unit = {
            if (marker != null) {
                val slotColor = when (state) {
                    OptionState.Correct -> quizColors.correct
                    OptionState.Wrong -> quizColors.wrong
                    else -> scheme.surfaceContainerHigh
                }
                Box(Modifier.size(32.dp).background(slotColor, CircleShape), contentAlignment = Alignment.Center) {
                    when (state) {
                        OptionState.Correct -> Icon(
                            HafizIcons.Check,
                            contentDescription = strings.correctAnswer,
                            modifier = Modifier.size(20.dp),
                            tint = quizColors.onCorrect,
                        )
                        OptionState.Wrong -> Icon(
                            HafizIcons.Close,
                            contentDescription = strings.wrongAnswer,
                            modifier = Modifier.size(20.dp),
                            tint = scheme.onError,
                        )
                        else -> when (marker) {
                            // Screen readers read only the option text, not the marker.
                            is OptionMarker.Letter -> Text(
                                marker.text,
                                style = MaterialTheme.typography.labelLarge,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.clearAndSetSemantics {},
                            )
                            is OptionMarker.Glyph -> Icon(
                                marker.icon,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = scheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
        val label: @Composable (Modifier) -> Unit = { labelModifier ->
            Text(
                text = text,
                style = if (quranTextSize != null) {
                    nextAyahOptionStyle(quranTextSize, LocalDensity.current.fontScale)
                } else {
                    MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                },
                textAlign = TextAlign.Center,
                modifier = labelModifier,
            )
        }
        if (stacked && marker != null) {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            ) {
                markerSlot()
                label(Modifier)
            }
        } else {
            if (marker != null) {
                markerSlot()
                Spacer(Modifier.width(10.dp))
            }
            label(Modifier.weight(1f))
            if (marker == null) {
                when (state) {
                    OptionState.Correct -> Icon(HafizIcons.CheckCircle, contentDescription = strings.correctAnswer, tint = quizColors.correct)
                    OptionState.Wrong -> Icon(HafizIcons.CrossCircle, contentDescription = strings.wrongAnswer, tint = quizColors.wrong)
                    else -> Unit
                }
            }
        }
    }
}

// ---------------------------------------------------------------- result

@Composable
private fun ResultDialog(
    state: QuizUiState,
    onRestart: () -> Unit,
    onShare: () -> Unit,
    onBack: () -> Unit,
    onMainMenu: () -> Unit,
    onNextLevel: (() -> Unit)?,
    onPractiseNext: (() -> Unit)?,
) {
    val strings = LocalStrings.current
    val mastery = state.level.masteryScore
    val practice = state.level.practice
    val endless = state.mode.endless
    val message = when {
        state.mode == GameMode.Survival -> strings.survivalResult(state.score)
        endless -> strings.livesResult(state.score, state.number)
        state.score == state.total -> strings.perfectScore
        state.score >= mastery -> if (practice) strings.surahReviewMastered else strings.levelMastered
        state.score * 2 >= state.total -> strings.keepReviewing
        else -> if (practice) strings.surahNeedsReview else strings.needsReview
    }
    AlertDialog(
        // Back and the system gesture close the dialog like the title-bar back arrow; a tap outside must not.
        onDismissRequest = onBack,
        properties = DialogProperties(dismissOnClickOutside = false),
        // A finished endless run is a neutral result; the trophy is for a new record.
        icon = if (!endless || state.isNewRecord) {
            { TrophyBadge() }
        } else {
            null
        },
        title = {
            Text(
                strings.resultTitle,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        text = {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    state.level.name(strings.language),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                if (endless) {
                    Text(
                        "${strings.gameModeTitle(state.mode)} · ${strings.styleTitle(state.level.style)}",
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(8.dp))
                val finalScore =
                    if (endless) strings.number(state.score) else strings.fraction(state.score, state.total)
                val shownScore = animatedCount(state.score)
                Text(
                    if (endless) strings.number(shownScore) else strings.fraction(shownScore, state.total),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary,
                    // TalkBack reads the final score, not a number partway through the count-up.
                    modifier = Modifier.semantics { contentDescription = finalScore },
                )
                Spacer(Modifier.height(4.dp))
                Text(message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                if (state.mode.showsLongestStreak) {
                    Text(strings.longestStreak(state.bestStreak), style = MaterialTheme.typography.bodyMedium)
                }
                if (!practice && state.isNewRecord && state.previousBest > 0) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        strings.newRecord(state.previousBest),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
                Spacer(Modifier.height(16.dp))
                // One column of full-width buttons: four buttons in two cramped rows wrapped badly at large font sizes.
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // The next step is the primary button; Retry steps back to outlined beside it.
                    val nextLevelStep = onNextLevel != null && !endless && !practice && state.score >= mastery
                    val practiseStep = practice && onPractiseNext != null
                    if (nextLevelStep) {
                        Button(onClick = onNextLevel, modifier = Modifier.fillMaxWidth()) { Text(strings.nextLevel) }
                    } else if (practiseStep) {
                        Button(onClick = onPractiseNext, modifier = Modifier.fillMaxWidth()) {
                            Text(strings.practiseNextWeak)
                        }
                    }
                    if (nextLevelStep || practiseStep) {
                        OutlinedButton(onClick = onRestart, modifier = Modifier.fillMaxWidth()) { Text(strings.retry) }
                    } else {
                        Button(onClick = onRestart, modifier = Modifier.fillMaxWidth()) { Text(strings.retry) }
                    }
                    if (state.score > 0) {
                        OutlinedButton(onClick = onShare, modifier = Modifier.fillMaxWidth()) { Text(strings.shareResult) }
                    }
                    TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            when {
                                practice -> strings.statistics
                                state.mode.wholeQuranOnly -> strings.chooseStyle
                                else -> strings.levelsList
                            },
                        )
                    }
                    TextButton(onClick = onMainMenu, modifier = Modifier.fillMaxWidth()) { Text(strings.mainMenu) }
                }
            }
        },
        confirmButton = {},
    )
}

/** The result dialogs' trophy in a gold-tinted circle. */
@Composable
internal fun TrophyBadge() {
    Box(
        Modifier.size(64.dp).background(MaterialTheme.colorScheme.tertiaryContainer, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            HafizIcons.Trophy,
            contentDescription = null,
            modifier = Modifier.size(32.dp),
            tint = MaterialTheme.colorScheme.onTertiaryContainer,
        )
    }
}

private fun shareScore(context: Context, state: QuizUiState, strings: Strings) {
    val text = if (state.mode.endless) {
        strings.shareRunText(
            state.score,
            state.level.name(strings.language),
            strings.gameModeTitle(state.mode),
            strings.styleTitle(state.level.style),
        )
    } else {
        strings.shareScoreText(
            state.score,
            state.total,
            state.level.name(strings.language),
            strings.styleTitle(state.level.style),
        )
    }
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, strings.appName)
        putExtra(Intent.EXTRA_TEXT, text + "\n" + PLAY_STORE_URL)
    }
    context.startActivity(Intent.createChooser(send, strings.shareResult))
}
