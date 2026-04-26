package com.example.animefans.presentation.common

import android.content.Context
import com.example.animefans.R

class AppStringResolver(
    private val context: Context
) {
    fun featureNotImplemented(): String = context.getString(R.string.feature_not_implemented)

    fun actionNotImplemented(actionLabelResId: Int): String {
        return context.getString(
            R.string.action_not_implemented,
            context.getString(actionLabelResId)
        )
    }
}
