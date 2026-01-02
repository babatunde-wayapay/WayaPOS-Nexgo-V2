package com.nexgo.wayapos.presentation.billpayment.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable

@Immutable
data class BillsItemModel(
    val name: String,
    val category: BillsCategory,
    @DrawableRes val icon: Int
)

enum class BillsCategory {
    AIRTIME, DATA, ELECTRICITY, CABLE, E_PIN, BETTING,
}