package suft.android.hafiz.domain

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SurahOrderQuizTest {

    @Test
    fun dealGivesFiveRoundsOfFourDistinctSurahsInAnUnsortedOffer() {
        for (seed in 0..999) {
            val rounds = SurahOrderQuiz.deal(Random(seed))
            assertEquals(SurahOrderQuiz.QUESTIONS, rounds.size)
            rounds.forEach {
                assertEquals(SurahOrderQuiz.SURAHS_PER_ROUND, it.shown.size)
                assertNotEquals("seed $seed", it.shown, it.answer)
                assertEquals(it.answer, it.answer.sorted())
            }
            val all = rounds.flatMap { it.shown }
            assertEquals("seed $seed", all.size, all.toSet().size)
            assertTrue(all.all { it in 0 until Quran.SURAH_COUNT })
        }
    }
}
