package com.nexgo.wayapos.iso8583

class IsoResponseConstants {


    companion object {
        val DEFAULT_REVERSAL_CODES = listOf(
            HostErrorConstant.TIME_OUT,
            HostErrorConstant.HOST_DISCONNECT,
            HostErrorConstant.ERROR_PACKAGING_MESSAGE,
            HostErrorConstant.MALFORMED_RESPONSE
        )

        val DEFAULT_APPROVED_CODES = listOf("00")
    }


}