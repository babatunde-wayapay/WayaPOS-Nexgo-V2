package com.nexgo.wayapos.presentation.services.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

data class ServicesItemModel(
    val name: String,
    val color: Color,
    val category: ServicesCategory,
    @DrawableRes val icon: Int
)

enum class ServicesCategory {
    KEY_EXCHANGE,
    POS_PIN,
    LOGOUT
}