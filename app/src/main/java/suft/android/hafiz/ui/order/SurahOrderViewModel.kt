package suft.android.hafiz.ui.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import suft.android.hafiz.AppContainer
import suft.android.hafiz.domain.SurahOrderQuestion
import suft.android.hafiz.domain.SurahOrderQuiz

data class SurahOrderUiState(
    val questions: List<SurahOrderQuestion>,
    /** 0-based index of the round on screen. */
    val current: Int = 0,
    /** Surahs placed so far, in the order tapped (0-based indices). */
    val placed: List<Int> = emptyList(),
    /** True once the round is judged; the order then stays on screen until the next round. */
    val answered: Boolean = false,
    val score: Int = 0,
    val finished: Boolean = false,
    /** Best score before this game. */
    val previousBest: Int = 0,
) {
    val question: SurahOrderQuestion get() = questions[current]
    val total: Int get() = questions.size

    /** Offered surahs not placed yet, in their offered order. */
    val remaining: List<Int> get() = question.shown.filter { it !in placed }
    val correct: Boolean get() = answered && placed == question.answer
    val isNewRecord: Boolean get() = finished && score > previousBest
}

class SurahOrderViewModel(
    private val container: AppContainer,
    private val random: Random = Random.Default,
) : ViewModel() {
    private val _state = MutableStateFlow(SurahOrderUiState(questions = SurahOrderQuiz.deal(random)))
    val state: StateFlow<SurahOrderUiState> = _state.asStateFlow()

    private var advanceJob: Job? = null

    /** Off with a screen reader: the answer stays on screen until the user taps "Next". */
    private var autoAdvance = true

    // The feedback timer runs only while the screen is in the foreground (not in the background, not behind another
    // screen); a skipped one is started again by [setForeground].
    private var foreground = false
    private var advancePending = false
    private var pendingAdvanceMs = 0L

    /** The user touched the options during the feedback: no auto-advance until "Next". */
    private var held = false

    init {
        viewModelScope.launch {
            val best = container.progress.progress.first().best(SurahOrderQuiz.LEVEL_ID)
            _state.update { it.copy(previousBest = best) }
        }
    }

    private var correctDelayMs = CORRECT_DELAY_MS
    private var wrongDelayMs = WRONG_DELAY_MS

    /** The feedback times, stretched for users with an accessibility timeout; a timer already running keeps its time. */
    fun setFeedbackDelays(correctMs: Long, wrongMs: Long) {
        correctDelayMs = correctMs
        wrongDelayMs = wrongMs
    }

    /**
     * Puts [surah] in the next free slot. The last slot is filled by the one surah left, so the fourth tap is never
     * needed; the round is judged as soon as every slot is full.
     */
    fun place(surah: Int) {
        val s = _state.value
        if (s.answered || s.finished || surah !in s.remaining) return
        var placed = s.placed + surah
        if (placed.size == SurahOrderQuiz.SURAHS_PER_ROUND - 1) {
            placed = placed + s.question.shown.first { it !in placed }
        }
        if (placed.size < SurahOrderQuiz.SURAHS_PER_ROUND) {
            _state.update { it.copy(placed = placed) }
            return
        }
        val correct = placed == s.question.answer
        _state.update {
            it.copy(placed = placed, answered = true, score = if (correct) it.score + 1 else it.score)
        }
        scheduleAdvance(if (correct) correctDelayMs else wrongDelayMs)
    }

    /** Takes [surah] out of its slot; the slots after it close up. */
    fun unplace(surah: Int) {
        val s = _state.value
        if (s.answered || s.finished) return
        _state.update { it.copy(placed = it.placed - surah) }
    }

    /** Skip the remaining feedback delay. */
    fun advanceNow() {
        if (!_state.value.answered) return
        advanceJob?.cancel()
        advance()
    }

    /** The options were touched while the answer is shown: stop the timer; "Next" moves on. */
    fun holdFeedback() {
        val s = _state.value
        if (!s.answered || s.finished) return
        held = true
        advanceJob?.cancel()
        advancePending = false
    }

    fun setAutoAdvance(enabled: Boolean) {
        val was = autoAdvance
        autoAdvance = enabled
        if (!enabled) {
            advanceJob?.cancel()
            advancePending = false
        } else if (!was) {
            // An answer given while auto-advance was off (TalkBack) still moves on once it is back on.
            val s = _state.value
            if (!held && s.answered && !s.finished) scheduleAdvance(pendingAdvanceMs)
        }
    }

    fun restart() {
        if (!_state.value.finished) return
        advanceJob?.cancel()
        advancePending = false
        held = false
        _state.update {
            it.copy(
                questions = SurahOrderQuiz.deal(random),
                current = 0,
                placed = emptyList(),
                answered = false,
                score = 0,
                finished = false,
                previousBest = maxOf(it.previousBest, it.score),
            )
        }
    }

    private fun scheduleAdvance(ms: Long) {
        pendingAdvanceMs = ms
        if (!autoAdvance) return
        if (foreground) startAdvanceTimer(ms) else advancePending = true
    }

    private fun startAdvanceTimer(ms: Long) {
        advanceJob?.cancel()
        advanceJob = viewModelScope.launch {
            delay(ms)
            advance()
        }
    }

    /** Called as the screen enters or leaves the resumed state; the feedback timer runs only while it is resumed. */
    fun setForeground(value: Boolean) {
        if (foreground == value) return
        foreground = value
        if (!value) {
            if (advanceJob?.isActive == true) {
                advanceJob?.cancel()
                advancePending = true
            }
        } else if (advancePending) {
            advancePending = false
            // The user gets the full feedback time again.
            startAdvanceTimer(pendingAdvanceMs)
        }
    }

    private fun advance() {
        advancePending = false
        held = false
        val s = _state.value
        if (s.finished) return
        if (s.current + 1 >= s.total) {
            finish()
        } else {
            _state.update { it.copy(current = it.current + 1, placed = emptyList(), answered = false) }
        }
    }

    private fun finish() {
        if (_state.value.finished) return
        _state.update { it.copy(finished = true) }
        val s = _state.value
        // appScope: the write must complete even if the user leaves the screen.
        container.appScope.launch { container.progress.recordQuickGame(SurahOrderQuiz.LEVEL_ID, s.score, s.total) }
    }

    override fun onCleared() {
        // A last round judged during the feedback delay still counts; a game left earlier records nothing.
        val s = _state.value
        if (!s.finished && s.answered && s.current == s.total - 1) finish()
    }

    internal companion object {
        internal const val CORRECT_DELAY_MS = 1_200L
        internal const val WRONG_DELAY_MS = 2_200L
    }
}
