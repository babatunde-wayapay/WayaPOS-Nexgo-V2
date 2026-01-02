package com.nexgo.wayapos.presentation.home.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable

@Immutable
data class MenuItemModel(
    val name: String,
    val category: MenuCategory,
    @DrawableRes val icon: Int
)
