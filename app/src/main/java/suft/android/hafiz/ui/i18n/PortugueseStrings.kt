package suft.android.hafiz.ui.i18n

import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.LevelSection
import suft.android.hafiz.domain.MushafEdition
import suft.android.hafiz.domain.ThemeMode
import suft.android.hafiz.domain.Weekday

object PortugueseStrings : Strings {
    override val language = AppLanguage.Portuguese

    override fun percent(value: Int) = "${number(value)}%"

    override val appName = "Hafiz"
    override val back = "Voltar"
    override val loadingQuran = "Carregando o Alcorão…"
    override val loadFailed = "O Hafiz não conseguiu carregar seus dados. Reinstale o app."
    override val tagline = "Teste sua memorização do Sagrado Alcorão"
    override fun styleTitle(style: GameStyle) = when (style) {
        GameStyle.GuessSurah -> "Adivinhe a surata"
        GameStyle.NextAyah -> "Próximo versículo"
        GameStyle.AyahPosition -> "Onde está o versículo?"
    }

    override fun styleSubtitle(style: GameStyle) = when (style) {
        GameStyle.GuessSurah -> "Leia o versículo e escolha sua surata"
        GameStyle.NextAyah -> "Escolha o versículo que vem a seguir"
        GameStyle.AyahPosition -> "Leia o versículo e escolha a página do mushaf de Medina em que ele começa: direita ou esquerda"
    }

    override fun gameModeTitle(mode: GameMode) = when (mode) {
        GameMode.Regular -> "Normal"
        GameMode.Survival -> "Sobrevivência"
        GameMode.Mutashabihat -> "Mutashabihat"
    }

    override fun gameModeSubtitle(mode: GameMode) = when (mode) {
        GameMode.Regular -> "Rodadas de tamanho fixo; domine cada nível"
        GameMode.Survival -> "Perguntas sem fim; um erro encerra o jogo"
        GameMode.Mutashabihat ->
            "Perguntas de todo o Alcorão com versículos parecidos como armadilha (mutashabihat); três erros encerram o jogo"
    }

    override val chooseStyle = "Escolha um estilo de pergunta"
    override val best = "melhor"
    override fun questionNumber(n: Int) = "Pergunta ${number(n)}"
    override fun livesLeft(n: Int) = "Vidas restantes: ${number(n)}"
    override val gameOver = "Fim de jogo"
    override fun survivalResult(score: Int) = "Acertos seguidos: ${number(score)}"
    override fun livesResult(score: Int, answered: Int) =
        "${number(score)} ${if (score == 1) "acerto" else "acertos"} em ${questionsCount(answered)}"
    override fun longestStreak(n: Int) = "Maior sequência: ${number(n)}"
    override fun bestScore(n: Int) = "Melhor pontuação: ${number(n)}"
    override fun gamesPlayed(n: Int) = "Partidas jogadas: ${number(n)}"
    override fun averageScore(n: Int) = "Pontuação média: ${number(n)}"
    override val noGamesYet = "Nenhuma partida ainda"
    override fun shareRunText(score: Int, levelName: String, modeTitle: String, styleTitle: String) =
        "Fiz ${number(score)} pontos no modo $modeTitle no nível “$levelName” do quiz do Alcorão “$appName – $styleTitle”"

