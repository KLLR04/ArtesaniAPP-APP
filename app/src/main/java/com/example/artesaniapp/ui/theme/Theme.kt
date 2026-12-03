package com.example.artesaniapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ColoresArtesaniAPP = lightColorScheme(
    primary = AzulAccion,
    onPrimary = FondoBlanco,
    primaryContainer = FondoBlanco,
    onPrimaryContainer = AzulAccion,
    secondary = Vino,
    onSecondary = FondoBlanco,
    secondaryContainer = FondoBlanco,
    onSecondaryContainer = Vino,
    tertiary = Vino,
    background = FondoBlanco,
    onBackground = TextoPrincipal,
    surface = FondoBlanco,
    onSurface = TextoPrincipal,
    surfaceVariant = FondoBlanco,
    onSurfaceVariant = TextoSecundario,
    surfaceContainerLowest = FondoBlanco,
    surfaceContainerLow = FondoBlanco,
    surfaceContainer = FondoBlanco,
    surfaceContainerHigh = FondoBlanco,
    surfaceContainerHighest = FondoBlanco,
    surfaceTint = FondoBlanco,
    outline = TextoSecundario,
    outlineVariant = BordeSuave,
    error = ColorError,
    onError = FondoBlanco
)

// Conserva los colores que elegimos, independientemente del tema del teléfono.
@Composable
fun ArtesaniAPPTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ColoresArtesaniAPP, typography = Typography) {
        // Poppins también como estilo por defecto: así los textos que fijan
        // solo su tamaño (sin estilo de Material) igual heredan la fuente.
        ProvideTextStyle(value = Typography.bodyLarge) { content() }
    }
}

