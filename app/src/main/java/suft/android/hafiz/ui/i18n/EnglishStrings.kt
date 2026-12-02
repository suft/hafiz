package suft.android.hafiz.ui.i18n

import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.LevelSection
import suft.android.hafiz.domain.MushafEdition
import suft.android.hafiz.domain.ThemeMode
import suft.android.hafiz.domain.Weekday

object EnglishStrings : Strings {
    override val language = AppLanguage.English

    override fun percent(value: Int) = "${number(value)}%"

    override val appName = "Hafiz"
    override val back = "Back"
    override val loadingQuran = "Loading the Quran…"
    override val loadFailed = "Hafiz could not load its data. Please reinstall the app."
    override val tagline = "Test your memorization of the Holy Quran"
    override fun styleTitle(style: GameStyle) = when (style) {
        GameStyle.GuessSurah -> "Guess the Surah"
        GameStyle.NextAyah -> "Next Ayah"
        GameStyle.AyahPosition -> "Where's the Ayah?"
    }

    override fun styleSubtitle(style: GameStyle) = when (style) {
        GameStyle.GuessSurah -> "Read the ayah and pick its surah"
        GameStyle.NextAyah -> "Pick the ayah that comes next"
        GameStyle.AyahPosition -> "Read the ayah and pick the Madinah mushaf page it starts on: right or left"
    }

    override fun gameModeTitle(mode: GameMode) = when (mode) {
        GameMode.Regular -> "Regular"
        GameMode.Survival -> "Survival"
        GameMode.Mutashabihat -> "Mutashabihat"
    }

    override fun gameModeSubtitle(mode: GameMode) = when (mode) {
        GameMode.Regular -> "Fixed-length rounds; master every level"
        GameMode.Survival -> "Endless questions; one mistake ends the game"
        GameMode.Mutashabihat -> "Questions from the whole Quran with similar-ayah traps (mutashabihat); three mistakes end the game"
    }

    override val chooseStyle = "Choose a question style"
    override val best = "best"
    override fun questionNumber(n: Int) = "Question ${number(n)}"
    override fun livesLeft(n: Int) = "Lives left: ${number(n)}"
    override val gameOver = "Game over"
    override fun survivalResult(score: Int) = "Correct in a row: ${number(score)}"
    override fun livesResult(score: Int, answered: Int) = "${number(score)} correct out of ${questionsCount(answered)}"
    override fun longestStreak(n: Int) = "Longest streak: ${number(n)}"
    override fun bestScore(n: Int) = "Best score: ${number(n)}"
    override fun gamesPlayed(n: Int) = "Games played: ${number(n)}"
    override fun averageScore(n: Int) = "Average score: ${number(n)}"
    override val noGamesYet = "No games yet"
    override fun shareRunText(score: Int, levelName: String, modeTitle: String, styleTitle: String) =
        "I scored ${number(score)} in $modeTitle mode on the level “$levelName” in the Quran quiz “$appName – $styleTitle”"

    override val mastered = "mastered"
    override val statistics = "Statistics"
    override val statisticsHint = "See which surahs need more review"
    override val play = "Play"
    override val playHint = "Pick a game mode, then a question style and a level"
    override val gameModes = "Game modes"
    override val howToPlay = "How to play"
    override val howToPlayHint = "Learn the question styles, game modes, levels and settings"
    override val guideStylesHeading = "Question styles"
    override val guideLevelsHeading = "Levels and mastery"
    override val guideLevels =
        "Each question style has levels covering different parts of the Quran, from the short surahs to the whole Quran. " +
            "Regular keeps your best round on each level and Survival your best game on each level. " +
            "You can also build custom levels from the surahs or juz' you choose (above the level list). " +
            "Mutashabihat has no levels: its questions come from the whole Quran."
    override fun guideMastery(styleTitle: String, questions: Int, mastery: Int) =
        "$styleTitle: a Regular round has ${questionsCount(questions)}; a score of ${number(mastery)} or more masters the level."
    override val guideStatsHeading = "Statistics and review"
    override val guideStats =
        "Statistics shows your accuracy and the surahs that need review. Start a review round for one surah from Statistics, or with “Review weak surahs”. " +
            "A day counts towards your streak after ${number(10)} answers; one missed day is forgiven."
    override val guideSettings
        get() = "The gear at the top of the main menu changes the app language and the mushaf used by " +
            "${styleTitle(GameStyle.AyahPosition)}: the ${mushafEditionName(MushafEdition.V1)}, the default, or the " +
            "${mushafEditionName(MushafEdition.V2)}. Some ayahs start in a different place in each print; " +
            "scores are shared by both." +
            " It also sets the size of the Quran text in questions and answers." +
            " There you also choose the theme and the reciter, whether recitations play and answers advance by themselves, and how long an answer stays on screen before the next question." +
            " It can also remind you at a time and on days you choose, and tell you when today's questions for your streak are still missing."
    override val guideRevelationSource = "Answers follow the Madinah Mushaf, as on quran.com. Scholars differ on a few surahs."
    override fun statisticsSummary(percent: Int, total: Int) =
        "Accuracy ${percent(percent)} across ${questionsCount(total)}"

