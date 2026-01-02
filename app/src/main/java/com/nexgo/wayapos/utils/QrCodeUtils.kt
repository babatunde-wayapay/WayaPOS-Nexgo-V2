package com.nexgo.wayapos.utils


//object QrCodeUtils {
//    /**
//     * Generates a plain QR code content
//     * @param transactionData the transactionData response
//     * @param sessionManager the SharedPreference wrapper class
//     * @return String
//     * */
//    fun generatePlainQRCode(transactionInfo: TransactionInfo, sessionManager: SessionManager): String {
//        val transPack = StringBuilder()
//            .append(sessionManager.getTerminalID())
//            .append(",")
//            .append(transactionInfo.rrn)
//            .append(",")
//            .append(transactionInfo.receiptDateTime)
//            .append(",")
//            .append(transactionInfo.amount)
//            .toString();
//        Timber.d(transPack);
//        return transPack;
//    }
//
//
//    /**
//     * Generates an encrypted QR code content
//     * @param rrn the reference returned from the PTSA
//     * @param stan of the receipt the transactionData response
//     * @param maskedCardPan the masked card pan.
//     * @param authCode
//     * @param amount
//     * @param dateTime the date and time of the transaction in yyyy-MM-dd HH:mm:ss format
//     * @param sessionManager the SharedPreference wrapper class
//     * @return String
//     * */
//    fun generateEncryptedQRCodeContent(
//        transactionInfo: TransactionInfo,
//        sessionManager: SessionManager
//    ): String {
//        val transPack = StringBuilder()
//            .append(sessionManager.getTerminalID())
//            .append(",")
//            .append(transactionInfo.rrn)
//            .append(",")
//            .append(transactionInfo.getDateTime())
//            .append(",")
//            .append(transactionInfo.stan)
//            .append(",")
//            .append(transactionInfo.amount)
//            .append(",")
//            .append(transactionInfo.cardInfo?.pan.maskCardSerial())
//            .append(",")
//            .append(transactionInfo.responseInfo?.authCode.orEmpty())
//        .toString()
//        Timber.d(transPack)
//        val result = Md5Cryptor().convert(transPack);
//        Timber.d(result);
//        Timber.d("[" + result.plus(",").plus(transPack) + "]");
//        val aesEncrypt = AesCryptor().encryptQrCodeContent(
//            encryptionKey = BuildConfig.ENCRYPTION_KEY,
//            encryptionInitVector = BuildConfig.ENCRYPTION_IV,
//            content = result.plus(",").plus(transPack)
//        )
//
//        val aesDecrypt = AesCryptor().decryptQrCodeContent(
//            encryptionKey = BuildConfig.ENCRYPTION_KEY,
//            encryptionInitVector = BuildConfig.ENCRYPTION_IV,
//            content = aesEncrypt
//        )
//        Timber.d("Aes Encrypt: %s", aesEncrypt);
//        Timber.d("Aes Decrypt: %s", aesDecrypt);
//        return aesEncrypt;
//    }
//
//}