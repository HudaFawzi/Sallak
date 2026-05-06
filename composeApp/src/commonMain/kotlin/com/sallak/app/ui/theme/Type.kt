package com.sallak.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.omnes_bold
import sallak.composeapp.generated.resources.omnes_light
import sallak.composeapp.generated.resources.omnes_medium
import sallak.composeapp.generated.resources.omnes_regular
import sallak.composeapp.generated.resources.omnes_semi_bold

@Composable
fun sallakTypography(): Typography {
    val family = FontFamily(
        Font(Res.font.omnes_regular, FontWeight.Normal),
        Font(Res.font.omnes_light, FontWeight.Light),
        Font(Res.font.omnes_medium, FontWeight.Medium),
        Font(Res.font.omnes_semi_bold, FontWeight.SemiBold),
        Font(Res.font.omnes_bold, FontWeight.Bold)
    )

    val default = Typography()
    return Typography(
        displayLarge = default.displayLarge.copy(fontFamily = family),
        displayMedium = default.displayMedium.copy(fontFamily = family),
        displaySmall = default.displaySmall.copy(fontFamily = family),
        headlineLarge = default.headlineLarge.copy(fontFamily = family),
        headlineMedium = default.headlineMedium.copy(fontFamily = family),
        headlineSmall = default.headlineSmall.copy(fontFamily = family),
        titleLarge = default.titleLarge.copy(fontFamily = family, fontWeight = FontWeight.SemiBold),
        titleMedium = default.titleMedium.copy(
            fontFamily = family, fontWeight = FontWeight.SemiBold
        ),
        titleSmall = default.titleSmall.copy(fontFamily = family, fontWeight = FontWeight.SemiBold),
        bodyLarge = default.bodyLarge.copy(fontFamily = family),
        bodyMedium = default.bodyMedium.copy(fontFamily = family),
        bodySmall = default.bodySmall.copy(fontFamily = family),
        labelLarge = default.labelLarge.copy(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp
        ),
        labelMedium = default.labelMedium.copy(fontFamily = family),
        labelSmall = default.labelSmall.copy(fontFamily = family)
    )
}
