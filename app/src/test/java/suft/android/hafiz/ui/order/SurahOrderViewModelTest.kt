package suft.android.hafiz.ui.order

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import java.util.concurrent.TimeUnit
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
class SurahOrderViewModelTest {

    @get:Rule val tmp = TemporaryFolder()

    private fun start(container: AppContainer): Pair<ViewModelStore, SurahOrderViewModel> {
        val store = ViewModelStore()
        val vm = ViewModelProvider(
            store,
            viewModelFactory { initializer { SurahOrderViewModel(container) } },
        )[SurahOrderViewModel::class.java]
        return store to vm
    }

    /** Places all four surahs in the right order, which judges the round. */
    private fun SurahOrderViewModel.placeRight() = state.value.question.answer.forEach(::place)

    private fun SurahOrderViewModel.answerCorrectly() {
        placeRight()
        advanceNow()
    }

    @Test
    fun finishedGameIsRecordedAndRestartDealsAgain() {
        val container = testContainer(tmp)
        val (_, vm) = start(container)

        repeat(5) { vm.answerCorrectly() }
        assertTrue(vm.state.value.finished)
        assertEquals(5, vm.state.value.score)
        awaitProgress(container) { it.best("order") == 5 && it.recentRounds.single().mode == "order" }

        vm.restart()
        val s = vm.state.value
        assertFalse(s.finished)
        assertEquals(0, s.score)
        assertEquals(5, s.previousBest)
        assertEquals(5, s.questions.size)
        assertTrue(s.placed.isEmpty())
    }

    @Test
    fun wrongOrderIsJudgedAfterFourTapsAndScoresNothing() {
        val (_, vm) = start(testContainer(tmp))
        val answer = vm.state.value.question.answer

        listOf(answer[1], answer[0], answer[2]).forEach(vm::place)
        val three = vm.state.value
        assertFalse(three.answered)
        assertEquals(listOf(answer[1], answer[0], answer[2]), three.placed)
        assertEquals(listOf(answer[3]), three.remaining)

        vm.place(answer[3])
        val s = vm.state.value
        assertTrue(s.answered)
        assertEquals(4, s.placed.size)
        assertFalse(s.correct)
        assertEquals(0, s.score)
    }

    @Test
    fun threePlacedCanStillBeChanged() {
        val (_, vm) = start(testContainer(tmp))
        val answer = vm.state.value.question.answer

        listOf(answer[0], answer[1], answer[3]).forEach(vm::place)
        vm.unplace(answer[3])
        assertFalse(vm.state.value.answered)
        listOf(answer[2], answer[3]).forEach(vm::place)
        assertTrue(vm.state.value.correct)
        assertEquals(1, vm.state.value.score)
    }

    @Test
    fun placedSurahGoesBackAndNothingMovesOnceJudged() {
        val (_, vm) = start(testContainer(tmp))
        val shown = vm.state.value.question.shown

        vm.place(shown[0])
        vm.unplace(shown[0])
        assertTrue(vm.state.value.placed.isEmpty())
        assertFalse(vm.state.value.answered)

        vm.placeRight()
        val judged = vm.state.value
        assertTrue(judged.answered)
        vm.place(shown[0])
        vm.unplace(shown[0])
        assertEquals(judged, vm.state.value)
    }

    @Test
    fun lastRoundBeforeLeavingCompletesTheGame() {
        val container = testContainer(tmp)
        val (store, vm) = start(container)

        repeat(4) { vm.answerCorrectly() }
        vm.placeRight()
        store.clear()
        awaitProgress(container) { it.roundsCompleted == 1 }
    }

    @Test
    fun feedbackTimerWaitsWhileInBackground() {
        val (_, vm) = start(testContainer(tmp))
        vm.setForeground(true)

        vm.placeRight()
        vm.setForeground(false)
        ShadowLooper.idleMainLooper(5, TimeUnit.SECONDS)
        assertEquals(0, vm.state.value.current)

        vm.setForeground(true)
        ShadowLooper.idleMainLooper(5, TimeUnit.SECONDS)
        idleMainUntil { vm.state.value.current == 1 }
    }

    @Test
    fun touchHoldsTheFeedback() {
        val (_, vm) = start(testContainer(tmp))
        vm.setForeground(true)

        vm.placeRight()
        vm.holdFeedback()
        ShadowLooper.idleMainLooper(5, TimeUnit.SECONDS)
        assertEquals(0, vm.state.value.current)
        assertTrue(vm.state.value.answered)

        vm.advanceNow()
        assertEquals(1, vm.state.value.current)
    }

    @Test
    fun autoAdvanceResumesAfterScreenReaderTurnsOff() {
        val (_, vm) = start(testContainer(tmp))
        vm.setForeground(true)

        vm.setAutoAdvance(false)
        vm.placeRight()
        ShadowLooper.idleMainLooper(5, TimeUnit.SECONDS)
        assertEquals(0, vm.state.value.current)

        vm.setAutoAdvance(true)
        ShadowLooper.idleMainLooper(5, TimeUnit.SECONDS)
        idleMainUntil { vm.state.value.current == 1 }
    }
}
