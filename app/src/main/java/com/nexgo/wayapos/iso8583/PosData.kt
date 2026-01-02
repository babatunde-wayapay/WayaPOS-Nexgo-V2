package com.nexgo.wayapos.iso8583

import com.nexgo.wayapos.core.postemplate.models.TransactionInfo


data class PosData(
    val cardDataInputCapability: String,
    val cardHolderAuthCapability: String,
    val cardCaptureCapability: String,
    val operationEnvironment: String,
    val cardHolderPresence: String,
    val cardPresence: String,
    val actualCardDataInputMode: String,
    val actualCardHolderAuthMethod: String,
    val cardHolderAuthEntity: String,
    val cardDataOutputCapability: String,
    val terminalOutputCapability: String,
    val pinCaptureCapability: String,
    val terminalOperator: String,
    val terminalType: String
) {
    val value
        get() = cardDataInputCapability + cardHolderAuthCapability + cardCaptureCapability +
                operationEnvironment + cardHolderPresence + cardPresence + actualCardDataInputMode + actualCardHolderAuthMethod +
                cardHolderAuthEntity + cardDataOutputCapability + terminalOutputCapability + pinCaptureCapability +
                terminalOperator + terminalType

    companion object {
        fun fromTransactionInfo(transactionInfo: TransactionInfo): PosData {
            return PosData(
                cardDataInputCapability = "A",
                cardHolderAuthCapability = "1",
                cardCaptureCapability = "1",
                operationEnvironment = "1",
                cardHolderPresence = "0",
                cardPresence = "1",
                actualCardDataInputMode = "7",
                actualCardHolderAuthMethod = "1",
                cardHolderAuthEntity = "1",
                cardDataOutputCapability = "3",
                terminalOutputCapability = "4",
                pinCaptureCapability = "C",
                terminalOperator = "1",
                terminalType = "01"
            )
        }
    }
}
