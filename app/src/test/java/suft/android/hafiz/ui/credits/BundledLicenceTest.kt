package suft.android.hafiz.ui.credits

import org.junit.Assert.assertEquals
import org.junit.Test
import suft.android.hafiz.testing.TestData

class BundledLicenceTest {
    @Test
    fun everyLicenceFileInTheAssetsIsListedOnTheCreditsPage() {
        val listed = BundledLicence.entries.map { it.file }.toSet()
        val bundled = TestData.asset("licenses").listFiles().orEmpty().map { it.name }.toSet()
        assertEquals(bundled, listed)
    }

    @Test
    fun reflowJoinsWrappedLinesAndKeepsParagraphs() {
        assertEquals("a b\n\nc", reflowLicence("a\nb\n\nc"))
    }
}