    override val mastered = "dominado"
    override val statistics = "Estatísticas"
    override val statisticsHint = "Veja quais suratas precisam de mais revisão"
    override val play = "Jogar"
    override val playHint = "Escolha um modo de jogo, depois um estilo de pergunta e um nível"
    override val gameModes = "Modos de jogo"
    override val howToPlay = "Como jogar"
    override val howToPlayHint = "Conheça os estilos de pergunta, modos de jogo, níveis e configurações"
    override val guideStylesHeading = "Estilos de pergunta"
    override val guideLevelsHeading = "Níveis e domínio"
    override val guideLevels =
        "Cada estilo de pergunta tem níveis que cobrem partes diferentes do Alcorão, das suratas curtas até o Alcorão inteiro. " +
            "O modo Normal guarda sua melhor rodada em cada nível e o modo Sobrevivência sua melhor partida em cada nível. " +
            "Você também pode criar níveis personalizados com as suratas ou os juz' que escolher (acima da lista de níveis). " +
            "O Mutashabihat não tem níveis: as perguntas vêm de todo o Alcorão."
    override fun guideMastery(styleTitle: String, questions: Int, mastery: Int) =
        "$styleTitle: uma rodada Normal tem ${questionsCount(questions)}; uma pontuação de ${number(mastery)} ou mais domina o nível."
    override val guideStatsHeading = "Estatísticas e revisão"
    override val guideStats =
        "As estatísticas mostram sua precisão e as suratas que precisam de revisão. Inicie uma rodada de revisão de uma única surata pelas estatísticas, ou com “Revisar as suratas mais fracas”. " +
            "Um dia conta para a sua sequência após ${number(10)} respostas; um dia perdido é perdoado."
    override val guideSettings
        get() = "A engrenagem no alto do menu principal muda o idioma do app e o mushaf usado em " +
            "${styleTitle(GameStyle.AyahPosition)}: a ${mushafEditionName(MushafEdition.V1).replaceFirstChar { it.lowercase() }}, a padrão, ou a " +
            "${mushafEditionName(MushafEdition.V2).replaceFirstChar { it.lowercase() }}. Alguns versículos começam em lugares diferentes em cada edição; " +
            "as pontuações são compartilhadas entre as duas." +
            " Ela também ajusta o tamanho do texto do Alcorão nas perguntas e nas respostas." +
            " Ela também permite escolher o tema e o recitador, se as recitações tocam e as perguntas avançam sozinhas, e quanto tempo a resposta fica na tela antes da próxima pergunta." +
            " Também pode lembrar você no horário e nos dias que escolher, e avisar quando ainda faltarem as perguntas de hoje para a sua sequência."
    override val guideRevelationSource =
        "As respostas seguem o Mushaf de Medina, como no quran.com. Os sábios divergem sobre algumas suratas."
    override fun statisticsSummary(percent: Int, total: Int) =
        "Precisão de ${percent(percent)} em ${questionsCount(total)}"

    override val languageLabel = "Idioma"
    override val settings = "Configurações"
    override val mushafEditionLabel get() = "Mushaf para “${styleTitle(GameStyle.AyahPosition)}”"

    override fun mushafEditionName(edition: MushafEdition) = when (edition) {
        MushafEdition.V1 -> "Edição de ${number(edition.hijriYear)} H (v1)"
        MushafEdition.V2 -> "Edição de ${number(edition.hijriYear)} H (v2)"
    }
    override val quranFontSizeLabel = "Tamanho do texto do Alcorão"
    override val decreaseFontSize = "Diminuir o texto"
    override val increaseFontSize = "Aumentar o texto"
    override val credits = "Créditos"
    override val creditsQuranText = "Texto do Alcorão"
    override val creditsRecitations = "Recitações"
    override val creditsMutashabihat = "Mutashabihat"
    override val creditsMushafLayout = "Posições dos versículos no mushaf"
    override val creditsTanzil = "Tanzil Project"
    override val creditsAswaatulQurraa = "Aswaatul Qurraa"
    override val creditsDeveloper = "Desenvolvedor"
    override val developerName = "Sufien Tout"
    override val creditsInspiredBy = "Inspirado por"
    override val privacyPolicy = "Política de privacidade"
    override val creditsSourcesHeading = "Fontes"
    override val creditsPeopleHeading = "Pessoas"
    override val creditsLicencesHeading = "Licenças e privacidade"
    override val creditsTanzilLicence =
        "CC BY 3.0, usado sem modificações (as opções de resposta ocultam o sinal de prostração ۩)"
    override val creditsMushafEditions
        get() = "Edições de ${number(MushafEdition.V1.hijriYear)} H e ${number(MushafEdition.V2.hijriYear)} H"
    override val creditsIcons = "Ícones"
    override val creditsMitLicence = "Licença MIT"
    override val opensInBrowser = "Abre no seu navegador"
    override val creditsFonts = "Fontes tipográficas"
    override val creditsOflLicence = "SIL Open Font License 1.1"
    override val creditsSourceCode = "Código-fonte"
    override val noBrowser = "Nenhum app deste aparelho consegue abrir links"
    override val versionCopied = "Versão copiada"
    override val copyVersion = "Copiar versão"
    override fun versionLabel(version: String) = "Versão $version"
    override fun totalPoints(points: Int) = "Total de pontos: ${number(points)}"
    override fun masteredCount(mastered: Int, total: Int) = "${number(mastered)} de ${number(total)} dominados"
    override val start = "Começar"
    override fun questionProgress(current: Int, total: Int) = "Pergunta ${number(current)} de ${number(total)}"
    override val next = "Avançar"
    override fun points(score: Int) = "Pontos: ${number(score)}"
    override val whichSurah = "De qual surata é este versículo?"
    override val whatIsNextAyah = "Qual é o próximo versículo?"
    override val whereIsAyah = "Onde este versículo começa no mushaf?"
    override fun optionMarker(index: Int) = listOf("A", "B", "C", "D")[index]
    override val pause = "Pausar"
    override val listen = "Ouvir"
    override val chooseReciter = "Escolher recitador"
    override val autoPlay = "Auto"
    override val correctAnswer = "Resposta correta"
    override val wrongAnswer = "Resposta errada"
    override val resultTitle = "Resultado"
    override val perfectScore = "Masha'Allah! Pontuação perfeita"
    override val levelMastered = "Muito bem! Você dominou este nível"
    override val keepReviewing = "Bom, continue revisando para dominá-lo"
    override val needsReview = "Este nível precisa de mais revisão"
    override val surahReviewMastered = "Boa rodada!"
    override val surahNeedsReview = "Esta surata precisa de mais revisão"
    override fun newRecord(previous: Int) = "Novo recorde! (anterior: ${number(previous)})"
    override val shareResult = "Compartilhar resultado"
    override val retry = "Tentar de novo"
    override val mainMenu = "Menu principal"
    override fun shareScoreText(score: Int, total: Int, levelName: String, styleTitle: String) =
        "Fiz ${number(score)} de ${number(total)} no nível “$levelName” do quiz do Alcorão “$appName – $styleTitle”"

