package suft.android.hafiz.ui.order

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import suft.android.hafiz.AppContainer
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.Quran
import suft.android.hafiz.domain.SurahOrderQuiz
import suft.android.hafiz.ui.components.AppTopBar
import suft.android.hafiz.ui.components.RoundedProgressBar
import suft.android.hafiz.ui.components.animatedCount
import suft.android.hafiz.ui.components.questionSwap
import suft.android.hafiz.ui.components.rememberReduceMotion
import suft.android.hafiz.ui.i18n.LocalStrings
import suft.android.hafiz.ui.quiz.OptionButton
import suft.android.hafiz.ui.quiz.OptionMarker
import suft.android.hafiz.ui.quiz.OptionState
import suft.android.hafiz.ui.quiz.RoundHeader
import suft.android.hafiz.ui.quiz.TrophyBadge
import suft.android.hafiz.ui.quiz.answer
import suft.android.hafiz.ui.quiz.rememberAccessibleTimeout
import suft.android.hafiz.ui.quiz.rememberTouchExplorationEnabled

/** The Surah-order game: five rounds, each puts four surahs in mushaf order. */
@Composable
fun SurahOrderScreen(container: AppContainer, quran: Quran, onBack: () -> Unit, onMainMenu: () -> Unit) {
    val vm: SurahOrderViewModel = viewModel { SurahOrderViewModel(container) }
    // The feedback timer runs only while the screen is resumed.
    LifecycleResumeEffect(vm) {
        vm.setForeground(true)
        onPauseOrDispose { vm.setForeground(false) }
    }
    val state by vm.state.collectAsStateWithLifecycle()
    val progress by container.progressState.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    val haptics = LocalHapticFeedback.current
    val touchExploration = rememberTouchExplorationEnabled()
    val autoAdvance = progress?.autoAdvance ?: true
    LaunchedEffect(touchExploration, autoAdvance) { vm.setAutoAdvance(!touchExploration && autoAdvance) }
    val holdOnTouch = progress?.holdOnTouch ?: false
    // Leaving mid-game asks first; a game left unfinished records nothing.
    var confirmLeave by rememberSaveable { mutableStateOf(false) }
    val inRound = !state.finished && (state.answered || state.current > 0 || state.placed.isNotEmpty())
    // Enabled for the whole game and reading the live state when invoked, as in the quiz: a handler enabled only after
    // an answer does not take the back press from the NavHost's own handler.
    BackHandler(enabled = !state.finished) {
        val now = vm.state.value
        if (!now.finished && (now.answered || now.current > 0 || now.placed.isNotEmpty())) confirmLeave = true else onBack()
    }
    val correctDelay = rememberAccessibleTimeout(progress?.correctDelayMs ?: (Progress.CORRECT_DELAY_DEFAULT * 100L))
    val wrongDelay = rememberAccessibleTimeout(progress?.wrongDelayMs ?: (Progress.WRONG_DELAY_DEFAULT * 100L))
    LaunchedEffect(vm, correctDelay, wrongDelay) { vm.setFeedbackDelays(correctDelay, wrongDelay) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { AppTopBar(title = strings.surahOrderTitle, onBack = { if (inRound) confirmLeave = true else onBack() }) },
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
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + padding.calculateBottomPadding()),
            ) {
                val answerText = state.question.answer.joinToString(strings.listSeparator) {
                    strings.surahWithNumber(quran.surahs[it].displayName(strings.language), it + 1)
                }
                RoundHeader(
                    label = strings.questionProgress(state.current + 1, state.total),
                    answered = state.answered,
                    correct = state.correct,
                    correctAnswerText = strings.surahOrderAnswer(answerText),
                    finished = state.finished,
                    score = state.score,
                    onNext = vm::advanceNow,
                )
                Spacer(Modifier.height(8.dp))
                val reduce = rememberReduceMotion()
                val animated by animateFloatAsState(
                    (state.current + if (state.answered) 1 else 0).toFloat() / state.total,
                    tween(if (reduce) 0 else 400),
                    label = "progress",
                )
                RoundedProgressBar(progress = { animated }, height = 8.dp)
                Spacer(Modifier.height(10.dp))
                Text(
                    strings.surahOrderQuestion,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                AnimatedContent(
                    targetState = state,
                    modifier = Modifier
                        .fillMaxWidth()
                        // A touch on the options while the answer is shown stops the feedback timer.
                        .pointerInput(vm, holdOnTouch) {
                            if (!holdOnTouch) return@pointerInput
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                vm.holdFeedback()
                            }
                        },
                    contentKey = { it.current },
                    transitionSpec = { questionSwap(reduce) },
                    label = "options",
                ) { shown ->
                    val question = shown.question
                    val placed = shown.placed
                    val remaining = shown.remaining
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (i in 0 until SurahOrderQuiz.SURAHS_PER_ROUND) {
                            if (i < placed.size) {
                                val surah = placed[i]
                                val name = quran.surahs[surah].displayName(strings.language)
                                OptionButton(
                                    text = if (shown.answered) strings.surahWithNumber(name, surah + 1) else name,
                                    tintIndex = i,
                                    quranTextSize = null,
                                    state = when {
                                        !shown.answered -> OptionState.Open
                                        surah == question.answer[i] -> OptionState.Correct
                                        else -> OptionState.Wrong
                                    },
                                    onClick = { vm.unplace(surah) },
                                    marker = OptionMarker.Letter(strings.number(i + 1)),
                                    modifier = Modifier
                                        .testTag("order.slot.$i")
                                        .semantics { stateDescription = strings.surahOrderSlot(i + 1) },
                                )
                            } else {
                                val slotLabel = strings.surahOrderSlot(i + 1)
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                                        .semantics { contentDescription = slotLabel },
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    Text(
                                        strings.number(i + 1),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(start = 20.dp),
                                    )
                                }
                            }
                        }
                        if (remaining.isNotEmpty()) {
                            HorizontalDivider(Modifier.padding(vertical = 4.dp))
                            // Two per row: the whole round (slots and picks) fits one screen without scrolling.
                            remaining.chunked(2).forEach { row ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    row.forEach { surah ->
                                        OptionButton(
                                            text = quran.surahs[surah].displayName(strings.language),
                                            tintIndex = question.shown.indexOf(surah),
                                            quranTextSize = null,
                                            state = OptionState.Open,
                                            onClick = {
                                                // The tap that leaves one surah fills the last slot too: judge for the haptic.
                                                if (placed.size == SurahOrderQuiz.SURAHS_PER_ROUND - 2) {
                                                    val last = remaining.single { it != surah }
                                                    haptics.answer(placed + surah + last == question.answer)
                                                }
                                                vm.place(surah)
                                            },
                                            marker = null,
                                            modifier = Modifier.weight(1f).testTag("order.pick.$surah"),
                                        )
                                    }
                                    // A lone surah keeps the width of a half row.
                                    if (row.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                        if (shown.answered && !shown.correct) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                strings.surahOrderAnswer(answerText),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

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

    if (state.finished) {
        val message = when {
            state.score == state.total -> strings.perfectScore
            state.score >= SurahOrderQuiz.GOOD_SCORE -> strings.quickGameGood
            else -> strings.surahOrderNeedsReview
        }
        AlertDialog(
            // Back and the system gesture close the dialog like the title-bar back arrow; a tap outside must not.
            onDismissRequest = onBack,
            properties = DialogProperties(dismissOnClickOutside = false),
            icon = { TrophyBadge() },
            title = { Text(strings.resultTitle, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
            text = {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        strings.surahOrderTitle,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    val finalScore = strings.fraction(state.score, state.total)
                    Text(
                        strings.fraction(animatedCount(state.score), state.total),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary,
                        // TalkBack reads the final score, not a number partway through the count-up.
                        modifier = Modifier.semantics { contentDescription = finalScore },
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                    if (state.isNewRecord && state.previousBest > 0) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            strings.newRecord(state.previousBest),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                }
            },
            confirmButton = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = vm::restart, modifier = Modifier.fillMaxWidth()) { Text(strings.retry) }
                    TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(strings.gameModes) }
                    TextButton(onClick = onMainMenu, modifier = Modifier.fillMaxWidth()) { Text(strings.mainMenu) }
                }
            },
        )
    }
}
