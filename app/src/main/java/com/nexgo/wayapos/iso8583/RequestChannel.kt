package com.nexgo.wayapos.iso8583

import org.jpos.iso.BaseChannel
import org.jpos.iso.ISOPackager
import org.jpos.iso.SunJSSESocketFactory
import org.jpos.iso.channel.NACChannel

class RequestChannel private constructor(
    host: String,
    port: Int,
    isoPackager: ISOPackager
) : BaseChannel(host, port, isoPackager) {

    companion object {
        fun getChannel(host: String, port: Int, isSSL: Boolean): BaseChannel {
            return NACChannel(host, port, RequestPackager(), null).apply {
                if (isSSL) socketFactory = SunJSSESocketFactory()
                timeout = 60_000
            }
        }
    }

    override fun getTimeout(): Int = 60_000
}