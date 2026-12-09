package com.monayem.crono.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

// 1. Material3 Color Schemes
private val M3DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80,
)
private val M3LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40,
)

// 2. Realistic Neumorph Color Schemes
private val NeumorphDark = darkColorScheme(
    primary = Color(0xFF60A5FA),
    secondary = Color(0xFF94A3B8),
    tertiary = Color(0xFF38BDF8),
    background = Color(0xFF16191E),
    surface = Color(0xFF1E2229),
    onSurface = Color(0xFFE2E8F0),
)
private val NeumorphLight = lightColorScheme(
    primary = Color(0xFF2563EB),
    secondary = Color(0xFF64748B),
    tertiary = Color(0xFF0EA5E9),
    background = Color(0xFFEEF2F6),
    surface = Color(0xFFE2E8F0),
    onSurface = Color(0xFF1E293B),
)

// 3. Minimal Countdown Color Schemes
private val MinimalDark = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    secondary = Color(0xFFAFAFAF),
    tertiary = Color(0xFFD4D4D4),
    background = Color(0xFF000000),
    surface = Color(0xFF111111),
    onSurface = Color(0xFFE5E5E5),
)
private val MinimalLight = lightColorScheme(
    primary = Color(0xFF000000),
    secondary = Color(0xFF525252),
    tertiary = Color(0xFF737373),
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFF5F5F5),
    onSurface = Color(0xFF171717),
)

// 4. Cyberpunk Neon Color Schemes
private val CyberpunkDark = darkColorScheme(
    primary = Color(0xFF00F0FF),
    secondary = Color(0xFFFF0055),
    tertiary = Color(0xFF7000FF),
    background = Color(0xFF090A0F),
    surface = Color(0xFF13151D),
    onSurface = Color(0xFFE2E8F0),
)
private val CyberpunkLight = lightColorScheme(
    primary = Color(0xFF0284C7),
    secondary = Color(0xFFDB2777),
    tertiary = Color(0xFF7C3AED),
    background = Color(0xFFF8FAFC),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
)

// 5. Classic Paper Color Schemes
private val PaperDark = darkColorScheme(
    primary = Color(0xFFD4A373),
    secondary = Color(0xFFCCD5AE),
    tertiary = Color(0xFFE9EDC9),
    background = Color(0xFF1F1A17),
    surface = Color(0xFF2B2421),
    onSurface = Color(0xFFFAEDCD),
)
private val PaperLight = lightColorScheme(
    primary = Color(0xFF8C5830),
    secondary = Color(0xFF586F51),
    tertiary = Color(0xFFD4A373),
    background = Color(0xFFFDFBF7),
    surface = Color(0xFFF4EEDD),
    onSurface = Color(0xFF3E2723),
)

@Composable
fun CronoTheme(
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val themeManager = remember { ThemeManager.getInstance(context) }
    val themeSettings by themeManager.themeSettings.collectAsState()

    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeSettings.mode) {
        "DARK" -> true
        "WHITE" -> false
        else -> systemDark
    }

    val colorScheme = when (themeSettings.themeStyle) {
        "NEUMORPH" -> if (isDark) NeumorphDark else NeumorphLight
        "MINIMAL_COUNTDOWN" -> if (isDark) MinimalDark else MinimalLight
        "CYBERPUNK" -> if (isDark) CyberpunkDark else CyberpunkLight
        "CLASSIC_PAPER" -> if (isDark) PaperDark else PaperLight
        else -> {
            if (themeSettings.mode == "SYSTEM" && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (isDark) M3DarkColorScheme else M3LightColorScheme
            }
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            @Suppress("DEPRECATION")
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
        }
    }

    val fontSettingsManager = remember { FontSettingsManager.getInstance(context) }
    val fontSizes by fontSettingsManager.fontSettings.collectAsState()

    val typography = Typography(
        titleLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = fontSizes.titleLarge.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = fontSizes.headlineSmall.sp
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = fontSizes.titleMedium.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = fontSizes.bodyLarge.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = fontSizes.bodyMedium.sp
        ),
        bodySmall = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = fontSizes.bodySmall.sp
        ),
        labelSmall = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = fontSizes.labelSmall.sp
        )
    )

    CompositionLocalProvider(LocalFontSizes provides fontSizes) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
