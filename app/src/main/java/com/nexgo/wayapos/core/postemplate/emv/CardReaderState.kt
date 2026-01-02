package com.nexgo.wayapos.core.postemplate.emv

import com.nexgo.wayapos.core.postemplate.models.CardInfo

sealed class CardReaderState {
    object Searching: CardReaderState()
    data class CardFound(val cardInfo: CardInfo): CardReaderState()
    data class OnError(val error: Throwable): CardReaderState()
}