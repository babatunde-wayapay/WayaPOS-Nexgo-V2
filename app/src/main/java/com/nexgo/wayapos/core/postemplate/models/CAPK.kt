package com.nexgo.wayapos.core.postemplate.models

import kotlinx.serialization.Serializable

@Serializable
data class CAPK(
    val checksum: String,
    val idx: Int,
    val arithInd: Int,
    val rid: String,
    val hashInd: Int,
    val expiryDate: String,
    val exponent: String,
    val modulus: String,
)