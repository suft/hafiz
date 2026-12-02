package suft.android.hafiz.ui.i18n

import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.LevelSection
import suft.android.hafiz.domain.MushafEdition
import suft.android.hafiz.domain.ThemeMode
import suft.android.hafiz.domain.Weekday

object GermanStrings : Strings {
    override val language = AppLanguage.German

    override fun percent(value: Int) = "${number(value)}\u00A0%"

    override val appName = "Hafiz"
    override val back = "Zurück"
    override val loadingQuran = "Koran wird geladen …"
    override val loadFailed = "Hafiz konnte seine Daten nicht laden. Bitte installiere die App neu."
    override val tagline = "Teste, wie gut du den Heiligen Koran auswendig kannst"
    override fun styleTitle(style: GameStyle) = when (style) {
        GameStyle.GuessSurah -> "Errate die Sure"
        GameStyle.NextAyah -> "Nächster Vers"
        GameStyle.AyahPosition -> "Wo steht der Vers?"
    }

    override fun styleSubtitle(style: GameStyle) = when (style) {
        GameStyle.GuessSurah -> "Lies den Vers und wähle seine Sure"
        GameStyle.NextAyah -> "Wähle den Vers, der als Nächstes kommt"
        GameStyle.AyahPosition -> "Lies den Vers und wähle die Seite im Medina-Mushaf, auf der er beginnt: rechts oder links"
    }

    override fun gameModeTitle(mode: GameMode) = when (mode) {
        GameMode.Regular -> "Normal"
        GameMode.Survival -> "Überleben"
        GameMode.Mutashabihat -> "Mutashabihat"
    }

    override fun gameModeSubtitle(mode: GameMode) = when (mode) {
        GameMode.Regular -> "Runden fester Länge; meistere jede Stufe"
        GameMode.Survival -> "Endlose Fragen; ein Fehler beendet das Spiel"
        GameMode.Mutashabihat ->
            "Fragen aus dem ganzen Koran mit ähnlichen Versen als Fallen (Mutashabihat); drei Fehler beenden das Spiel"
    }

    override val chooseStyle = "Wähle eine Fragenart"
    override val best = "Bestwert"
    override fun questionNumber(n: Int) = "Frage ${number(n)}"
    override fun livesLeft(n: Int) = "Verbleibende Leben: ${number(n)}"
    override val gameOver = "Spiel vorbei"
    override fun survivalResult(score: Int) = "Richtig in Folge: ${number(score)}"
    override fun livesResult(score: Int, answered: Int) = "${number(score)} richtig von ${questionsCount(answered)}"
    override fun longestStreak(n: Int) = "Längste Serie: ${number(n)}"
    override fun bestScore(n: Int) = "Bestes Ergebnis: ${number(n)}"
    override fun gamesPlayed(n: Int) = "Gespielte Spiele: ${number(n)}"
    override fun averageScore(n: Int) = "Durchschnittliches Ergebnis: ${number(n)}"
    override val noGamesYet = "Noch keine Spiele"
    override fun shareRunText(score: Int, levelName: String, modeTitle: String, styleTitle: String) =
        "Ich habe ${number(score)} Punkte im Modus „$modeTitle“ auf der Stufe „$levelName“ " +
            "im Koran-Quiz „$appName – $styleTitle“ erreicht"

