package suft.android.hafiz.ui.i18n

import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.LevelSection
import suft.android.hafiz.domain.MushafEdition
import suft.android.hafiz.domain.ThemeMode
import suft.android.hafiz.domain.Weekday

object ItalianStrings : Strings {
    override val language = AppLanguage.Italian

    override fun percent(value: Int) = "${number(value)}%"

    override val appName = "Hafiz"
    override val back = "Indietro"
    override val loadingQuran = "Caricamento del Corano…"
    override val loadFailed = "Hafiz non è riuscito a caricare i suoi dati. Reinstalla l’app."
    override val tagline = "Metti alla prova la tua memorizzazione del Sacro Corano"
    override fun styleTitle(style: GameStyle) = when (style) {
        GameStyle.GuessSurah -> "Indovina la sura"
        GameStyle.NextAyah -> "Versetto successivo"
        GameStyle.AyahPosition -> "Dov’è il versetto?"
    }

    override fun styleSubtitle(style: GameStyle) = when (style) {
        GameStyle.GuessSurah -> "Leggi il versetto e scegli la sua sura"
        GameStyle.NextAyah -> "Scegli il versetto che segue"
        GameStyle.AyahPosition -> "Leggi il versetto e scegli la pagina del mushaf di Medina in cui inizia: destra o sinistra"
    }

    override fun gameModeTitle(mode: GameMode) = when (mode) {
        GameMode.Regular -> "Normale"
        GameMode.Survival -> "Sopravvivenza"
        GameMode.Mutashabihat -> "Mutashabihat"
    }

    override fun gameModeSubtitle(mode: GameMode) = when (mode) {
        GameMode.Regular -> "Round di lunghezza fissa; supera ogni livello"
        GameMode.Survival -> "Domande senza fine; un errore chiude la partita"
        GameMode.Mutashabihat -> "Domande su tutto il Corano con trappole di versetti simili (mutashabihat); tre errori chiudono la partita"
    }

    override val chooseStyle = "Scegli un tipo di domanda"
    override val best = "record"
    override fun questionNumber(n: Int) = "Domanda ${number(n)}"
    override fun livesLeft(n: Int) = "Vite rimaste: ${number(n)}"
    override val gameOver = "Partita finita"
    override fun survivalResult(score: Int) = "Risposte esatte di fila: ${number(score)}"
    override fun livesResult(score: Int, answered: Int) =
        "${number(score)} ${if (score == 1) "esatta" else "esatte"} su ${questionsCount(answered)}"
    override fun longestStreak(n: Int) = "Serie più lunga: ${number(n)}"
    override fun bestScore(n: Int) = "Punteggio migliore: ${number(n)}"
    override fun gamesPlayed(n: Int) = "Partite giocate: ${number(n)}"
    override fun averageScore(n: Int) = "Punteggio medio: ${number(n)}"
    override val noGamesYet = "Ancora nessuna partita"
    override fun shareRunText(score: Int, levelName: String, modeTitle: String, styleTitle: String) =
        "Ho totalizzato ${number(score)} in modalità $modeTitle al livello «$levelName» nel quiz sul Corano «$appName – $styleTitle»"

