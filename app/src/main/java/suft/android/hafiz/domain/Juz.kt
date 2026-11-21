package suft.android.hafiz.domain

/** The 30 juz' by their first ayah (surah, ayah; 1-based), as quran.com API v4 `/juzs` verse_mapping gives them. */
object Juz {
    const val COUNT = 30

    private val starts: List<Pair<Int, Int>> = listOf(
        1 to 1, 2 to 142, 2 to 253, 3 to 93, 4 to 24, 4 to 148, 5 to 82, 6 to 111, 7 to 88, 8 to 41,
        9 to 93, 11 to 6, 12 to 53, 15 to 1, 17 to 1, 18 to 75, 21 to 1, 23 to 1, 25 to 21, 27 to 56,
        29 to 46, 33 to 31, 36 to 28, 39 to 32, 41 to 47, 46 to 1, 51 to 31, 58 to 1, 67 to 1, 78 to 1,
    )

    /** First global ayah index of [juz] (1..30). */
    fun firstAyah(juz: Int, quran: Quran): Int {
        val (surah, ayah) = starts[juz - 1]
        return quran.surahs[surah - 1].firstAyah + ayah - 1
    }

    /** Global ayah indices of [juz]: up to the ayah before the next juz' (Juz' 30 ends at the last ayah). */
    fun ayahRange(juz: Int, quran: Quran): IntRange {
        val last = if (juz == COUNT) quran.ayahCount - 1 else firstAyah(juz + 1, quran) - 1
        return firstAyah(juz, quran)..last
    }

    /**
     * 0-based surahs [juz] touches, from the table alone (no Quran needed): the last one is the surah before the next
     * juz' starts, or the one it starts in when that juz' begins mid-surah.
     */
    fun surahs(juz: Int): IntRange {
        val first = starts[juz - 1].first - 1
        val last = if (juz == COUNT) {
            Quran.SURAH_COUNT - 1
        } else {
            val (nextSurah, nextAyah) = starts[juz]
            if (nextAyah == 1) nextSurah - 2 else nextSurah - 1
        }
        return first..last
    }
}
