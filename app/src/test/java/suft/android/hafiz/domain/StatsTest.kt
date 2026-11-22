package suft.android.hafiz.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StatsTest {

    @Test
    fun strongestRequiresStrongAccuracy() {
        assertTrue(Stats.strongestFirst(mapOf(0 to Score(1, 9))).isEmpty())
    }

    @Test
    fun reviewListSkipsStrongSurahsAndIsCapped() {
        assertTrue(Stats.weakestFirst(mapOf(0 to Score(199, 1))).isEmpty())
        val many = (0 until 15).associateWith { Score(1, 1) }
        assertEquals(10, Stats.weakestFirst(many).size)
    }

    @Test
    fun percentIsExact() {
        assertEquals(29, Score(29, 71).percent)
        assertEquals(58, Score(29, 21).percent)
        assertEquals(57, Score(57, 43).percent)
        assertEquals(0, Score().percent)
    }

    @Test
    fun reviewSurahsStalestFirst() {
        val scores = mapOf(1 to Score(1, 1), 2 to Score(1, 1))
        assertEquals(listOf(2, 1), Stats.reviewSurahs(scores, mapOf(1 to 10L, 2 to 5L)))
    }

    @Test
    fun tierBoundaries() {
        assertEquals(SurahTier.NotPractised, Stats.tier(null))
        assertEquals(SurahTier.NotPractised, Stats.tier(Score(0, 0)))
        assertEquals(SurahTier.Few, Stats.tier(Score(4, 0)))
        assertEquals(SurahTier.Weak, Stats.tier(Score(2, 3)))
        assertEquals(SurahTier.Fair, Stats.tier(Score(3, 2)))
        assertEquals(SurahTier.Fair, Stats.tier(Score(8, 1)))
        assertEquals(SurahTier.Strong, Stats.tier(Score(9, 1)))
    }

    @Test
    fun weakestFirstRanksConsistentMissesFirst() {
        val scores = mapOf(0 to Score(0, 1), 1 to Score(1, 5), 2 to Score(9, 1), 3 to Score(5, 0))
        assertEquals(listOf(1, 0), Stats.weakestFirst(scores).map { it.surahIndex })
    }

    @Test
    fun runAverageRoundsHalfUp() {
        assertEquals(4, RunStats(2, 7, 0, 0).average)
        assertEquals(3, RunStats(2, 5, 0, 0).average)
        assertEquals(0, RunStats(0, 0, 0, 0).average)
    }
}
