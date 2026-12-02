package suft.android.hafiz.video

import android.content.Intent
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import java.io.File
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Test
import org.junit.runner.RunWith
import suft.android.hafiz.MainActivity
import suft.android.hafiz.appContainer
import suft.android.hafiz.audio.Reciters
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.ArabicText
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.ui.i18n.stringsFor

/**
 * Records the app for the preview videos (`tools/video`): every test method is one flow that screen-records while a
 * human-paced script drives the app through UiAutomator, so the touches and animations run in real time, and writes
 * `files/video/<flow>.json` with the marks, taps and answers the video is cut and annotated from. `tools/video/record.py`
 * seeds the fixture, runs one method with `-e language <tag>` and pulls both files.
 */
@RunWith(AndroidJUnit4::class)
class VideoFlowsTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val device = UiDevice.getInstance(instrumentation)
    private val language = AppLanguage.forTag(InstrumentationRegistry.getArguments().getString("language")!!)!!
    private val strings = stringsFor(language)
    private val container get() = instrumentation.targetContext.appContainer
    private val quran get() = checkNotNull(container.quran.value)

    // ---------------------------------------------------------------- recording

    private fun shell(command: String): String {
        val fd = instrumentation.uiAutomation.executeShellCommand(command)
        return ParcelFileDescriptor.AutoCloseInputStream(fd).use { it.readBytes().toString(Charsets.UTF_8) }
    }

    private fun record(flow: String, body: FlowLog.() -> Unit) {
        val context = instrumentation.targetContext
        context.startActivity(
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
        )
        check(device.wait(Until.hasObject(By.text(strings.statistics)), 20_000)) { "home did not appear" }
        val deadline = SystemClock.elapsedRealtime() + 20_000
        while (container.quran.value == null) {
            check(SystemClock.elapsedRealtime() < deadline) { "the Quran did not load" }
            SystemClock.sleep(100)
        }
        shell("mkdir -p /data/local/tmp/hafiz-video")
        val file = "/data/local/tmp/hafiz-video/$flow.mp4"
        shell("rm -f $file")
        val recorder = instrumentation.uiAutomation.executeShellCommand("screenrecord --bit-rate 20000000 $file")
        // screenrecord's first frame is t0 of the footage: start the clock once it is writing.
        val started = SystemClock.elapsedRealtime() + 5_000
        while (shell("ls $file 2>/dev/null").isBlank() && SystemClock.elapsedRealtime() < started) SystemClock.sleep(50)
        val log = FlowLog(flow, SystemClock.elapsedRealtime())
        SystemClock.sleep(800)
        log.body()
        SystemClock.sleep(800)
        shell("pkill -INT screenrecord")
        val stopped = SystemClock.elapsedRealtime() + 5_000
        while (shell("pidof screenrecord").isNotBlank() && SystemClock.elapsedRealtime() < stopped) SystemClock.sleep(200)
        recorder.close()
        val out = File(context.filesDir, "video/$flow.json")
        out.parentFile!!.mkdirs()
        out.writeText(log.toJson().toString())
    }

    /** What happened in one flow; every time is in seconds since the recording started. */
    private inner class FlowLog(private val flow: String, private val t0: Long) {
        private val marks = JSONObject()
        private val taps = JSONArray()
        private val answers = JSONArray()
        private var recitation: JSONObject? = null

        private fun now() = Math.round((SystemClock.elapsedRealtime() - t0) / 1000.0 * 1000) / 1000.0

        private fun ratio(value: Double) = Math.round(value * 1000) / 1000.0

        fun toJson() = JSONObject()
            .put("flow", flow)
            .put("width", device.displayWidth)
            .put("height", device.displayHeight)
            .put("marks", marks)
            .put("taps", taps)
            .put("answers", answers)
            .also { json -> recitation?.let { json.put("recitation", it) } }

        fun mark(name: String) {
            marks.put(name, now())
        }

        fun pause(millis: Long) = SystemClock.sleep(millis)

        /** Polls for a node showing [label] as its text or content description. */
        fun find(label: String): UiObject2 {
            val deadline = SystemClock.elapsedRealtime() + 15_000
            do {
                device.findObject(By.text(label))?.let { return it }
                device.findObject(By.desc(label))?.let { return it }
                device.findObject(By.textContains(label))?.let { return it }
                SystemClock.sleep(150)
            } while (SystemClock.elapsedRealtime() < deadline)
            error("not found: $label")
        }

        private fun findRes(id: String): UiObject2 =
            device.wait(Until.findObject(By.res(id)), 15_000) ?: error("not found: $id")

        fun tap(obj: UiObject2) {
            val bounds = obj.visibleBounds
            taps.put(
                JSONObject()
                    .put("t", now())
                    .put("x", ratio(bounds.centerX().toDouble() / device.displayWidth))
                    .put("y", ratio(bounds.centerY().toDouble() / device.displayHeight)),
            )
            device.click(bounds.centerX(), bounds.centerY())
        }

        fun tapRes(id: String) = tap(findRes(id))

        fun swipeUp() {
            val w = device.displayWidth
            val h = device.displayHeight
            device.swipe(w / 2, (h * 0.78).toInt(), w / 2, (h * 0.38).toInt(), 140)
        }

        fun awaitQuestion() {
            check(device.wait(Until.hasObject(By.res("quiz.option.0")), 20_000)) { "no question appeared" }
            pause(600)
        }

        private fun texts(obj: UiObject2): List<String> =
            listOfNotNull(obj.text) + obj.children.flatMap { texts(it) }

        /** The prompt's ayahs, split the way `formatPrompt` in QuizScreen joins them. */
        private fun promptAyahs(style: GameStyle): List<String> {
            val prompt = findRes("quiz.prompt")
            val arabic = Regex("(?s).*[\\u0621-\\u064A].*")
            val text = texts(prompt).filter { arabic.matches(it) }.maxByOrNull { it.length }
                ?: error("the prompt has no Arabic text")
            return when (style) {
                GameStyle.GuessSurah, GameStyle.AyahPosition ->
                    text.split("۝").map(String::trim).filter(String::isNotEmpty)
                GameStyle.NextAyah ->
                    text.split(Regex("\\s*﴿[٠-٩]+﴾\\s*")).map(String::trim).filter(String::isNotEmpty)
            }
        }

        private fun key(text: String) = ArabicText.equalityKey(ArabicText.withoutSajdahSign(text))

        /** The global index of the prompt's first ayah. */
        private fun locate(parts: List<String>): Int {
            val keys = parts.map(::key)
            val q = quran
            for (i in 0..q.ayahCount - keys.size) {
                if (keys.indices.all { k -> key(q.text(i + k)) == keys[k] }) return i
            }
            error("prompt not found in the Quran")
        }

        private fun optionShowing(expected: String): Int {
            val want = key(expected)
            for (j in 0..3) {
                val option = device.findObject(By.res("quiz.option.$j")) ?: continue
                if (texts(option).any { key(it) == want }) return j
            }
            error("no option shows: $expected")
        }

        /** Taps the right option, computed from the domain as `QuestionGenerator` builds it. */
        fun answerCorrectly(style: GameStyle) {
            val parts = promptAyahs(style)
            val i = locate(parts)
            val j = when (style) {
                GameStyle.GuessSurah -> optionShowing(quran.surahOf(i).displayName(language))
                GameStyle.NextAyah -> optionShowing(quran.text(i + parts.size))
                GameStyle.AyahPosition -> {
                    val layout = checkNotNull(container.mushafLayouts.value)
                        .getValue(checkNotNull(container.progressState.value).mushafEdition)
                    layout.side(i).ordinal
                }
            }
            mark("answer")
            // A tap that lands while the question is still settling can be dropped: tap again, logging only the last.
            var at = 0.0
            var ok = false
            for (attempt in 0 until 3) {
                if (attempt > 0) taps.remove(taps.length() - 1)
                tapRes("quiz.option.$j")
                at = now()
                ok = device.wait(Until.hasObject(By.desc(strings.correctAnswer)), 1_500)
                if (ok || device.hasObject(By.desc(strings.wrongAnswer))) break
            }
            check(ok) {
                "answer was not correct: option $j for ayah $i of ${parts.size} shown, wrong marker " +
                    "${device.hasObject(By.desc(strings.wrongAnswer))}"
            }
            answers.put(JSONObject().put("t", at).put("correct", true))
        }

        fun logRecitation() {
            val i = locate(promptAyahs(GameStyle.GuessSurah))
            val reciter = Reciters.byFolder(container.progressState.value?.reciterFolder)
            recitation = JSONObject()
                .put("surah", quran.surahOf(i).number)
                .put("ayah", quran.ayahNumberInSurah(i))
                .put("folder", reciter.folder)
                .put("nameLatin", reciter.latinName)
        }

        /** Play, then the Regular mode and one style, then the first level; `pace` pauses between the taps. */
        fun openRegular(style: GameStyle, pace: Long) {
            tap(find(strings.play)); pause(pace)
            tap(find(strings.gameModeTitle(GameMode.Regular))); pause(pace)
            tap(find(strings.styleTitle(style))); pause(pace)
            tapRes("level.0")
        }
    }

    // ---------------------------------------------------------------- flows

    @Test
    fun home() = record("home") {
        mark("home")
        pause(3_200)
    }

    @Test
    fun guess() = record("guess") {
        mark("menu"); pause(1_200)
        openRegular(GameStyle.GuessSurah, 1_100)
        awaitQuestion(); mark("question"); pause(3_000)
        logRecitation()
        mark("listen"); tap(find(strings.listen)); pause(6_500)
        answerCorrectly(GameStyle.GuessSurah); pause(2_500)
    }

    @Test
    fun nextAyah() = record("nextAyah") {
        openRegular(GameStyle.NextAyah, 700)
        awaitQuestion(); mark("question"); pause(2_800)
        answerCorrectly(GameStyle.NextAyah); pause(2_500)
    }

    @Test
    fun position() = record("position") {
        openRegular(GameStyle.AyahPosition, 700)
        awaitQuestion(); mark("question"); pause(2_800)
        answerCorrectly(GameStyle.AyahPosition); pause(2_500)
    }

    @Test
    fun modes() = record("modes") {
        tap(find(strings.play))
        find(strings.surahOrderTitle)
        mark("modes"); pause(1_500); swipeUp(); pause(1_500); swipeUp(); pause(1_800)
    }

    @Test
    fun mutashabihat() = record("mutashabihat") {
        tap(find(strings.play)); pause(700)
        tap(find(strings.gameModeTitle(GameMode.Mutashabihat))); pause(700)
        tap(find(strings.styleTitle(GameStyle.GuessSurah)))
        awaitQuestion(); mark("question"); pause(2_800)
        answerCorrectly(GameStyle.GuessSurah); pause(2_500)
    }

    @Test
    fun stats() = record("stats") {
        tap(find(strings.statistics)); pause(900)
        tap(find(strings.tabSurahs))
        mark("stats"); pause(1_800); swipeUp(); pause(1_800)
    }
}
