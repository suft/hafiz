package suft.android.hafiz.data

import java.util.TimeZone
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import suft.android.hafiz.domain.CustomLevel
import suft.android.hafiz.domain.CustomLevelKind
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.MushafEdition
import suft.android.hafiz.domain.Score
import suft.android.hafiz.domain.Weekday

class ProgressTest {

    private val guess = GameStyle.GuessSurah
    private val json = Json { ignoreUnknownKeys = true }

    /** [n] answers on [day]. */
    private fun Progress.answers(n: Int, day: Long, style: GameStyle = guess, surah: Int = 0, correct: Boolean = true) =
        (1..n).fold(this) { p, _ -> p.withAnswer(style, surah, correct, day) }

    @Test
    fun dayStreaks() {
        var p = Progress().answers(9, day = 1)
        assertEquals(0, p.dayStreak)
        p = p.answers(1, day = 1)
        assertEquals(1, p.dayStreak)
        // Day 2 is missed and forgiven.
        p = p.answers(10, day = 3)
        assertEquals(2, p.dayStreak)
        // Day 4 and 5 are missed: the streak restarts.
        p = p.answers(10, day = 6)
        assertEquals(1, p.dayStreak)
        assertEquals(2, p.bestDayStreak)
        assertEquals(6L, p.lastStreakDay)
        assertTrue(p.currentDayStreak(p.lastStreakDay + 2) > 0)
        assertEquals(0, p.currentDayStreak(p.lastStreakDay + 3))
    }

    @Test
    fun finishedRoundsDoNotMoveStreak() {
        val p = Progress().withCompletedRound(RoundRecord("ayah:1-114", 5, 10, day = 10))
        assertEquals(0, p.dayStreak)
        assertEquals(1, p.roundsCompleted)
        assertEquals(10L, p.levelLastDay.getValue(GameMode.Regular.key).getValue("ayah:1-114"))
    }

    @Test
    fun answersCountPerDay() {
        var p = Progress().withAnswer(guess, 0, true, day = 10).withAnswer(guess, 0, true, day = 10)
        assertEquals(2, p.answersToday(10))
        assertEquals(0, p.dayStreak)

        p = p.withAnswer(guess, 0, true, day = 11)
        assertEquals(1, p.answersToday(11))
        assertEquals(0, p.answersToday(10))

        p = p.withAnswer(guess, 0, true, day = 9)
        assertEquals(9L, p.lastActiveDay)
        assertEquals(1, p.answersToday(9))
        assertEquals(0, p.answersToday(11))
    }

    @Test
    fun surahWindowKeepsLastTen() {
        val p = Progress().answers(2, day = 1, correct = false).answers(10, day = 1)
        assertEquals(Score(10, 0), p.surahScores().getValue(0))
        assertEquals(12, p.totalCorrect + p.totalWrong)
    }

    @Test
    fun legacySurahHistoryFillsWindow() {
        val legacy = Progress(surahCorrect = mapOf(0 to 6), surahWrong = mapOf(0 to 4))
        assertEquals(Score(6, 4), legacy.surahScores().getValue(0))
        // Two new correct answers: 8 older answers fill the rest in their 6 : 4 ratio (4.8 -> 5 correct, 3 wrong).
        val next = legacy.answers(2, day = 1)
        assertEquals(Score(7, 3), next.surahScores().getValue(0))
    }

    @Test
    fun positionAnswersSkipSurahStrength() {
        val p = Progress().withAnswer(GameStyle.AyahPosition, 0, true, day = 1)
        assertEquals(1, p.totalCorrect)
        assertTrue(p.surahScores().isEmpty())
    }

    @Test
    fun resetSurahKeepsTotals() {
        val p = Progress().answers(3, day = 1).answers(2, day = 1, surah = 5).withoutSurah(0)
        assertEquals(setOf(5), p.surahScores().keys)
        assertEquals(5, p.totalCorrect)
    }

    @Test
    fun currentDayStreakExpires() {
        val p = Progress(lastStreakDay = 11, dayStreak = 2)
        assertEquals(2, p.currentDayStreak(12))
        assertEquals(2, p.currentDayStreak(13))
        assertEquals(0, p.currentDayStreak(14))
        assertEquals(0, Progress().currentDayStreak(5))
    }

