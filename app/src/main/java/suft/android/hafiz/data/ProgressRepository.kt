package suft.android.hafiz.data

import android.util.Log
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.retryWhen
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import suft.android.hafiz.audio.Reciters
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.CustomLevel
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.Level
import suft.android.hafiz.domain.MushafEdition
import suft.android.hafiz.domain.RunStats
import suft.android.hafiz.domain.Score
import suft.android.hafiz.domain.ThemeMode
import suft.android.hafiz.domain.Weekday

/** The latest normal (not review) round started: what Home offers under "Continue". */
@Serializable
data class LastPlayed(val mode: String, val levelId: String)

/** One completed round, for the statistics history. [day] is a local epoch day ([localEpochDay]). */
@Serializable
data class RoundRecord(
    val levelId: String,
    val score: Int,
    val total: Int,
    val day: Long,
    /** [GameMode.key]; records from before game modes existed are Regular. */
    val mode: String = GameMode.Regular.key,
)

/** Days since 1970-01-01 in the device's time zone (java.time needs API 26; minSdk is 24). */
fun localEpochDay(nowMillis: Long = System.currentTimeMillis(), zone: TimeZone = TimeZone.getDefault()): Long =
    Math.floorDiv(nowMillis + zone.getOffset(nowMillis), 86_400_000L)

/** Milliseconds until the next local midnight (23 or 25 h across a daylight-saving change). */
fun millisUntilNextLocalDay(nowMillis: Long = System.currentTimeMillis(), zone: TimeZone = TimeZone.getDefault()): Long {
    val next = Calendar.getInstance(zone).apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.DAY_OF_YEAR, 1)
    }
    return next.timeInMillis - nowMillis
}

