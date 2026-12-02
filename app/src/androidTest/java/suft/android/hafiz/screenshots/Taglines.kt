package suft.android.hafiz.screenshots

import suft.android.hafiz.domain.AppLanguage

/**
 * Store-listing taglines, one per shot in shot order: Home, Guess the Surah, Where's the Ayah?, Statistics → Surahs,
 * Next Ayah, Mutashabihat, quick games, Surah order. They are marketing text, not app UI, so they stay out of `Strings`.
 * French keeps a narrow no-break space (\u202F) before `?`.
 */
internal val TAGLINES: Map<AppLanguage, List<String>> = mapOf(
    AppLanguage.Arabic to listOf(
        "راجع ما حفظته من القرآن الكريم",
        "اعرف سورة كل آية",
        "الصفحة اليمنى أم اليسرى؟ حدّد موضع الآية في المصحف",
        "اعرف السور التي تحتاج إلى مراجعة",
        "أكمل بالآية التالية",
        "ميّز بين الآيات المتشابهة",
        "ألعاب سريعة لأي وقت",
        "رتّب السور كما في المصحف",
    ),
    AppLanguage.English to listOf(
        "Review the Quran you have memorized",
        "Name the surah of every ayah",
        "Right page or left? Place each ayah in the mushaf",
        "See which surahs need more review",
        "Continue with the next ayah",
        "Tell look-alike ayahs apart",
        "Quick games for a spare moment",
        "Tap the surahs in mushaf order",
    ),
    AppLanguage.German to listOf(
        "Wiederhole, was du vom Koran auswendig kannst",
        "Erkenne die Sure jedes Verses",
        "Rechte oder linke Seite? Finde den Vers im Mushaf",
        "Sieh, welche Suren du wiederholen solltest",
        "Setze mit dem nächsten Vers fort",
        "Unterscheide ähnliche Verse",
        "Schnelle Spiele für zwischendurch",
        "Ordne die Suren wie im Mushaf",
    ),
    AppLanguage.Spanish to listOf(
        "Repasa lo que has memorizado del Corán",
        "Reconoce la sura de cada aleya",
        "¿Página derecha o izquierda? Sitúa la aleya en el mushaf",
        "Mira qué suras necesitas repasar",
        "Continúa con la siguiente aleya",
        "Distingue las aleyas parecidas",
        "Juegos rápidos para cualquier momento",
        "Ordena las suras como en el mushaf",
    ),
    AppLanguage.French to listOf(
        "Révisez ce que vous avez mémorisé du Coran",
        "Reconnaissez la sourate de chaque verset",
        "Page de droite ou de gauche\u202F? Situez le verset dans le mushaf",
        "Voyez quelles sourates réviser",
        "Poursuivez avec le verset suivant",
        "Distinguez les versets qui se ressemblent",
        "Des jeux rapides pour chaque instant",
        "Classez les sourates dans l’ordre du mushaf",
    ),
    AppLanguage.Italian to listOf(
        "Ripassa ciò che hai memorizzato del Corano",
        "Riconosci la sura di ogni versetto",
        "Pagina destra o sinistra? Trova il versetto nel mushaf",
        "Scopri quali sure ripassare",
        "Continua con il versetto successivo",
        "Distingui i versetti simili",
        "Giochi rapidi per ogni momento",
        "Metti le sure nell’ordine del mushaf",
    ),
    AppLanguage.Portuguese to listOf(
        "Revise o que você memorizou do Alcorão",
        "Reconheça a surata de cada versículo",
        "Página direita ou esquerda? Encontre o versículo no mushaf",
        "Veja quais suratas precisam de revisão",
        "Continue com o próximo versículo",
        "Diferencie versículos parecidos",
        "Jogos rápidos para qualquer momento",
        "Coloque as suratas na ordem do mushaf",
    ),
)
