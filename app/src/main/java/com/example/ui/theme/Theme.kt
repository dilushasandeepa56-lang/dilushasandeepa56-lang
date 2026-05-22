package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = AccentSageLight,
    secondary = PeachMuted,
    tertiary = NaturalGold,
    background = DarkCharcoal,
    surface = DarkCharcoal,
    onPrimary = DarkCharcoal,
    onSecondary = Color.Black,
    onBackground = SoftClayCream,
    onSurface = SoftClayCream,
    surfaceVariant = SageClay,
    onSurfaceVariant = PebbleGrey,
    outline = PebbleGrey
  )

private val LightColorScheme =
  lightColorScheme(
    primary = ForestGreen,
    secondary = TerracottaRed,
    tertiary = NaturalGold,
    background = NaturalBeige,
    surface = NaturalBeige,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = EarthyBark,
    onSurface = EarthyBark,
    surfaceVariant = LinenGray,
    onSurfaceVariant = SageClay,
    outline = PebbleGrey
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamicColor to fully manifest custom "Natural Tones" by default
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
