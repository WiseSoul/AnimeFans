package com.example.animefans.ui.theme

import androidx.annotation.DimenRes
import androidx.annotation.FractionRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import android.content.res.Resources
import androidx.compose.ui.platform.LocalResources

/**
 * Reads a dimension resource and converts its dp-based value into sp.
 *
 * Useful for text-related values such as font size, line height, and letter
 * spacing that are stored in `dimens.xml` but consumed by Compose as [TextUnit].
 */
@Composable
fun dimensionTextUnitResource(@DimenRes id: Int): TextUnit {
    val resources = LocalResources.current
    val density = LocalDensity.current
    val px = resources.getDimension(id)

    return (px / density.density / density.fontScale).sp
}

@Composable
fun fractionResourceValue(@FractionRes id: Int, fallback: Float = 0f): Float {
    val resources = LocalResources.current

    return try {
        resources.getFraction(id, 1, 1)
    } catch (_: Resources.NotFoundException) {
        fallback
    }
}
