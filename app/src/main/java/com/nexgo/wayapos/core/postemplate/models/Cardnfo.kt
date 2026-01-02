package com.nexgo.wayapos.core.postemplate.models

import kotlinx.serialization.Serializable

@Serializable
data class CardInfo(
    var pan: String,
    var expiry: String,
    var track2: String,
    var aid: String = "",
    var cardHolderName: String,
    var cardLabel: String = "",
    var sequenceNumber: String = "",
    var isOnlinePin: Boolean = false,
    var iccData: String,
    var cardSlotType: CardSlotType?,
    var pinData: String? = null,
) {
    val serviceCode: String
        get() {
            val remainderData = track2.substring(pan.length + 1)
            return remainderData.substring(4, 7)
        }
}