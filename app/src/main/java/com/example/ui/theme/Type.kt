package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Alabaster Studio Typography
 * ---------------------------------------------------------------
 * 2-font editorial pairing:
 *  1. Fraunces (Display & Editorial Serif) — variable axes: opsz (24–72), SOFT (35–65), WONK = 0.
 *  2. Plus Jakarta Sans (Modern Geometric-Humanist UI Sans) — variable weights 300–800.
 *
 * Numeric counters, timers, streaks, dates, scores, and metrics should apply [tabular]
 * (`fontFeatureSettings = "tnum"`) so digits never jitter when updating.
 */
@OptIn(ExperimentalTextApi::class)
val Fraunces = FontFamily(
    Font(
        resId = R.font.fraunces_variable,
        weight = FontWeight.Light,
        style = FontStyle.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(FontWeight.Light.weight),
            FontVariation.Setting("opsz", 72f),
            FontVariation.Setting("SOFT", 40f),
            FontVariation.Setting("WONK", 0f)
        )
    ),
    Font(
        resId = R.font.fraunces_variable,
        weight = FontWeight.Normal,
        style = FontStyle.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(FontWeight.Normal.weight),
            FontVariation.Setting("opsz", 48f),
            FontVariation.Setting("SOFT", 50f),
            FontVariation.Setting("WONK", 0f)
        )
    ),
    Font(
        resId = R.font.fraunces_variable,
        weight = FontWeight.Medium,
        style = FontStyle.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(FontWeight.Medium.weight),
            FontVariation.Setting("opsz", 36f),
            FontVariation.Setting("SOFT", 55f),
            FontVariation.Setting("WONK", 0f)
        )
    ),
    Font(
        resId = R.font.fraunces_variable,
        weight = FontWeight.SemiBold,
        style = FontStyle.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(FontWeight.SemiBold.weight),
            FontVariation.Setting("opsz", 28f),
            FontVariation.Setting("SOFT", 60f),
            FontVariation.Setting("WONK", 0f)
        )
    ),
    Font(
        resId = R.font.fraunces_italic,
        weight = FontWeight.Normal,
        style = FontStyle.Italic,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(FontWeight.Normal.weight),
            FontVariation.Setting("opsz", 36f),
            FontVariation.Setting("SOFT", 55f),
            FontVariation.Setting("WONK", 0f)
        )
    ),
    Font(
        resId = R.font.fraunces_italic,
        weight = FontWeight.Medium,
        style = FontStyle.Italic,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(FontWeight.Medium.weight),
            FontVariation.Setting("opsz", 36f),
            FontVariation.Setting("SOFT", 60f),
            FontVariation.Setting("WONK", 0f)
        )
    )
)

@OptIn(ExperimentalTextApi::class)
val FrauncesItalic = FontFamily(
    Font(
        resId = R.font.fraunces_italic,
        weight = FontWeight.Light,
        style = FontStyle.Italic,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(FontWeight.Light.weight),
            FontVariation.Setting("opsz", 48f),
            FontVariation.Setting("SOFT", 50f),
            FontVariation.Setting("WONK", 0f)
        )
    ),
    Font(
        resId = R.font.fraunces_italic,
        weight = FontWeight.Normal,
        style = FontStyle.Italic,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(FontWeight.Normal.weight),
            FontVariation.Setting("opsz", 36f),
            FontVariation.Setting("SOFT", 55f),
            FontVariation.Setting("WONK", 0f)
        )
    ),
    Font(
        resId = R.font.fraunces_italic,
        weight = FontWeight.Medium,
        style = FontStyle.Italic,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(FontWeight.Medium.weight),
            FontVariation.Setting("opsz", 28f),
            FontVariation.Setting("SOFT", 60f),
            FontVariation.Setting("WONK", 0f)
        )
    )
)

@OptIn(ExperimentalTextApi::class)
val PlusJakartaSans = FontFamily(
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Light,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Light.weight))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Normal.weight))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Medium.weight))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.SemiBold.weight))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Bold.weight))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.ExtraBold.weight))
    )
)

/** Convenience alias for tabular numerals in UI sans. */
val IBMPlexMonoFontFamily = PlusJakartaSans

/** Applies tabular numerals (`tnum`) to prevent digit jitter on counters, timers, and dates. */
fun TextStyle.tabular(): TextStyle = this.copy(fontFeatureSettings = "tnum")

/** Dedicated Hero number style (56.sp–62.sp Fraunces Light with tabular numerals). */
val HeroNumberStyle = TextStyle(
    fontFamily = Fraunces,
    fontWeight = FontWeight.Light,
    fontSize = 58.sp,
    lineHeight = 60.sp,
    letterSpacing = (-1.6).sp,
    fontFeatureSettings = "tnum"
)

/** Dedicated Editorial quote style (Fraunces Italic). */
val EditorialQuoteStyle = TextStyle(
    fontFamily = Fraunces,
    fontStyle = FontStyle.Italic,
    fontWeight = FontWeight.Normal,
    fontSize = 15.sp,
    lineHeight = 23.sp,
    letterSpacing = (-0.1).sp
)

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = Fraunces,
        fontWeight = FontWeight.Light,
        fontSize = 54.sp,
        lineHeight = 56.sp,
        letterSpacing = (-1.6).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = Fraunces,
        fontWeight = FontWeight.Normal,
        fontSize = 42.sp,
        lineHeight = 46.sp,
        letterSpacing = (-1.1).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = Fraunces,
        fontWeight = FontWeight.Normal,
        fontSize = 32.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.7).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = Fraunces,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = Fraunces,
        fontWeight = FontWeight.Normal,
        fontSize = 23.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.35).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = Fraunces,
        fontWeight = FontWeight.Medium,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.25).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.5.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Medium,
        fontSize = 14.5.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.1).sp,
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
        letterSpacing = (-0.1).sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.5.sp,
        letterSpacing = (-0.05).sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.1.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 1.1.sp,
    )
)
