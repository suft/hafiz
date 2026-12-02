package suft.android.hafiz.ui.i18n

import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.LevelSection
import suft.android.hafiz.domain.MushafEdition
import suft.android.hafiz.domain.ThemeMode
import suft.android.hafiz.domain.Weekday

object SpanishStrings : Strings {
    override val language = AppLanguage.Spanish

    override fun percent(value: Int) = "${number(value)}\u00A0%"

    override val appName = "Hafiz"
    override val back = "Atrás"
    override val loadingQuran = "Cargando el Corán…"
    override val loadFailed = "Hafiz no pudo cargar sus datos. Reinstala la aplicación."
    override val tagline = "Pon a prueba tu memorización del Sagrado Corán"
    override fun styleTitle(style: GameStyle) = when (style) {
        GameStyle.GuessSurah -> "Adivina la sura"
        GameStyle.NextAyah -> "Siguiente aleya"
        GameStyle.AyahPosition -> "¿Dónde está la aleya?"
    }

    override fun styleSubtitle(style: GameStyle) = when (style) {
        GameStyle.GuessSurah -> "Lee la aleya y elige su sura"
        GameStyle.NextAyah -> "Elige la aleya que sigue"
        GameStyle.AyahPosition -> "Lee la aleya y elige la página del mushaf de Medina donde empieza: derecha o izquierda"
    }

    override fun gameModeTitle(mode: GameMode) = when (mode) {
        GameMode.Regular -> "Normal"
        GameMode.Survival -> "Supervivencia"
        GameMode.Mutashabihat -> "Mutashabihat"
    }

    override fun gameModeSubtitle(mode: GameMode) = when (mode) {
        GameMode.Regular -> "Rondas de duración fija; domina todos los niveles"
        GameMode.Survival -> "Preguntas sin fin; un error termina la partida"
        GameMode.Mutashabihat -> "Preguntas de todo el Corán con trampas de aleyas parecidas (mutashabihat); tres errores terminan la partida"
    }

    override val chooseStyle = "Elige un tipo de pregunta"
    override val best = "mejor"
    override fun questionNumber(n: Int) = "Pregunta ${number(n)}"
    override fun livesLeft(n: Int) = "Vidas restantes: ${number(n)}"
    override val gameOver = "Fin de la partida"
    override fun survivalResult(score: Int) = "Aciertos seguidos: ${number(score)}"
    override fun livesResult(score: Int, answered: Int) =
        "${number(score)} ${if (score == 1) "acierto" else "aciertos"} de ${questionsCount(answered)}"
    override fun longestStreak(n: Int) = "Racha más larga: ${number(n)}"
    override fun bestScore(n: Int) = "Mejor puntuación: ${number(n)}"
    override fun gamesPlayed(n: Int) = "Partidas jugadas: ${number(n)}"
    override fun averageScore(n: Int) = "Puntuación media: ${number(n)}"
    override val noGamesYet = "Aún no hay partidas"
    override fun shareRunText(score: Int, levelName: String, modeTitle: String, styleTitle: String) =
        "He logrado ${number(score)} en el modo $modeTitle, nivel «$levelName», del quiz del Corán «$appName – $styleTitle»"

