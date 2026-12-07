package com.rafiqk.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.rafiqk.app.R

/** ذهب رفيقك: لون واحد للتفاصيل المهمة في كل الشاشات. */
val Gold = Color(0xFFE7C27D)
val GoldDeep = Color(0xFFC2974A)
val Mint = Color(0xFF7FD3B4)

/** لوحة الليل: كحلي متدرّج، ذهب، ولمسة نعناعية. هي المظهر الافتراضي. */
private val NightColors = darkColorScheme(
    primary = Gold,
    onPrimary = Color(0xFF23180A),
    primaryContainer = Color(0xFF2C2415),
    onPrimaryContainer = Color(0xFFF3E1BE),
    secondary = Mint,
    onSecondary = Color(0xFF06251B),
    secondaryContainer = Color(0xFF12302A),
    onSecondaryContainer = Color(0xFFC9EEDF),
    tertiary = Color(0xFF9FB6D8),
    onTertiary = Color(0xFF0A1626),
    background = Color(0xFF080D18),
    onBackground = Color(0xFFE8EDF6),
    surface = Color(0xFF101A2B),
    onSurface = Color(0xFFE8EDF6),
    surfaceVariant = Color(0xFF18263A),
    onSurfaceVariant = Color(0xFF9AA9C0),
    outline = Color(0xFF3C4B63),
    outlineVariant = Color(0xFF23324A),
    error = Color(0xFFF3B4A9),
    onError = Color(0xFF3B0A05),
)

/** لوحة النهار: ورق كريمي وذهب داكن، لمن يفضّل الفاتح من الإعدادات. */
private val DawnColors = lightColorScheme(
    primary = Color(0xFF1F6F5A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEFE6),
    onPrimaryContainer = Color(0xFF0B3B2F),
    secondary = Color(0xFF8A6414),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF7E9C8),
    onSecondaryContainer = Color(0xFF4A3507),
    tertiary = Color(0xFF3A6EA5),
    onTertiary = Color.White,
    background = Color(0xFFF8F2E6),
    onBackground = Color(0xFF1A2530),
    surface = Color(0xFFFFFDF8),
    onSurface = Color(0xFF1A2530),
    surfaceVariant = Color(0xFFEFE7D7),
    onSurfaceVariant = Color(0xFF5E6B78),
    outline = Color(0xFFB7B0A0),
    outlineVariant = Color(0xFFE4DCC9),
    error = Color(0xFFB3261E),
)

// خط Cairo: يُرفق داخل التطبيق ولا يعتمد على خط الجهاز.
private val Cairo = FontFamily(
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo, FontWeight.Medium),
    Font(R.font.cairo, FontWeight.SemiBold),
    Font(R.font.cairo, FontWeight.Bold),
)

/** أميري: خط نسخي عربي لاسم الصلاة والعدّاد الكبير. */
val AmiriDisplay = FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Bold),
)

private fun TextStyle.cairo(lineHeight: Int? = null): TextStyle =
    copy(fontFamily = Cairo, lineHeight = lineHeight?.sp ?: this.lineHeight)

private val base = Typography()

private val AppTypography = Typography(
    displayLarge = base.displayLarge.cairo(),
    displayMedium = base.displayMedium.cairo(),
    displaySmall = base.displaySmall.cairo(),
    headlineLarge = base.headlineLarge.cairo(),
    headlineMedium = base.headlineMedium.cairo(),
    headlineSmall = base.headlineSmall.cairo(),
    titleLarge = base.titleLarge.cairo(),
    titleMedium = base.titleMedium.cairo(),
    titleSmall = base.titleSmall.cairo(),
    bodyLarge = base.bodyLarge.cairo(lineHeight = 32),
    bodyMedium = base.bodyMedium.cairo(lineHeight = 26),
    bodySmall = base.bodySmall.cairo(lineHeight = 20),
    labelLarge = base.labelLarge.cairo(),
    labelMedium = base.labelMedium.cairo(),
    labelSmall = base.labelSmall.cairo(),
)

/** خلفية الشاشة نفسها: تدرّج لوني يغطي كل التطبيق. */
class RafiqkBackdrop(val brush: Brush, val isNight: Boolean)

val LocalBackdrop = staticCompositionLocalOf {
    RafiqkBackdrop(
        Brush.verticalGradient(
            listOf(Color(0xFF05080F), Color(0xFF0A1220), Color(0xFF122036), Color(0xFF0A1120)),
        ),
        true,
    )
}

private val NightBackdrop = RafiqkBackdrop(
    Brush.verticalGradient(
        listOf(Color(0xFF05080F), Color(0xFF0A1220), Color(0xFF122036), Color(0xFF0A1120)),
    ),
    true,
)

private val DawnBackdrop = RafiqkBackdrop(
    Brush.verticalGradient(
        listOf(Color(0xFFFFFCF4), Color(0xFFF7EEDC), Color(0xFFEFE3CC)),
    ),
    false,
)

@Composable
fun RafiqkTheme(night: Boolean = true, content: @Composable () -> Unit) {
    val colors = if (night) NightColors else DawnColors
    // التطبيق عربي بالكامل: نثبّت الاتجاه من اليمين لليسار مهما كانت لغة الجهاز
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalBackdrop provides (if (night) NightBackdrop else DawnBackdrop),
    ) {
        MaterialTheme(colorScheme = colors, typography = AppTypography, content = content)
    }
}
