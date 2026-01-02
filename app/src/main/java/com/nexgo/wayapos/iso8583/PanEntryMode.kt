package com.nexgo.wayapos.iso8583

object PanEntryMode {
    const val UNKNOWN = "00"
    const val MANUAL = "01"
    const val MAG_STRIPE = "02"
    const val BARCODE = "03"
    const val OCR = "04"
    const val ICC_CVV_MAY_BE_CHECKED = "05"
    const val AUTO_ENTRY_VIA_CONTACTLESS_ICC = "07"
    const val MAGNETIC_STRIP_FROM_TRACK_2 = "90"
    const val AUTO_ENTRY_VIA_CONTACTLESS_MAGNETIC_STRIPE = "91"
    const val ICC_CVV_MAY_NOT_BE_CHECKED = "95"
}