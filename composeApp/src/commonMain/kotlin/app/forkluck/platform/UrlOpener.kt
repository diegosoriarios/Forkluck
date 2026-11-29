package app.forkluck.platform

import androidx.compose.runtime.Composable

/** Minimal boundary for opening an external link (privacy policy, store management). */
fun interface UrlOpener {
    fun open(url: String)
}

@Composable
expect fun rememberUrlOpener(): UrlOpener
