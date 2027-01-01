package com.sycord.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val SyCordWhite = Color(0xFFFFFFFF)
val SyCordBackground = Color(0xFFF7F7F9)
val SyCordPrimary = Color(0xFF6838F5)
val SyCordPrimarySoft = Color(0xFFF3EEFF)
val SyCordTextPrimary = Color(0xFF171717)
val SyCordTextSecondary = Color(0xFF777777)
val SyCordBorder = Color(0xFFE8E8EE)
val SyCordDanger = Color(0xFFDC2626)
val SyCordWarning = Color(0xFFD97706)
val SyCordSuccess = Color(0xFF16A34A)

private val SyCordColorScheme = lightColorScheme(
    primary = SyCordPrimary,
    onPrimary = SyCordWhite,
    primaryContainer = SyCordPrimarySoft,
    onPrimaryContainer = SyCordPrimary,
    background = SyCordBackground,
    onBackground = SyCordTextPrimary,
    surface = SyCordWhite,
    onSurface = SyCordTextPrimary,
    surfaceVariant = SyCordBackground,
    onSurfaceVariant = SyCordTextSecondary,
    outline = SyCordBorder,
    error = SyCordDanger
)

private val SyCordTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        color = SyCordTextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold,
        color = SyCordTextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        color = SyCordTextPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal,
        color = SyCordTextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal,
        color = SyCordTextSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = SyCordTextPrimary
    )
)

private val SyCordShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp)
)

@Composable
fun SyCordTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SyCordColorScheme,
        typography = SyCordTypography,
        shapes = SyCordShapes,
        content = content
    )
}
