package com.nexgo.wayapos.utils

//import android.graphics.Bitmap
//import com.google.zxing.MultiFormatWriter
//import com.journeyapps.barcodescanner.BarcodeEncoder
//
//object QrCodeBuilder {
//
//    fun create(content: String, size: Int = 100): Bitmap {
//        val bitMatrix = MultiFormatWriter().encode(
//            content,
//            com.google.zxing.BarcodeFormat.QR_CODE,
//            size,
//            size
//        )
//
//        val barcodeEncoder = BarcodeEncoder()
//        return barcodeEncoder.createBitmap(bitMatrix)
//    }
//
//}