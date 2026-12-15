package com.revenant.player.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.revenant.player.R

private val Ember = Color(0xFFE0573A)
private val colors = darkColorScheme(
    primary = Ember,
    onPrimary = Color(0xFFFFFFFF),
    background = Color(0xFF111113),
    surface = Color(0xFF1C1C20),
    surfaceVariant = Color(0xFF2A2A30),
    onBackground = Color(0xFFF2F2F4),
    onSurface = Color(0xFFF2F2F4),
    onSurfaceVariant = Color(0xFFB8B8C0),
    error = Color(0xFFE5484D)
)
private val Inter = FontFamily(Font(R.font.inter, FontWeight.Normal))

@Composable
fun RevenantTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colors,
        typography = androidx.compose.material3.Typography(
            headlineSmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 30.sp),
            titleLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 26.sp),
            titleMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp),
            bodyLarge = TextStyle(fontFamily = Inter, fontSize = 16.sp, lineHeight = 24.sp),
            bodyMedium = TextStyle(fontFamily = Inter, fontSize = 14.sp, lineHeight = 21.sp),
            labelLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        ),
        content = content
    )
}

