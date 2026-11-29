package app.forkluck.android.design

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import app.forkluck.core.designsystem.component.WelcomeHeroArtwork
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the Welcome artwork as a vector so the generated path data is proven to parse and paint
 * on Android, where SVG files are not supported by Compose Resources.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w390dp-h844dp-xxhdpi")
class WelcomeHeroArtworkTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun artworkRendersAsVector() {
        composeRule.setContent {
            Box(
                modifier = Modifier
                    .size(350.dp, 301.dp)
                    .background(Color.White),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    imageVector = WelcomeHeroArtwork,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(330.dp, 284.dp),
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage(
            "build/outputs/roborazzi/welcome-hero-artwork.png",
        )
    }
}
