package suft.android.hafiz.ui.credits

import android.content.ClipData
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import suft.android.hafiz.R
import suft.android.hafiz.ui.components.AppTitle
import suft.android.hafiz.ui.components.AppTopBar
import suft.android.hafiz.ui.components.ListRow
import suft.android.hafiz.ui.components.ListRowDivider
import suft.android.hafiz.ui.components.SectionCard
import suft.android.hafiz.ui.i18n.LocalStrings
import suft.android.hafiz.ui.icons.HafizIcons

private const val PRIVACY_POLICY_URL = "https://suft.github.io/hafiz/privacy-policy.html"
private const val SOURCE_CODE_URL = "https://github.com/suft/hafiz"

/**
 * Credits: the app header (long-press the version to copy it), then cards for the people, the sources (links open in
 * the browser; a snackbar says when no app can) and the licences: the source code, each bundled licence text (opens
 * [LicenceScreen]) and the privacy policy.
 */
@Composable
fun CreditsScreen(onBack: () -> Unit, onOpenLicence: (BundledLicence) -> Unit) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboard.current
    val snackbar = remember { SnackbarHostState() }
    val version = remember(context) {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull()
    }

    fun openLink(url: String) {
        try {
            uriHandler.openUri(url)
        } catch (e: IllegalArgumentException) {
            // AndroidUriHandler throws this when no installed app can handle the link.
            scope.launch { snackbar.showSnackbar(strings.noBrowser) }
        }
    }
    fun link(url: String) =
        Modifier.clickable(role = Role.Button, onClickLabel = strings.opensInBrowser) { openLink(url) }
    fun copyVersion() {
        scope.launch {
            clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(strings.appName, version)))
            // Android 13+ shows its own clipboard confirmation.
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) snackbar.showSnackbar(strings.versionCopied)
        }
    }
    val noAction = Modifier.semantics(mergeDescendants = true) {}
    val openIcon: @Composable () -> Unit = {
        Icon(HafizIcons.OpenExternal, contentDescription = null, modifier = Modifier.size(20.dp), tint = scheme.primary)
    }
    val chevron: @Composable () -> Unit = {
        Icon(HafizIcons.Chevron, contentDescription = null, modifier = Modifier.size(20.dp), tint = scheme.onSurfaceVariant)
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { AppTopBar(title = strings.credits, onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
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
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(painterResource(R.drawable.hafiz), contentDescription = null, modifier = Modifier.size(96.dp))
                    Spacer(Modifier.height(8.dp))
                    AppTitle()
                    Text(
                        strings.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    if (!version.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "${strings.appName} · ${strings.versionLabel(version)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                            modifier = Modifier
                                .pointerInput(version) { detectTapGestures(onLongPress = { copyVersion() }) }
                                .semantics {
                                    onLongClick(label = strings.copyVersion) {
                                        copyVersion()
                                        true
                                    }
                                },
                        )
                    }
                }
                SectionCard(strings.creditsPeopleHeading) {
                    ListRow(HafizIcons.Developer, strings.creditsDeveloper, strings.developerName, noAction)
                    ListRowDivider()
                    ListRow(HafizIcons.InspiredBy, strings.creditsInspiredBy, "AlrazyLabs", noAction)
                }
                SectionCard(strings.creditsSourcesHeading) {
                    ListRow(
                        HafizIcons.QuranText,
                        strings.creditsQuranText,
                        strings.creditsTanzil,
                        link("https://tanzil.net"),
                        openIcon,
                        note = strings.creditsTanzilLicence,
                    )
                    ListRowDivider()
                    ListRow(
                        HafizIcons.Reciter,
                        strings.creditsRecitations,
                        "everyayah.com",
                        link("https://everyayah.com"),
                        openIcon,
                    )
                    ListRowDivider()
                    ListRow(
                        HafizIcons.ModeMutashabihat,
                        strings.creditsMutashabihat,
                        strings.creditsAswaatulQurraa,
                        link("https://www.aswaatulqurraa.com/mutashabihat/"),
                        openIcon,
                    )
                    ListRowDivider()
                    ListRow(
                        HafizIcons.Mushaf,
                        strings.creditsMushafLayout,
                        "quran.com",
                        link("https://quran.com"),
                        openIcon,
                        note = strings.creditsMushafEditions,
                    )
                    ListRowDivider()
                    ListRow(
                        HafizIcons.IconSet,
                        strings.creditsIcons,
                        "Phosphor Icons",
                        link("https://phosphoricons.com"),
                        openIcon,
                        note = strings.creditsMitLicence,
                    )
                    ListRowDivider()
                    ListRow(
                        HafizIcons.IconSet,
                        strings.creditsIcons,
                        "Hugeicons",
                        link("https://hugeicons.com"),
                        openIcon,
                        note = strings.creditsMitLicence,
                    )
                    ListRowDivider()
                    ListRow(
                        HafizIcons.Fonts,
                        strings.creditsFonts,
                        "Amiri · Rakkas · Marhey · Inter · IBM Plex Sans Arabic",
                        noAction,
                        note = strings.creditsOflLicence,
                    )
                }
                SectionCard(strings.creditsLicencesHeading) {
                    ListRow(
                        HafizIcons.SourceCode,
                        strings.creditsSourceCode,
                        "github.com/suft/hafiz",
                        link(SOURCE_CODE_URL),
                        openIcon,
                        note = strings.creditsMitLicence,
                    )
                    for (licence in BundledLicence.entries) {
                        ListRowDivider()
                        ListRow(
                            HafizIcons.Licence,
                            licence.title,
                            when (licence.kind) {
                                BundledLicence.Kind.Ofl -> strings.creditsOflLicence
                                BundledLicence.Kind.Mit -> strings.creditsMitLicence
                            },
                            Modifier.clickable(role = Role.Button) { onOpenLicence(licence) },
                            chevron,
                        )
                    }
                    ListRowDivider()
                    ListRow(
                        HafizIcons.Privacy,
                        strings.privacyPolicy,
                        "suft.github.io/hafiz",
                        link(PRIVACY_POLICY_URL),
                        openIcon,
                    )
                }
            }
        }
    }
}
