package co.julian.bitacora.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Paleta más viva: azul eléctrico, violeta, verde tipo Duolingo y naranja, sobre fondos con un toque de color.
private val Claro = lightColorScheme(
    primary = Color(0xFF3D5AFE),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE3FF),
    onPrimaryContainer = Color(0xFF0E1A5C),
    secondary = Color(0xFF8E44EC),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF0E3FF),
    onSecondaryContainer = Color(0xFF2E0F57),
    tertiary = Color(0xFF14B86A),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD3F7E4),
    onTertiaryContainer = Color(0xFF053D23),
    background = Color(0xFFF3F5FF),
    onBackground = Color(0xFF141936),
    surface = Color.White,
    onSurface = Color(0xFF141936),
    surfaceVariant = Color(0xFFE8EBFA),
    onSurfaceVariant = Color(0xFF545C80),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8F9FF),
    outline = Color(0xFFBEC4E6),
    outlineVariant = Color(0xFFDCE0F5),
    error = Color(0xFFE5304F),
    errorContainer = Color(0xFFFFDDE3),
)

private val Oscuro = darkColorScheme(
    primary = Color(0xFF7C8CFF),
    onPrimary = Color(0xFF0B1040),
    primaryContainer = Color(0xFF283590),
    onPrimaryContainer = Color(0xFFE3E7FF),
    secondary = Color(0xFFC08BFF),
    onSecondary = Color(0xFF2A0B52),
    secondaryContainer = Color(0xFF4A2580),
    onSecondaryContainer = Color(0xFFF2E6FF),
    tertiary = Color(0xFF3DDC97),
    onTertiary = Color(0xFF00391F),
    tertiaryContainer = Color(0xFF0E5A38),
    onTertiaryContainer = Color(0xFFCFFBE5),
    background = Color(0xFF0D1026),
    onBackground = Color(0xFFEDEFFF),
    surface = Color(0xFF171B3A),
    onSurface = Color(0xFFEDEFFF),
    surfaceVariant = Color(0xFF242A55),
    onSurfaceVariant = Color(0xFFA9B0DA),
    surfaceContainer = Color(0xFF1B2045),
    surfaceContainerLow = Color(0xFF141832),
    outline = Color(0xFF3A4180),
    outlineVariant = Color(0xFF2B3166),
    error = Color(0xFFFF6B81),
    errorContainer = Color(0xFF5C1426),
)

/** Colores por tipo de bloque: (principal, fondo suave). */
class ColoresTipo(private val oscuro: Boolean) {
    fun principal(tipo: String): Color = when (tipo) {
        "uni" -> if (oscuro) Color(0xFFFFB547) else Color(0xFFF08C00)
        "study" -> if (oscuro) Color(0xFF7C8CFF) else Color(0xFF3D5AFE)
        "eng" -> if (oscuro) Color(0xFFC08BFF) else Color(0xFF8E44EC)
        "gym" -> if (oscuro) Color(0xFF3DDC97) else Color(0xFF14B86A)
        "work" -> if (oscuro) Color(0xFF5BC8FF) else Color(0xFF0A8FD6)
        else -> if (oscuro) Color(0xFFFF7AB6) else Color(0xFFE0458B)
    }

    fun suave(tipo: String): Color = when (tipo) {
        "uni" -> if (oscuro) Color(0xFF4A3210) else Color(0xFFFFEFD6)
        "study" -> if (oscuro) Color(0xFF232E78) else Color(0xFFDDE3FF)
        "eng" -> if (oscuro) Color(0xFF3D1F6B) else Color(0xFFF0E3FF)
        "gym" -> if (oscuro) Color(0xFF0E4A30) else Color(0xFFD3F7E4)
        "work" -> if (oscuro) Color(0xFF0D3A57) else Color(0xFFDDF1FF)
        else -> if (oscuro) Color(0xFF4A1734) else Color(0xFFFFE3F0)
    }

    val bien: Color get() = principal("gym")
    val alerta: Color get() = principal("uni")
}

val LocalColoresTipo = staticCompositionLocalOf { ColoresTipo(false) }

@Composable
fun BitacoraTheme(content: @Composable () -> Unit) {
    val oscuro = isSystemInDarkTheme()
    CompositionLocalProvider(LocalColoresTipo provides ColoresTipo(oscuro)) {
        MaterialTheme(
            colorScheme = if (oscuro) Oscuro else Claro,
            shapes = androidx.compose.material3.Shapes(
                small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                medium = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                large = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
            ),
            content = content,
        )
    }
}
