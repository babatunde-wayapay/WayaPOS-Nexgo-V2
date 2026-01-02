package com.nexgo.wayapos.data.models

enum class TransactionStatus {
    Approved,
    PartiallyApproved,
    Declined,
    Failed,
    Pending,
    Cancelled,
    ;
    companion object {
        fun getStatus(respCode: String): TransactionStatus? {
            return when (respCode) {
                "00" -> Approved
                "10" -> PartiallyApproved
                else -> Declined }
        }
    }
}