    override val languageLabel = "Language"
    override val settings = "Settings"
    override val mushafEditionLabel get() = "Mushaf for “${styleTitle(GameStyle.AyahPosition)}”"

    override fun mushafEditionName(edition: MushafEdition) = when (edition) {
        MushafEdition.V1 -> "${number(edition.hijriYear)}H print (v1)"
        MushafEdition.V2 -> "${number(edition.hijriYear)}H print (v2)"
    }
    override val quranFontSizeLabel = "Quran text size"
    override val decreaseFontSize = "Smaller text"
    override val increaseFontSize = "Larger text"
    override val credits = "Credits"
    override val creditsQuranText = "Quran text"
    override val creditsRecitations = "Recitations"
    override val creditsMutashabihat = "Mutashabihat"
    override val creditsMushafLayout = "Ayah positions in the mushaf"
    override val creditsTanzil = "Tanzil Project"
    override val creditsAswaatulQurraa = "Aswaatul Qurraa"
    override val creditsDeveloper = "Developer"
    override val developerName = "Sufien Tout"
    override val creditsInspiredBy = "Inspired by"
    override val privacyPolicy = "Privacy policy"
    override val creditsSourcesHeading = "Sources"
    override val creditsPeopleHeading = "People"
    override val creditsLicencesHeading = "Licences and privacy"
    override val creditsTanzilLicence = "CC BY 3.0, used unmodified (answer options hide the sajdah sign ۩)"
    override val creditsMushafEditions get() = "${number(MushafEdition.V1.hijriYear)}H and ${number(MushafEdition.V2.hijriYear)}H prints"
    override val creditsIcons = "Icons"
    override val creditsMitLicence = "MIT licence"
    override val opensInBrowser = "Opens in your browser"
    override val creditsFonts = "Fonts"
    override val creditsOflLicence = "SIL Open Font License 1.1"
    override val creditsSourceCode = "Source code"
    override val noBrowser = "No app on this device can open links"
    override val versionCopied = "Version copied"
    override val copyVersion = "Copy version"
    override fun versionLabel(version: String) = "Version $version"
    override fun totalPoints(points: Int) = "Total points: ${number(points)}"
    override fun masteredCount(mastered: Int, total: Int) = "${number(mastered)} of ${number(total)} mastered"
    override val start = "Start"
    override fun questionProgress(current: Int, total: Int) = "Question ${number(current)} of ${number(total)}"
    override val next = "Next"
    override fun points(score: Int) = "Points: ${number(score)}"
    override val whichSurah = "Which surah is this ayah from?"
    override val whatIsNextAyah = "What is the next ayah?"
    override val whereIsAyah = "Where does this ayah start in the mushaf?"
    override fun optionMarker(index: Int) = listOf("A", "B", "C", "D")[index]
    override val pause = "Pause"
    override val listen = "Listen"
    override val chooseReciter = "Choose reciter"
    override val autoPlay = "Auto"
    override val correctAnswer = "Correct answer"
    override val wrongAnswer = "Wrong answer"
    override val resultTitle = "Result"
    override val perfectScore = "Masha'Allah! A perfect score"
    override val levelMastered = "Well done! You have mastered this level"
    override val keepReviewing = "Good, keep reviewing to master it"
    override val needsReview = "This level needs more review"
    override val surahReviewMastered = "Good round!"
    override val surahNeedsReview = "This surah needs more review"
    override fun newRecord(previous: Int) = "New record! (previous: ${number(previous)})"
    override val shareResult = "Share result"
    override val retry = "Retry"
    override val mainMenu = "Main menu"
    override fun shareScoreText(score: Int, total: Int, levelName: String, styleTitle: String) =
        "I scored ${number(score)} out of ${number(total)} on the level “$levelName” in the Quran quiz “$appName – $styleTitle”"

