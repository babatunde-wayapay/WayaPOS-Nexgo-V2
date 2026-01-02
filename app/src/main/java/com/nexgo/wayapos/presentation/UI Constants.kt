package com.nexgo.wayapos.presentation

import com.nexgo.wayapos.R
import com.nexgo.wayapos.data.SingleSelectionMenuItem


val defaultAccountTypeList = listOf<SingleSelectionMenuItem>(
    SingleSelectionMenuItem(
        icon = R.drawable.ic_card,
        title = "Default"
    ),
    SingleSelectionMenuItem(
        icon = R.drawable.ic_card,
        title = "Savings"
    ),
    SingleSelectionMenuItem(
        icon = R.drawable.ic_card,
        title = "Current"
    ),
)