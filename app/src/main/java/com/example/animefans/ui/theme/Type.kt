package com.example.animefans.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.animefans.R

@Composable
fun animeFansTypography(): Typography {
    return Typography(
        bodyLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = dimensionTextUnitResource(R.dimen.text_size_body_large),
            lineHeight = dimensionTextUnitResource(R.dimen.typography_body_large_line_height),
            letterSpacing = dimensionTextUnitResource(R.dimen.typography_body_large_letter_spacing)
        ),
        titleLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Black,
            fontSize = dimensionTextUnitResource(R.dimen.text_size_title_large),
            lineHeight = dimensionTextUnitResource(R.dimen.typography_title_large_line_height),
            letterSpacing = dimensionTextUnitResource(R.dimen.typography_title_large_letter_spacing)
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Bold,
            fontSize = dimensionTextUnitResource(R.dimen.text_size_title_medium),
            lineHeight = dimensionTextUnitResource(R.dimen.typography_title_medium_line_height),
            letterSpacing = dimensionTextUnitResource(R.dimen.typography_title_medium_letter_spacing)
        ),
        bodySmall = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = dimensionTextUnitResource(R.dimen.text_size_body_small),
            lineHeight = dimensionTextUnitResource(R.dimen.typography_body_small_line_height),
            letterSpacing = dimensionTextUnitResource(R.dimen.typography_body_small_letter_spacing)
        ),
        labelSmall = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Bold,
            fontSize = dimensionTextUnitResource(R.dimen.text_size_label_small),
            lineHeight = dimensionTextUnitResource(R.dimen.typography_label_small_line_height),
            letterSpacing = dimensionTextUnitResource(R.dimen.typography_label_small_letter_spacing)
        )
    )
}
