package suft.android.hafiz.ui.i18n

import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.LevelSection
import suft.android.hafiz.domain.MushafEdition
import suft.android.hafiz.domain.ThemeMode
import suft.android.hafiz.domain.Weekday

object FrenchStrings : Strings {
    override val language = AppLanguage.French

    override fun percent(value: Int) = "${number(value)}\u202F%"

    override val appName = "Hafiz"
    override val back = "Retour"
    override val loadingQuran = "Chargement du Coran…"
    override val loadFailed = "Hafiz n’a pas pu charger ses données. Veuillez réinstaller l’application."
    override val tagline = "Testez votre mémorisation du saint Coran"
    override fun styleTitle(style: GameStyle) = when (style) {
        GameStyle.GuessSurah -> "Devinez la sourate"
        GameStyle.NextAyah -> "Verset suivant"
        GameStyle.AyahPosition -> "Où est le verset\u202F?"
    }

    override fun styleSubtitle(style: GameStyle) = when (style) {
        GameStyle.GuessSurah -> "Lisez le verset et choisissez sa sourate"
        GameStyle.NextAyah -> "Choisissez le verset qui suit"
        GameStyle.AyahPosition -> "Lisez le verset et choisissez la page du mushaf de Médine où il commence\u00A0: droite ou gauche"
    }

    override fun gameModeTitle(mode: GameMode) = when (mode) {
        GameMode.Regular -> "Classique"
        GameMode.Survival -> "Survie"
        GameMode.Mutashabihat -> "Mutashabihat"
    }

    override fun gameModeSubtitle(mode: GameMode) = when (mode) {
        GameMode.Regular -> "Manches de longueur fixe\u00A0; maîtrisez chaque niveau"
        GameMode.Survival -> "Questions sans fin\u00A0; une erreur et c’est fini"
        GameMode.Mutashabihat ->
            "Questions sur tout le Coran avec des pièges de versets similaires (mutashabihat)\u00A0; trois erreurs et c’est fini"
    }

    override val chooseStyle = "Choisissez un type de question"
    override val best = "record"
    override fun questionNumber(n: Int) = "Question ${number(n)}"
    override fun livesLeft(n: Int) = "Vies restantes\u00A0: ${number(n)}"
    override val gameOver = "Partie terminée"
    override fun survivalResult(score: Int) = "Bonnes réponses d’affilée\u00A0: ${number(score)}"
    override fun livesResult(score: Int, answered: Int) =
        "${number(score)} ${if (score <= 1) "bonne réponse" else "bonnes réponses"} sur ${questionsCount(answered)}"
    override fun longestStreak(n: Int) = "Plus longue série\u00A0: ${number(n)}"
    override fun bestScore(n: Int) = "Meilleur score\u00A0: ${number(n)}"
    override fun gamesPlayed(n: Int) = "Parties jouées\u00A0: ${number(n)}"
    override fun averageScore(n: Int) = "Score moyen\u00A0: ${number(n)}"
    override val noGamesYet = "Aucune partie pour l’instant"
    override fun shareRunText(score: Int, levelName: String, modeTitle: String, styleTitle: String) =
        "J’ai obtenu ${number(score)} en mode $modeTitle au niveau «\u00A0$levelName\u00A0» du quiz du Coran " +
            "«\u00A0$appName – $styleTitle\u00A0»"

