package suft.android.hafiz.ui.components

import android.app.Application
import android.content.Intent
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import java.util.TimeZone
import org.junit.After
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import suft.android.hafiz.HafizApp

// The real application: the time-zone broadcast also reaches the manifest's reminder receiver, which needs its container.
@RunWith(RobolectricTestRunner::class)
@Config(application = HafizApp::class)
class TodayTest {

    @get:Rule val rule = createComposeRule()

    private val defaultZone = TimeZone.getDefault()

    @After fun restoreZone() = TimeZone.setDefault(defaultZone)

    private fun shownDay() =
        rule.onNodeWithTag("today").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)!!.joinToString()

    @Test
    fun followsTimeZoneChanges() {
        // The two zones are 25 hours apart, so the local date always differs between them.
        TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Kiritimati"))
        rule.setContent { Text(rememberToday().toString(), Modifier.testTag("today")) }
        val before = shownDay()

        TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Pago_Pago"))
        ApplicationProvider.getApplicationContext<Application>().sendBroadcast(Intent(Intent.ACTION_TIMEZONE_CHANGED))
        rule.waitForIdle()

        assertNotEquals(before, shownDay())
    }
}
