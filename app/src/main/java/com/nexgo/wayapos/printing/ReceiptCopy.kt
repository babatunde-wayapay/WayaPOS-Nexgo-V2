package com.nexgo.wayapos.printing

enum class ReceiptCopy {
    CUSTOMER, MERCHANT;

    val copyText: String get() = "$name copy"
}