    override val mastered = "maîtrisé"
    override val statistics = "Statistiques"
    override val statisticsHint = "Voyez quelles sourates demandent plus de révision"
    override val play = "Jouer"
    override val playHint = "Choisissez un mode de jeu, puis un type de question et un niveau"
    override val gameModes = "Modes de jeu"
    override val howToPlay = "Comment jouer"
    override val howToPlayHint = "Découvrez les types de questions, les modes de jeu, les niveaux et les paramètres"
    override val guideStylesHeading = "Types de questions"
    override val guideLevelsHeading = "Niveaux et maîtrise"
    override val guideLevels =
        "Chaque type de question propose des niveaux couvrant différentes parties du Coran, des sourates courtes au Coran entier. " +
            "Le mode Classique garde votre meilleure manche à chaque niveau et le mode Survie votre meilleure partie. " +
            "Vous pouvez aussi créer des niveaux personnalisés à partir des sourates ou des juz’ de votre choix (au-dessus de la liste des niveaux). " +
            "Mutashabihat n’a pas de niveaux\u00A0: ses questions portent sur tout le Coran."
    override fun guideMastery(styleTitle: String, questions: Int, mastery: Int) =
        "$styleTitle\u00A0: une manche Classique compte ${questionsCount(questions)}\u00A0; " +
            "un score de ${number(mastery)} ou plus maîtrise le niveau."
    override val guideStatsHeading = "Statistiques et révision"
    override val guideStats =
        "Les statistiques montrent votre précision et les sourates à réviser. Lancez une manche de révision pour une seule sourate depuis les statistiques, ou avec «\u00A0Réviser les sourates les plus faibles\u00A0». " +
            "Une journée compte pour votre série après ${number(10)} réponses\u00A0; un jour manqué est pardonné."
    override val guideSettings
        get() = "La roue dentée en haut du menu principal change la langue de l’application et le mushaf utilisé par " +
            "${styleTitle(GameStyle.AyahPosition)}\u00A0: l’${mushafEditionName(MushafEdition.V1).replaceFirstChar { it.lowercase() }}, par défaut, ou l’" +
            "${mushafEditionName(MushafEdition.V2).replaceFirstChar { it.lowercase() }}. Certains versets commencent à un endroit différent selon l’édition\u00A0; " +
            "les scores sont communs aux deux." +
            " Elle règle aussi la taille du texte du Coran dans les questions et les réponses." +
            " Elle permet aussi de choisir le thème et le récitateur, de décider si les récitations se lancent et si les questions avancent d’elles-mêmes, et combien de temps la réponse reste affichée avant la question suivante." +
            " Il peut aussi vous rappeler de réviser à l’heure et les jours de votre choix, et vous prévenir quand il vous manque encore des questions du jour pour votre série."
    override val guideRevelationSource =
        "Les réponses suivent le Mushaf de Médine, comme sur quran.com. Les savants divergent sur quelques sourates."
    override fun statisticsSummary(percent: Int, total: Int) =
        "Précision ${percent(percent)} sur ${questionsCount(total)}"

    override val languageLabel = "Langue"
    override val settings = "Paramètres"
    override val mushafEditionLabel get() = "Mushaf pour «\u00A0${styleTitle(GameStyle.AyahPosition)}\u00A0»"

    override fun mushafEditionName(edition: MushafEdition) = when (edition) {
        MushafEdition.V1 -> "Édition de ${number(edition.hijriYear)} H (v1)"
        MushafEdition.V2 -> "Édition de ${number(edition.hijriYear)} H (v2)"
    }
    override val quranFontSizeLabel = "Taille du texte du Coran"
    override val decreaseFontSize = "Réduire le texte"
    override val increaseFontSize = "Agrandir le texte"
    override val credits = "Crédits"
    override val creditsQuranText = "Texte du Coran"
    override val creditsRecitations = "Récitations"
    override val creditsMutashabihat = "Mutashabihat"
    override val creditsMushafLayout = "Position des versets dans le mushaf"
    override val creditsTanzil = "Tanzil Project"
    override val creditsAswaatulQurraa = "Aswaatul Qurraa"
    override val creditsDeveloper = "Développeur"
    override val developerName = "Sufien Tout"
    override val creditsInspiredBy = "Inspiré par"
    override val privacyPolicy = "Politique de confidentialité"
    override val creditsSourcesHeading = "Sources"
    override val creditsPeopleHeading = "Personnes"
    override val creditsLicencesHeading = "Licences et confidentialité"
    override val creditsTanzilLicence =
        "CC BY 3.0, utilisé sans modification (les réponses proposées masquent le signe de prosternation ۩)"
    override val creditsMushafEditions
        get() = "Éditions de ${number(MushafEdition.V1.hijriYear)} H et ${number(MushafEdition.V2.hijriYear)} H"
    override val creditsIcons = "Icônes"
    override val creditsMitLicence = "Licence MIT"
    override val opensInBrowser = "S’ouvre dans votre navigateur"
    override val creditsFonts = "Polices"
    override val creditsOflLicence = "SIL Open Font License 1.1"
    override val creditsSourceCode = "Code source"
    override val noBrowser = "Aucune application de cet appareil ne peut ouvrir les liens"
    override val versionCopied = "Version copiée"
    override val copyVersion = "Copier la version"
    override fun versionLabel(version: String) = "Version $version"
    override fun totalPoints(points: Int) = "Total de points\u00A0: ${number(points)}"
    override fun masteredCount(mastered: Int, total: Int) = "${number(mastered)} sur ${number(total)} maîtrisés"
    override val start = "Commencer"
    override fun questionProgress(current: Int, total: Int) = "Question ${number(current)} sur ${number(total)}"
    override val next = "Suivant"
    override fun points(score: Int) = "Points\u00A0: ${number(score)}"
    override val whichSurah = "De quelle sourate vient ce verset\u202F?"
    override val whatIsNextAyah = "Quel est le verset suivant\u202F?"
    override val whereIsAyah = "Où commence ce verset dans le mushaf\u202F?"
    override fun optionMarker(index: Int) = listOf("A", "B", "C", "D")[index]
    override val pause = "Pause"
    override val listen = "Écouter"
    override val chooseReciter = "Choisir le récitateur"
    override val autoPlay = "Auto"
    override val correctAnswer = "Bonne réponse"
    override val wrongAnswer = "Mauvaise réponse"
    override val resultTitle = "Résultat"
    override val perfectScore = "Masha'Allah\u202F! Un score parfait"
    override val levelMastered = "Bravo\u202F! Vous avez maîtrisé ce niveau"
    override val keepReviewing = "Bien, continuez à réviser pour le maîtriser"
    override val needsReview = "Ce niveau demande plus de révision"
    override val surahReviewMastered = "Bonne manche\u202F!"
    override val surahNeedsReview = "Cette sourate demande plus de révision"
    override fun newRecord(previous: Int) = "Nouveau record\u202F! (précédent\u00A0: ${number(previous)})"
    override val shareResult = "Partager le résultat"
    override val retry = "Réessayer"
    override val mainMenu = "Menu principal"
    override fun shareScoreText(score: Int, total: Int, levelName: String, styleTitle: String) =
        "J’ai obtenu ${number(score)} sur ${number(total)} au niveau «\u00A0$levelName\u00A0» du quiz du Coran " +
            "«\u00A0$appName – $styleTitle\u00A0»"