/** Everything the app remembers between launches. Stored as JSON via DataStore. */
@Serializable
data class Progress(
    /** Best round score per [suft.android.hafiz.domain.Level.id]. */
    val bestScores: Map<String, Int> = emptyMap(),
    val totalCorrect: Int = 0,
    val totalWrong: Int = 0,
    /** Per-surah answer counts, keyed by 0-based surah index. */
    val surahCorrect: Map<Int, Int> = emptyMap(),
    val surahWrong: Map<Int, Int> = emptyMap(),
    /** Answer counts per [GameStyle.key]; only counted since this field was added. */
    @SerialName("modeCorrect") val styleCorrect: Map<String, Int> = emptyMap(),
    @SerialName("modeWrong") val styleWrong: Map<String, Int> = emptyMap(),
    /** Local epoch day of the latest answer, or [NO_DAY]. */
    val lastActiveDay: Long = NO_DAY,
    /** Local epoch day on which the latest day streak day was earned (10 answers), or [NO_DAY]. */
    val lastStreakDay: Long = NO_DAY,
    /** Consecutive days that reached [STREAK_MIN_ANSWERS] answers, one missed day forgiven, ending at [lastStreakDay]. */
    val dayStreak: Int = 0,
    val bestDayStreak: Int = 0,
    /** Answers given on [lastActiveDay]. */
    val answersOnLastActiveDay: Int = 0,
    /** Consecutive correct answers (across rounds) and the best such run. */
    val correctRun: Int = 0,
    val bestCorrectRun: Int = 0,
    val roundsCompleted: Int = 0,
    /** Newest first, at most [MAX_RECENT_ROUNDS]. */
    val recentRounds: List<RoundRecord> = emptyList(),
    /** Best endless-game score: [GameMode.key] → [Level.id] → score. */
    val runBestScores: Map<String, Map<String, Int>> = emptyMap(),
    /** Finished endless games per [GameMode.key]. */
    val runsPlayed: Map<String, Int> = emptyMap(),
    /** Sum of finished endless-game scores per [GameMode.key]. */
    val runPoints: Map<String, Int> = emptyMap(),
    /** Longest correct streak inside one endless game, per [GameMode.key]. */
    val runBestStreak: Map<String, Int> = emptyMap(),
    /** [suft.android.hafiz.audio.Reciter.folder] of the chosen reciter; null = the default reciter. */
    val reciterFolder: String? = null,
    val autoPlay: Boolean = true,
    val language: AppLanguage = AppLanguage.English,
    val mushafEdition: MushafEdition = MushafEdition.V1,
    /** Font size in sp of all Quran text: the question prompt and the Next Ayah answers. */
    @SerialName("nextAyahFontSize")
    val quranFontSize: Int = QURAN_FONT_DEFAULT,
    /** Newest last, at most [SURAH_WINDOW]: the recent answers per surah (0-based index) behind [surahScores]. */
    val surahRecent: Map<Int, List<Boolean>> = emptyMap(),
    /** Local epoch day of the latest answer that counted for the surah. */
    val surahLastDay: Map<Int, Long> = emptyMap(),
    val lastPlayed: LastPlayed? = null,
    /** [GameMode.key] → [Level.id] → local epoch day of the latest finished round. */
    val levelLastDay: Map<String, Map<String, Long>> = emptyMap(),
    /** Move on to the next question by itself after an answer; off: the answer stays until Next is tapped. */
    val autoAdvance: Boolean = true,
    /** Touching the options after an answer keeps it on screen until Next is tapped (only with [autoAdvance]). */
    val holdOnTouch: Boolean = false,
    /** Wait before the next question after a correct and after a wrong answer, in tenths of a second. */
    val correctDelayTenths: Int = CORRECT_DELAY_DEFAULT,
    val wrongDelayTenths: Int = WRONG_DELAY_DEFAULT,
    /** Light or dark colours, or the system's choice. */
    val themeMode: ThemeMode = ThemeMode.System,
    val autoPlayNoticeShown: Boolean = false,
    val welcomeDismissed: Boolean = false,
    /** The player's own levels, in the player's order (a new one goes last). */
    val customLevels: List<CustomLevel> = emptyList(),
    /** Daily reminder: on/off, minutes after local midnight, and the days it repeats on (never empty). */
    val reminderEnabled: Boolean = false,
    val reminderMinute: Int = REMINDER_DEFAULT_MINUTE,
    val reminderDays: Set<Weekday> = Weekday.entries.toSet(),
    /** Streak reminder: sent at [streakReminderMinute] every day, only while [streakAtRisk]. */
    val streakReminderEnabled: Boolean = false,
    val streakReminderMinute: Int = STREAK_REMINDER_DEFAULT_MINUTE,
) {
    val overall: Score get() = Score(totalCorrect, totalWrong)

    /**
     * Strength per surah: the last [SURAH_WINDOW] answers. When fewer are stored (history from before the window
     * existed), the rest is filled from the older lifetime counts in their ratio.
     */
    fun surahScores(): Map<Int, Score> =
        (surahCorrect.keys + surahWrong.keys + surahRecent.keys).associateWith { surah ->
            val recent = surahRecent[surah].orEmpty()
            val rc = recent.count { it }
            val rw = recent.size - rc
            if (recent.size >= SURAH_WINDOW) {
                Score(rc, rw)
            } else {
                val lc = maxOf(0, (surahCorrect[surah] ?: 0) - rc)
                val lw = maxOf(0, (surahWrong[surah] ?: 0) - rw)
                val lt = lc + lw
                val k = minOf(SURAH_WINDOW - recent.size, lt)
                val fc = if (lt == 0) 0 else Math.round(k * lc / lt.toDouble()).toInt()
                Score(rc + fc, rw + k - fc)
            }
        }

    fun best(levelId: String): Int = bestScores[levelId] ?: 0

    fun runBest(mode: GameMode, levelId: String): Int = runBestScores[mode.key]?.get(levelId) ?: 0

    fun runStats(mode: GameMode): RunStats = RunStats(
        played = runsPlayed[mode.key] ?: 0,
        totalScore = runPoints[mode.key] ?: 0,
        best = runBestScores[mode.key]?.values?.maxOrNull() ?: 0,
        bestStreak = runBestStreak[mode.key] ?: 0,
    )

    fun styleScore(style: GameStyle): Score = Score(styleCorrect[style.key] ?: 0, styleWrong[style.key] ?: 0)

    fun mastered(levels: List<Level>): Int = levels.count { best(it.id) >= it.masteryScore }

    fun points(levels: List<Level>): Int = levels.sumOf { best(it.id) }

    /**
     * The streak counts while the next streak day can still follow: a day is earned after [STREAK_MIN_ANSWERS]
     * answers, and one missed day is forgiven.
     */
    fun currentDayStreak(today: Long): Int =
        if (lastStreakDay != NO_DAY && today - lastStreakDay <= 2) dayStreak else 0

    fun answersToday(today: Long): Int = if (lastActiveDay == today) answersOnLastActiveDay else 0

    /** A streak is running and today has not earned its day yet (what Home and the streak reminder warn about). */
    fun streakAtRisk(today: Long): Boolean = currentDayStreak(today) > 0 && lastStreakDay != today

    /** Answers still needed today for the streak day; at least 1. */
    fun streakAnswersLeft(today: Long): Int = (STREAK_MIN_ANSWERS - answersToday(today)).coerceAtLeast(1)

    fun withReminderMinute(minute: Int): Progress = copy(reminderMinute = minute.coerceIn(0, MINUTES_PER_DAY - 1))

    fun withStreakReminderMinute(minute: Int): Progress =
        copy(streakReminderMinute = minute.coerceIn(0, MINUTES_PER_DAY - 1))

    /** Adds or removes [day]; removing the last day leaves the set unchanged. */
    fun withReminderDay(day: Weekday, on: Boolean): Progress = when {
        on -> copy(reminderDays = reminderDays + day)
        reminderDays == setOf(day) -> this
        else -> copy(reminderDays = reminderDays - day)
    }

    fun withAnswer(style: GameStyle, surahIndex: Int, correct: Boolean, day: Long): Progress {
        val sameDay = lastActiveDay != NO_DAY && day == lastActiveDay
        val answersToday = if (sameDay) answersOnLastActiveDay + 1 else 1
        val run = if (correct) correctRun + 1 else 0
        var next = copy(
            // A clock that went backwards moves the "today" counters back with it, so they never freeze.
            lastActiveDay = day,
            answersOnLastActiveDay = answersToday,
            correctRun = run,
            bestCorrectRun = maxOf(bestCorrectRun, run),
        )
        if (answersToday == STREAK_MIN_ANSWERS) next = next.withStreakDay(day)
        if (style.countsForSurahStrength) {
            val recent = (surahRecent[surahIndex].orEmpty() + correct).takeLast(SURAH_WINDOW)
            next = next.copy(
                surahRecent = surahRecent + (surahIndex to recent),
                surahLastDay = surahLastDay + (surahIndex to day),
            )
            next = if (correct) {
                next.copy(surahCorrect = surahCorrect + (surahIndex to (surahCorrect[surahIndex] ?: 0) + 1))
            } else {
                next.copy(surahWrong = surahWrong + (surahIndex to (surahWrong[surahIndex] ?: 0) + 1))
            }
        }
        return if (correct) {
            next.copy(
                totalCorrect = totalCorrect + 1,
                styleCorrect = styleCorrect + (style.key to (styleCorrect[style.key] ?: 0) + 1),
            )
        } else {
            next.copy(
                totalWrong = totalWrong + 1,
                styleWrong = styleWrong + (style.key to (styleWrong[style.key] ?: 0) + 1),
            )
        }
    }

    /** [day] reached [STREAK_MIN_ANSWERS] answers: it extends the streak, or restarts it after more than a missed day. */
    private fun withStreakDay(day: Long): Progress {
        val streak = when {
            lastStreakDay == NO_DAY -> 1
            day == lastStreakDay -> dayStreak
            day - lastStreakDay in 1..2 -> dayStreak + 1
            // The clock moved back, or a day in the future was stored: keep the streak and continue from today.
            day < lastStreakDay -> dayStreak
            else -> 1
        }
        return copy(lastStreakDay = day, dayStreak = streak, bestDayStreak = maxOf(bestDayStreak, streak))
    }

    fun withCompletedRound(record: RoundRecord): Progress = copy(
        roundsCompleted = roundsCompleted + 1,
        recentRounds = (listOf(record) + recentRounds).take(MAX_RECENT_ROUNDS),
        levelLastDay = levelLastDay + (record.mode to (levelLastDay[record.mode].orEmpty() + (record.levelId to record.day))),
    )

    /**
     * What "Clear statistics" leaves: the best score of every level (as the dialog says) and the settings,
     * nothing else.
     */
    fun afterStatisticsReset(): Progress = Progress(
        bestScores = bestScores,
        runBestScores = runBestScores,
        reciterFolder = reciterFolder,
        autoPlay = autoPlay,
        language = language,
        mushafEdition = mushafEdition,
        quranFontSize = quranFontSize,
        lastPlayed = lastPlayed,
        autoAdvance = autoAdvance,
        holdOnTouch = holdOnTouch,
        correctDelayTenths = correctDelayTenths,
        wrongDelayTenths = wrongDelayTenths,
        themeMode = themeMode,
        autoPlayNoticeShown = autoPlayNoticeShown,
        welcomeDismissed = welcomeDismissed,
        customLevels = customLevels,
        reminderEnabled = reminderEnabled,
        reminderMinute = reminderMinute,
        reminderDays = reminderDays,
        streakReminderEnabled = streakReminderEnabled,
        streakReminderMinute = streakReminderMinute,
    )

    /** "Reset this surah": forgets its answers only; the overall totals and the other surahs stay. */
    fun withoutSurah(index: Int): Progress = copy(
        surahCorrect = surahCorrect - index,
        surahWrong = surahWrong - index,
        surahRecent = surahRecent - index,
        surahLastDay = surahLastDay - index,
    )

    /** Adds [level], or puts it in place of the saved level keyed [replacing]; a changed selection drops the old scores. */
    fun withCustomLevel(level: CustomLevel, replacing: String?): Progress {
        val at = customLevels.indexOfFirst { it.key == replacing }
        if (at < 0) return copy(customLevels = customLevels + level)
        val replaced = copy(customLevels = customLevels.toMutableList().also { it[at] = level })
        return if (replacing != level.key) replaced.withoutCustomScores(replacing!!) else replaced
    }

    /** Removes the custom level keyed [key] with its scores; its rounds stay in [recentRounds]. */
    fun withoutCustomLevel(key: String): Progress =
        copy(customLevels = customLevels.filter { it.key != key }).withoutCustomScores(key)

    /** Swaps the custom levels keyed [a] and [b] in the list order; unchanged when either is missing or they are the same. */
    fun withCustomLevelsSwapped(a: String, b: String): Progress {
        val i = customLevels.indexOfFirst { it.key == a }
        val j = customLevels.indexOfFirst { it.key == b }
        if (i < 0 || j < 0 || i == j) return this
        return copy(customLevels = customLevels.toMutableList().also { it[i] = customLevels[j]; it[j] = customLevels[i] })
    }

    private fun withoutCustomScores(key: String): Progress {
        val suffix = ":custom:$key"
        fun belongs(id: String) = id.endsWith(suffix)
        return copy(
            bestScores = bestScores.filterKeys { !belongs(it) },
            runBestScores = runBestScores.mapValues { (_, scores) -> scores.filterKeys { !belongs(it) } },
            levelLastDay = levelLastDay.mapValues { (_, days) -> days.filterKeys { !belongs(it) } },
            lastPlayed = lastPlayed?.takeIf { !belongs(it.levelId) },
        )
    }

    fun withQuranFontSize(size: Int): Progress =
        copy(quranFontSize = size.coerceIn(QURAN_FONT_MIN, QURAN_FONT_MAX))

    /** The delays in milliseconds, clamped to the range (a file edited by hand may hold anything). */
    val correctDelayMs: Long get() = correctDelayTenths.coerceIn(DELAY_MIN, DELAY_MAX) * 100L
    val wrongDelayMs: Long get() = wrongDelayTenths.coerceIn(DELAY_MIN, DELAY_MAX) * 100L

    fun withCorrectDelay(tenths: Int): Progress = copy(correctDelayTenths = tenths.coerceIn(DELAY_MIN, DELAY_MAX))
    fun withWrongDelay(tenths: Int): Progress = copy(wrongDelayTenths = tenths.coerceIn(DELAY_MIN, DELAY_MAX))

    /** Keeps the higher of the stored and the new value, for the level's best score and the mode's best streak. */
    fun withRunBest(mode: GameMode, levelId: String, score: Int, streak: Int): Progress {
        val levels = runBestScores[mode.key].orEmpty()
        val newScores = if (score > (levels[levelId] ?: 0)) {
            runBestScores + (mode.key to (levels + (levelId to score)))
        } else {
            runBestScores
        }
        val newStreaks = if (streak > (runBestStreak[mode.key] ?: 0)) {
            runBestStreak + (mode.key to streak)
        } else {
            runBestStreak
        }
        return copy(runBestScores = newScores, runBestStreak = newStreaks)
    }

    /** An endless game is over: counts toward the day streak, rounds completed and the activity history too. */
    fun withFinishedRun(record: RoundRecord): Progress = withCompletedRound(record).copy(
        runsPlayed = runsPlayed + (record.mode to (runsPlayed[record.mode] ?: 0) + 1),
        runPoints = runPoints + (record.mode to (runPoints[record.mode] ?: 0) + record.score),
    )

    /** A finished quick game (Makki/Madani, Surah order): a completed round in the history (day streak, rounds completed) and the best score. */
    fun withQuickGame(key: String, score: Int, total: Int, day: Long): Progress {
        val p = withCompletedRound(RoundRecord(key, score, total, day, key))
        return if (score > p.best(key)) p.copy(bestScores = p.bestScores + (key to score)) else p
    }

    companion object {
        const val NO_DAY = -1L
        const val MAX_RECENT_ROUNDS = 20
        const val QURAN_FONT_MIN = 14
        const val QURAN_FONT_MAX = 32
        const val QURAN_FONT_DEFAULT = 22

        /** Feedback delay range and defaults, in tenths of a second (0.5 to 8 s). */
        const val DELAY_MIN = 5
        const val DELAY_MAX = 80
        const val CORRECT_DELAY_DEFAULT = 12
        const val WRONG_DELAY_DEFAULT = 22

        /** Answers kept per surah for its strength. */
        const val SURAH_WINDOW = 10

        /** Answers in a day for it to count towards the day streak. */
        const val STREAK_MIN_ANSWERS = 10

        const val REMINDER_DEFAULT_MINUTE = 20 * 60
        const val STREAK_REMINDER_DEFAULT_MINUTE = 21 * 60
        const val MINUTES_PER_DAY = 24 * 60
    }
}

