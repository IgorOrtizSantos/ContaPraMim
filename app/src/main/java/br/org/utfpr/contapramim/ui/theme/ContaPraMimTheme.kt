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

private val EsmeraldaPrincipal = Color(0xFF0F6B52)
private val EsmeraldaClara = Color(0xFF5CD6B0)
private val EsmeraldaContainer = Color(0xFFD4F5E9)
private val TerracotaDestaque = Color(0xFFD96B27)
private val FundoModernoClaro = Color(0xFFF3F6F5)
private val FundoModernoEscuro = Color(0xFF0E1413)

object AzulejoPalette {
    val AzulCobalto = Color(0xFF1A438A)
    val AzulProfundo = Color(0xFF0F2B5B)
    val AzulClaro = Color(0xFF6B9AE8)
    val AzulSuave = Color(0xFFDCE7FA)
    val PapelEmentaClaro = Color(0xFFFCF8EE)
    val PapelEmentaEscuro = Color(0xFF151C28)
    val FundoMesaClaro = Color(0xFFEDE6D6)
    val FundoMesaEscuro = Color(0xFF0D121B)
    val Dourado = Color(0xFFB5892E)
    val DouradoClaro = Color(0xFFD9B45B)
    val TintaClara = Color(0xFF1A2742)
    val TintaEscura = Color(0xFFEAF0FA)
}

object NotaFiscalPalette {
    val FundoMesaClaro = Color(0xFFE4E7EB)
    val FundoMesaEscuro = Color(0xFF111317)
    val PapelClaro = Color(0xFFFFFDF0)
    val PapelEscuro = Color(0xFF21201A)
    val TintaClaro = Color(0xFF1E1E1A)
    val TintaEscuro = Color(0xFFF3F0E1)
    val TintaSecundariaClaro = Color(0xFF5A584D)
    val TintaSecundariaEscuro = Color(0xFFB5B09B)
    val TracoClaro = Color(0xFFB8B39C)
    val TracoEscuro = Color(0xFF575447)
    val CarimboVerde = Color(0xFF1D6B4B)
}

private val LightColors = lightColorScheme(
    primary = EsmeraldaPrincipal,
    onPrimary = Color.White,
    primaryContainer = EsmeraldaContainer,
    onPrimaryContainer = Color(0xFF063225),
    secondary = TerracotaDestaque,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE4D2),
    onSecondaryContainer = Color(0xFF4A1F04),
    background = FundoModernoClaro,
    onBackground = Color(0xFF131D1B),
    surface = Color.White,
    onSurface = Color(0xFF131D1B),
    surfaceVariant = Color(0xFFE4ECE9),
    onSurfaceVariant = Color(0xFF42524E),
    outline = Color(0xFFB5C4BF)
)

private val DarkColors = darkColorScheme(
    primary = EsmeraldaClara,
    onPrimary = Color(0xFF043829),
    primaryContainer = Color(0xFF0C4F3C),
    onPrimaryContainer = EsmeraldaContainer,
    secondary = Color(0xFFFFB284),
    onSecondary = Color(0xFF4F2205),
    secondaryContainer = Color(0xFF6B320E),
    onSecondaryContainer = Color(0xFFFFE4D2),
    background = FundoModernoEscuro,
    onBackground = Color(0xFFE4ECE9),
    surface = Color(0xFF17201E),
    onSurface = Color(0xFFE4ECE9),
    surfaceVariant = Color(0xFF23302D),
    onSurfaceVariant = Color(0xFFB4C5C0),
    outline = Color(0xFF4B5E59)
)

private val ContaPraMimTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 23.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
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