    override val playbackFailed = "Não foi possível carregar a recitação. Verifique sua conexão com a internet."
    override val playbackFailedAutoPlayOff =
        "Não foi possível carregar a recitação, então a reprodução automática foi desativada. " +
            "Verifique sua conexão com a internet."
    override val clearStatistics = "Apagar estatísticas"
    override val clearStatisticsQuestion = "Apagar estatísticas?"
    override val clearStatisticsBody =
        "Isso apaga o histórico de respostas de todas as suratas, a precisão por estilo de pergunta, as sequências de dias " +
            "e de acertos, o histórico de rodadas e as partidas jogadas, médias e maiores sequências dos modos " +
            "Sobrevivência e Mutashabihat. " +
            "Sua melhor pontuação em cada nível é mantida."
    override val clear = "Apagar"
    override val cancel = "Cancelar"
    override val statisticsEmpty = "Responda algumas perguntas para ver aqui as suratas que precisam de revisão."
    override val noMistakes = "Nenhum erro até agora."
    override fun nothingToReview(percent: Int) = "Nada para revisar: todas as suratas praticadas estão em ${percent(percent)} ou mais."
    override val surahsToReview = "Suratas que precisam de revisão"
    override val accuracy = "Precisão"
    override fun correctAnswers(n: Int) = "Respostas corretas: ${number(n)}"
    override fun wrongAnswers(n: Int) = "Respostas erradas: ${number(n)}"
    override fun rankedSurah(rank: Int, name: String) = "${number(rank)}. Surata $name"
    override fun surahCounts(correct: Int, wrong: Int) =
        "${number(correct)} ${if (correct == 1) "certa" else "certas"} · ${number(wrong)} ${if (wrong == 1) "errada" else "erradas"}"
    override val tabOverview = "Resumo"
    override val tabSurahs = "Suratas"
    override val tabActivity = "Atividade"
    override val noAnswersYet = "Nenhuma resposta ainda"
    override val styleAccuracySinceUpdate =
        "A precisão por estilo conta as respostas dadas desde esta atualização; as mais antigas entram só na precisão geral."
    override val surahMap = "Mapa das suratas"
    override fun surahsPractised(n: Int, total: Int) = "${number(n)} de ${number(total)} suratas praticadas"
    override val tierNotPractised = "Não praticada"
    override val tierWeak = "Precisa de revisão"
    override val tierFair = "Boa"
    override val tierStrong = "Forte"
    override val strongestSurahs = "Suratas mais fortes"
    override val practice = "Praticar"
    override val notPractisedYet = "Ainda não praticada"
    override val currentStreak = "Sequência atual de dias"
    override val bestStreak = "Melhor sequência de dias"
    override val questionsToday = "Perguntas hoje"
    override val roundsCompleted = "Rodadas concluídas"
    override val currentRun = "Acertos seguidos"
    override val bestRun = "Maior sequência de acertos"
    override val scoreTrend = "Evolução da pontuação"
    override val recentRounds = "Rodadas concluídas"
    override val noRoundsYet = "Termine uma rodada para ver seu histórico aqui."
    override fun daysAgo(days: Int) = when (days) {
        0 -> "Hoje"
        1 -> "Ontem"
        else -> "Há ${number(days)} dias"
    }
    override fun questionsCount(n: Int) = if (n == 1) "${number(n)} pergunta" else "${number(n)} perguntas"
    override fun surahCell(name: String, tier: String, percent: Int?) =
        "Surata $name, $tier" + (percent?.let { ", ${percent(it)}" } ?: "")
    override fun scoreTrendDescription(first: Int, last: Int) =
        "Evolução da pontuação: de ${percent(first)} na rodada mais antiga a ${percent(last)} na mais recente"
    override val notMastered = "não dominado"
    override val levelsList = "Níveis"
    override val revelationTitle = "Mecana ou Medinense"
    override val revelationSubtitle = "Cinco suratas: diga se cada uma foi revelada em Meca ou em Medina"
    override val revelationQuestion = "Onde esta surata foi revelada?"
    override fun revelationSurah(name: String) = "Surata $name"
    override val makki = "Mecana"
    override val madani = "Medinense"
    override val quickGameGood = "Muito bem! Continue para uma pontuação perfeita"
    override val revelationNeedsReview = "Revise onde as suratas foram reveladas e tente de novo"
    override val surahOrderTitle = "Ordem das suratas"
    override val surahOrderSubtitle = "Cinco rodadas: coloque quatro suratas na ordem do mushaf"
    override val surahOrderQuestion = "Toque nas suratas na ordem do mushaf"
    override fun surahOrderAnswer(order: String) = "Ordem do mushaf: $order"
    override fun surahOrderSlot(position: Int) = "Posição ${number(position)}"
    override val surahOrderNeedsReview = "Revise a ordem das suratas e tente de novo"

