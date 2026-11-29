package app.forkluck.android.design

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import app.forkluck.core.designsystem.token.ForkluckMode
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders each mode off-device so the three grounds can be compared without an emulator. Output:
 * `androidApp/build/outputs/roborazzi/design-system-<mode>.png`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w390dp-h1300dp-xxhdpi")
class DesignSystemScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun decide() = capture(ForkluckMode.Decide)

    @Test
    fun detail() = capture(ForkluckMode.Detail)

    @Test
    fun cook() = capture(ForkluckMode.Cook)

    private fun capture(mode: ForkluckMode) {
        composeRule.setContent {
            DesignSystemModeSection(mode = mode)
        }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage(
            "build/outputs/roborazzi/design-system-${mode.name.lowercase()}.png",
        )
    }
}
