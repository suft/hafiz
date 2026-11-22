package suft.android.hafiz.ui.credits

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import suft.android.hafiz.ui.components.AppTopBar
import suft.android.hafiz.ui.components.pressScale
import suft.android.hafiz.ui.i18n.LocalStrings
import suft.android.hafiz.ui.icons.HafizIcons

private const val PRIVACY_POLICY_URL = "https://suft.github.io/hafiz/privacy-policy.html"

/**
 * Credits as cards in three groups: the sources (Tanzil's licence asks for a link; the mutashabihat come from
 * Aswaatul Qurraa; the ayah positions of both mushaf prints come from quran.com), the people, and the privacy
 * policy. A card with a link is one tap target that opens it in the browser.
 */
@Composable
fun CreditsScreen(onBack: () -> Unit) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val version = remember(context) {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull()
    }
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { AppTopBar(title = strings.credits, onBack = onBack) },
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
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (!version.isNullOrBlank()) {
                    Text(
                        "${strings.appName} · ${strings.versionLabel(version)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                CreditGroup(strings.creditsSourcesHeading) {
                    CreditCard(
                        strings.creditsQuranText,
                        strings.creditsTanzil,
                        note = strings.creditsTanzilLicence,
                        url = "https://tanzil.net",
                    )
                    CreditCard(strings.creditsRecitations, "everyayah.com", url = "https://everyayah.com")
                    CreditCard(
                        strings.creditsMutashabihat,
                        strings.creditsAswaatulQurraa,
                        url = "https://www.aswaatulqurraa.com/mutashabihat/",
                    )
                    CreditCard(
                        strings.creditsMushafLayout,
                        "quran.com",
                        note = strings.creditsMushafEditions,
                        url = "https://quran.com",
                    )
                    CreditCard(
                        strings.creditsIcons,
                        "Phosphor Icons · Hugeicons",
                        note = strings.creditsIconsLicence,
                        url = "https://phosphoricons.com",
                    )
                }
                CreditGroup(strings.creditsPeopleHeading) {
                    CreditCard(strings.creditsInspiredBy, "AlrazyLabs")
                    CreditCard(strings.creditsDeveloper, strings.developerName)
                }
                CreditGroup(strings.creditsLegalHeading) {
                    CreditCard(strings.privacyPolicy, "suft.github.io/hafiz", url = PRIVACY_POLICY_URL)
                }
            }
        }
    }
}

/** A heading above its cards. */
@Composable
private fun CreditGroup(label: String, cards: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() },
        )
        cards()
    }
}

/** One credit: label, source and an optional note, centred; with a [url] the whole card opens it. */
@Composable
private fun CreditCard(label: String, source: String, note: String? = null, url: String? = null) {
    val strings = LocalStrings.current
    val uriHandler = LocalUriHandler.current
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    val interaction = remember { MutableInteractionSource() }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .then(if (url == null) Modifier else Modifier.pressScale(interaction))
            .clip(shape)
            .then(
                if (url == null) {
                    Modifier
                } else {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = ripple(),
                        onClickLabel = strings.opensInBrowser,
                        role = Role.Button,
                    ) {
                        try {
                            uriHandler.openUri(url)
                        } catch (e: IllegalArgumentException) {
                            // AndroidUriHandler throws this when no app can open https links.
                        }
                    }
                },
            ),
        shape = shape,
        color = scheme.surfaceContainerLow,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(
                Modifier.padding(horizontal = 44.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = scheme.onSurfaceVariant)
                Text(
                    source,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (url != null) scheme.primary else scheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                if (note != null) {
                    Text(
                        note,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            if (url != null) {
                Icon(
                    HafizIcons.OpenExternal,
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 14.dp).size(20.dp),
                    tint = scheme.primary,
                )
            }
        }
    }
}
