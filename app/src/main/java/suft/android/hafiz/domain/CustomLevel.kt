package suft.android.hafiz.domain

import kotlinx.serialization.Serializable

@Serializable
enum class CustomLevelKind(val key: String) { Surahs("s"), Juz("j") }

/** A player-made level: whole surahs or whole juz' (1-based numbers, ascending, distinct), with an optional name. */
@Serializable
data class CustomLevel(val kind: CustomLevelKind, val numbers: List<Int>, val name: String? = null) {
    init {
        require(numbers.isNotEmpty() && numbers == numbers.distinct().sorted())
        require(numbers.all { it in 1..(if (kind == CustomLevelKind.Surahs) Quran.SURAH_COUNT else Juz.COUNT) })
        require(name == null || name.isNotBlank())
    }

    /** Selection identity, used in [Level.id]: "s=36,67" / "j=29,30". The name is not part of it. */
    val key: String get() = "${kind.key}=" + numbers.joinToString(",")

    /**
     * 0-based surahs played, ascending, distinct (juz' via [Juz.surahs]). A getter, not a stored val:
     * a body property with a backing field would be serialized into the progress file.
     */
    val surahs: List<Int>
        get() = if (kind == CustomLevelKind.Surahs) {
            numbers.map { it - 1 }
        } else {
            numbers.flatMap { Juz.surahs(it) }.distinct().sorted()
        }

    /** Global ayah ranges played, ascending, with adjacent ranges merged (Juz' 2 + 3 → one range). */
    fun ayahRanges(quran: Quran): List<IntRange> {
        val ranges = numbers.map {
            if (kind == CustomLevelKind.Surahs) quran.surahs[it - 1].ayahRange else Juz.ayahRange(it, quran)
        }.sortedBy { it.first }
        val merged = ArrayList<IntRange>(ranges.size)
        for (range in ranges) {
            val previous = merged.lastOrNull()
            if (previous != null && range.first == previous.last + 1) {
                merged[merged.lastIndex] = previous.first..range.last
            } else {
                merged += range
            }
        }
        return merged
    }

    /** Guess the Surah needs at least two surahs, or every answer would be the same one. */
    fun offers(style: GameStyle): Boolean = style != GameStyle.GuessSurah || surahs.size >= 2

    companion object {
        /** Parses [key]; null when it is malformed or out of range. */
        fun fromKey(key: String): CustomLevel? {
            val kind = CustomLevelKind.entries.firstOrNull { key.startsWith(it.key + "=") } ?: return null
            val numbers = key.substringAfter('=').split(',').map { it.toIntOrNull() ?: return null }
            return try {
                CustomLevel(kind, numbers)
            } catch (_: IllegalArgumentException) {
                null
            }
        }
    }
}