    override val mastered = "gemeistert"
    override val statistics = "Statistik"
    override val statisticsHint = "Sieh, welche Suren mehr Wiederholung brauchen"
    override val play = "Spielen"
    override val playHint = "Wähle einen Spielmodus, dann eine Fragenart und eine Stufe"
    override val gameModes = "Spielmodi"
    override val howToPlay = "Anleitung"
    override val howToPlayHint = "Lerne Fragenarten, Spielmodi, Stufen und Einstellungen kennen"
    override val guideStylesHeading = "Fragenarten"
    override val guideLevelsHeading = "Stufen und Meisterschaft"
    override val guideLevels =
        "Jede Fragenart hat Stufen, die verschiedene Teile des Korans abdecken, von den kurzen Suren bis zum ganzen Koran. " +
            "Normal speichert deine beste Runde je Stufe, Überleben dein bestes Spiel je Stufe. " +
            "Du kannst auch eigene Stufen aus Suren oder Juz' deiner Wahl anlegen (über der Stufenliste). " +
            "Mutashabihat hat keine Stufen: Die Fragen stammen aus dem ganzen Koran."
    override fun guideMastery(styleTitle: String, questions: Int, mastery: Int) =
        "$styleTitle: Eine normale Runde hat ${questionsCount(questions)}; ab ${number(mastery)} Punkten ist die Stufe gemeistert."
    override val guideStatsHeading = "Statistik und Wiederholung"
    override val guideStats =
        "Die Statistik zeigt deine Trefferquote und die Suren, die Wiederholung brauchen. Eine Wiederholungsrunde für eine einzelne Sure startest du in der Statistik, oder mit „Schwächste Suren wiederholen“. " +
            "Ein Tag zählt für deine Serie nach ${number(10)} Antworten; ein verpasster Tag wird verziehen."
    override val guideSettings
        get() = "Das Zahnrad oben im Hauptmenü ändert die Sprache der App und den Mushaf für " +
            "${styleTitle(GameStyle.AyahPosition)}: ${mushafEditionName(MushafEdition.V1)} (Standard) oder " +
            "${mushafEditionName(MushafEdition.V2)}. Manche Verse beginnen in jedem Druck an einer anderen Stelle; " +
            "die Ergebnisse gelten für beide." +
            " Dort stellst du auch die Schriftgröße des Korantexts in Fragen und Antworten ein." +
            " Dort wählst du auch das Design und den Rezitator, legst fest, ob Rezitationen von selbst abspielen und es nach einer Antwort automatisch weitergeht, und wie lange die Antwort davor sichtbar bleibt." +
            " Dort kannst du dich auch zu einer gewählten Uhrzeit an gewählten Tagen erinnern lassen und daran, wenn dir heute noch Fragen für deine Serie fehlen."
    override val guideRevelationSource =
        "Die Antworten folgen dem Medina-Mushaf, wie auf quran.com. Bei einigen Suren sind sich die Gelehrten uneinig."
    override fun statisticsSummary(percent: Int, total: Int) =
        "Trefferquote ${percent(percent)} bei ${questionsCount(total)}"

    override val languageLabel = "Sprache"
    override val settings = "Einstellungen"
    override val mushafEditionLabel get() = "Mushaf für „${styleTitle(GameStyle.AyahPosition)}“"

    override fun mushafEditionName(edition: MushafEdition) = when (edition) {
        MushafEdition.V1 -> "Druck von ${number(edition.hijriYear)} n. H. (v1)"
        MushafEdition.V2 -> "Druck von ${number(edition.hijriYear)} n. H. (v2)"
    }
    override val quranFontSizeLabel = "Schriftgröße des Korantexts"
    override val decreaseFontSize = "Schrift verkleinern"
    override val increaseFontSize = "Schrift vergrößern"
    override val credits = "Danksagung"
    override val creditsQuranText = "Koran-Text"
    override val creditsRecitations = "Rezitationen"
    override val creditsMutashabihat = "Mutashabihat"
    override val creditsMushafLayout = "Versposition im Mushaf"
    override val creditsTanzil = "Tanzil Project"
    override val creditsAswaatulQurraa = "Aswaatul Qurraa"
    override val creditsDeveloper = "Entwickler"
    override val developerName = "Sufien Tout"
    override val creditsInspiredBy = "Inspiriert von"
    override val privacyPolicy = "Datenschutzerklärung"
    override val creditsSourcesHeading = "Quellen"
    override val creditsPeopleHeading = "Personen"
    override val creditsLicencesHeading = "Lizenzen und Datenschutz"
    override val creditsTanzilLicence = "CC BY 3.0, unverändert verwendet (Antwortoptionen blenden das Sajda-Zeichen ۩ aus)"
    override val creditsMushafEditions
        get() = "Drucke von ${number(MushafEdition.V1.hijriYear)} und ${number(MushafEdition.V2.hijriYear)} n. H."
    override val creditsIcons = "Symbole"
    override val creditsMitLicence = "MIT-Lizenz"
    override val opensInBrowser = "Öffnet sich im Browser"
    override val creditsFonts = "Schriftarten"
    override val creditsOflLicence = "SIL Open Font License 1.1"
    override val creditsSourceCode = "Quellcode"
    override val noBrowser = "Auf diesem Gerät kann keine App Links öffnen"
    override val versionCopied = "Version kopiert"
    override val copyVersion = "Version kopieren"
    override fun versionLabel(version: String) = "Version $version"
    override fun totalPoints(points: Int) = "Punkte gesamt: ${number(points)}"
    override fun masteredCount(mastered: Int, total: Int) = "${number(mastered)} von ${number(total)} gemeistert"
    override val start = "Start"
    override fun questionProgress(current: Int, total: Int) = "Frage ${number(current)} von ${number(total)}"
    override val next = "Weiter"
    override fun points(score: Int) = "Punkte: ${number(score)}"
    override val whichSurah = "Aus welcher Sure stammt dieser Vers?"
    override val whatIsNextAyah = "Welcher Vers kommt als Nächster?"
    override val whereIsAyah = "Wo beginnt dieser Vers im Mushaf?"
    override fun optionMarker(index: Int) = listOf("A", "B", "C", "D")[index]
    override val pause = "Pause"
    override val listen = "Anhören"
    override val chooseReciter = "Rezitator wählen"
    override val autoPlay = "Auto"
    override val correctAnswer = "Richtige Antwort"
    override val wrongAnswer = "Falsche Antwort"
    override val resultTitle = "Ergebnis"
    override val perfectScore = "Masha'Allah! Volle Punktzahl"
    override val levelMastered = "Gut gemacht! Du hast diese Stufe gemeistert"
    override val keepReviewing = "Gut, wiederhole weiter, um sie zu meistern"
    override val needsReview = "Diese Stufe braucht mehr Wiederholung"
    override val surahReviewMastered = "Gute Runde!"
    override val surahNeedsReview = "Diese Sure braucht mehr Wiederholung"
    override fun newRecord(previous: Int) = "Neuer Rekord! (bisher: ${number(previous)})"
    override val shareResult = "Ergebnis teilen"
    override val retry = "Nochmal"
    override val mainMenu = "Hauptmenü"
    override fun shareScoreText(score: Int, total: Int, levelName: String, styleTitle: String) =
        "Ich habe ${number(score)} von ${number(total)} auf der Stufe „$levelName“ im Koran-Quiz „$appName – $styleTitle“ erreicht"