internal object ProgressSerializer : Serializer<Progress> {
    // coerceInputValues: an enum value this version does not know (a downgrade) falls back to its default
    // instead of discarding the whole file.
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = false; coerceInputValues = true }

    // A fresh install follows the device language when the app has it. The data-class default stays English so that
    // an existing file without a language key (encodeDefaults = false) keeps reading as English.
    override val defaultValue: Progress
        get() = Progress(language = AppLanguage.forTag(Locale.getDefault().language) ?: AppLanguage.English)

    override suspend fun readFrom(input: InputStream): Progress =
        try {
            val root = json.parseToJsonElement(input.readBytes().decodeToString()).jsonObject
            json.decodeFromJsonElement(Progress.serializer(), migrateLegacyReciter(root))
        } catch (e: IllegalArgumentException) { // SerializationException and "not an object" alike
            throw CorruptionException("Unreadable progress file", e)
        }

    /**
     * Reads what can be read of a file [readFrom] rejected: each top-level field that decodes on its own is kept,
     * the rest fall back to their defaults.
     */
    internal fun salvage(bytes: ByteArray): Progress {
        try {
            val root = migrateLegacyReciter(json.parseToJsonElement(bytes.decodeToString()).jsonObject)
            val readable = root.filter { (k, v) ->
                try {
                    json.decodeFromJsonElement(Progress.serializer(), JsonObject(mapOf(k to v)))
                    true
                } catch (e: IllegalArgumentException) {
                    false
                }
            }
            return json.decodeFromJsonElement(Progress.serializer(), JsonObject(readable))
        } catch (e: IllegalArgumentException) {
            return Progress()
        }
    }

    /** Older files stored the reciter as an index into a list that has since changed; they store the folder now. */
    private fun migrateLegacyReciter(root: JsonObject): JsonObject {
        val index = (root["reciter"] as? JsonPrimitive)?.intOrNull ?: return root
        val folder = Reciters.legacyIndexFolders.getOrNull(index)
        return JsonObject(
            root.toMutableMap().apply {
                remove("reciter")
                if (folder != null && "reciterFolder" !in this) put("reciterFolder", JsonPrimitive(folder))
            },
        )
    }

    override suspend fun writeTo(t: Progress, output: OutputStream) {
        output.write(json.encodeToString(Progress.serializer(), t).encodeToByteArray())
    }
}

