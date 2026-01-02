package com.nexgo.wayapos.presentation.eod.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

data class EodItemModel(
    val name: String,
    val color: Color,
    val category: EodCategory,
    @DrawableRes val icon: Int
)