    override val playbackFailed = "Impossible de charger la récitation. Vérifiez votre connexion internet."
    override val playbackFailedAutoPlayOff =
        "Impossible de charger la récitation\u00A0: la lecture automatique a été désactivée. " +
            "Vérifiez votre connexion internet."
    override val clearStatistics = "Effacer les statistiques"
    override val clearStatisticsQuestion = "Effacer les statistiques\u202F?"
    override val clearStatisticsBody =
        "Cela supprime l’historique des réponses de chaque sourate, la précision par type de question, " +
            "les séries de jours et de bonnes réponses, l’historique des manches, ainsi que les parties jouées, " +
            "les moyennes et les plus longues séries des modes Survie et Mutashabihat. " +
            "Votre meilleur score à chaque niveau est conservé."
    override val clear = "Effacer"
    override val cancel = "Annuler"
    override val statisticsEmpty = "Répondez à quelques questions pour voir ici les sourates à réviser."
    override val noMistakes = "Aucune erreur pour l’instant."
    override fun nothingToReview(percent: Int) = "Rien à réviser\u00A0: chaque sourate travaillée est à ${percent(percent)} ou plus."
    override val surahsToReview = "Sourates à réviser"
    override val accuracy = "Précision"
    override fun correctAnswers(n: Int) = "Bonnes réponses\u00A0: ${number(n)}"
    override fun wrongAnswers(n: Int) = "Mauvaises réponses\u00A0: ${number(n)}"
    override fun rankedSurah(rank: Int, name: String) = "${number(rank)}. Sourate $name"
    override fun surahCounts(correct: Int, wrong: Int) =
        "${number(correct)} ${if (correct <= 1) "bonne" else "bonnes"} · ${number(wrong)} ${if (wrong <= 1) "mauvaise" else "mauvaises"}"
    override val tabOverview = "Aperçu"
    override val tabSurahs = "Sourates"
    override val tabActivity = "Activité"
    override val noAnswersYet = "Aucune réponse pour l’instant"
    override val styleAccuracySinceUpdate =
        "La précision par type de question compte les réponses données depuis cette mise à jour\u00A0; " +
            "les plus anciennes ne figurent que dans la précision globale."
    override val surahMap = "Carte des sourates"
    override fun surahsPractised(n: Int, total: Int) =
        "${number(n)} ${if (n <= 1) "sourate travaillée" else "sourates travaillées"} sur ${number(total)}"
    override val tierNotPractised = "Non travaillée"
    override val tierWeak = "À réviser"
    override val tierFair = "Bien"
    override val tierStrong = "Solide"
    override val strongestSurahs = "Sourates les plus solides"
    override val practice = "S’entraîner"
    override val notPractisedYet = "Pas encore travaillée"
    override val currentStreak = "Série de jours en cours"
    override val bestStreak = "Meilleure série de jours"
    override val questionsToday = "Questions aujourd’hui"
    override val roundsCompleted = "Manches terminées"
    override val currentRun = "Bonnes réponses d’affilée"
    override val bestRun = "Meilleure série de bonnes réponses"
    override val scoreTrend = "Évolution du score"
    override val recentRounds = "Manches terminées"
    override val noRoundsYet = "Terminez une manche pour voir votre historique ici."
    override fun daysAgo(days: Int) = when (days) {
        0 -> "Aujourd’hui"
        1 -> "Hier"
        else -> "Il y a ${number(days)} jours"
    }
    override fun questionsCount(n: Int) = if (n <= 1) "${number(n)} question" else "${number(n)} questions"
    override fun surahCell(name: String, tier: String, percent: Int?) =
        "Sourate $name, $tier" + (percent?.let { ", ${percent(it)}" } ?: "")
    override fun scoreTrendDescription(first: Int, last: Int) =
        "Évolution du score\u00A0: de ${percent(first)} dans la plus ancienne manche à ${percent(last)} dans la plus récente"
    override val notMastered = "non maîtrisé"
    override val levelsList = "Niveaux"
    override val revelationTitle = "Mecquoise ou médinoise"
    override val revelationSubtitle = "Cinq sourates\u00A0: dites si chacune a été révélée à La Mecque ou à Médine"
    override val revelationQuestion = "Où cette sourate a-t-elle été révélée\u202F?"
    override fun revelationSurah(name: String) = "Sourate $name"
    override val makki = "Mecquoise"
    override val madani = "Médinoise"
    override val quickGameGood = "Bravo\u202F! Continuez pour un score parfait"
    override val revelationNeedsReview = "Révisez où les sourates ont été révélées et réessayez"
    override val surahOrderTitle = "Ordre des sourates"
    override val surahOrderSubtitle = "Cinq manches\u00A0: remettez quatre sourates dans l’ordre du mushaf"
    override val surahOrderQuestion = "Touchez les sourates dans l’ordre du mushaf"
    override fun surahOrderAnswer(order: String) = "Ordre du mushaf\u00A0: $order"
    override fun surahOrderSlot(position: Int) = "Position ${number(position)}"
    override val surahOrderNeedsReview = "Révisez l’ordre des sourates et réessayez"