/** Opens the progress file as a DataStore. Tests pass a temp file and their own [scope]. */
internal fun createProgressStore(
    file: File,
    scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
): DataStore<Progress> = DataStoreFactory.create(
    serializer = ProgressSerializer,
    corruptionHandler = ReplaceFileCorruptionHandler { e ->
        keepCorruptCopy(file, e)
        salvageFile(file)
    },
    scope = scope,
    produceFile = { file },
)

/**
 * The handler is about to replace the unreadable file with what can be salvaged; keep the bytes for support/recovery.
 * The newest [MAX_CORRUPT_COPIES] copies are kept.
 */
private fun keepCorruptCopy(file: File, cause: CorruptionException) {
    Log.e(TAG, "The progress file is unreadable; salvaging what can be read", cause)
    try {
        file.copyTo(File(file.path + CORRUPT_INFIX + System.currentTimeMillis()), overwrite = false)
        val prefix = file.name + CORRUPT_INFIX
        file.parentFile?.listFiles { _, name -> name.startsWith(prefix) }
            ?.sortedByDescending { it.name.removePrefix(prefix).toLongOrNull() ?: 0L }
            ?.drop(MAX_CORRUPT_COPIES)
            ?.forEach { it.delete() }
    } catch (e: IOException) {
        Log.e(TAG, "Could not keep a copy of the unreadable progress file", e)
    }
}