    override val playbackFailed = "Couldn't load the recitation. Check your internet connection."
    override val playbackFailedAutoPlayOff =
        "Couldn't load the recitation, so auto-play was turned off. Check your internet connection."
    override val clearStatistics = "Clear statistics"
    override val clearStatisticsQuestion = "Clear statistics?"
    override val clearStatisticsBody =
        "This deletes the answer history for every surah, the accuracy per question style, day streaks and correct-answer runs, " +
            "the round history, and the games played, averages and longest streaks of Survival and Mutashabihat. " +
            "Your best score on each level is kept."
    override val clear = "Clear"
    override val cancel = "Cancel"
    override val statisticsEmpty = "Answer some questions to see the surahs that need review here."
    override val noMistakes = "No mistakes so far."
    override fun nothingToReview(percent: Int) = "Nothing to review: every surah you practised is at ${percent(percent)} or better."
    override val surahsToReview = "Surahs that need review"
    override val accuracy = "Accuracy"
    override fun correctAnswers(n: Int) = "Correct answers: ${number(n)}"
    override fun wrongAnswers(n: Int) = "Wrong answers: ${number(n)}"
    override fun rankedSurah(rank: Int, name: String) = "${number(rank)}. Surah $name"
    override fun surahCounts(correct: Int, wrong: Int) = "${number(correct)} correct · ${number(wrong)} wrong"
    override val tabOverview = "Overview"
    override val tabSurahs = "Surahs"
    override val tabActivity = "Activity"
    override val noAnswersYet = "No answers yet"
    override val styleAccuracySinceUpdate = "Per-style accuracy counts answers given since this update; older answers are only in the overall accuracy."
    override val surahMap = "Surah map"
    override fun surahsPractised(n: Int, total: Int) = "${number(n)} of ${number(total)} surahs practised"
    override val tierNotPractised = "Not practised"
    override val tierWeak = "Needs review"
    override val tierFair = "Good"
    override val tierStrong = "Strong"
    override val strongestSurahs = "Strongest surahs"
    override val practice = "Practise"
    override val notPractisedYet = "Not practised yet"
    override val currentStreak = "Current day streak"
    override val bestStreak = "Best day streak"
    override val questionsToday = "Questions today"
    override val roundsCompleted = "Rounds completed"
    override val currentRun = "Correct in a row"
    override val bestRun = "Best correct run"
    override val scoreTrend = "Score trend"
    override val recentRounds = "Finished rounds"
    override val noRoundsYet = "Finish a round to see your history here."
    override fun daysAgo(days: Int) = when (days) {
        0 -> "Today"
        1 -> "Yesterday"
        else -> "${number(days)} days ago"
    }
    override fun questionsCount(n: Int) = if (n == 1) "${number(n)} question" else "${number(n)} questions"
    override fun surahCell(name: String, tier: String, percent: Int?) =
        "Surah $name, $tier" + (percent?.let { ", ${percent(it)}" } ?: "")
    override fun scoreTrendDescription(first: Int, last: Int) =
        "Score trend: from ${percent(first)} in the oldest round to ${percent(last)} in the latest"
    override val notMastered = "not mastered"
    override val levelsList = "Levels"
    override val revelationTitle = "Makki or Madani"
    override val revelationSubtitle = "Five surahs: say whether each was revealed in Makkah or Madinah"
    override val revelationQuestion = "Where was this surah revealed?"
    override fun revelationSurah(name: String) = "Surah $name"
    override val makki = "Makki"
    override val madani = "Madani"
    override val quickGameGood = "Well done! Keep going for a perfect score"
    override val revelationNeedsReview = "Review where the surahs were revealed and try again"
    override val surahOrderTitle = "Surah order"
    override val surahOrderSubtitle = "Five rounds: put four surahs in mushaf order"
    override val surahOrderQuestion = "Tap the surahs in mushaf order"
    override fun surahOrderAnswer(order: String) = "Mushaf order: $order"
    override fun surahOrderSlot(position: Int) = "Position ${number(position)}"
    override val surahOrderNeedsReview = "Review the order of the surahs and try again"

