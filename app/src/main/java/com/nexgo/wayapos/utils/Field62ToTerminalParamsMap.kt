package com.nexgo.wayapos.utils

object Field62ToTerminalParamsMap {

    fun parse(field62: String): Map<String, String> {
        val map = parseParams(field62)
        val clientParameters = HashMap<String, String>()
        clientParameters["MerchantID"] = map["03"].orEmpty()
        clientParameters["MerchantCategoryCode"] = map["08"].orEmpty()
        clientParameters["MerchantName"] = map["52"].orEmpty()
        return clientParameters
    }
}