private const val CORRUPT_INFIX = ".corrupt-"

private fun salvageFile(file: File): Progress =
    try {
        ProgressSerializer.salvage(file.readBytes())
    } catch (e: IOException) {
        Progress()
    }

class ProgressRepository(private val store: DataStore<Progress>) {

    /**
     * An unreadable store (disk error) reads as empty progress until a read succeeds, and is retried with a backoff;
     * it never blanks a value that was already delivered.
     */
    val progress: Flow<Progress> = flow {
        var delivered = false
        emitAll(
            store.data
                .onEach { delivered = true }
                .retryWhen { e, attempt ->
                    if (e !is IOException) return@retryWhen false
                    Log.e(TAG, "Could not read the progress file", e)
                    if (!delivered) {
                        delivered = true
                        emit(Progress())
                    }
                    delay(minOf(READ_RETRY_FIRST_MS shl attempt.coerceAtMost(6L).toInt(), READ_RETRY_MAX_MS))
                    true
                },
        )
    }

    suspend fun recordAnswer(style: GameStyle, surahIndex: Int, correct: Boolean) {
        store.updateData { it.withAnswer(style, surahIndex, correct, localEpochDay()) }
    }

    suspend fun recordCompletedRound(levelId: String, score: Int, total: Int) {
        store.updateData { it.withCompletedRound(RoundRecord(levelId, score, total, localEpochDay())) }
    }