    override val mastered = "padroneggiato"
    override val statistics = "Statistiche"
    override val statisticsHint = "Scopri quali sure hanno bisogno di ripasso"
    override val play = "Gioca"
    override val playHint = "Scegli una modalità, poi un tipo di domanda e un livello"
    override val gameModes = "Modalità di gioco"
    override val howToPlay = "Come si gioca"
    override val howToPlayHint = "Scopri i tipi di domanda, le modalità, i livelli e le impostazioni"
    override val guideStylesHeading = "Tipi di domanda"
    override val guideLevelsHeading = "Livelli e padronanza"
    override val guideLevels =
        "Ogni tipo di domanda ha livelli che coprono parti diverse del Corano, dalle sure brevi a tutto il Corano. " +
            "Normale conserva il tuo round migliore di ogni livello e Sopravvivenza la tua partita migliore di ogni livello. " +
            "Puoi anche creare livelli personalizzati con le sure o i juz' che scegli (sopra l’elenco dei livelli). " +
            "Mutashabihat non ha livelli: le sue domande provengono da tutto il Corano."
    override fun guideMastery(styleTitle: String, questions: Int, mastery: Int) =
        "$styleTitle: un round Normale ha ${questionsCount(questions)}; un punteggio di ${number(mastery)} o più padroneggia il livello."
    override val guideStatsHeading = "Statistiche e ripasso"
    override val guideStats =
        "Le statistiche mostrano la tua precisione e le sure da ripassare. Avvia un round di ripasso per una singola sura dalle statistiche, o con «Ripassa le sure più deboli». " +
            "Un giorno conta per la tua serie dopo ${number(10)} risposte; un giorno saltato viene perdonato."
    override val guideSettings
        get() = "L’ingranaggio in alto nel menu principale cambia la lingua dell’app e il mushaf usato da " +
            "${styleTitle(GameStyle.AyahPosition)}: la ${mushafEditionName(MushafEdition.V1).replaceFirstChar { it.lowercase() }}, predefinita, o la " +
            "${mushafEditionName(MushafEdition.V2).replaceFirstChar { it.lowercase() }}. Alcuni versetti iniziano in un punto diverso in ciascuna edizione; " +
            "i punteggi sono condivisi da entrambe." +
            " Regola anche la dimensione del testo del Corano nelle domande e nelle risposte." +
            " Permette anche di scegliere il tema e il recitatore, se le recitazioni partono e le domande avanzano da sole, e per quanto tempo la risposta resta visibile prima della domanda successiva." +
            " Può anche ricordarti di ripassare all’ora e nei giorni che scegli, e avvisarti quando ti mancano ancora le domande di oggi per la tua serie."
    override val guideRevelationSource =
        "Le risposte seguono il Mushaf di Medina, come su quran.com. I sapienti divergono su alcune sure."
    override fun statisticsSummary(percent: Int, total: Int) =
        "Precisione ${percent(percent)} su ${questionsCount(total)}"

    override val languageLabel = "Lingua"
    override val settings = "Impostazioni"
    override val mushafEditionLabel get() = "Mushaf per «${styleTitle(GameStyle.AyahPosition)}»"

    override fun mushafEditionName(edition: MushafEdition) = when (edition) {
        MushafEdition.V1 -> "Edizione del ${number(edition.hijriYear)} H (v1)"
        MushafEdition.V2 -> "Edizione del ${number(edition.hijriYear)} H (v2)"
    }
    override val quranFontSizeLabel = "Dimensione del testo del Corano"
    override val decreaseFontSize = "Riduci il testo"
    override val increaseFontSize = "Ingrandisci il testo"
    override val credits = "Crediti"
    override val creditsQuranText = "Testo del Corano"
    override val creditsRecitations = "Recitazioni"
    override val creditsMutashabihat = "Mutashabihat"
    override val creditsMushafLayout = "Posizione dei versetti nel mushaf"
    override val creditsTanzil = "Tanzil Project"
    override val creditsAswaatulQurraa = "Aswaatul Qurraa"
    override val creditsDeveloper = "Sviluppatore"
    override val developerName = "Sufien Tout"
    override val creditsInspiredBy = "Ispirato da"
    override val privacyPolicy = "Informativa sulla privacy"
    override val creditsSourcesHeading = "Fonti"
    override val creditsPeopleHeading = "Persone"
    override val creditsLicencesHeading = "Licenze e privacy"
    override val creditsTanzilLicence =
        "CC BY 3.0, usato senza modifiche (le opzioni di risposta nascondono il segno di prosternazione ۩)"
    override val creditsMushafEditions get() = "Edizioni del ${number(MushafEdition.V1.hijriYear)} H e del ${number(MushafEdition.V2.hijriYear)} H"
    override val creditsIcons = "Icone"
    override val creditsMitLicence = "Licenza MIT"
    override val opensInBrowser = "Si apre nel browser"
    override val creditsFonts = "Caratteri"
    override val creditsOflLicence = "SIL Open Font License 1.1"
    override val creditsSourceCode = "Codice sorgente"
    override val noBrowser = "Nessuna app su questo dispositivo può aprire i link"
    override val versionCopied = "Versione copiata"
    override val copyVersion = "Copia versione"
    override fun versionLabel(version: String) = "Versione $version"
    override fun totalPoints(points: Int) = "Punti totali: ${number(points)}"
    override fun masteredCount(mastered: Int, total: Int) = "${number(mastered)} su ${number(total)} padroneggiati"
    override val start = "Inizia"
    override fun questionProgress(current: Int, total: Int) = "Domanda ${number(current)} di ${number(total)}"
    override val next = "Avanti"
    override fun points(score: Int) = "Punti: ${number(score)}"
    override val whichSurah = "Di quale sura è questo versetto?"
    override val whatIsNextAyah = "Qual è il versetto successivo?"
    override val whereIsAyah = "Dove inizia questo versetto nel mushaf?"
    override fun optionMarker(index: Int) = listOf("A", "B", "C", "D")[index]
    override val pause = "Pausa"
    override val listen = "Ascolta"
    override val chooseReciter = "Scegli il recitatore"
    override val autoPlay = "Auto"
    override val correctAnswer = "Risposta esatta"
    override val wrongAnswer = "Risposta sbagliata"
    override val resultTitle = "Risultato"
    override val perfectScore = "Masha'Allah! Punteggio perfetto"
    override val levelMastered = "Bravo! Hai padroneggiato questo livello"
    override val keepReviewing = "Bene, continua a ripassare per superarlo"
    override val needsReview = "Questo livello ha bisogno di più ripasso"
    override val surahReviewMastered = "Bel round!"
    override val surahNeedsReview = "Questa sura ha bisogno di più ripasso"
    override fun newRecord(previous: Int) = "Nuovo record! (precedente: ${number(previous)})"
    override val shareResult = "Condividi il risultato"
    override val retry = "Riprova"
    override val mainMenu = "Menu principale"
    override fun shareScoreText(score: Int, total: Int, levelName: String, styleTitle: String) =
        "Ho totalizzato ${number(score)} su ${number(total)} al livello «$levelName» nel quiz sul Corano «$appName – $styleTitle»"

