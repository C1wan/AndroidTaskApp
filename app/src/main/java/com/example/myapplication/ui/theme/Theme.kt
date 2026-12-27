
package com.example.myapplication.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(

    primary = Color(0xFF4659B5),
    onPrimary = Color.White,

    primaryContainer = Color(0xFFDEE5FF),
    onPrimaryContainer = Color(0xFF192659),

    secondary = Color(0xFF59637D),
    onSecondary = Color.White,

    secondaryContainer = Color(0xFFE5E9F5),
    onSecondaryContainer = Color(0xFF242C40),

    background = Color(0xFFF5F6FA),
    onBackground = Color(0xFF171A24),

    surface = Color.White,
    onSurface = Color(0xFF171A24),

    surfaceVariant = Color(0xFFF0F2F9),
    onSurfaceVariant = Color(0xFF555D72),

    surfaceContainer = Color(0xFFEDF0F7),
    surfaceContainerLow = Color(0xFFF4F5FA),
    surfaceContainerLowest = Color.White,
    surfaceContainerHigh = Color(0xFFE7EAF3),
    surfaceContainerHighest = Color(0xFFE1E5EF),

    outline = Color(0xFF9299AA),
    outlineVariant = Color(0xFFDCE0EA),

    error = Color(0xFFBA1A1A)
)

private val DarkColors = darkColorScheme(

    primary = Color(0xFFB8C5FF),
    onPrimary = Color(0xFF182659),

    primaryContainer = Color(0xFF303E75),
    onPrimaryContainer = Color(0xFFDEE5FF),

    secondary = Color(0xFFBBC5E0),
    onSecondary = Color(0xFF252F48),

    secondaryContainer = Color(0xFF30394E),
    onSecondaryContainer = Color(0xFFDFE5F8),

    background = Color(0xFF11131B),
    onBackground = Color(0xFFE9EAF2),

    surface = Color(0xFF1B1E2A),
    onSurface = Color(0xFFE9EAF2),

    surfaceVariant = Color(0xFF252938),
    onSurfaceVariant = Color(0xFFB9C0D2),

    surfaceContainerLowest = Color(0xFF11131B),
    surfaceContainerLow = Color(0xFF171923),
    surfaceContainer = Color(0xFF1F222E),
    surfaceContainerHigh = Color(0xFF272B39),
    surfaceContainerHighest = Color(0xFF303646),

    outline = Color(0xFF8991A5),
    outlineVariant = Color(0xFF343A4A),

    error = Color(0xFFFFB4AB)
)

private val TaskShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val TaskTypography = Typography(

    headlineLarge = TextStyle(
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 38.sp
    ),

    headlineMedium = TextStyle(
        fontSize = 28.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 34.sp
    ),

    headlineSmall = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 30.sp
    ),

    titleLarge = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 26.sp
    ),

    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 22.sp
    ),

    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),

    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),

    labelLarge = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium
    )
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = TaskTypography,
        shapes = TaskShapes,
        content = content
    )
}
