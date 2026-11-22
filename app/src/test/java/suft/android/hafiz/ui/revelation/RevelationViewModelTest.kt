package suft.android.hafiz.ui.revelation

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import suft.android.hafiz.AppContainer
import suft.android.hafiz.testing.awaitProgress
import suft.android.hafiz.testing.idleMainUntil
import suft.android.hafiz.testing.testContainer

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class RevelationViewModelTest {

    @get:Rule val tmp = TemporaryFolder()

    private fun start(container: AppContainer): Pair<ViewModelStore, RevelationViewModel> {
        val store = ViewModelStore()
        val vm = ViewModelProvider(
            store,
            viewModelFactory { initializer { RevelationViewModel(container) } },
        )[RevelationViewModel::class.java]
        return store to vm
    }

    private fun RevelationViewModel.answerCorrectly() {
        select(state.value.question.place)
        advanceNow()
    }

    @Test
    fun finishedGameIsRecordedAndRestartDealsAgain() {
        val container = testContainer(tmp)
        val (_, vm) = start(container)

        repeat(5) { vm.answerCorrectly() }
        assertTrue(vm.state.value.finished)
        assertEquals(5, vm.state.value.score)
        awaitProgress(container) { it.best("revelation") == 5 && it.recentRounds.single().mode == "revelation" }

        vm.restart()
        val s = vm.state.value
        assertFalse(s.finished)
        assertEquals(0, s.score)
        assertEquals(5, s.previousBest)
        assertEquals(5, s.questions.size)
    }

    @Test
    fun lastAnswerBeforeLeavingCompletesTheGame() {
        val container = testContainer(tmp)
        val (store, vm) = start(container)

        repeat(4) { vm.answerCorrectly() }
        vm.select(vm.state.value.question.place)
        store.clear()
        awaitProgress(container) { it.roundsCompleted == 1 }
    }

    @Test
    fun feedbackTimerWaitsWhileInBackground() {
        val container = testContainer(tmp)
        val (_, vm) = start(container)
        vm.setForeground(true)

        vm.select(vm.state.value.question.place)
        vm.setForeground(false)
        ShadowLooper.idleMainLooper(5, TimeUnit.SECONDS)
        assertEquals(0, vm.state.value.current)

        vm.setForeground(true)
        ShadowLooper.idleMainLooper(5, TimeUnit.SECONDS)
        idleMainUntil { vm.state.value.current == 1 }
    }

    @Test
    fun touchHoldsTheFeedback() {
        val container = testContainer(tmp)
        val (_, vm) = start(container)
        vm.setForeground(true)

        vm.select(vm.state.value.question.place)
        vm.holdFeedback()
        ShadowLooper.idleMainLooper(5, TimeUnit.SECONDS)
        assertEquals(0, vm.state.value.current)
        assertTrue(vm.state.value.answered)

        vm.advanceNow()
        assertEquals(1, vm.state.value.current)
    }

    @Test
    fun feedbackDelaysCanBeStretched() {
        val container = testContainer(tmp)
        val (_, vm) = start(container)
        vm.setForeground(true)
        vm.setFeedbackDelays(5_000, 5_000)

        vm.select(vm.state.value.question.place)
        ShadowLooper.idleMainLooper(2, TimeUnit.SECONDS)
        assertEquals(0, vm.state.value.current)

        ShadowLooper.idleMainLooper(4, TimeUnit.SECONDS)
        idleMainUntil { vm.state.value.current == 1 }
    }

    @Test
    fun storedBestIsLoaded() {
        val container = testContainer(tmp)
        runBlocking { container.progress.recordQuickGame("revelation", 3, 5) }
        val (_, vm) = start(container)
        idleMainUntil { vm.state.value.previousBest == 3 }
    }

    @Test
    fun autoAdvanceResumesAfterScreenReaderTurnsOff() {
        val container = testContainer(tmp)
        val (_, vm) = start(container)
        vm.setForeground(true)

        // TalkBack was on: the answer stays until "Next"; turning it off must not strand the round.
        vm.setAutoAdvance(false)
        vm.select(vm.state.value.question.place)
        ShadowLooper.idleMainLooper(5, TimeUnit.SECONDS)
        assertEquals(0, vm.state.value.current)

        vm.setAutoAdvance(true)
        ShadowLooper.idleMainLooper(5, TimeUnit.SECONDS)
        idleMainUntil { vm.state.value.current == 1 }
    }
}