    override val playbackFailed = "Impossibile caricare la recitazione. Controlla la connessione a internet."
    override val playbackFailedAutoPlayOff =
        "Impossibile caricare la recitazione, quindi la riproduzione automatica è stata disattivata. Controlla la connessione a internet."
    override val clearStatistics = "Cancella le statistiche"
    override val clearStatisticsQuestion = "Cancellare le statistiche?"
    override val clearStatisticsBody =
        "Verranno eliminati la cronologia delle risposte di ogni sura, la precisione per tipo di domanda, le serie di giorni e di risposte esatte, " +
            "la cronologia dei round e le partite giocate, le medie e le serie più lunghe di Sopravvivenza e Mutashabihat. " +
            "Il tuo punteggio migliore di ogni livello viene conservato."
    override val clear = "Cancella"
    override val cancel = "Annulla"
    override val statisticsEmpty = "Rispondi ad alcune domande per vedere qui le sure da ripassare."
    override val noMistakes = "Nessun errore finora."
    override fun nothingToReview(percent: Int) = "Niente da ripassare: ogni sura esercitata è al ${percent(percent)} o più."
    override val surahsToReview = "Sure da ripassare"
    override val accuracy = "Precisione"
    override fun correctAnswers(n: Int) = "Risposte esatte: ${number(n)}"
    override fun wrongAnswers(n: Int) = "Risposte sbagliate: ${number(n)}"
    override fun rankedSurah(rank: Int, name: String) = "${number(rank)}. Sura $name"
    override fun surahCounts(correct: Int, wrong: Int) =
        "${number(correct)} ${if (correct == 1) "esatta" else "esatte"} · ${number(wrong)} ${if (wrong == 1) "sbagliata" else "sbagliate"}"
    override val tabOverview = "Panoramica"
    override val tabSurahs = "Sure"
    override val tabActivity = "Attività"
    override val noAnswersYet = "Ancora nessuna risposta"
    override val styleAccuracySinceUpdate = "La precisione per tipo conta le risposte date dopo questo aggiornamento; quelle precedenti sono solo nella precisione complessiva."
    override val surahMap = "Mappa delle sure"
    override fun surahsPractised(n: Int, total: Int) = "${number(n)} su ${number(total)} sure esercitate"
    override val tierNotPractised = "Non esercitata"
    override val tierWeak = "Da ripassare"
    override val tierFair = "Buona"
    override val tierStrong = "Solida"
    override val strongestSurahs = "Sure più solide"
    override val practice = "Esercitati"
    override val notPractisedYet = "Non ancora esercitata"
    override val currentStreak = "Serie di giorni attuale"
    override val bestStreak = "Migliore serie di giorni"
    override val questionsToday = "Domande di oggi"
    override val roundsCompleted = "Round completati"
    override val currentRun = "Esatte di fila"
    override val bestRun = "Migliore serie esatta"
    override val scoreTrend = "Andamento del punteggio"
    override val recentRounds = "Round conclusi"
    override val noRoundsYet = "Concludi un round per vedere qui la cronologia."
    override fun daysAgo(days: Int) = when (days) {
        0 -> "Oggi"
        1 -> "Ieri"
        else -> "${number(days)} giorni fa"
    }
    override fun questionsCount(n: Int) = if (n == 1) "${number(n)} domanda" else "${number(n)} domande"
    override fun surahCell(name: String, tier: String, percent: Int?) =
        "Sura $name, $tier" + (percent?.let { ", ${percent(it)}" } ?: "")
    override fun scoreTrendDescription(first: Int, last: Int) =
        "Andamento del punteggio: da ${percent(first)} nel round più vecchio a ${percent(last)} in quello più recente"
    override val notMastered = "non padroneggiato"
    override val levelsList = "Livelli"
    override val revelationTitle = "Meccana o Medinese"
    override val revelationSubtitle = "Cinque sure: indica se ciascuna è stata rivelata alla Mecca o a Medina"
    override val revelationQuestion = "Dove è stata rivelata questa sura?"
    override fun revelationSurah(name: String) = "Sura $name"
    override val makki = "Meccana"
    override val madani = "Medinese"
    override val quickGameGood = "Bravo! Continua per un punteggio perfetto"
    override val revelationNeedsReview = "Ripassa dove sono state rivelate le sure e riprova"
    override val surahOrderTitle = "Ordine delle sure"
    override val surahOrderSubtitle = "Cinque round: metti quattro sure nell’ordine del mushaf"
    override val surahOrderQuestion = "Tocca le sure nell’ordine del mushaf"
    override fun surahOrderAnswer(order: String) = "Ordine del mushaf: $order"
    override fun surahOrderSlot(position: Int) = "Posizione ${number(position)}"
    override val surahOrderNeedsReview = "Ripassa l’ordine delle sure e riprova"

