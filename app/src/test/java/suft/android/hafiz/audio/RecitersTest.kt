package suft.android.hafiz.audio

import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecitersTest {

    private val defaultLocale = Locale.getDefault()

    @After fun restoreLocale() = Locale.setDefault(defaultLocale)

    @Test
    fun urlsUseAsciiDigitsUnderAnArabicLocale() {
        Locale.setDefault(Locale("ar"))
        val reciter = Reciters.all.first { it.folder == "Alafasy_64kbps" }
        assertEquals("https://everyayah.com/data/Alafasy_64kbps/002255.mp3", reciter.url(2, 255))
    }

    @Test
    fun foldersAreUnique() {
        val folders = Reciters.all.map { it.folder }
        assertEquals(folders.toSet().size, folders.size)
    }

    @Test
    fun legacyIndexFoldersAreStillOffered() {
        val offered = Reciters.all.map { it.folder }.toSet()
        Reciters.legacyIndexFolders.forEach { assertTrue("$it is no longer offered", it in offered) }
    }
}
