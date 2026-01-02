package com.nexgo.wayapos.utils

object BankNameProvider {

    private val banksMap: HashMap<String, String> = hashMapOf()

    init {
        banksMap["2058"] = "Guaranty Trust Bank PLC"
        banksMap["2044"] = "Access Bank PLC"
        banksMap["2063"] = "Diamond Bank PLC"
        banksMap["2050"] = "ECOBANK NIGERIA PLC"
        banksMap["2084"] = "ENTERPRISE BANK"
        banksMap["2070"] = "FIDELITY BANK PLC"
        banksMap["2011"] = "FIRST BANK OF NIGERIA PLC"
        banksMap["2214"] = "FIRST CITY MONUMENT BANK PLC"
        banksMap["2030"] = "HERITAGE BANKING COMPANY LIMITED"
        banksMap["2301"] = "JAIZ BANK PLC"
        banksMap["2082"] = "KEYSTONE BANK"
        banksMap["2014"] = "MAINSTREET BANK"
        banksMap["2076"] = "POLARIS BANK PLC"
        banksMap["2039"] = "STANBIC-IBTC BANK PLC"
        banksMap["2232"] = "STERLING BANK PLC"
        banksMap["2032"] = "UNION BANK OF NIGERIA PLC"
        banksMap["2033"] = "UNITED BANK FOR AFRICA PLC"
        banksMap["2215"] = "UNITY BANK PLC"
        banksMap["2035"] = "WEMA BANK PLC"
        banksMap["2057"] = "ZENITH BANK PLC"
    }

    fun get(bankCode: String): String {
        return banksMap[bankCode] ?: "NO BANK"
    }

}