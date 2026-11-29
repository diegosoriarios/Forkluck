package app.forkluck.core.designsystem.token

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSBundle
import platform.Foundation.NSFileManager
import platform.posix.memcpy

/**
 * iOS loads the bundled TTFs as bytes through Skia, so the app does not depend on `UIAppFonts`
 * registration order. The files live in `iosApp/iosApp/Fonts` and are copied into the bundle.
 */
actual fun forkluckSerifFontFamily(): FontFamily = loadFamily(
    "Fraunces-Regular.ttf" to FontWeight.Normal,
    "Fraunces-Medium.ttf" to FontWeight.Medium,
)

actual fun forkluckSansFontFamily(): FontFamily = loadFamily(
    "Inter-Regular.ttf" to FontWeight.Normal,
    "Inter-Medium.ttf" to FontWeight.Medium,
    "Inter-SemiBold.ttf" to FontWeight.SemiBold,
)

private fun loadFamily(vararg faces: Pair<String, FontWeight>): FontFamily {
    val fonts = faces.mapNotNull { (fileName, weight) ->
        val data = bundleBytes(fileName) ?: return@mapNotNull null
        Font(identity = fileName, data = data, weight = weight)
    }
    return if (fonts.isEmpty()) FontFamily.Default else FontFamily(fonts)
}

@OptIn(ExperimentalForeignApi::class)
private fun bundleBytes(fileName: String): ByteArray? {
    val name = fileName.substringBeforeLast('.')
    val extension = fileName.substringAfterLast('.', missingDelimiterValue = "")
    val path = NSBundle.mainBundle.pathForResource(
        name = name,
        ofType = extension.ifEmpty { null },
    ) ?: return null

    val data = NSFileManager.defaultManager.contentsAtPath(path) ?: return null
    val size = data.length.toInt()
    if (size == 0) return null

    val bytes = ByteArray(size)
    bytes.usePinned { pinned ->
        memcpy(pinned.addressOf(0), data.bytes, data.length)
    }
    return bytes
}