    override val close = "Fechar"
    override fun correctAnswerIs(answer: String) = "Resposta correta: $answer"
    override val nextLevel = "Próximo nível"
    override val autoPlayNotice = "A recitação toca automaticamente"
    override val turnOff = "Desativar"
    override val autoPlayDescription = "Tocar a recitação automaticamente"
    override val autoAdvanceLabel = "Avançar automaticamente"
    override val autoAdvanceNote = "Desativado: a resposta fica na tela até você tocar em Avançar"
    override val holdOnTouchLabel = "Manter a resposta ao tocar"
    override val holdOnTouchNote = "Tocar nas opções após responder mantém a resposta na tela até você tocar em Avançar"
    override val correctDelayLabel = "Espera após uma resposta certa"
    override val wrongDelayLabel = "Espera após uma resposta errada"
    override fun seconds(tenths: Int) = "${number(tenths / 10)},${number(tenths % 10)}\u00A0s"
    override val settingsAppSection = "Aplicativo"
    override val settingsQuranTextSection = "Texto do Alcorão"
    override val settingsQuizSection = "Perguntas"
    override val themeLabel = "Tema"
    override val reciterLabel = "Recitador"
    override fun themeName(mode: ThemeMode) = when (mode) {
        ThemeMode.System -> "Conforme o sistema"
        ThemeMode.Light -> "Claro"
        ThemeMode.Dark -> "Escuro"
    }
    override fun pageInEdition(page: Int, edition: String) = "Página ${number(page)} · $edition"
    override val leaveRoundTitle = "Sair desta rodada?"
    override val leaveRoundBody = "Suas respostas até agora são mantidas."
    override val leave = "Sair"
    override val keepPlaying = "Continuar jogando"
    override val continueLabel = "Continuar"
    override val upNext = "A seguir"
    override val levelsMastered = "níveis dominados"
    override fun masteryRule(mastery: Int, questions: Int) = "Dominar um nível: ${number(mastery)} de ${number(questions)} certas"
    override val quickGame = "Jogo rápido"
    override val welcomeTitle = "Novo por aqui?"
    override val welcomeBody = "Veja como funcionam os estilos de pergunta e os modos de jogo antes da sua primeira rodada."
    override fun mushafEditionNote(edition: MushafEdition) = "Páginas da edição de Medina de ${number(edition.hijriYear)} H"
    override val unavailableTapToRetry = "Não foi possível carregar. Toque para tentar de novo."
    override fun styleNotOffered(style: String) = "“$style” não é oferecido neste modo: com apenas duas respostas, não há versículos parecidos."
    override fun surahNumbers(first: Int, last: Int) =
        if (first == last) "Surata ${number(first)}" else "Suratas ${number(first)}–${number(last)}"
    override val reviewWeakSurahs = "Revisar as suratas mais fracas"
    override val tierFew = "Poucas respostas"
    override val guessingLevel = "Chute"
    override fun streakAtRisk(remaining: Int) = "Mais ${questionsCount(remaining)} hoje para manter sua sequência"
    override fun answersSoFar(n: Int) = "${questionsCount(n)} respondidas até agora"
    override val resetSurah = "Redefinir esta surata"
    override fun resetSurahQuestion(name: String) = "Redefinir a surata $name?"
    override val resetSurahBody = "Isso apaga as respostas desta surata. Suas outras estatísticas são mantidas."
    override val reset = "Redefinir"
    override val practiseNextWeak = "Praticar a próxima surata fraca"
    override val customLevels = "Níveis personalizados"
    override val customLevelsHint = "Escolha as suratas ou os juz' que quer praticar."
    override val newCustomLevel = "Novo nível personalizado"
    override val editCustomLevel = "Editar nível personalizado"
    override val customLevelName = "Nome (opcional)"
    override val juzTab = "Juz'"
    override val save = "Salvar"
    override val edit = "Editar"
    override val delete = "Excluir"
    override fun levelSection(section: LevelSection) = when (section) {
        LevelSection.Short -> "Suratas curtas"
        LevelSection.Middle -> "Suratas médias"
        LevelSection.Long -> "Suratas longas"
        LevelSection.Whole -> "Alcorão completo"
    }
    override fun showMastered(count: Int) = "Mostrar dominados (${number(count)})"
    override val hideMastered = "Ocultar dominados"
    override val done = "Concluído"
    override val moveUp = "Mover para cima"
    override val moveDown = "Mover para baixo"
    override val customLevelExists = "Já existe um nível personalizado com esta seleção."
    override fun customLevelOneSurah(styleTitle: String) = "Dentro de uma só surata: não é oferecido em $styleTitle."
    override fun deleteCustomLevelQuestion(name: String) = "Excluir “$name”?"
    override val deleteCustomLevelBody = "Os melhores resultados dele também são excluídos. As rodadas jogadas continuam no histórico."
    override val settingsRemindersSection = "Lembretes"
    override val reminderLabel = "Lembrete diário"
    override val reminderTimeLabel = "Horário"
    override val reminderDaysLabel = "Dias do lembrete"
    override val streakReminderLabel = "Lembrete da sequência"
    override val streakReminderNote = "Só quando ainda faltam as perguntas de hoje"
    override val notificationsBlocked = "As notificações do Hafiz estão desativadas nas configurações do sistema."
    override val openNotificationSettings = "Abrir configurações"
    override val reminderTitle = "Hora de revisar"
    override val reminderBody = "Algumas perguntas mantêm sua memorização em dia."
    override val streakReminderTitle = "Mantenha sua sequência"
    override val amMarker = "AM"
    override val pmMarker = "PM"
    override fun weekdayShort(day: Weekday) = when (day) {
        Weekday.Monday -> "Seg"
        Weekday.Tuesday -> "Ter"
        Weekday.Wednesday -> "Qua"
        Weekday.Thursday -> "Qui"
        Weekday.Friday -> "Sex"
        Weekday.Saturday -> "Sáb"
        Weekday.Sunday -> "Dom"
    }
    override fun weekdayName(day: Weekday) = when (day) {
        Weekday.Monday -> "segunda-feira"
        Weekday.Tuesday -> "terça-feira"
        Weekday.Wednesday -> "quarta-feira"
        Weekday.Thursday -> "quinta-feira"
        Weekday.Friday -> "sexta-feira"
        Weekday.Saturday -> "sábado"
        Weekday.Sunday -> "domingo"
    }
}