    override val close = "Close"
    override fun correctAnswerIs(answer: String) = "Correct answer: $answer"
    override val nextLevel = "Next level"
    override val autoPlayNotice = "Recitation plays automatically"
    override val turnOff = "Turn off"
    override val autoPlayDescription = "Play the recitation automatically"
    override val autoAdvanceLabel = "Advance automatically"
    override val autoAdvanceNote = "Off: the answer stays on screen until you tap Next"
    override val holdOnTouchLabel = "Hold the answer on touch"
    override val holdOnTouchNote = "Touching the options after an answer keeps it on screen until you tap Next"
    override val correctDelayLabel = "Wait after a correct answer"
    override val wrongDelayLabel = "Wait after a wrong answer"
    override fun seconds(tenths: Int) = "${number(tenths / 10)}.${number(tenths % 10)}\u00A0s"
    override val settingsAppSection = "App"
    override val settingsQuranTextSection = "Quran text"
    override val settingsQuizSection = "Quiz"
    override val themeLabel = "Theme"
    override val reciterLabel = "Reciter"
    override fun themeName(mode: ThemeMode) = when (mode) {
        ThemeMode.System -> "System default"
        ThemeMode.Light -> "Light"
        ThemeMode.Dark -> "Dark"
    }
    override fun pageInEdition(page: Int, edition: String) = "Page ${number(page)} · $edition"
    override val leaveRoundTitle = "Leave this round?"
    override val leaveRoundBody = "Your answers so far are kept."
    override val leave = "Leave"
    override val keepPlaying = "Keep playing"
    override val continueLabel = "Continue"
    override val upNext = "Up next"
    override val levelsMastered = "levels mastered"
    override fun masteryRule(mastery: Int, questions: Int) = "Master a level: ${number(mastery)} of ${number(questions)} correct"
    override val quickGame = "Quick game"
    override val welcomeTitle = "New here?"
    override val welcomeBody = "See how the question styles and game modes work before your first round."
    override fun mushafEditionNote(edition: MushafEdition) = "Pages of the ${number(edition.hijriYear)} H Madinah print"
    override val unavailableTapToRetry = "Couldn't be loaded. Tap to try again."
    override fun styleNotOffered(style: String) = "$style is not offered in this mode: with only two answers it has no look-alikes."
    override fun surahNumbers(first: Int, last: Int) =
        if (first == last) "Surah ${number(first)}" else "Surahs ${number(first)}–${number(last)}"
    override val reviewWeakSurahs = "Review weak surahs"
    override val tierFew = "Few answers"
    override val guessingLevel = "Guessing"
    override fun streakAtRisk(remaining: Int) = "${questionsCount(remaining)} to go today to keep your streak"
    override fun answersSoFar(n: Int) = "${questionsCount(n)} answered so far"
    override val resetSurah = "Reset this surah"
    override fun resetSurahQuestion(name: String) = "Reset Surah $name?"
    override val resetSurahBody = "This clears this surah's answers. Your other statistics are kept."
    override val reset = "Reset"
    override val practiseNextWeak = "Practise next weak surah"
    override val customLevels = "Custom levels"
    override val customLevelsHint = "Choose the surahs or juz' you want to practise."
    override val newCustomLevel = "New custom level"
    override val editCustomLevel = "Edit custom level"
    override val customLevelName = "Name (optional)"
    override val juzTab = "Juz'"
    override val save = "Save"
    override val edit = "Edit"
    override val delete = "Delete"
    override fun levelSection(section: LevelSection) = when (section) {
        LevelSection.Short -> "Short surahs"
        LevelSection.Middle -> "Middle surahs"
        LevelSection.Long -> "Long surahs"
        LevelSection.Whole -> "Whole Quran"
    }
    override fun showMastered(count: Int) = "Show mastered (${number(count)})"
    override val hideMastered = "Hide mastered"
    override val done = "Done"
    override val moveUp = "Move up"
    override val moveDown = "Move down"
    override val customLevelExists = "A custom level with this selection already exists."
    override fun customLevelOneSurah(styleTitle: String) = "Inside one surah: not offered in $styleTitle."
    override fun deleteCustomLevelQuestion(name: String) = "Delete “$name”?"
    override val deleteCustomLevelBody = "Its best scores are deleted too. Rounds already played stay in your history."
    override val settingsRemindersSection = "Reminders"
    override val reminderLabel = "Daily reminder"
    override val reminderTimeLabel = "Time"
    override val reminderDaysLabel = "Reminder days"
    override val streakReminderLabel = "Streak reminder"
    override val streakReminderNote = "Only when today's questions are still missing"
    override val notificationsBlocked = "Notifications are off for Hafiz in system settings."
    override val openNotificationSettings = "Open settings"
    override val reminderTitle = "Time to revise"
    override val reminderBody = "A few questions keep your memorisation fresh."
    override val streakReminderTitle = "Keep your streak"
    override val amMarker = "AM"
    override val pmMarker = "PM"
    override fun weekdayShort(day: Weekday) = when (day) {
        Weekday.Monday -> "Mo"
        Weekday.Tuesday -> "Tu"
        Weekday.Wednesday -> "We"
        Weekday.Thursday -> "Th"
        Weekday.Friday -> "Fr"
        Weekday.Saturday -> "Sa"
        Weekday.Sunday -> "Su"
    }
    override fun weekdayName(day: Weekday) = when (day) {
        Weekday.Monday -> "Monday"
        Weekday.Tuesday -> "Tuesday"
        Weekday.Wednesday -> "Wednesday"
        Weekday.Thursday -> "Thursday"
        Weekday.Friday -> "Friday"
        Weekday.Saturday -> "Saturday"
        Weekday.Sunday -> "Sunday"
    }
}
