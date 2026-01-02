package com.nexgo.wayapos.keyexchange

interface KeyExchangeRequest {

    suspend fun perform(terminalId: String): Result<TerminalKeys>
}