    override val close = "Chiudi"
    override fun correctAnswerIs(answer: String) = "Risposta esatta: $answer"
    override val nextLevel = "Livello successivo"
    override val autoPlayNotice = "La recitazione parte automaticamente"
    override val turnOff = "Disattiva"
    override val autoPlayDescription = "Riproduci la recitazione automaticamente"
    override val autoAdvanceLabel = "Avanza automaticamente"
    override val autoAdvanceNote = "Disattivato: la risposta resta sullo schermo finché non tocchi Avanti"
    override val holdOnTouchLabel = "Mantieni la risposta al tocco"
    override val holdOnTouchNote = "Se tocchi le opzioni dopo una risposta, resta sullo schermo finché non tocchi Avanti"
    override val correctDelayLabel = "Attesa dopo una risposta corretta"
    override val wrongDelayLabel = "Attesa dopo una risposta sbagliata"
    override fun seconds(tenths: Int) = "${number(tenths / 10)},${number(tenths % 10)}\u00A0s"
    override val settingsAppSection = "App"
    override val settingsQuranTextSection = "Testo del Corano"
    override val settingsQuizSection = "Quiz"
    override val themeLabel = "Tema"
    override val reciterLabel = "Recitatore"
    override fun themeName(mode: ThemeMode) = when (mode) {
        ThemeMode.System -> "Come il sistema"
        ThemeMode.Light -> "Chiaro"
        ThemeMode.Dark -> "Scuro"
    }
    override fun pageInEdition(page: Int, edition: String) = "Pagina ${number(page)} · $edition"
    override val leaveRoundTitle = "Uscire da questo round?"
    override val leaveRoundBody = "Le tue risposte finora vengono conservate."
    override val leave = "Esci"
    override val keepPlaying = "Continua a giocare"
    override val continueLabel = "Continua"
    override val upNext = "Prossimo"
    override val levelsMastered = "livelli padroneggiati"
    override fun masteryRule(mastery: Int, questions: Int) = "Padroneggiare un livello: ${number(mastery)} esatte su ${number(questions)}"
    override val quickGame = "Partita veloce"
    override val welcomeTitle = "Sei nuovo?"
    override val welcomeBody = "Scopri come funzionano i tipi di domanda e le modalità di gioco prima del tuo primo round."
    override fun mushafEditionNote(edition: MushafEdition) = "Pagine dell’edizione di Medina del ${number(edition.hijriYear)} H"
    override val unavailableTapToRetry = "Impossibile caricare. Tocca per riprovare."
    override fun styleNotOffered(style: String) = "«$style» non è disponibile in questa modalità: con sole due risposte non ci sono versetti simili."
    override fun surahNumbers(first: Int, last: Int) =
        if (first == last) "Sura ${number(first)}" else "Sure ${number(first)}–${number(last)}"
    override val reviewWeakSurahs = "Ripassa le sure più deboli"
    override val tierFew = "Poche risposte"
    override val guessingLevel = "Tirare a indovinare"
    override fun streakAtRisk(remaining: Int) = "Ancora ${questionsCount(remaining)} oggi per mantenere la tua serie"
    override fun answersSoFar(n: Int) = "${questionsCount(n)} finora"
    override val resetSurah = "Azzera questa sura"
    override fun resetSurahQuestion(name: String) = "Azzerare la sura $name?"
    override val resetSurahBody = "Questo cancella le risposte di questa sura. Le altre statistiche vengono conservate."
    override val reset = "Azzera"
    override val practiseNextWeak = "Esercitati sulla prossima sura debole"
    override val customLevels = "Livelli personalizzati"
    override val customLevelsHint = "Scegli le sure o i juz' da ripassare."
    override val newCustomLevel = "Nuovo livello personalizzato"
    override val editCustomLevel = "Modifica livello personalizzato"
    override val customLevelName = "Nome (facoltativo)"
    override val juzTab = "Juz'"
    override val save = "Salva"
    override val edit = "Modifica"
    override val delete = "Elimina"
    override fun levelSection(section: LevelSection) = when (section) {
        LevelSection.Short -> "Sure brevi"
        LevelSection.Middle -> "Sure medie"
        LevelSection.Long -> "Sure lunghe"
        LevelSection.Whole -> "Corano intero"
    }
    override fun showMastered(count: Int) = "Mostra padroneggiati (${number(count)})"
    override val hideMastered = "Nascondi padroneggiati"
    override val done = "Fine"
    override val moveUp = "Sposta su"
    override val moveDown = "Sposta giù"
    override val customLevelExists = "Esiste già un livello personalizzato con questa selezione."
    override fun customLevelOneSurah(styleTitle: String) = "Dentro una sola sura: non disponibile in $styleTitle."
    override fun deleteCustomLevelQuestion(name: String) = "Eliminare «$name»?"
    override val deleteCustomLevelBody = "Anche i suoi punteggi migliori vengono eliminati. I round giocati restano nella cronologia."
    override val settingsRemindersSection = "Promemoria"
    override val reminderLabel = "Promemoria quotidiano"
    override val reminderTimeLabel = "Ora"
    override val reminderDaysLabel = "Giorni del promemoria"
    override val streakReminderLabel = "Promemoria della serie"
    override val streakReminderNote = "Solo se mancano ancora le domande di oggi"
    override val notificationsBlocked = "Le notifiche di Hafiz sono disattivate nelle impostazioni di sistema."
    override val openNotificationSettings = "Apri impostazioni"
    override val reminderTitle = "È ora di ripassare"
    override val reminderBody = "Qualche domanda mantiene viva la tua memorizzazione."
    override val streakReminderTitle = "Mantieni la tua serie"
    override val amMarker = "AM"
    override val pmMarker = "PM"
    override fun weekdayShort(day: Weekday) = when (day) {
        Weekday.Monday -> "Lu"
        Weekday.Tuesday -> "Ma"
        Weekday.Wednesday -> "Me"
        Weekday.Thursday -> "Gi"
        Weekday.Friday -> "Ve"
        Weekday.Saturday -> "Sa"
        Weekday.Sunday -> "Do"
    }
    override fun weekdayName(day: Weekday) = when (day) {
        Weekday.Monday -> "lunedì"
        Weekday.Tuesday -> "martedì"
        Weekday.Wednesday -> "mercoledì"
        Weekday.Thursday -> "giovedì"
        Weekday.Friday -> "venerdì"
        Weekday.Saturday -> "sabato"
        Weekday.Sunday -> "domenica"
    }
}
