package suft.android.hafiz.ui.i18n

import java.lang.reflect.Method
import java.lang.reflect.Modifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.PageSide
import suft.android.hafiz.testing.TestData

/** Rules every text of every language has to follow, checked on each [Strings] member with sample arguments. */
class StringsContractTest {

    private val nullWord = Regex("\\bnull\\b")
    private val urls = Regex("https?://\\S+")
    private val arabicIndicDigits = '\u0660'..'\u0669'
    private val frenchBareSpaceBeforePunctuation = Regex(" [:;?!»]")

    /** The sample arguments of [method]: each parameter's candidates, whose combinations are all tried. */
    private fun candidates(method: Method): List<List<Any>> = method.parameterTypes.mapIndexed { i, type ->
        when {
            method.name == "optionMarker" -> listOf(0, 1, 2, 3)
            type == Int::class.javaPrimitiveType || type == Int::class.javaObjectType -> listOf(7)
            type == String::class.java -> listOf("X" + ('a' + i))
            type == Boolean::class.javaPrimitiveType -> listOf(true, false)
            type.isEnum -> type.enumConstants!!.toList()
            else -> fail("No sample for $type in ${method.name}").let { emptyList() }
        }
    }

    private fun combinations(lists: List<List<Any>>): List<List<Any>> =
        lists.fold(listOf(emptyList())) { acc, options -> acc.flatMap { prefix -> options.map { prefix + it } } }

    @Test
    fun everyMemberRendersInEveryLanguage() {
        val methods = Strings::class.java.methods
            .filter { it.returnType == String::class.java && !it.isSynthetic && !Modifier.isStatic(it.modifiers) }
            .sortedBy { it.name }
        val failures = mutableListOf<String>()
        assertTrue(methods.size > 150)

        for (lang in AppLanguage.entries) {
            val s = stringsFor(lang)
            assertEquals(lang, s.language)
            for (method in methods) {
                val hasInt = method.parameterTypes.any { it == Int::class.javaPrimitiveType || it == Int::class.javaObjectType }
                for (args in combinations(candidates(method))) {
                    val call = "$lang ${method.name}(${args.joinToString()})"
                    val text = method.invoke(s, *args.toTypedArray()) as String
                    fun check(ok: Boolean, rule: String) {
                        if (!ok) failures += "$call: $rule: «$text»"
                    }
                    check(text.isNotBlank() && !nullWord.containsMatchIn(text), "blank or contains the word null")
                    check(method.name == "getListSeparator" || text == text.trim(), "not trimmed")
                    args.filterIsInstance<String>().forEach { check(it in text, "lacks the argument $it") }
                    if (hasInt && method.name != "optionMarker") check(lang.number(7) in text, "lacks ${lang.number(7)}")
                    if (lang == AppLanguage.Arabic) {
                        check(urls.replace(text, "").none { it in '0'..'9' }, "ASCII digit in Arabic")
                    } else {
                        check(text.none { it in arabicIndicDigits }, "Arabic-Indic digit in a Latin language")
                    }
                    if (lang == AppLanguage.French) {
                        check(
                            !frenchBareSpaceBeforePunctuation.containsMatchIn(text) && "« " !in text,
                            "ordinary space beside French punctuation (use U+00A0 before : and U+202F before ; ? !)",
                        )
                    }
                }
                // Entries of one enum must not share a text.
                val only = method.parameterTypes.singleOrNull()
                if (only != null && only.isEnum) {
                    val texts = only.enumConstants!!.map { method.invoke(s, it) as String }
                    if (texts.toSet().size != texts.size) failures += "$lang ${method.name}: entries share a text: $texts"
                }
            }
        }
        if (failures.isNotEmpty()) fail("${failures.size} failures:\n" + failures.joinToString("\n"))
    }

    @Test
    fun everyLanguageNamesPageSidesAndAyahs() {
        val quran = TestData.quran
        val baqarah = quran.surahs[1]
        val i = baqarah.firstAyah + 254 // 2:255
        for (lang in AppLanguage.entries) {
            val right = PageSide.Right.label(lang)
            val left = PageSide.Left.label(lang)
            assertTrue("$lang page sides", right.isNotBlank() && left.isNotBlank() && right != left)

            val one = quran.reference(i..i, lang)
            assertTrue("$lang: $one", baqarah.displayName(lang) in one && lang.number(255) in one)
            val two = quran.reference(i..i + 1, lang)
            assertTrue("$lang: $two", "–" in two && lang.number(256) in two)
        }
    }
}