    override val mastered = "dominado"
    override val statistics = "Estadísticas"
    override val statisticsHint = "Mira qué suras necesitan más repaso"
    override val play = "Jugar"
    override val playHint = "Elige un modo de juego, un tipo de pregunta y un nivel"
    override val gameModes = "Modos de juego"
    override val howToPlay = "Cómo jugar"
    override val howToPlayHint = "Conoce los tipos de pregunta, los modos de juego, los niveles y los ajustes"
    override val guideStylesHeading = "Tipos de pregunta"
    override val guideLevelsHeading = "Niveles y dominio"
    override val guideLevels =
        "Cada tipo de pregunta tiene niveles que abarcan distintas partes del Corán, desde las suras cortas hasta el Corán completo. " +
            "El modo Normal guarda tu mejor ronda en cada nivel y Supervivencia tu mejor partida en cada nivel. " +
            "También puedes crear niveles personalizados con las suras o los juz' que elijas (sobre la lista de niveles). " +
            "Mutashabihat no tiene niveles: sus preguntas proceden de todo el Corán."
    override fun guideMastery(styleTitle: String, questions: Int, mastery: Int) =
        "$styleTitle: una ronda normal tiene ${questionsCount(questions)}; una puntuación de ${number(mastery)} o más domina el nivel."
    override val guideStatsHeading = "Estadísticas y repaso"
    override val guideStats =
        "Las estadísticas muestran tu precisión y las suras que necesitan repaso. Inicia una ronda de repaso de una sola sura desde las estadísticas, o con «Repasar las suras más débiles». " +
            "Un día cuenta para tu racha tras ${number(10)} respuestas; se perdona un día perdido."
    override val guideSettings
        get() = "El engranaje de la parte superior del menú principal cambia el idioma de la app y el mushaf que usa " +
            "${styleTitle(GameStyle.AyahPosition)}: la ${mushafEditionName(MushafEdition.V1).replaceFirstChar { it.lowercase() }}, la predeterminada, o la " +
            "${mushafEditionName(MushafEdition.V2).replaceFirstChar { it.lowercase() }}. Algunas aleyas empiezan en un lugar distinto en cada edición; " +
            "las puntuaciones se comparten entre ambas." +
            " También ajusta el tamaño del texto del Corán en las preguntas y las respuestas." +
            " También elige el tema y el recitador, si las recitaciones se reproducen y las preguntas avanzan solas, y cuánto tiempo queda visible la respuesta antes de la siguiente pregunta." +
            " También puede recordarte a la hora y los días que elijas, y avisarte cuando aún te falten las preguntas de hoy para tu racha."
    override val guideRevelationSource =
        "Las respuestas siguen el Mushaf de Medina, como en quran.com. Los sabios discrepan sobre algunas suras."
    override fun statisticsSummary(percent: Int, total: Int) =
        "Precisión ${percent(percent)} en ${questionsCount(total)}"

    override val languageLabel = "Idioma"
    override val settings = "Ajustes"
    override val mushafEditionLabel get() = "Mushaf para «${styleTitle(GameStyle.AyahPosition)}»"

    override fun mushafEditionName(edition: MushafEdition) = when (edition) {
        MushafEdition.V1 -> "Edición de ${number(edition.hijriYear)} H (v1)"
        MushafEdition.V2 -> "Edición de ${number(edition.hijriYear)} H (v2)"
    }
    override val quranFontSizeLabel = "Tamaño del texto del Corán"
    override val decreaseFontSize = "Reducir el texto"
    override val increaseFontSize = "Ampliar el texto"
    override val credits = "Créditos"
    override val creditsQuranText = "Texto del Corán"
    override val creditsRecitations = "Recitaciones"
    override val creditsMutashabihat = "Mutashabihat"
    override val creditsMushafLayout = "Posiciones de las aleyas en el mushaf"
    override val creditsTanzil = "Tanzil Project"
    override val creditsAswaatulQurraa = "Aswaatul Qurraa"
    override val creditsDeveloper = "Desarrollador"
    override val developerName = "Sufien Tout"
    override val creditsInspiredBy = "Inspirado en"
    override val privacyPolicy = "Política de privacidad"
    override val creditsSourcesHeading = "Fuentes"
    override val creditsPeopleHeading = "Personas"
    override val creditsLicencesHeading = "Licencias y privacidad"
    override val creditsTanzilLicence = "CC BY 3.0, sin modificar (las opciones de respuesta ocultan el signo de postración ۩)"
    override val creditsMushafEditions get() = "Ediciones de ${number(MushafEdition.V1.hijriYear)} H y ${number(MushafEdition.V2.hijriYear)} H"
    override val creditsIcons = "Iconos"
    override val creditsMitLicence = "Licencia MIT"
    override val opensInBrowser = "Se abre en el navegador"
    override val creditsFonts = "Tipografías"
    override val creditsOflLicence = "SIL Open Font License 1.1"
    override val creditsSourceCode = "Código fuente"
    override val noBrowser = "Ninguna app de este dispositivo puede abrir enlaces"
    override val versionCopied = "Versión copiada"
    override val copyVersion = "Copiar versión"
    override fun versionLabel(version: String) = "Versión $version"
    override fun totalPoints(points: Int) = "Puntos totales: ${number(points)}"
    override fun masteredCount(mastered: Int, total: Int) = "${number(mastered)} de ${number(total)} dominados"
    override val start = "Empezar"
    override fun questionProgress(current: Int, total: Int) = "Pregunta ${number(current)} de ${number(total)}"
    override val next = "Siguiente"
    override fun points(score: Int) = "Puntos: ${number(score)}"
    override val whichSurah = "¿De qué sura es esta aleya?"
    override val whatIsNextAyah = "¿Cuál es la siguiente aleya?"
    override val whereIsAyah = "¿Dónde empieza esta aleya en el mushaf?"
    override fun optionMarker(index: Int) = listOf("A", "B", "C", "D")[index]
    override val pause = "Pausa"
    override val listen = "Escuchar"
    override val chooseReciter = "Elegir recitador"
    override val autoPlay = "Auto"
    override val correctAnswer = "Respuesta correcta"
    override val wrongAnswer = "Respuesta incorrecta"
    override val resultTitle = "Resultado"
    override val perfectScore = "¡Masha'Allah! Puntuación perfecta"
    override val levelMastered = "¡Bien hecho! Has dominado este nivel"
    override val keepReviewing = "Bien, sigue repasando para dominarlo"
    override val needsReview = "Este nivel necesita más repaso"
    override val surahReviewMastered = "¡Buena ronda!"
    override val surahNeedsReview = "Esta sura necesita más repaso"
    override fun newRecord(previous: Int) = "¡Nuevo récord! (anterior: ${number(previous)})"
    override val shareResult = "Compartir resultado"
    override val retry = "Reintentar"
    override val mainMenu = "Menú principal"
    override fun shareScoreText(score: Int, total: Int, levelName: String, styleTitle: String) =
        "He logrado ${number(score)} de ${number(total)} en el nivel «$levelName» del quiz del Corán «$appName – $styleTitle»"

