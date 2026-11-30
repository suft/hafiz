package suft.android.hafiz

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.datastore.dataStoreFile
import java.io.File
import java.io.InputStream
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import suft.android.hafiz.audio.AudioCache
import suft.android.hafiz.audio.Reciter
import suft.android.hafiz.data.Progress
import suft.android.hafiz.data.ProgressRepository
import suft.android.hafiz.data.createProgressStore
import suft.android.hafiz.domain.MushafEdition
import suft.android.hafiz.domain.MushafLayout
import suft.android.hafiz.domain.Mutashabihat
import suft.android.hafiz.domain.Quran
import suft.android.hafiz.domain.QuranXmlParser
import suft.android.hafiz.reminders.ReminderScheduler
import suft.android.hafiz.reminders.ReminderSettings

class HafizApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/** A bundled asset that is parsed at startup and can fail on its own. */
enum class Asset { Quran, Mutashabihat, MushafLayout }

/** Manual dependency container — the app is small enough not to need a DI framework. */
@OptIn(ExperimentalCoroutinesApi::class)
class AppContainer(
    context: Context,
    progressFile: File = context.applicationContext.dataStoreFile(PROGRESS_FILE),
    /** Where recitations are streamed from; tests use an address that refuses connections. */
    val recitationBaseUrl: String = Reciter.BASE_URL,
    /** Opens a bundled asset; tests make one fail. */
    private val openAsset: (String) -> InputStream = context.applicationContext.assets::open,
) {
    val appContext: Context = context.applicationContext

    /** Outlives screens; used for writes that must finish even if the user leaves. */
    val appScope = CoroutineScope(
        SupervisorJob() + Dispatchers.Default +
            CoroutineExceptionHandler { _, e -> Log.e("Hafiz", "Background task failed", e) },
    )

    private val _failedAssets = MutableStateFlow<Set<Asset>>(emptySet())

    /** The bundled assets that failed to parse: the app shows an error or a retry instead of loading forever. */
    val failedAssets: StateFlow<Set<Asset>> = _failedAssets.asStateFlow()

    private val quranAttempt = MutableStateFlow(0)
    private val extrasAttempt = MutableStateFlow(0)

    /** Parsed once, off the main thread, at startup (`null` while loading or after a failure). */
    val quran: StateFlow<Quran?> = quranAttempt
        .flatMapLatest {
            flow<Quran?> {
                emit(null)
                emit(openAsset(QURAN_ASSET).let(QuranXmlParser::parse))
            }
                .flowOn(Dispatchers.IO)
                .catch { e -> assetFailed(Asset.Quran, e); emit(null) }
        }
        .stateIn(appScope, SharingStarted.Eagerly, null)

    /** Similar-ayah pairs used for wrong options (Mutashabihat mode fully, the other modes for one option), parsed once the Quran is loaded (`null` until then or after a failure). */
    val mutashabihat: StateFlow<Mutashabihat?> = afterQuran(Asset.Mutashabihat) { q ->
        openAsset(MUTASHABIHAT_ASSET).use { Mutashabihat.parse(it, q) }
    }

    /** Both editions' layouts (Where's the Ayah? questions), parsed once the Quran is loaded (`null` until then or after a failure). */
    val mushafLayouts: StateFlow<Map<MushafEdition, MushafLayout>?> = afterQuran(Asset.MushafLayout) { q ->
        MushafEdition.entries.associateWith { e -> openAsset(e.asset).use { MushafLayout.parse(it, q) } }
    }

    /**
     * Parses an asset that needs the Quran. A failure is recorded and ends only that attempt, so [retryAssets] can
     * try again.
     */
    private fun <T : Any> afterQuran(asset: Asset, parse: (Quran) -> T): StateFlow<T?> =
        quran.combine(extrasAttempt) { q, _ -> q }
            .flatMapLatest { q ->
                if (q == null) {
                    flowOf(null)
                } else {
                    flow<T?> { emit(parse(q)) }
                        .flowOn(Dispatchers.IO)
                        .catch { e -> assetFailed(asset, e); emit(null) }
                }
            }
            .stateIn(appScope, SharingStarted.Eagerly, null)

    private fun assetFailed(asset: Asset, e: Throwable) {
        Log.e("Hafiz", "Bundled asset $asset failed to load", e)
        _failedAssets.value += asset
    }

    /** Tries the assets that failed again. */
    fun retryAssets() {
        val failed = _failedAssets.value
        _failedAssets.value = emptySet()
        if (Asset.Quran in failed) quranAttempt.value++
        extrasAttempt.value++
    }

    /** The look-alike data once loaded; null once it failed to load (or the Quran did). */
    suspend fun awaitMutashabihat(): Mutashabihat? =
        combine(mutashabihat, failedAssets) { value, failed -> value to failed }
            .first { (value, failed) -> value != null || Asset.Mutashabihat in failed || Asset.Quran in failed }
            .first

    /** The mushaf layouts once loaded; null once they failed to load (or the Quran did). */
    suspend fun awaitMushafLayouts(): Map<MushafEdition, MushafLayout>? =
        combine(mushafLayouts, failedAssets) { value, failed -> value to failed }
            .first { (value, failed) -> value != null || Asset.MushafLayout in failed || Asset.Quran in failed }
            .first

    val progress = ProgressRepository(createProgressStore(progressFile))

    /** Settings and statistics; `null` until the file has been read (milliseconds). Screens read it from here. */
    val progressState: StateFlow<Progress?> = progress.progress
        .stateIn(appScope, SharingStarted.Eagerly, null)

    val audioCache: AudioCache by lazy { AudioCache(appContext) }

    val reminderScheduler: ReminderScheduler by lazy { ReminderScheduler(appContext) }

    init {
        // The cache opens a database and scans its directory; do that off the main thread, before the quiz needs it.
        appScope.launch(Dispatchers.IO) { audioCache }
        // Arms the reminder alarms on every process start (a boot or an update starts the process) and on every change.
        appScope.launch {
            progress.progress.map(ReminderSettings::of).distinctUntilChanged().collect { reminderScheduler.apply(it) }
        }
    }

    companion object {
        /** Under `filesDir/datastore/`, where the old `dataStore(fileName = ...)` delegate kept it. */
        const val PROGRESS_FILE = "progress.json"
        private const val QURAN_ASSET = "quran_simple.xml"
        private const val MUTASHABIHAT_ASSET = "mutashabihat.txt"
    }
}

val Context.appContainer: AppContainer
    get() = (applicationContext as HafizApp).container
