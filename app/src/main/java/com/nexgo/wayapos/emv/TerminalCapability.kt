package com.nexgo.wayapos.emv

object TerminalCapability {
    const val TERMINAL_CAPABILITY_CVM = "E0F8C8" // Tag : 9F33  // Signature Required

    const val TERMINAL_CAPABILITY_ONLINE_ONLY = "A040C8" // Tag : 9F33  // Signature Required

    const val TERMINAL_CAPABILITY_NO_CVM = "E0DOC8" // Tag : 9F33

    const val TERMINAL_CAPABILITY_CVM_ONLY = "E020C8" // Tag: 9F33 // Signature only

    const val ADDITIONAL_TERMINAL_CAPABILITY = "7F00F0F001" // Tag : 9F40  or // 6000F0A001
}