    override val playbackFailed = "No se pudo cargar la recitación. Comprueba tu conexión a internet."
    override val playbackFailedAutoPlayOff =
        "No se pudo cargar la recitación, así que se desactivó la reproducción automática. Comprueba tu conexión a internet."
    override val clearStatistics = "Borrar estadísticas"
    override val clearStatisticsQuestion = "¿Borrar las estadísticas?"
    override val clearStatisticsBody =
        "Se eliminan el historial de respuestas de cada sura, la precisión por tipo de pregunta, las rachas de días y de aciertos, " +
            "el historial de rondas, y las partidas jugadas, las medias y las rachas más largas de Supervivencia y Mutashabihat. " +
            "Se conserva tu mejor puntuación en cada nivel."
    override val clear = "Borrar"
    override val cancel = "Cancelar"
    override val statisticsEmpty = "Responde algunas preguntas para ver aquí las suras que necesitan repaso."
    override val noMistakes = "Ningún error hasta ahora."
    override fun nothingToReview(percent: Int) = "Nada que repasar: todas las suras practicadas están en el ${percent(percent)} o más."
    override val surahsToReview = "Suras que necesitan repaso"
    override val accuracy = "Precisión"
    override fun correctAnswers(n: Int) = "Respuestas correctas: ${number(n)}"
    override fun wrongAnswers(n: Int) = "Respuestas incorrectas: ${number(n)}"
    override fun rankedSurah(rank: Int, name: String) = "${number(rank)}. Sura $name"
    override fun surahCounts(correct: Int, wrong: Int) =
        "${number(correct)} ${if (correct == 1) "correcta" else "correctas"} · ${number(wrong)} ${if (wrong == 1) "incorrecta" else "incorrectas"}"
    override val tabOverview = "Resumen"
    override val tabSurahs = "Suras"
    override val tabActivity = "Actividad"
    override val noAnswersYet = "Aún no hay respuestas"
    override val styleAccuracySinceUpdate = "La precisión por tipo cuenta las respuestas dadas desde esta actualización; las anteriores solo figuran en la precisión global."
    override val surahMap = "Mapa de suras"
    override fun surahsPractised(n: Int, total: Int) = "${number(n)} de ${number(total)} suras practicadas"
    override val tierNotPractised = "Sin practicar"
    override val tierWeak = "Necesita repaso"
    override val tierFair = "Bien"
    override val tierStrong = "Sólida"
    override val strongestSurahs = "Suras más sólidas"
    override val practice = "Practicar"
    override val notPractisedYet = "Aún sin practicar"
    override val currentStreak = "Racha de días actual"
    override val bestStreak = "Mejor racha de días"
    override val questionsToday = "Preguntas de hoy"
    override val roundsCompleted = "Rondas completadas"
    override val currentRun = "Aciertos seguidos"
    override val bestRun = "Mejor racha de aciertos"
    override val scoreTrend = "Evolución de la puntuación"
    override val recentRounds = "Rondas terminadas"
    override val noRoundsYet = "Termina una ronda para ver aquí tu historial."
    override fun daysAgo(days: Int) = when (days) {
        0 -> "Hoy"
        1 -> "Ayer"
        else -> "Hace ${number(days)} días"
    }
    override fun questionsCount(n: Int) = if (n == 1) "${number(n)} pregunta" else "${number(n)} preguntas"
    override fun surahCell(name: String, tier: String, percent: Int?) =
        "Sura $name, $tier" + (percent?.let { ", ${percent(it)}" } ?: "")
    override fun scoreTrendDescription(first: Int, last: Int) =
        "Evolución de la puntuación: del ${percent(first)} en la ronda más antigua al ${percent(last)} en la más reciente"
    override val notMastered = "no dominado"
    override val levelsList = "Niveles"
    override val revelationTitle = "Mequí o Mediní"
    override val revelationSubtitle = "Cinco suras: indica si cada una fue revelada en La Meca o en Medina"
    override val revelationQuestion = "¿Dónde fue revelada esta sura?"
    override fun revelationSurah(name: String) = "Sura $name"
    override val makki = "Mequí"
    override val madani = "Mediní"
    override val quickGameGood = "¡Bien hecho! Sigue para lograr la puntuación perfecta"
    override val revelationNeedsReview = "Repasa dónde fueron reveladas las suras e inténtalo de nuevo"
    override val surahOrderTitle = "Orden de las suras"
    override val surahOrderSubtitle = "Cinco rondas: ordena cuatro suras según el mushaf"
    override val surahOrderQuestion = "Toca las suras en el orden del mushaf"
    override fun surahOrderAnswer(order: String) = "Orden del mushaf: $order"
    override fun surahOrderSlot(position: Int) = "Posición ${number(position)}"
    override val surahOrderNeedsReview = "Repasa el orden de las suras e inténtalo de nuevo"

