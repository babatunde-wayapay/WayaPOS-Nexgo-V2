package com.nexgo.wayapos.presentation.fundtransfer.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

data class FundTransferItemModel(
    val name: String,
    val color: Color,
    val category: FundTransferCategory,
    @DrawableRes val icon: Int
)

enum class FundTransferCategory {
    WAYA_BANK,
    COMMERCIAL_BANKS
}