    override val playbackFailed = "Die Rezitation konnte nicht geladen werden. Prüfe deine Internetverbindung."
    override val playbackFailedAutoPlayOff =
        "Die Rezitation konnte nicht geladen werden, daher wurde die automatische Wiedergabe ausgeschaltet. " +
            "Prüfe deine Internetverbindung."
    override val clearStatistics = "Statistik löschen"
    override val clearStatisticsQuestion = "Statistik löschen?"
    override val clearStatisticsBody =
        "Dies löscht den Antwortverlauf jeder Sure, die Trefferquote je Fragenart, Tagesserien und Serien richtiger Antworten, " +
            "den Rundenverlauf sowie gespielte Spiele, Durchschnitte und längste Serien von Überleben und Mutashabihat. " +
            "Dein bestes Ergebnis je Stufe bleibt erhalten."
    override val clear = "Löschen"
    override val cancel = "Abbrechen"
    override val statisticsEmpty = "Beantworte einige Fragen, um hier die Suren zu sehen, die Wiederholung brauchen."
    override val noMistakes = "Bisher keine Fehler."
    override fun nothingToReview(percent: Int) = "Nichts zu wiederholen: Jede geübte Sure liegt bei ${percent(percent)} oder mehr."
    override val surahsToReview = "Suren mit Wiederholungsbedarf"
    override val accuracy = "Trefferquote"
    override fun correctAnswers(n: Int) = "Richtige Antworten: ${number(n)}"
    override fun wrongAnswers(n: Int) = "Falsche Antworten: ${number(n)}"
    override fun rankedSurah(rank: Int, name: String) = "${number(rank)}. Sure $name"
    override fun surahCounts(correct: Int, wrong: Int) = "${number(correct)} richtig · ${number(wrong)} falsch"
    override val tabOverview = "Übersicht"
    override val tabSurahs = "Suren"
    override val tabActivity = "Aktivität"
    override val noAnswersYet = "Noch keine Antworten"
    override val styleAccuracySinceUpdate =
        "Die Trefferquote je Fragenart zählt Antworten seit diesem Update; ältere Antworten fließen nur in die Gesamtquote ein."
    override val surahMap = "Surenkarte"
    override fun surahsPractised(n: Int, total: Int) = "${number(n)} von ${number(total)} Suren geübt"
    override val tierNotPractised = "Nicht geübt"
    override val tierWeak = "Schwach"
    override val tierFair = "Gut"
    override val tierStrong = "Stark"
    override val strongestSurahs = "Stärkste Suren"
    override val practice = "Üben"
    override val notPractisedYet = "Noch nicht geübt"
    override val currentStreak = "Aktuelle Tagesserie"
    override val bestStreak = "Beste Tagesserie"
    override val questionsToday = "Fragen heute"
    override val roundsCompleted = "Abgeschlossene Runden"
    override val currentRun = "Richtig in Folge"
    override val bestRun = "Beste Serie richtiger Antworten"
    override val scoreTrend = "Ergebnisverlauf"
    override val recentRounds = "Beendete Runden"
    override val noRoundsYet = "Beende eine Runde, um hier deinen Verlauf zu sehen."
    override fun daysAgo(days: Int) = when (days) {
        0 -> "Heute"
        1 -> "Gestern"
        else -> "Vor ${number(days)} Tagen"
    }
    override fun questionsCount(n: Int) = if (n == 1) "${number(n)} Frage" else "${number(n)} Fragen"
    override fun surahCell(name: String, tier: String, percent: Int?) =
        "Sure $name, $tier" + (percent?.let { ", ${percent(it)}" } ?: "")
    override fun scoreTrendDescription(first: Int, last: Int) =
        "Ergebnisverlauf: von ${percent(first)} in der ältesten Runde auf ${percent(last)} in der neuesten"
    override val notMastered = "nicht gemeistert"
    override val levelsList = "Stufen"
    override val revelationTitle = "Mekkanisch oder Medinensisch"
    override val revelationSubtitle = "Fünf Suren: Sag, ob jede in Mekka oder Medina offenbart wurde"
    override val revelationQuestion = "Wo wurde diese Sure offenbart?"
    override fun revelationSurah(name: String) = "Sure $name"
    override val makki = "Mekkanisch"
    override val madani = "Medinensisch"
    override val quickGameGood = "Gut gemacht! Weiter so für die volle Punktzahl"
    override val revelationNeedsReview = "Wiederhole, wo die Suren offenbart wurden, und versuche es erneut"
    override val surahOrderTitle = "Reihenfolge der Suren"
    override val surahOrderSubtitle = "Fünf Runden: Bringe vier Suren in die Reihenfolge des Mushaf"
    override val surahOrderQuestion = "Tippe die Suren in der Reihenfolge des Mushaf an"
    override fun surahOrderAnswer(order: String) = "Reihenfolge im Mushaf: $order"
    override fun surahOrderSlot(position: Int) = "Platz ${number(position)}"
    override val surahOrderNeedsReview = "Wiederhole die Reihenfolge der Suren und versuche es noch einmal"

