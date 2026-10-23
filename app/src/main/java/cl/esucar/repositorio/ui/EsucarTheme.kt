package cl.esucar.repositorio.ui

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
val Forest = Color(0xFF263457)
val ForestDark = Color(0xFF172B4F)
val Mint = Color(0xFFE2F1E8)
val Canvas = Color(0xFFF5F7F4)
val Ink = Color(0xFF19231F)
val Muted = Color(0xFF64716A)
val Border = Color(0xFFE0E7E1)
val BrandBlue = Color(0xFF2456A6)
val PendingRed = Color(0xFFB42318)
val PendingTint = Color(0xFFFFF0EF)
val SuccessGreen = Color(0xFF44868F)

@Composable
fun EsucarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Forest,
            onPrimary = Color.White,
            secondary = Color(0xFF709D7D),
            onSecondary = Color.White,
            background = Canvas,
            surface = Color.White,
            onSurface = Ink,
            surfaceVariant = Mint,
            onSurfaceVariant = Muted,
            outline = Border
        ),
        content = content
    )
}
