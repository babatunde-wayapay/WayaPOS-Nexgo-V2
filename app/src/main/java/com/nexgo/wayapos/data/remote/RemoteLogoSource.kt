package com.nexgo.wayapos.data.remote

import javax.inject.Inject

class RemoteLogoSource @Inject constructor(
//    private val sessionManager: SessionManager
) {

//    fun get(): Bitmap? = try {
//        BitmapFactory.decodeStream(
//            URL(buildLogoUrl()).openConnection()
//                .run {
//                    connectTimeout = 15_000 //ms
//                    getInputStream()
//                }
//        )
//    } catch (e: Exception) {
//        Timber.e(e)
//        null
//    }

//    fun buildLogoUrl() = buildString {
//        append("https://ga-pos-banklogos.s3-eu-west-1.amazonaws.com/")
//        if (!sessionManager.getBankLogoCode().isNullOrBlank()) {
//            append(sessionManager.getBankLogoCode())
//        } else {
//            append(sessionManager.getTerminalID().take(4))
//        }
//        append(".png")
//    }
}