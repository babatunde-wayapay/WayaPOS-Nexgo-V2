package com.nexgo.wayapos.data.remote

import org.jpos.iso.ISOMsg

interface ISO8583Service {
    suspend fun sendRequest(isoMsg: ISOMsg, sessionKey: String = ""): Result<ISOMsg>
}