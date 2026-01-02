package com.nexgo.wayapos.data.repositories


import com.nexgo.wayapos.core.postemplate.models.TransactionInfo
import com.nexgo.wayapos.core.postemplate.models.TxState
import com.nexgo.wayapos.data.local.entity.GenericTransaction
import com.nexgo.wayapos.data.local.entity.NonCardTransactionEntity
import com.nexgo.wayapos.data.local.entity.TransactionEntity


interface TransactionRepository {
    suspend fun saveTransaction(transactionInfo: TransactionInfo): Boolean
    suspend fun updateTransaction(transactionEntity: TransactionEntity): Boolean
    suspend fun updateTransactionStatusByRRN(tid: String, stan: String, rrn: String, txState: TxState): Boolean
    suspend fun getNonCardTransactionByReference(reference: String, paymentChannel: String): NonCardTransactionEntity?

    suspend fun getTransactionEntityByTidRrnAndStan(tid: String, rrn: String, stan: String): TransactionEntity?

    suspend fun getLastTransaction(): GenericTransaction?

    suspend fun getTransactionByStan(stan: String): GenericTransaction?

    suspend fun getTransactionByRRN(rrn: String): TransactionInfo?
    suspend fun getEOD(): List<GenericTransaction>
    suspend fun getTotal(): List<GenericTransaction>
    suspend fun getEODByDate(startDate: String, endDate: String): List<GenericTransaction>
    suspend fun clearAllTransactions(): Boolean

    suspend fun saveNonCardTransaction(entity: NonCardTransactionEntity): Boolean
}