    override val close = "Schließen"
    override fun correctAnswerIs(answer: String) = "Richtige Antwort: $answer"
    override val nextLevel = "Nächste Stufe"
    override val autoPlayNotice = "Die Rezitation startet automatisch"
    override val turnOff = "Ausschalten"
    override val autoPlayDescription = "Rezitation automatisch abspielen"
    override val autoAdvanceLabel = "Automatisch weiter"
    override val autoAdvanceNote = "Aus: Die Antwort bleibt sichtbar, bis du auf Weiter tippst"
    override val holdOnTouchLabel = "Antwort beim Berühren halten"
    override val holdOnTouchNote = "Berührst du die Optionen nach einer Antwort, bleibt sie sichtbar, bis du auf Weiter tippst"
    override val correctDelayLabel = "Wartezeit nach richtiger Antwort"
    override val wrongDelayLabel = "Wartezeit nach falscher Antwort"
    override fun seconds(tenths: Int) = "${number(tenths / 10)},${number(tenths % 10)}\u00A0s"
    override val settingsAppSection = "App"
    override val settingsQuranTextSection = "Korantext"
    override val settingsQuizSection = "Quiz"
    override val themeLabel = "Design"
    override val reciterLabel = "Rezitator"
    override fun themeName(mode: ThemeMode) = when (mode) {
        ThemeMode.System -> "Wie das System"
        ThemeMode.Light -> "Hell"
        ThemeMode.Dark -> "Dunkel"
    }
    override fun pageInEdition(page: Int, edition: String) = "Seite ${number(page)} · $edition"
    override val leaveRoundTitle = "Runde verlassen?"
    override val leaveRoundBody = "Deine bisherigen Antworten bleiben gespeichert."
    override val leave = "Verlassen"
    override val keepPlaying = "Weiterspielen"
    override val continueLabel = "Fortsetzen"
    override val upNext = "Als Nächstes"
    override val levelsMastered = "Stufen gemeistert"
    override fun masteryRule(mastery: Int, questions: Int) = "Stufe meistern: ${number(mastery)} von ${number(questions)} richtig"
    override val quickGame = "Schnelles Spiel"
    override val welcomeTitle = "Neu hier?"
    override val welcomeBody = "Sieh dir vor deiner ersten Runde an, wie Fragenarten und Spielmodi funktionieren."
    override fun mushafEditionNote(edition: MushafEdition) = "Seiten des Madinah-Drucks von ${number(edition.hijriYear)} n. H."
    override val unavailableTapToRetry = "Konnte nicht geladen werden. Tippe, um es erneut zu versuchen."
    override fun styleNotOffered(style: String) = "„$style“ gibt es in diesem Modus nicht: Mit nur zwei Antworten gibt es keine ähnlichen Verse."
    override fun surahNumbers(first: Int, last: Int) =
        if (first == last) "Sure ${number(first)}" else "Suren ${number(first)}–${number(last)}"
    override val reviewWeakSurahs = "Schwächste Suren wiederholen"
    override val tierFew = "Wenige Antworten"
    override val guessingLevel = "Raten"
    override fun streakAtRisk(remaining: Int) = "Noch ${questionsCount(remaining)} heute, um deine Serie zu halten"
    override fun answersSoFar(n: Int) = "${questionsCount(n)} bisher beantwortet"
    override val resetSurah = "Sure zurücksetzen"
    override fun resetSurahQuestion(name: String) = "Sure $name zurücksetzen?"
    override val resetSurahBody = "Dadurch werden die Antworten dieser Sure gelöscht. Deine übrigen Statistiken bleiben erhalten."
    override val reset = "Zurücksetzen"
    override val practiseNextWeak = "Nächste schwache Sure üben"
    override val customLevels = "Eigene Stufen"
    override val customLevelsHint = "Wähle die Suren oder Juz', die du üben möchtest."
    override val newCustomLevel = "Neue eigene Stufe"
    override val editCustomLevel = "Eigene Stufe bearbeiten"
    override val customLevelName = "Name (optional)"
    override val juzTab = "Juz'"
    override val save = "Speichern"
    override val edit = "Bearbeiten"
    override val delete = "Löschen"
    override fun levelSection(section: LevelSection) = when (section) {
        LevelSection.Short -> "Kurze Suren"
        LevelSection.Middle -> "Mittellange Suren"
        LevelSection.Long -> "Lange Suren"
        LevelSection.Whole -> "Ganzer Koran"
    }
    override fun showMastered(count: Int) = "Gemeisterte zeigen (${number(count)})"
    override val hideMastered = "Gemeisterte ausblenden"
    override val done = "Fertig"
    override val moveUp = "Nach oben"
    override val moveDown = "Nach unten"
    override val customLevelExists = "Eine eigene Stufe mit dieser Auswahl gibt es schon."
    override fun customLevelOneSurah(styleTitle: String) = "Innerhalb einer Sure: nicht in $styleTitle angeboten."
    override fun deleteCustomLevelQuestion(name: String) = "„$name“ löschen?"
    override val deleteCustomLevelBody = "Ihre Bestwerte werden ebenfalls gelöscht. Gespielte Runden bleiben im Verlauf."
    override val settingsRemindersSection = "Erinnerungen"
    override val reminderLabel = "Tägliche Erinnerung"
    override val reminderTimeLabel = "Uhrzeit"
    override val reminderDaysLabel = "Erinnerungstage"
    override val streakReminderLabel = "Serien-Erinnerung"
    override val streakReminderNote = "Nur wenn die heutigen Fragen noch fehlen"
    override val notificationsBlocked = "Benachrichtigungen für Hafiz sind in den Systemeinstellungen aus."
    override val openNotificationSettings = "Einstellungen öffnen"
    override val reminderTitle = "Zeit zum Wiederholen"
    override val reminderBody = "Ein paar Fragen halten dein Auswendiggelerntes frisch."
    override val streakReminderTitle = "Halte deine Serie"
    override val amMarker = "AM"
    override val pmMarker = "PM"
    override fun weekdayShort(day: Weekday) = when (day) {
        Weekday.Monday -> "Mo"
        Weekday.Tuesday -> "Di"
        Weekday.Wednesday -> "Mi"
        Weekday.Thursday -> "Do"
        Weekday.Friday -> "Fr"
        Weekday.Saturday -> "Sa"
        Weekday.Sunday -> "So"
    }
    override fun weekdayName(day: Weekday) = when (day) {
        Weekday.Monday -> "Montag"
        Weekday.Tuesday -> "Dienstag"
        Weekday.Wednesday -> "Mittwoch"
        Weekday.Thursday -> "Donnerstag"
        Weekday.Friday -> "Freitag"
        Weekday.Saturday -> "Samstag"
        Weekday.Sunday -> "Sonntag"
    }
}