    /** Keeps the higher of the stored and the new score. */
    suspend fun recordLevelScore(levelId: String, score: Int) {
        store.updateData { p ->
            if (score <= p.best(levelId)) p else p.copy(bestScores = p.bestScores + (levelId to score))
        }
    }

    suspend fun recordRunBest(mode: GameMode, levelId: String, score: Int, streak: Int) {
        store.updateData { it.withRunBest(mode, levelId, score, streak) }
    }

    /** [answered] is stored as the record's total. */
    suspend fun recordFinishedRun(mode: GameMode, levelId: String, score: Int, answered: Int) {
        store.updateData { it.withFinishedRun(RoundRecord(levelId, score, answered, localEpochDay(), mode.key)) }
    }

    suspend fun recordQuickGame(key: String, score: Int, total: Int) {
        store.updateData { it.withQuickGame(key, score, total, localEpochDay()) }
    }

    suspend fun setReciter(folder: String) {
        store.updateData { it.copy(reciterFolder = folder) }
    }

    suspend fun setAutoPlay(enabled: Boolean) {
        store.updateData { it.copy(autoPlay = enabled) }
    }

    suspend fun setLastPlayed(mode: GameMode, levelId: String) {
        store.updateData { it.copy(lastPlayed = LastPlayed(mode.key, levelId)) }
    }

