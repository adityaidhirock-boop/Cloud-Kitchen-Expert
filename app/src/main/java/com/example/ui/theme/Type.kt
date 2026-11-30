package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val InterFontFamily = FontFamily(Font(R.font.inter, FontWeight.Normal))

val JetBrainsMonoFontFamily = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))

object KitchenTextStyles {
  val HeadlineLg =
    TextStyle(
      fontFamily = InterFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 22.sp,
      lineHeight = 28.sp,
      letterSpacing = (-0.25).sp,
    )
  val HeadlineMd =
    TextStyle(
      fontFamily = InterFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 18.sp,
      lineHeight = 24.sp,
      letterSpacing = (-0.15).sp,
    )
  val TitleLg =
    TextStyle(
      fontFamily = InterFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 16.sp,
      lineHeight = 22.sp,
      letterSpacing = 0.sp,
    )
  val TitleMd =
    TextStyle(
      fontFamily = InterFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 14.sp,
      lineHeight = 20.sp,
      letterSpacing = 0.1.sp,
    )
  val BodyMd =
    TextStyle(
      fontFamily = InterFontFamily,
      fontWeight = FontWeight.Normal,
      fontSize = 14.sp,
      lineHeight = 20.sp,
      letterSpacing = 0.15.sp,
    )
  val BodySm =
    TextStyle(
      fontFamily = InterFontFamily,
      fontWeight = FontWeight.Normal,
      fontSize = 12.sp,
      lineHeight = 16.sp,
      letterSpacing = 0.2.sp,
    )
  val LabelLg =
    TextStyle(
      fontFamily = InterFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 14.sp,
      lineHeight = 20.sp,
      letterSpacing = 0.1.sp,
    )
  val LabelMd =
    TextStyle(
      fontFamily = InterFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 12.sp,
      lineHeight = 16.sp,
      letterSpacing = 0.25.sp,
    )
  val LabelSm =
    TextStyle(
      fontFamily = InterFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 11.sp,
      lineHeight = 14.sp,
      letterSpacing = 0.3.sp,
    )
  val MonoLg =
    TextStyle(
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 22.sp,
      lineHeight = 28.sp,
      letterSpacing = (-0.25).sp,
      fontFeatureSettings = "tnum",
    )
  val MonoHeadlineMd =
    TextStyle(
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 18.sp,
      lineHeight = 24.sp,
      letterSpacing = (-0.15).sp,
      fontFeatureSettings = "tnum",
    )
  val MonoTitleLg =
    TextStyle(
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 16.sp,
      lineHeight = 22.sp,
      letterSpacing = 0.sp,
      fontFeatureSettings = "tnum",
    )
  val MonoMd =
    TextStyle(
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 13.sp,
      lineHeight = 18.sp,
      letterSpacing = 0.sp,
      fontFeatureSettings = "tnum",
    )
  val MonoSm =
    TextStyle(
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.Medium,
      fontSize = 11.sp,
      lineHeight = 16.sp,
      letterSpacing = 0.sp,
      fontFeatureSettings = "tnum",
    )
}

val Typography =
  Typography(
    headlineLarge = KitchenTextStyles.HeadlineLg,
    headlineMedium = KitchenTextStyles.HeadlineMd,
    titleLarge = KitchenTextStyles.TitleLg,
    titleMedium = KitchenTextStyles.TitleMd,
    bodyLarge = KitchenTextStyles.BodyMd,
    bodyMedium = KitchenTextStyles.BodyMd,
    bodySmall = KitchenTextStyles.BodySm,
    labelLarge = KitchenTextStyles.LabelLg,
    labelMedium = KitchenTextStyles.LabelMd,
    labelSmall = KitchenTextStyles.LabelSm,
  )
