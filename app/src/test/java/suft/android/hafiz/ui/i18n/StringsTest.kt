package suft.android.hafiz.ui.i18n

import org.junit.Assert.assertEquals
import org.junit.Test

class StringsTest {

    @Test
    fun arabicQuestionCountsAgree() {
        assertEquals("٠ صحيحة من ٣ أسئلة", ArabicStrings.livesResult(0, 3))
        assertEquals("٢ صحيحة من ١١ سؤالاً", ArabicStrings.livesResult(2, 11))
        assertEquals("دقة إجاباتك ٥٠٪ في ٥ أسئلة", ArabicStrings.statisticsSummary(50, 5))
        assertEquals("دقة إجاباتك ٩٠٪ في سؤالين", ArabicStrings.statisticsSummary(90, 2))
    }

    @Test
    fun latinQuestionCountsAgree() {
        assertEquals("0 question", FrenchStrings.questionsCount(0))
        assertEquals("1 question", FrenchStrings.questionsCount(1))
        assertEquals("2 questions", FrenchStrings.questionsCount(2))
        assertEquals("1 Frage", GermanStrings.questionsCount(1))
        assertEquals("0 Fragen", GermanStrings.questionsCount(0))
        assertEquals("1 pregunta", SpanishStrings.questionsCount(1))
        assertEquals("2 domande", ItalianStrings.questionsCount(2))
        assertEquals("1 pergunta", PortugueseStrings.questionsCount(1))
        assertEquals("50\u202F%", FrenchStrings.percent(50))
    }

    @Test
    fun latinSingularsAgree() {
        assertEquals("1 bonne réponse sur 3 questions", FrenchStrings.livesResult(1, 3))
        assertEquals("2 bonnes réponses sur 3 questions", FrenchStrings.livesResult(2, 3))
        assertEquals("1 bonne · 1 mauvaise", FrenchStrings.surahCounts(1, 1))
        assertEquals("1 sourate travaillée sur 114", FrenchStrings.surahsPractised(1, 114))
        assertEquals("1 acierto de 1 pregunta", SpanishStrings.livesResult(1, 1))
        assertEquals("1 correcta · 2 incorrectas", SpanishStrings.surahCounts(1, 2))
        assertEquals("1 esatta su 2 domande", ItalianStrings.livesResult(1, 2))
        assertEquals("1 esatta · 1 sbagliata", ItalianStrings.surahCounts(1, 1))
        assertEquals("1 acerto em 2 perguntas", PortugueseStrings.livesResult(1, 2))
        assertEquals("1 certa · 0 erradas", PortugueseStrings.surahCounts(1, 0))
    }

    @Test
    fun arabicDaysAgoAgrees() {
        assertEquals("منذ ١٠ أيام", ArabicStrings.daysAgo(10))
        assertEquals("منذ ٢٥ يوماً", ArabicStrings.daysAgo(25))
        assertEquals("منذ ١٠٠ يوم", ArabicStrings.daysAgo(100))
        assertEquals("منذ ١٠٣ أيام", ArabicStrings.daysAgo(103))
    }

    @Test
    fun streakHintAgreesWithItsCount() {
        assertEquals("1 question to go today to keep your streak", EnglishStrings.streakAtRisk(1))
        assertEquals("3 questions to go today to keep your streak", EnglishStrings.streakAtRisk(3))
        assertEquals("Noch 1 Frage heute, um deine Serie zu halten", GermanStrings.streakAtRisk(1))
        assertEquals("Noch 3 Fragen heute, um deine Serie zu halten", GermanStrings.streakAtRisk(3))
        assertEquals("Te queda 1 pregunta hoy para mantener tu racha", SpanishStrings.streakAtRisk(1))
        assertEquals("Te quedan 3 preguntas hoy para mantener tu racha", SpanishStrings.streakAtRisk(3))
        assertEquals("Encore 1 question aujourd’hui pour garder votre série", FrenchStrings.streakAtRisk(1))
        assertEquals("Encore 3 questions aujourd’hui pour garder votre série", FrenchStrings.streakAtRisk(3))
        assertEquals("Ancora 1 domanda oggi per mantenere la tua serie", ItalianStrings.streakAtRisk(1))
        assertEquals("Ancora 3 domande oggi per mantenere la tua serie", ItalianStrings.streakAtRisk(3))
        assertEquals("Mais 1 pergunta hoje para manter sua sequência", PortugueseStrings.streakAtRisk(1))
        assertEquals("Mais 3 perguntas hoje para manter sua sequência", PortugueseStrings.streakAtRisk(3))
    }
}
