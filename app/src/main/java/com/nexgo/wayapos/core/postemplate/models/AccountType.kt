package com.nexgo.wayapos.core.postemplate.models

enum class AccountType(val code: Int) {
    SAVINGS(10),
    CURRENT(20),
    CREDIT(30),
    DEFAULT(0x00);

    val displayName get() = name.lowercase().replaceFirstChar { it.uppercase() }
    val codeAsString get() = "$code".padStart(2, '0')
}