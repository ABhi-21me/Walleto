package com.walleto.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.walleto.app.R

private val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private val PoppinsGoogleFont = GoogleFont("Poppins")
private val InterGoogleFont = GoogleFont("Inter")

val PoppinsFontFamily = FontFamily(
    Font(googleFont = PoppinsGoogleFont, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = PoppinsGoogleFont, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = PoppinsGoogleFont, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = PoppinsGoogleFont, fontProvider = fontProvider, weight = FontWeight.Bold),
    Font(googleFont = PoppinsGoogleFont, fontProvider = fontProvider, weight = FontWeight.ExtraBold)
)

val InterFontFamily = FontFamily(
    Font(googleFont = InterGoogleFont, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = InterGoogleFont, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = InterGoogleFont, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = InterGoogleFont, fontProvider = fontProvider, weight = FontWeight.Bold)
)

// Poppins for headings, Inter for body/numbers (WALLETO_MASTER_BUILD_SPEC.md §1)
val WalletoTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp,
        lineHeight = 38.sp
    ),
    displayMedium = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)