    @Test
    fun correctRuns() {
        var p = Progress()
        for (correct in listOf(true, true, false, true)) p = p.withAnswer(guess, 0, correct, day = 1)
        assertEquals(1, p.correctRun)
        assertEquals(2, p.bestCorrectRun)
    }

    @Test
    fun styleCountersFeedOverall() {
        val p = Progress()
            .withAnswer(GameStyle.GuessSurah, 0, true, day = 1)
            .withAnswer(GameStyle.NextAyah, 1, false, day = 1)
        assertEquals(Score(1, 0), p.styleScore(GameStyle.GuessSurah))
        assertEquals(Score(0, 1), p.styleScore(GameStyle.NextAyah))
        assertEquals(Score(1, 1), p.overall)
    }

    @Test
    fun recentRoundsAreCapped() {
        var p = Progress()
        for (score in 0 until 25) p = p.withCompletedRound(RoundRecord("surah:1-114", score, 20, day = 1))
        assertEquals(Progress.MAX_RECENT_ROUNDS, p.recentRounds.size)
        assertEquals(24, p.recentRounds.first().score)
        assertEquals(25, p.roundsCompleted)
    }

    @Test
    fun statisticsResetKeepsSettings() {
        assertEquals(
            MushafEdition.V2,
            Progress(totalCorrect = 3, mushafEdition = MushafEdition.V2).afterStatisticsReset().mushafEdition,
        )
        assertEquals(26, Progress(totalCorrect = 3, quranFontSize = 26).afterStatisticsReset().quranFontSize)
    }

    @Test
    fun quranFontSizeIsClamped() {
        assertEquals(22, Progress().quranFontSize)
        assertEquals(32, Progress().withQuranFontSize(100).quranFontSize)
        assertEquals(14, Progress().withQuranFontSize(5).quranFontSize)
        assertEquals(20, Progress().withQuranFontSize(20).quranFontSize)
    }

    @Test
    fun feedbackDelaysAreClampedAndKeptByStatisticsReset() {
        assertEquals(1_200L, Progress().correctDelayMs)
        assertEquals(2_200L, Progress().wrongDelayMs)
        assertEquals(80, Progress().withCorrectDelay(100).correctDelayTenths)
        assertEquals(5, Progress().withWrongDelay(1).wrongDelayTenths)
        assertEquals(8_000L, Progress(correctDelayTenths = 999).correctDelayMs)
        val reset = Progress(totalCorrect = 3, correctDelayTenths = 30, wrongDelayTenths = 40).afterStatisticsReset()
        assertEquals(30, reset.correctDelayTenths)
        assertEquals(40, reset.wrongDelayTenths)
    }

    @Test
    fun storedNextAyahFontSizeIsKept() {
        val p = json.decodeFromString(Progress.serializer(), """{"nextAyahFontSize":20}""")
        assertEquals(20, p.quranFontSize)
    }

    @Test
    fun oldProgressFilesStillLoad() {
        val p = json
            .decodeFromString(Progress.serializer(), """{"totalCorrect":3,"surahCorrect":{"0":3}}""")
        assertEquals(Progress.NO_DAY, p.lastActiveDay)
        assertEquals(emptyList<RoundRecord>(), p.recentRounds)
        assertEquals(Score(3, 0), p.overall)
    }

    @Test
    fun legacyModeCountersStillLoad() {
        val p = json.decodeFromString(
            Progress.serializer(),
            """{"modeCorrect":{"surah":2},"modeWrong":{"ayah":1}}""",
        )
        assertEquals(Score(2, 0), p.styleScore(GameStyle.GuessSurah))
        assertEquals(Score(0, 1), p.styleScore(GameStyle.NextAyah))
    }

    @Test
    fun oldRoundRecordsAreRegular() {
        val p = json.decodeFromString(
            Progress.serializer(),
            """{"recentRounds":[{"levelId":"ayah:1-114","score":5,"total":10,"day":3}]}""",
        )
        assertEquals("regular", p.recentRounds[0].mode)
    }

