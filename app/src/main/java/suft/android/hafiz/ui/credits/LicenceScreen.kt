package suft.android.hafiz.ui.credits

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import suft.android.hafiz.ui.components.AppTopBar
import suft.android.hafiz.ui.i18n.LocalStrings

/**
 * One bundled licence text, opened from Credits. The texts are English, so they stay left-aligned in every UI
 * language, including Arabic.
 */
@Composable
fun LicenceScreen(licence: BundledLicence, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val text by produceState<String?>(null, licence) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open(licence.asset).bufferedReader().use { reflowLicence(it.readText()) }
            }.getOrNull()
        } ?: strings.loadFailed
    }
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { AppTopBar(title = licence.title, onBack = onBack) },
    ) { padding ->
        val dir = LocalLayoutDirection.current
        // The bottom inset goes inside the scrolled column, so the content scrolls under the navigation bar.
        Box(
            Modifier
                .fillMaxSize()
                .padding(
                    top = padding.calculateTopPadding(),
                    start = padding.calculateStartPadding(dir),
                    end = padding.calculateEndPadding(dir),
                ),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp + padding.calculateBottomPadding()),
            ) {
                val body = text
                if (body != null) {
                    Surface(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                body,
                                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
