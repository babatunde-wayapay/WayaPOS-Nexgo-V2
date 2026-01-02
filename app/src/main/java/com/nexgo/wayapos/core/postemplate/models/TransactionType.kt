package com.nexgo.wayapos.core.postemplate.models

enum class TransactionType(val code: Int, val mti: String, val displayName: String, val mtiResponse: String) {
    BALANCE(
        0x31,
        "0100",
        "BALANCE",
        "0110"
    ),
    PURCHASE(
        0x00,
        "0200",
        "PURCHASE",
        "0210"
    ), PURCHASEWITHCB(
        0x09,
        "0200",
        "PURCHASE WITH CASHBACK",
        "0210"
    ), CASHADVANCE(
        0x01,
        "0200",
        "CASH ADVANCE",
        "0210"
    ),
    REVERSAL(
        0x20,
        "0420",
        "REVERSAL",
        "0430"
    ),
    REFUND(
        0x20,
        "0200",
        "REFUND",
        "0210"
    ), PREAUTH(
        0x60,
        "0100",
        "PRE-AUTH",
        "0110"
    ),
    PREAUTHCOMPLETE(0x61, "0220", "PRE-AUTH COMPLETION", "0230");

    val codeAsString get() = code.toString(16).padStart(2, '0')
}