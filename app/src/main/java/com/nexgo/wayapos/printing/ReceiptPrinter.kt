package com.nexgo.wayapos.printing

import com.nexgo.wayapos.core.postemplate.models.TransactionInfo
import com.nexgo.wayapos.data.local.entity.GenericTransaction
import com.nexgo.wayapos.domain.model.BillsPayment
import com.nexgo.wayapos.domain.model.FundTransfer


interface ReceiptPrinter {
    suspend fun printTransactionReceipt(
        transactionInfo: TransactionInfo,
        receiptCopy: ReceiptCopy
    ): Result<Boolean>

    suspend fun reprintTransactionReceipt(
        transaction: GenericTransaction
    ): Result<Boolean>

    suspend fun printEndOfDayReceipt(
        transactions: List<GenericTransaction>
    ): Result<Boolean>

    suspend fun printFundTransferReceipt(
        fundTransfer: FundTransfer,
        receiptCopy: ReceiptCopy
    ): Result<Boolean>

    suspend fun printBillsPaymentReceipt(
        billsPayment: BillsPayment,
        receiptCopy: ReceiptCopy
    ): Result<Boolean>
}