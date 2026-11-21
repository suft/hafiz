package suft.android.hafiz.domain

import kotlin.random.Random

/** One round: [shown] are 0-based surah indices in the order they are offered; [answer] is mushaf order. */
data class SurahOrderQuestion(val shown: List<Int>) {
    val answer: List<Int> get() = shown.sorted()
}

object SurahOrderQuiz {
    const val QUESTIONS = 5
    const val SURAHS_PER_ROUND = 4

    /** Key of the best score in Progress.bestScores and RoundRecord.levelId; no Level.id has this shape. */
    const val LEVEL_ID = "order"

    /** RoundRecord.mode of a finished game; not a GameMode.key. */
    const val MODE_KEY = "order"

    /** A game with at least this many right rounds shows as "good" (green) in the history (same as Makki/Madani). */
    const val GOOD_SCORE = 4

    /**
     * [QUESTIONS] rounds of [SURAHS_PER_ROUND] surahs, all distinct across the game. The offered order is never already
     * sorted: an ascending draw is reversed.
     */
    fun deal(random: Random = Random.Default): List<SurahOrderQuestion> =
        (0 until Quran.SURAH_COUNT).shuffled(random).take(QUESTIONS * SURAHS_PER_ROUND)
            .chunked(SURAHS_PER_ROUND)
            .map { SurahOrderQuestion(if (it == it.sorted()) it.reversed() else it) }
}