    @Test
    fun runBestKeepsHigherPerModeAndLevel() {
        val id = "surah:1-114"
        val p = Progress()
            .withRunBest(GameMode.Survival, id, 5, 5)
            .withRunBest(GameMode.Survival, id, 3, 3)
        assertEquals(5, p.runBest(GameMode.Survival, id))
        assertEquals(5, p.runStats(GameMode.Survival).bestStreak)
        assertEquals(0, p.runBest(GameMode.Mutashabihat, id))
    }

    @Test
    fun finishedRunsFeedStatsAndActivity() {
        val id = "surah:1-114"
        val p = Progress()
            .withFinishedRun(RoundRecord(id, 6, 9, day = 10, mode = GameMode.Mutashabihat.key))
            .withFinishedRun(RoundRecord(id, 3, 5, day = 11, mode = GameMode.Mutashabihat.key))
        val stats = p.runStats(GameMode.Mutashabihat)
        assertEquals(2, stats.played)
        assertEquals(5, stats.average)
        assertEquals(2, p.roundsCompleted)
        assertEquals(0, p.dayStreak)
        assertEquals(3, p.recentRounds.first().score)
    }

    @Test
    fun revelationGamesKeepBestAndFeedActivity() {
        val p = Progress().withQuickGame("revelation", 3, 5, day = 10).withQuickGame("revelation", 2, 5, day = 11)
        assertEquals(3, p.best("revelation"))
        assertEquals(2, p.roundsCompleted)
        assertEquals(0, p.dayStreak)
        val last = p.recentRounds.first()
        assertEquals("revelation", last.mode)
        assertEquals("revelation", last.levelId)
        assertEquals(2, last.score)
        assertEquals(5, last.total)
    }

    @Test
    fun localEpochDayUsesTimeZone() {
        val utc = TimeZone.getTimeZone("UTC")
        assertEquals(0L, localEpochDay(0L, utc))
        assertEquals(1L, localEpochDay(86_399_999L, TimeZone.getTimeZone("GMT+03:00")))
        assertEquals(86_400_000L, millisUntilNextLocalDay(0L, utc))
        assertEquals(1_000L, millisUntilNextLocalDay(86_399_000L, utc))
        assertEquals(75_600_000L, millisUntilNextLocalDay(0L, TimeZone.getTimeZone("GMT+03:00")))
    }

    @Test
    fun nextLocalDayHonoursDaylightSaving() {
        // 2026-03-29 00:30 CET; clocks spring forward at 02:00, so local midnight is 22.5 h away, not 23.5 h.
        assertEquals(81_000_000L, millisUntilNextLocalDay(1_774_740_600_000L, TimeZone.getTimeZone("Europe/Berlin")))
    }

    @Test
    fun forwardSkewedClockRecovers() {
        // A clock that was wrong (far in the future) once must not freeze today's counters and streak.
        var p = Progress().answers(10, day = 1000)
        p = p.answers(10, day = 10)
        assertEquals(10, p.answersToday(10))

        p = p.answers(10, day = 11)
        assertEquals(2, p.dayStreak)
        assertEquals(2, p.currentDayStreak(11))
    }

    @Test
    fun legacyReciterIndexIsMigrated() = runBlocking {
        suspend fun folder(legacy: String) = ProgressSerializer.readFrom(legacy.byteInputStream()).reciterFolder
        assertEquals("Alafasy_64kbps", folder("""{"reciter":17}"""))
        assertEquals("Ahmed_ibn_Ali_al-Ajamy_64kbps_QuranExplorer.Com", folder("""{"reciter":18}"""))
        assertEquals(null, folder("""{"reciter":99}"""))
    }

    private val sixtyTwo = CustomLevel(CustomLevelKind.Surahs, listOf(1, 2))
    private val yasin = CustomLevel(CustomLevelKind.Surahs, listOf(36))
    private val oneTwoId = "surah:custom:s=1,2"

    private fun withScores() = Progress(
        customLevels = listOf(sixtyTwo, yasin),
        bestScores = mapOf(oneTwoId to 12, "surah:custom:s=36" to 5),
        runBestScores = mapOf(GameMode.Survival.key to mapOf(oneTwoId to 30, "surah:custom:s=36" to 9)),
        levelLastDay = mapOf(GameMode.Regular.key to mapOf(oneTwoId to 7L, "surah:custom:s=36" to 8L)),
        lastPlayed = LastPlayed(GameMode.Regular.key, oneTwoId),
    ).withCompletedRound(RoundRecord(oneTwoId, 12, 20, day = 7))

