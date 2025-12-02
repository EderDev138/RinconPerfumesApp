package cl.duoc.rinconperfumes.ui.theme

import android.app.Activity
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ============================================
// TEMA CLARO - RINCÓN PERFUMES
// Elegante con dorado y crema
// ============================================
private val LightColorScheme = lightColorScheme(
    // Colores principales
    primary = GoldPrimary,
    onPrimary = TextOnGold,
    primaryContainer = GoldLight,
    onPrimaryContainer = TextPrimary,
    
    // Secundarios
    secondary = NavbarBackground,
    onSecondary = TextOnDark,
    secondaryContainer = SurfaceLight,
    onSecondaryContainer = TextPrimary,
    
    // Terciarios
    tertiary = Info,
    onTertiary = White,
    tertiaryContainer = InfoLight,
    onTertiaryContainer = TextPrimary,
    
    // Error
    error = Error,
    onError = White,
    errorContainer = ErrorLight,
    onErrorContainer = Error,
    
    // Fondos
    background = CreamBackground,
    onBackground = TextPrimary,
    
    // Superficies
    surface = White,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceLight,
    onSurfaceVariant = TextSecondary,
    
    // Outline
    outline = BorderLight,
    outlineVariant = BorderGold,
    
    // Inversos
    inverseSurface = NavbarBackground,
    inverseOnSurface = White,
    inversePrimary = GoldLight
)

// ============================================
// TEMA OSCURO - RINCÓN PERFUMES
// Elegante con dorado sobre fondos oscuros
// ============================================
private val DarkColorScheme = darkColorScheme(
    // Colores principales
    primary = GoldPrimary,
    onPrimary = TextPrimary,
    primaryContainer = GoldDark,
    onPrimaryContainer = GoldLight,
    
    // Secundarios
    secondary = GoldLight,
    onSecondary = TextPrimary,
    secondaryContainer = NavbarBackground,
    onSecondaryContainer = GoldLight,
    
    // Terciarios
    tertiary = Info,
    onTertiary = White,
    tertiaryContainer = Color(0xFF1E3A5F),
    onTertiaryContainer = InfoLight,
    
    // Error
    error = Color(0xFFF87171),
    onError = TextPrimary,
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = ErrorLight,
    
    // Fondos
    background = Color(0xFF121212),
    onBackground = White,
    
    // Superficies
    surface = Color(0xFF1E1E1E),
    onSurface = White,
    surfaceVariant = Color(0xFF2D2D2D),
    onSurfaceVariant = TextLight,
    
    // Outline
    outline = Color(0xFF404040),
    outlineVariant = GoldTransparent,
    
    // Inversos
    inverseSurface = White,
    inverseOnSurface = TextPrimary,
    inversePrimary = GoldDark
)

// ============================================
// COMPOSABLE DEL TEMA
// ============================================
@Composable
fun RinconPerfumesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Status bar con color del navbar
            window.statusBarColor = NavbarBackground.toArgb()
            // Iconos claros en status bar (porque el fondo es oscuro)
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
