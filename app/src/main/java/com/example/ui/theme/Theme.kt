package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.data.security.DarkModePreference

private val DarkColorScheme =
  darkColorScheme(
    primary = ElectricCyan,
    onPrimary = Color(0xFF04222B),
    primaryContainer = DeepCyanContainer,
    onPrimaryContainer = SoftCyanOnContainer,
    secondary = EmeraldShield,
    onSecondary = Color(0xFF022C22),
    secondaryContainer = DeepEmeraldContainer,
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = IntruderCoral,
    onTertiary = Color.White,
    tertiaryContainer = DeepCoralContainer,
    onTertiaryContainer = Color(0xFFFECDD3),
    background = SlateCanvas,
    onBackground = IceText,
    surface = VaultCard,
    onSurface = IceText,
    surfaceVariant = VaultSurfaceAlt,
    onSurfaceVariant = SlateMuted,
    outline = VaultBorderDark,
    error = IntruderCoral,
    onError = Color.White,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = OceanCyan,
    onPrimary = Color.White,
    primaryContainer = SoftCyanTint,
    onPrimaryContainer = DeepOceanInk,
    secondary = EmeraldLight,
    onSecondary = Color.White,
    secondaryContainer = SoftEmeraldTint,
    onSecondaryContainer = Color(0xFF064E3B),
    tertiary = CoralAlertLight,
    onTertiary = Color.White,
    tertiaryContainer = SoftCoralTint,
    onTertiaryContainer = Color(0xFF881337),
    background = AlabasterCanvas,
    onBackground = SlateInk,
    surface = PureWhite,
    onSurface = SlateInk,
    surfaceVariant = LightSurfaceAlt,
    onSurfaceVariant = SlateBodyLight,
    outline = VaultBorderLight,
    error = CoralAlertLight,
    onError = Color.White,
  )

@Composable
fun AppLockerTheme(
  darkModePreference: DarkModePreference = DarkModePreference.DARK,
  content: @Composable () -> Unit,
) {
  val useDark =
    when (darkModePreference) {
      DarkModePreference.SYSTEM -> isSystemInDarkTheme()
      DarkModePreference.DARK -> true
      DarkModePreference.LIGHT -> false
    }

  val colorScheme = if (useDark) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    content = content,
  )
}