    override val close = "Fermer"
    override fun correctAnswerIs(answer: String) = "Bonne réponse\u00A0: $answer"
    override val nextLevel = "Niveau suivant"
    override val autoPlayNotice = "La récitation se lance automatiquement"
    override val turnOff = "Désactiver"
    override val autoPlayDescription = "Lancer la récitation automatiquement"
    override val autoAdvanceLabel = "Passer automatiquement à la suite"
    override val autoAdvanceNote = "Désactivé\u00A0: la réponse reste affichée jusqu’à ce que vous touchiez Suivant"
    override val holdOnTouchLabel = "Garder la réponse au toucher"
    override val holdOnTouchNote = "Si vous touchez les options après une réponse, elle reste affichée jusqu’à ce que vous touchiez Suivant"
    override val correctDelayLabel = "Délai après une bonne réponse"
    override val wrongDelayLabel = "Délai après une mauvaise réponse"
    override fun seconds(tenths: Int) = "${number(tenths / 10)},${number(tenths % 10)}\u00A0s"
    override val settingsAppSection = "Application"
    override val settingsQuranTextSection = "Texte du Coran"
    override val settingsQuizSection = "Quiz"
    override val themeLabel = "Thème"
    override val reciterLabel = "Récitateur"
    override fun themeName(mode: ThemeMode) = when (mode) {
        ThemeMode.System -> "Selon le système"
        ThemeMode.Light -> "Clair"
        ThemeMode.Dark -> "Sombre"
    }
    override fun pageInEdition(page: Int, edition: String) = "Page ${number(page)} · $edition"
    override val leaveRoundTitle = "Quitter cette manche\u202F?"
    override val leaveRoundBody = "Vos réponses jusqu’ici sont conservées."
    override val leave = "Quitter"
    override val keepPlaying = "Continuer à jouer"
    override val continueLabel = "Continuer"
    override val upNext = "À suivre"
    override val levelsMastered = "niveaux maîtrisés"
    override fun masteryRule(mastery: Int, questions: Int) = "Maîtriser un niveau\u00A0: ${number(mastery)} bonnes réponses sur ${number(questions)}"
    override val quickGame = "Partie rapide"
    override val welcomeTitle = "Nouveau ici\u202F?"
    override val welcomeBody = "Découvrez le fonctionnement des types de questions et des modes de jeu avant votre première manche."
    override fun mushafEditionNote(edition: MushafEdition) = "Pages de l’édition de Médine de ${number(edition.hijriYear)} H"
    override val unavailableTapToRetry = "Chargement impossible. Touchez pour réessayer."
    override fun styleNotOffered(style: String) = "«\u00A0$style\u00A0» n’est pas proposé dans ce mode\u00A0: avec seulement deux réponses, il n’y a pas de versets semblables."
    override fun surahNumbers(first: Int, last: Int) =
        if (first == last) "Sourate ${number(first)}" else "Sourates ${number(first)}–${number(last)}"
    override val reviewWeakSurahs = "Réviser les sourates les plus faibles"
    override val tierFew = "Peu de réponses"
    override val guessingLevel = "Au hasard"
    override fun streakAtRisk(remaining: Int) = "Encore ${questionsCount(remaining)} aujourd’hui pour garder votre série"
    override fun answersSoFar(n: Int) = "${questionsCount(n)} jusqu’ici"
    override val resetSurah = "Réinitialiser cette sourate"
    override fun resetSurahQuestion(name: String) = "Réinitialiser la sourate $name\u202F?"
    override val resetSurahBody = "Cela efface les réponses de cette sourate. Vos autres statistiques sont conservées."
    override val reset = "Réinitialiser"
    override val practiseNextWeak = "S’entraîner sur la prochaine sourate faible"
    override val customLevels = "Niveaux personnalisés"
    override val customLevelsHint = "Choisissez les sourates ou les juz’ à réviser."
    override val newCustomLevel = "Nouveau niveau personnalisé"
    override val editCustomLevel = "Modifier le niveau personnalisé"
    override val customLevelName = "Nom (facultatif)"
    override val juzTab = "Juz’"
    override val save = "Enregistrer"
    override val edit = "Modifier"
    override val delete = "Supprimer"
    override fun levelSection(section: LevelSection) = when (section) {
        LevelSection.Short -> "Sourates courtes"
        LevelSection.Middle -> "Sourates moyennes"
        LevelSection.Long -> "Sourates longues"
        LevelSection.Whole -> "Coran entier"
    }
    override fun showMastered(count: Int) = "Afficher les niveaux maîtrisés (${number(count)})"
    override val hideMastered = "Masquer les niveaux maîtrisés"
    override val done = "Terminé"
    override val moveUp = "Monter"
    override val moveDown = "Descendre"
    override val customLevelExists = "Un niveau personnalisé avec cette sélection existe déjà."
    override fun customLevelOneSurah(styleTitle: String) = "Dans une seule sourate\u00A0: non proposé dans $styleTitle."
    override fun deleteCustomLevelQuestion(name: String) = "Supprimer «\u00A0$name\u00A0»\u00A0?"
    override val deleteCustomLevelBody = "Ses meilleurs scores sont aussi supprimés. Les parties déjà jouées restent dans l’historique."
    override val settingsRemindersSection = "Rappels"
    override val reminderLabel = "Rappel quotidien"
    override val reminderTimeLabel = "Heure"
    override val reminderDaysLabel = "Jours de rappel"
    override val streakReminderLabel = "Rappel de série"
    override val streakReminderNote = "Seulement s’il manque encore les questions du jour"
    override val notificationsBlocked = "Les notifications de Hafiz sont désactivées dans les réglages du système."
    override val openNotificationSettings = "Ouvrir les réglages"
    override val reminderTitle = "C’est l’heure de réviser"
    override val reminderBody = "Quelques questions gardent votre mémorisation vivante."
    override val streakReminderTitle = "Gardez votre série"
    override val amMarker = "AM"
    override val pmMarker = "PM"
    override fun weekdayShort(day: Weekday) = when (day) {
        Weekday.Monday -> "Lu"
        Weekday.Tuesday -> "Ma"
        Weekday.Wednesday -> "Me"
        Weekday.Thursday -> "Je"
        Weekday.Friday -> "Ve"
        Weekday.Saturday -> "Sa"
        Weekday.Sunday -> "Di"
    }
    override fun weekdayName(day: Weekday) = when (day) {
        Weekday.Monday -> "lundi"
        Weekday.Tuesday -> "mardi"
        Weekday.Wednesday -> "mercredi"
        Weekday.Thursday -> "jeudi"
        Weekday.Friday -> "vendredi"
        Weekday.Saturday -> "samedi"
        Weekday.Sunday -> "dimanche"
    }
}
