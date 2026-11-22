package suft.android.hafiz.ui.quiz

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import suft.android.hafiz.AppContainer
import suft.android.hafiz.audio.PlaybackStatus
import suft.android.hafiz.audio.Reciters
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.Level
import suft.android.hafiz.domain.Levels
import suft.android.hafiz.testing.TestData
import suft.android.hafiz.testing.awaitProgress
import suft.android.hafiz.testing.idleMainAdvancingUntil
import suft.android.hafiz.testing.idleMainUntil
import suft.android.hafiz.testing.testContainer

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class QuizViewModelTest {

    @get:Rule val tmp = TemporaryFolder()

    private val quran = TestData.quran

    private fun start(
        container: AppContainer,
        level: Level,
        mode: GameMode,
        ready: (QuizUiState) -> Boolean = { it.question != null },
    ): Pair<ViewModelStore, QuizViewModel> {
        runBlocking { container.progress.setAutoPlay(false) }
        val store = ViewModelStore()
        val vm = ViewModelProvider(
            store,
            viewModelFactory { initializer { QuizViewModel(container, quran, level, mode, AppLanguage.Arabic) } },
        )[QuizViewModel::class.java]
        idleMainUntil { ready(vm.state.value) }
        return store to vm
    }

    private fun QuizViewModel.answerCorrectly() {
        val q = state.value.question!!
        select(q.correctOption)
        advanceNow()
    }

    @Test
    fun endlessBestSurvivesProcessDeath() {
        val container = testContainer(tmp)
        val level = Levels.forStyle(GameStyle.GuessSurah, quran)[0]
        val (_, vm) = start(container, level, GameMode.Survival)

        repeat(6) { vm.answerCorrectly() }
        // The store is deliberately not cleared: the process dies without onCleared.
        awaitProgress(container) { it.runBest(GameMode.Survival, level.id) == 6 }
    }

    @Test
    fun lastAnswerBeforeLeavingCompletesTheRound() {
        val container = testContainer(tmp)
        val level = Levels.surahPractice(102, quran) // two questions
        val (store, vm) = start(container, level, GameMode.Regular)

        vm.answerCorrectly()
        val q = vm.state.value.question!!
        vm.select(q.correctOption)
        store.clear()
        awaitProgress(container) { it.roundsCompleted == 1 && it.recentRounds.size == 1 }
    }

    @Test
    fun autoAdvanceResumesAfterScreenReaderTurnsOff() {
        val container = testContainer(tmp)
        val level = Levels.forStyle(GameStyle.GuessSurah, quran)[0]
        val (_, vm) = start(container, level, GameMode.Regular)
        vm.setForeground(true)

        // TalkBack was on: the answer stays until "Next"; turning it off must not strand the round.
        vm.setAutoAdvance(false)
        vm.select(vm.state.value.question!!.correctOption)
        vm.setAutoAdvance(true)

        // The feedback delay runs on the main looper's clock, which only moves when told to.
        ShadowLooper.idleMainLooper(5, TimeUnit.SECONDS)
        idleMainUntil { vm.state.value.number == 2 }
    }

    @Test
    fun touchHoldsTheFeedback() {
        val container = testContainer(tmp)
        val level = Levels.forStyle(GameStyle.GuessSurah, quran)[0]
        val (_, vm) = start(container, level, GameMode.Regular)
        vm.setForeground(true)

        vm.select(vm.state.value.question!!.correctOption)
        vm.holdFeedback()

        // Touching the options stopped the timer: the answer stays until "Next".
        ShadowLooper.idleMainLooper(5, TimeUnit.SECONDS)
        assertTrue(vm.state.value.answered)
        assertEquals(1, vm.state.value.number)
        vm.advanceNow()
        assertEquals(2, vm.state.value.number)
    }

    @Test
    fun noPlaybackOnceTheRoundIsFinished() {
        val container = testContainer(tmp)
        val level = Levels.surahPractice(102, quran) // two questions
        val (_, vm) = start(container, level, GameMode.Regular)
        vm.setForeground(true)

        vm.answerCorrectly()
        vm.answerCorrectly()
        assertTrue(vm.state.value.finished)

        vm.setAutoPlay(true)
        assertEquals(PlaybackStatus.Idle, vm.playback.value)
        vm.togglePlayback()
        assertEquals(PlaybackStatus.Idle, vm.playback.value)
    }

    @Test
    fun loadFailureTurnsAutoPlayOffForTheRound() {
        val container = testContainer(tmp)
        val (_, vm) = start(container, Levels.forStyle(GameStyle.GuessSurah, quran)[0], GameMode.Regular)
        vm.setForeground(true)
        vm.setAutoPlay(true)

        idleMainAdvancingUntil { vm.state.value.playbackError == PlaybackError.LoadFailedAutoPlayOff }
        assertFalse(vm.state.value.autoPlay)
        // Only for this round: the stored setting stays on.
        awaitProgress(container) { it.autoPlay }

        vm.playbackErrorShown()
        assertNull(vm.state.value.playbackError)
    }

    @Test
    fun loadFailureWithAutoPlayOffIsReported() {
        val container = testContainer(tmp)
        val (_, vm) = start(container, Levels.forStyle(GameStyle.GuessSurah, quran)[0], GameMode.Regular)
        vm.setForeground(true)

        vm.togglePlayback()
        idleMainAdvancingUntil { vm.state.value.playbackError == PlaybackError.LoadFailed }
    }

    @Test
    fun reciterChangeReplaysTheQuestion() {
        val container = testContainer(tmp)
        val (_, vm) = start(container, Levels.forStyle(GameStyle.GuessSurah, quran)[0], GameMode.Regular)
        vm.setForeground(true)
        vm.setAutoPlay(true)
        val other = Reciters.all[1]

        vm.setReciter(other)

        assertEquals(other, vm.state.value.reciter)
        assertEquals(PlaybackStatus.Buffering, vm.playback.value)
        awaitProgress(container) { it.reciterFolder == other.folder }
    }

    @Test
    fun feedbackTimerRestartsInFullAfterTheBackground() {
        val container = testContainer(tmp)
        val (_, vm) = start(container, Levels.forStyle(GameStyle.GuessSurah, quran)[0], GameMode.Regular)
        vm.setForeground(true)
        vm.setFeedbackDelays(3_000, 3_000)
        vm.select(vm.state.value.question!!.correctOption)

        ShadowLooper.idleMainLooper(2, TimeUnit.SECONDS)
        vm.setForeground(false)
        ShadowLooper.idleMainLooper(5, TimeUnit.SECONDS)
        assertEquals(1, vm.state.value.number)

        // The 2 s already spent do not count: the full 3 s start again.
        vm.setForeground(true)
        ShadowLooper.idleMainLooper(2, TimeUnit.SECONDS)
        assertEquals(1, vm.state.value.number)
        ShadowLooper.idleMainLooper(2, TimeUnit.SECONDS)
        idleMainUntil { vm.state.value.number == 2 }
    }

    @Test
    fun restartStartsAFreshRoundOnce() {
        val container = testContainer(tmp)
        val (_, vm) = start(container, Levels.surahPractice(102, quran), GameMode.Regular) // two questions
        vm.answerCorrectly()
        vm.answerCorrectly()
        assertTrue(vm.state.value.finished)

        vm.restart()
        val fresh = vm.state.value
        assertEquals(1, fresh.number)
        assertEquals(0, fresh.score)
        assertFalse(fresh.finished)
        assertEquals(2, fresh.previousBest)
        assertNotNull(fresh.question)

        // A second tap while the new round runs must not deal another one.
        vm.restart()
        assertEquals(fresh, vm.state.value)
    }

    @Test
    fun survivalEndsOnTheFirstMistakeAndIsRecorded() {
        val container = testContainer(tmp)
        val (_, vm) = start(container, Levels.forStyle(GameStyle.GuessSurah, quran)[0], GameMode.Survival)
        val q = vm.state.value.question!!

        vm.select(if (q.correctOption == 0) 1 else 0)
        vm.advanceNow()

        assertTrue(vm.state.value.finished)
        awaitProgress(container) {
            it.runStats(GameMode.Survival).played == 1 && it.recentRounds.single().mode == GameMode.Survival.key
        }
    }

    @Test
    fun missingLookAlikesMakeTheModeUnavailable() {
        val container = testContainer(tmp, setOf("mutashabihat.txt"))
        val level = Levels.wholeQuran(GameStyle.GuessSurah, quran)
        val (_, vm) = start(container, level, GameMode.Mutashabihat, ready = { it.unavailable })

        assertNull(vm.state.value.question)
    }
}
