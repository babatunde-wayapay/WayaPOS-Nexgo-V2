package com.nexgo.wayapos.keyexchange

data class TerminalKeys(
    val terminalMasterKey: String,
    val encryptedTerminalPinKey: String,
    val terminalPinKey: String,
    val terminalSessionKey: String,
    val params: String
)