    @Test
    fun changingACustomSelectionDropsItsScoresAndKeepsItsPlace() {
        val changed = CustomLevel(CustomLevelKind.Surahs, listOf(1, 2, 3))
        val p = withScores().withCustomLevel(changed, replacing = sixtyTwo.key)
        assertEquals(listOf(changed, yasin), p.customLevels)
        assertEquals(mapOf("surah:custom:s=36" to 5), p.bestScores)
        assertEquals(mapOf("surah:custom:s=36" to 9), p.runBestScores.getValue(GameMode.Survival.key))
        assertEquals(mapOf("surah:custom:s=36" to 8L), p.levelLastDay.getValue(GameMode.Regular.key))
        assertEquals(null, p.lastPlayed)
    }

    @Test
    fun renamingACustomLevelKeepsItsScores() {
        val renamed = sixtyTwo.copy(name = "Start")
        val p = withScores().withCustomLevel(renamed, replacing = sixtyTwo.key)
        assertEquals(listOf(renamed, yasin), p.customLevels)
        assertEquals(12, p.best(oneTwoId))
        assertEquals(30, p.runBestScores.getValue(GameMode.Survival.key).getValue(oneTwoId))
        assertEquals(LastPlayed(GameMode.Regular.key, oneTwoId), p.lastPlayed)
    }

    @Test
    fun deletingACustomLevelKeepsItsRoundsInTheHistory() {
        val before = withScores()
        val p = before.withoutCustomLevel(sixtyTwo.key)
        assertEquals(listOf(yasin), p.customLevels)
        assertEquals(0, p.best(oneTwoId))
        assertEquals(before.recentRounds, p.recentRounds)
    }

    @Test
    fun clearingStatisticsKeepsCustomLevels() {
        assertEquals(listOf(sixtyTwo, yasin), withScores().afterStatisticsReset().customLevels)
    }

    @Test
    fun swappingCustomLevelsReordersThemAndKeepsScores() {
        val p = withScores().withCustomLevelsSwapped(sixtyTwo.key, yasin.key)
        assertEquals(listOf(yasin, sixtyTwo), p.customLevels)
        assertEquals(12, p.best(oneTwoId))
        assertEquals(withScores(), withScores().withCustomLevelsSwapped(sixtyTwo.key, "s=99"))
    }

    @Test
    fun theLastReminderDayCannotBeRemoved() {
        val onlyMonday = Progress(reminderDays = setOf(Weekday.Monday))
        assertEquals(setOf(Weekday.Monday), onlyMonday.withReminderDay(Weekday.Monday, false).reminderDays)
        assertEquals(
            setOf(Weekday.Monday, Weekday.Friday),
            onlyMonday.withReminderDay(Weekday.Friday, true).reminderDays,
        )
        assertEquals(
            setOf(Weekday.Friday),
            onlyMonday.withReminderDay(Weekday.Friday, true).withReminderDay(Weekday.Monday, false).reminderDays,
        )
    }

    @Test
    fun reminderTimesStayInsideTheDay() {
        assertEquals(1439, Progress().withReminderMinute(5000).reminderMinute)
        assertEquals(0, Progress().withStreakReminderMinute(-5).streakReminderMinute)
    }

    @Test
    fun clearingStatisticsKeepsTheReminderSettings() {
        val set = Progress(
            totalCorrect = 3,
            reminderEnabled = true,
            reminderMinute = 7 * 60 + 30,
            reminderDays = setOf(Weekday.Tuesday, Weekday.Sunday),
            streakReminderEnabled = true,
            streakReminderMinute = 22 * 60,
        )
        val reset = set.afterStatisticsReset()
        assertEquals(true, reset.reminderEnabled)
        assertEquals(7 * 60 + 30, reset.reminderMinute)
        assertEquals(setOf(Weekday.Tuesday, Weekday.Sunday), reset.reminderDays)
        assertEquals(true, reset.streakReminderEnabled)
        assertEquals(22 * 60, reset.streakReminderMinute)
    }
}
