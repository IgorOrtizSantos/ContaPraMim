package br.org.utfpr.contapramim.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val VerdePrincipal = Color(0xFF1B5E20)
private val VerdeClaro = Color(0xFF81C784)
private val VerdeContainer = Color(0xFFC8E6C9)
private val AmbarDestaque = Color(0xFFEF6C00)
private val FundoClaro = Color(0xFFF8FAF8)
private val FundoEscuro = Color(0xFF121612)

private val LightColors = lightColorScheme(
    primary = VerdePrincipal,
    onPrimary = Color.White,
    primaryContainer = VerdeContainer,
    onPrimaryContainer = Color(0xFF0A2E0D),
    secondary = AmbarDestaque,
    onSecondary = Color.White,
    background = FundoClaro,
    onBackground = Color(0xFF1A1C1A),
    surface = Color.White,
    onSurface = Color(0xFF1A1C1A),
    surfaceVariant = Color(0xFFE8F0E8),
    onSurfaceVariant = Color(0xFF3F493F),
    outline = Color(0xFF6F796F)
)

private val DarkColors = darkColorScheme(
    primary = VerdeClaro,
    onPrimary = Color(0xFF08390C),
    primaryContainer = Color(0xFF1E4620),
    onPrimaryContainer = VerdeContainer,
    secondary = Color(0xFFFFB74D),
    onSecondary = Color(0xFF472100),
    background = FundoEscuro,
    onBackground = Color(0xFFE2E5E2),
    surface = Color(0xFF1B201B),
    onSurface = Color(0xFFE2E5E2),
    surfaceVariant = Color(0xFF2B332B),
    onSurfaceVariant = Color(0xFFC0C9C0),
    outline = Color(0xFF8A938A)
)

private val ContaPraMimTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp
    )
)

@Composable
fun ContaPraMimTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ContaPraMimTypography,
        content = content
    )
}