    override val close = "Cerrar"
    override fun correctAnswerIs(answer: String) = "Respuesta correcta: $answer"
    override val nextLevel = "Siguiente nivel"
    override val autoPlayNotice = "La recitación se reproduce automáticamente"
    override val turnOff = "Desactivar"
    override val autoPlayDescription = "Reproducir la recitación automáticamente"
    override val autoAdvanceLabel = "Avanzar automáticamente"
    override val autoAdvanceNote = "Desactivado: la respuesta se queda en pantalla hasta que pulses Siguiente"
    override val holdOnTouchLabel = "Mantener la respuesta al tocar"
    override val holdOnTouchNote = "Si tocas las opciones tras responder, la respuesta se queda en pantalla hasta que pulses Siguiente"
    override val correctDelayLabel = "Espera tras una respuesta correcta"
    override val wrongDelayLabel = "Espera tras una respuesta incorrecta"
    override fun seconds(tenths: Int) = "${number(tenths / 10)},${number(tenths % 10)}\u00A0s"
    override val settingsAppSection = "Aplicación"
    override val settingsQuranTextSection = "Texto del Corán"
    override val settingsQuizSection = "Preguntas"
    override val themeLabel = "Tema"
    override val reciterLabel = "Recitador"
    override fun themeName(mode: ThemeMode) = when (mode) {
        ThemeMode.System -> "Según el sistema"
        ThemeMode.Light -> "Claro"
        ThemeMode.Dark -> "Oscuro"
    }
    override fun pageInEdition(page: Int, edition: String) = "Página ${number(page)} · $edition"
    override val leaveRoundTitle = "¿Salir de esta ronda?"
    override val leaveRoundBody = "Tus respuestas hasta ahora se conservan."
    override val leave = "Salir"
    override val keepPlaying = "Seguir jugando"
    override val continueLabel = "Continuar"
    override val upNext = "A continuación"
    override val levelsMastered = "niveles dominados"
    override fun masteryRule(mastery: Int, questions: Int) = "Dominar un nivel: ${number(mastery)} de ${number(questions)} correctas"
    override val quickGame = "Partida rápida"
    override val welcomeTitle = "¿Eres nuevo?"
    override val welcomeBody = "Mira cómo funcionan los tipos de pregunta y los modos de juego antes de tu primera ronda."
    override fun mushafEditionNote(edition: MushafEdition) = "Páginas de la edición de Medina de ${number(edition.hijriYear)} H"
    override val unavailableTapToRetry = "No se pudo cargar. Pulsa para intentarlo de nuevo."
    override fun styleNotOffered(style: String) = "«$style» no se ofrece en este modo: con solo dos respuestas no hay aleyas parecidas."
    override fun surahNumbers(first: Int, last: Int) =
        if (first == last) "Sura ${number(first)}" else "Suras ${number(first)}–${number(last)}"
    override val reviewWeakSurahs = "Repasar las suras más débiles"
    override val tierFew = "Pocas respuestas"
    override val guessingLevel = "Adivinar al azar"
    override fun streakAtRisk(remaining: Int) =
        "Te ${if (remaining == 1) "queda" else "quedan"} ${questionsCount(remaining)} hoy para mantener tu racha"
    override fun answersSoFar(n: Int) = "${questionsCount(n)} respondidas hasta ahora"
    override val resetSurah = "Restablecer esta sura"
    override fun resetSurahQuestion(name: String) = "¿Restablecer la sura $name?"
    override val resetSurahBody = "Esto borra las respuestas de esta sura. El resto de tus estadísticas se conserva."
    override val reset = "Restablecer"
    override val practiseNextWeak = "Practicar la siguiente sura débil"
    override val customLevels = "Niveles personalizados"
    override val customLevelsHint = "Elige las suras o los juz' que quieres practicar."
    override val newCustomLevel = "Nuevo nivel personalizado"
    override val editCustomLevel = "Editar nivel personalizado"
    override val customLevelName = "Nombre (opcional)"
    override val juzTab = "Juz'"
    override val save = "Guardar"
    override val edit = "Editar"
    override val delete = "Eliminar"
    override fun levelSection(section: LevelSection) = when (section) {
        LevelSection.Short -> "Suras cortas"
        LevelSection.Middle -> "Suras medianas"
        LevelSection.Long -> "Suras largas"
        LevelSection.Whole -> "Corán completo"
    }
    override fun showMastered(count: Int) = "Mostrar dominados (${number(count)})"
    override val hideMastered = "Ocultar dominados"
    override val done = "Listo"
    override val moveUp = "Subir"
    override val moveDown = "Bajar"
    override val customLevelExists = "Ya existe un nivel personalizado con esta selección."
    override fun customLevelOneSurah(styleTitle: String) = "Dentro de una sola sura: no se ofrece en $styleTitle."
    override fun deleteCustomLevelQuestion(name: String) = "¿Eliminar «$name»?"
    override val deleteCustomLevelBody = "También se eliminan sus mejores puntuaciones. Las rondas jugadas siguen en tu historial."
    override val settingsRemindersSection = "Recordatorios"
    override val reminderLabel = "Recordatorio diario"
    override val reminderTimeLabel = "Hora"
    override val reminderDaysLabel = "Días del recordatorio"
    override val streakReminderLabel = "Recordatorio de racha"
    override val streakReminderNote = "Solo si aún faltan las preguntas de hoy"
    override val notificationsBlocked = "Las notificaciones de Hafiz están desactivadas en los ajustes del sistema."
    override val openNotificationSettings = "Abrir ajustes"
    override val reminderTitle = "Hora de repasar"
    override val reminderBody = "Unas pocas preguntas mantienen fresca tu memorización."
    override val streakReminderTitle = "Mantén tu racha"
    override val amMarker = "a. m."
    override val pmMarker = "p. m."
    override fun weekdayShort(day: Weekday) = when (day) {
        Weekday.Monday -> "Lu"
        Weekday.Tuesday -> "Ma"
        Weekday.Wednesday -> "Mi"
        Weekday.Thursday -> "Ju"
        Weekday.Friday -> "Vi"
        Weekday.Saturday -> "Sá"
        Weekday.Sunday -> "Do"
    }
    override fun weekdayName(day: Weekday) = when (day) {
        Weekday.Monday -> "lunes"
        Weekday.Tuesday -> "martes"
        Weekday.Wednesday -> "miércoles"
        Weekday.Thursday -> "jueves"
        Weekday.Friday -> "viernes"
        Weekday.Saturday -> "sábado"
        Weekday.Sunday -> "domingo"
    }
}
