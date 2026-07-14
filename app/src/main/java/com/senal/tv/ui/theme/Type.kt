package com.senal.tv.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Typography

val SenalTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 44.sp, color = SenalWhite),
    displayMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 36.sp, color = SenalWhite),
    headlineLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 28.sp, color = SenalWhite),
    headlineMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 24.sp, color = SenalWhite),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 20.sp, color = SenalWhite),
    titleMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 18.sp, color = SenalWhite),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp, color = SenalWhite),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, color = SenalTextSecondary),
    labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, color = SenalWhite),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, color = SenalTextSecondary),
)