    suspend fun setAutoAdvance(enabled: Boolean) {
        store.updateData { it.copy(autoAdvance = enabled) }
    }

    suspend fun setHoldOnTouch(enabled: Boolean) {
        store.updateData { it.copy(holdOnTouch = enabled) }
    }

    suspend fun setReminder(enabled: Boolean) {
        store.updateData { it.copy(reminderEnabled = enabled) }
    }

    suspend fun setReminderTime(minute: Int) {
        store.updateData { it.withReminderMinute(minute) }
    }

    suspend fun setReminderDay(day: Weekday, on: Boolean) {
        store.updateData { it.withReminderDay(day, on) }
    }

    suspend fun setStreakReminder(enabled: Boolean) {
        store.updateData { it.copy(streakReminderEnabled = enabled) }
    }

    suspend fun setStreakReminderTime(minute: Int) {
        store.updateData { it.withStreakReminderMinute(minute) }
    }

    suspend fun setCorrectDelay(tenths: Int) {
        store.updateData { it.withCorrectDelay(tenths) }
    }

    suspend fun setWrongDelay(tenths: Int) {
        store.updateData { it.withWrongDelay(tenths) }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        store.updateData { it.copy(themeMode = mode) }
    }

    suspend fun markAutoPlayNoticeShown() {
        store.updateData { it.copy(autoPlayNoticeShown = true) }
    }

    suspend fun dismissWelcome() {
        store.updateData { it.copy(welcomeDismissed = true) }
    }

    suspend fun resetSurah(index: Int) {
        store.updateData { it.withoutSurah(index) }
    }

    suspend fun saveCustomLevel(level: CustomLevel, replacing: String?) {
        store.updateData { it.withCustomLevel(level, replacing) }
    }

    suspend fun deleteCustomLevel(key: String) {
        store.updateData { it.withoutCustomLevel(key) }
    }

    suspend fun swapCustomLevels(a: String, b: String) {
        store.updateData { it.withCustomLevelsSwapped(a, b) }
    }

    suspend fun setLanguage(language: AppLanguage) {
        store.updateData { it.copy(language = language) }
    }

    suspend fun setMushafEdition(edition: MushafEdition) {
        store.updateData { it.copy(mushafEdition = edition) }
    }

    suspend fun adjustQuranFontSize(delta: Int) {
        store.updateData { it.withQuranFontSize(it.quranFontSize + delta) }
    }

    suspend fun resetStatistics() {
        store.updateData { it.afterStatisticsReset() }
    }
}

private const val TAG = "ProgressRepository"
private const val READ_RETRY_FIRST_MS = 1_000L
private const val READ_RETRY_MAX_MS = 60_000L
private const val MAX_CORRUPT_COPIES = 3
