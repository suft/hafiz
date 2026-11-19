package suft.android.hafiz.data

import androidx.datastore.core.DataStore
import java.io.File
import java.io.IOException
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import suft.android.hafiz.domain.AppLanguage

class ProgressStoreTest {

    @get:Rule val tmp = TemporaryFolder()

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    @After fun closeStore() = scope.cancel()

    /** A store whose `data` runs [collection] afresh for every collection; the 0-based collection number is passed in. */
    private fun fakeStore(collection: suspend kotlinx.coroutines.flow.FlowCollector<Progress>.(Int) -> Unit) =
        object : DataStore<Progress> {
            var collections = 0
            override val data: Flow<Progress> = flow { collection(collections++) }
            override suspend fun updateData(transform: suspend (t: Progress) -> Progress): Progress = error("unused")
        }

    private fun corruptCopies(file: File) =
        file.parentFile!!.listFiles { _, name -> name.startsWith(file.name + ".corrupt-") }!!.toList()

    @Test
    fun unknownEnumKeepsOtherFields() = runBlocking {
        val p = ProgressSerializer.readFrom("""{"totalCorrect":5,"language":"Klingon"}""".byteInputStream())
        assertEquals(5, p.totalCorrect)
        assertEquals(AppLanguage.English, p.language)
    }

    @Test
    fun corruptFileIsKept() = runBlocking {
        val original = """{"surahCorrect":{"x":1}}"""
        val file = File(tmp.root, "progress.json").apply { writeText(original) }
        val loaded = createProgressStore(file, scope).data.first()
        assertEquals(Progress(), loaded)
        val copy = corruptCopies(file).single()
        assertEquals(original, copy.readText())
    }

    @Test
    fun corruptFileKeepsReadableFields() = runBlocking {
        val file = File(tmp.root, "progress.json").apply { writeText("""{"totalCorrect":5,"surahCorrect":{"x":1}}""") }
        val loaded = createProgressStore(file, scope).data.first()
        assertEquals(5, loaded.totalCorrect)
        assertTrue(loaded.surahCorrect.isEmpty())
    }

    @Test
    fun onlyThreeCorruptCopiesAreKept() = runBlocking {
        val file = File(tmp.root, "progress.json").apply { writeText("not json") }
        for (n in 1..3) File(tmp.root, "progress.json.corrupt-$n").writeText("old $n")
        createProgressStore(file, scope).data.first()
        val kept = corruptCopies(file)
        assertEquals(3, kept.size)
        assertFalse(File(tmp.root, "progress.json.corrupt-1").exists())
        assertTrue("the new copy was not kept", kept.any { it.readText() == "not json" })
    }

    @Test
    fun fontSizeStepsAreAtomic() = runBlocking {
        val repo = ProgressRepository(createProgressStore(File(tmp.root, "progress.json"), scope))
        coroutineScope { repeat(5) { launch(Dispatchers.Default) { repo.adjustQuranFontSize(1) } } }
        assertEquals(Progress.QURAN_FONT_DEFAULT + 5, repo.progress.first().quranFontSize)
    }

    @Test
    fun readErrorsAreRetried() = runTest {
        val store = fakeStore { n ->
            if (n == 0) throw IOException("disk")
            emit(Progress(totalCorrect = 5))
        }
        assertEquals(
            listOf(Progress(), Progress(totalCorrect = 5)),
            ProgressRepository(store).progress.take(2).toList(),
        )
    }

    @Test
    fun readErrorAfterAValueDoesNotBlankIt() = runTest {
        val a = Progress(totalCorrect = 3)
        val b = Progress(totalCorrect = 4)
        val store = fakeStore { n ->
            if (n == 0) {
                emit(a)
                throw IOException("disk")
            }
            emit(b)
        }
        assertEquals(listOf(a, b), ProgressRepository(store).progress.take(2).toList())
    }

    @Test
    fun freshInstallFollowsDeviceLanguage() = runBlocking {
        val saved = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMAN)
            val file = File(tmp.root, "fresh.json")
            assertEquals(AppLanguage.German, createProgressStore(file, scope).data.first().language)
        } finally {
            Locale.setDefault(saved)
        }
    }

    @Test
    fun existingFileKeepsEnglish() = runBlocking {
        val saved = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMAN)
            val file = File(tmp.root, "existing.json").apply { writeText("""{"totalCorrect":1}""") }
            assertEquals(AppLanguage.English, createProgressStore(file, scope).data.first().language)
        } finally {
            Locale.setDefault(saved)
        }
    }
}
