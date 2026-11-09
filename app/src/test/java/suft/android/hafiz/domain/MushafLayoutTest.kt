package suft.android.hafiz.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import suft.android.hafiz.testing.TestData

class MushafLayoutTest {

    private val quran = TestData.quran
    private val layout = TestData.mushafLayout()

    private fun ayah(surah: Int, number: Int) = quran.surahs[surah - 1].firstAyah + number - 1

    private val bundledLines: List<String> by lazy { TestData.asset(MushafEdition.V1.asset).readLines() }

    private fun parse(lines: List<String>) = MushafLayout.parse(lines.joinToString("\n").byteInputStream(), quran)

    @Test
    fun sideFollowsPageParity() {
        fun check(surah: Int, number: Int, page: Int, side: PageSide) {
            assertEquals(page, layout.page(ayah(surah, number)))
            assertEquals(side, layout.side(ayah(surah, number)))
        }
        check(1, 1, 1, PageSide.Right)
        check(2, 1, 2, PageSide.Left)
        check(2, 6, 3, PageSide.Right)
        check(2, 255, 42, PageSide.Left)
        check(18, 1, 293, PageSide.Right)
        check(114, 1, 604, PageSide.Left)
    }

    @Test
    fun pagesNeverDecrease() {
        for (edition in MushafEdition.entries) {
            val layout = TestData.mushafLayout(edition)
            for (a in 1 until quran.ayahCount) {
                assertTrue("$edition: ayah $a starts before ayah ${a - 1}", layout.page(a) >= layout.page(a - 1))
            }
        }
    }

    @Test
    fun editionsDifferWhereThePrintsDo() {
        // 5:77 is on page 121 (right) in v1 and page 120 (left) in v2.
        assertEquals(PageSide.Right, TestData.mushafLayout(MushafEdition.V1).side(ayah(5, 77)))
        assertEquals(PageSide.Left, TestData.mushafLayout(MushafEdition.V2).side(ayah(5, 77)))
    }

    @Test
    fun parseRejectsAMissingAyah() {
        val data = bundledLines.indices.filter { !bundledLines[it].startsWith('#') }
        assertThrows(IllegalArgumentException::class.java) { parse(bundledLines.filterIndexed { i, _ -> i != data[100] }) }
    }

    @Test
    fun parseRejectsAyahsOutOfOrder() {
        val data = bundledLines.indices.filter { !bundledLines[it].startsWith('#') }
        val swapped = bundledLines.toMutableList().apply { this[data[100]] = this[data[101]].also { this[data[101]] = this[data[100]] } }
        assertThrows(IllegalArgumentException::class.java) { parse(swapped) }
    }
}
