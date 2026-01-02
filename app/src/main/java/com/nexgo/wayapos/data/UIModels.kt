package com.nexgo.wayapos.data

import androidx.annotation.DrawableRes

data class TransactionInstruction(
    val title: String,
    val description: String
)

data class SingleSelectionMenuItem(
    @DrawableRes val icon: Int,
    val title: String
)