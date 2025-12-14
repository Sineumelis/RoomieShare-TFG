package com.example.sinpaga.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

//El tema ha sido inspirado usando Matherial Theme Builder, pero me parecía poco manejable la manera
//En la que se importan las variables y decidí hacerlo algo más simple y a gusto mío de colores
val PrimaryColor = Color(0xFFE88903)
val SecondaryColor = Color(0xFF03DAC5)
val BackgroundColor = Color(0xFF89B6FF)
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryColor,
    secondary = SecondaryColor,
    tertiary = Pink80,

    background = BackgroundColor,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = SecondaryColor,
    onTertiary = Color.White,
    onBackground = BackgroundColor,
    onSurface = Color(0xFFFFFFFF),
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryColor,
    secondary = SecondaryColor,
    tertiary = Pink80,

    background = BackgroundColor,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = SecondaryColor,
    onTertiary = Color.White,
    onBackground = BackgroundColor,
    onSurface = Color(0xFFFFFFFF),
)
val EasterEggColorScheme = lightColorScheme(
    primary = Color(0xFFFF80B0),
    secondary = Color(0xFFFFB3D6),
    tertiary = Color(0xFFFFD6E8),

    background = Color(0xFFFFE4F1),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF4A4A4A),
    onSurface = Color(0xFF000000),
)

@Composable
fun SinPagaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Esto es para que los colores de las cosas se adapten al fondo pero quiero hacerlos yo
    dynamicColor: Boolean = false,
    easterEggTheme: Boolean = false, //Esto es un pequeño easter egg
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        easterEggTheme -> EasterEggColorScheme
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}