package com.nexgo.wayapos.data.repositories


import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.data.local.dao.NonCardTransactionDao
import com.nexgo.wayapos.data.local.dao.TransactionDao
import com.nexgo.wayapos.data.local.entity.GenericTransaction
import com.nexgo.wayapos.data.local.entity.NonCardTransactionEntity
import com.nexgo.wayapos.data.local.entity.TransactionEntity
import com.nexgo.wayapos.data.remote.api.WayaPOSApi
import com.nexgo.wayapos.data.toGenericTransactionEntity
import com.nexgo.wayapos.data.toTransactionEntity
import com.nexgo.wayapos.data.toTransactionInfo
import com.nexgo.wayapos.core.postemplate.models.TransactionInfo
import com.nexgo.wayapos.core.postemplate.models.TxState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.Calendar
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val nonCardTransactionDao: NonCardTransactionDao,
    private val wayaPOSApi: WayaPOSApi,
    private val sessionManager: SessionManager
) : TransactionRepository {
        override suspend fun saveTransaction(transactionInfo: TransactionInfo): Boolean =
        withContext(Dispatchers.IO) {
            Timber.d("Save Transaction Called")
            transactionDao.saveTransaction(transactionInfo.toTransactionEntity()) > 0
        }

    override suspend fun updateTransaction(transactionEntity: TransactionEntity): Boolean =
        withContext(Dispatchers.IO) {
            transactionDao.saveTransaction(transactionEntity) > 0
        }

    override suspend fun getNonCardTransactionByReference(
        reference: String,
        paymentChannel: String
    ): NonCardTransactionEntity? = withContext(Dispatchers.IO) {
        nonCardTransactionDao.getNonCardTransactionEntityByReference(reference, paymentChannel)
    }


    override suspend fun updateTransactionStatusByRRN(tid: String, stan: String, rrn: String, txState: TxState): Boolean =
        withContext(Dispatchers.IO){
            transactionDao.updateTransactionStatusByRRN(tid, stan, rrn, txState.name) > 0
        }

    override suspend fun getTransactionEntityByTidRrnAndStan(tid: String, rrn: String, stan: String): TransactionEntity? =
        withContext(Dispatchers.IO) {
            transactionDao.getTransactionByTidRrnAndStan(tid, stan, rrn)
        }

    override suspend fun getTransactionByRRN(rrn: String): TransactionInfo? =
        withContext(Dispatchers.IO) {
            transactionDao.getTransactionByRRN(rrn)?.toTransactionInfo()
        }

    override suspend fun getLastTransaction(): GenericTransaction? =
        withContext(Dispatchers.IO) {
            val lastCardTransaction = transactionDao.getLastTransaction()?.toGenericTransactionEntity(sessionManager = sessionManager)
            val lastNonCardTransaction = nonCardTransactionDao.getLastTransaction()?.toGenericTransactionEntity()
            val lastTransactions = mutableListOf<GenericTransaction>()
            if (lastCardTransaction != null) {
                lastTransactions.add(lastCardTransaction)
            }
            if (lastNonCardTransaction != null) {
                lastTransactions.add(lastNonCardTransaction)
            }
            lastTransactions.sortByDescending { it.date }
            lastTransactions.firstOrNull()
        }

    override suspend fun getTransactionByStan(stan: String): GenericTransaction? =
        withContext(Dispatchers.IO) {
            transactionDao.getTransactionByStan(stan)?.toGenericTransactionEntity(sessionManager = sessionManager)
        }


    override suspend fun getEOD(): List<GenericTransaction> =
        withContext(Dispatchers.IO) {
            val calendar = Calendar.getInstance()

            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val startTimeToday = calendar.timeInMillis // Long value for 00:00:00.000

            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            calendar.set(Calendar.MILLISECOND, 999)
            val endTimeToday = calendar.timeInMillis // Long value for 23:59:59.999
            transactionDao.getTransactionsForToday().map { it.toGenericTransactionEntity(sessionManager) }.plus(
                nonCardTransactionDao.getNonCardTransactionsForToday(startTimeToday, endTimeToday).map { it.toGenericTransactionEntity() }.sortedByDescending { it.date }
            )
        }

    override suspend fun getTotal(): List<GenericTransaction> =
        withContext(Dispatchers.IO) {
            transactionDao.getTotal().map { it.toGenericTransactionEntity(sessionManager) }.plus(
                nonCardTransactionDao.getAllNonCardTransactionEntities().map { it.toGenericTransactionEntity() }).sortedByDescending { it.date }
        }

    override suspend fun getEODByDate(startDate: String, endDate: String): List<GenericTransaction> =
        withContext(Dispatchers.IO) {
            transactionDao.getTransactionsBetweenDateRange(startDate, endDate).map { it.toGenericTransactionEntity(sessionManager) }
        }


    override suspend fun clearAllTransactions(): Boolean =
        withContext(Dispatchers.IO) {
            val resp = transactionDao.clearAllTransactions()
            resp > 0
        }

    override suspend fun saveNonCardTransaction(entity: NonCardTransactionEntity): Boolean =
        withContext(Dispatchers.IO) {
            Timber.d("Save Non Card Transaction Called")
            nonCardTransactionDao.insertNonCardTransactionEntity(entity) > 0
        }



}