package com.nexgo.wayapos.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nexgo.wayapos.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTransaction(transaction: TransactionEntity): Long

    @Query("SELECT * FROM transactions")
    fun getAllTransaction(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE (:startDateTime <= dateTime) & (dateTime <= :endDateTime)")
    fun getAllTransactionsByDate(
        startDateTime: String,
        endDateTime: String
    ): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE rrn = :rrn")
    fun getTransactionByRRN(rrn: String): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE terminalId = :tid AND rrn = :rrn AND stan = :stan")
    fun getTransactionByTidRrnAndStan(tid: String, stan: String, rrn: String): TransactionEntity?

    @Query("UPDATE transactions SET transactionState = :txState WHERE terminalId = :tid AND stan = :stan AND rrn = :rrn")
    fun updateTransactionStatusByRRN(tid: String, stan: String, rrn: String, txState: String): Int

    @Query("SELECT * FROM transactions ORDER BY dateTime DESC limit 1")
    fun getLastTransaction(): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE stan = :stan")
    fun getTransactionByStan(stan: String): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE substr(terminalTransactionDateTime, 1, 8) = strftime('%Y%m%d', 'now') ORDER BY dateTime DESC")
    fun getTransactionsForToday(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE terminalTransactionDateTime BETWEEN :startDate AND :endDate ORDER BY dateTime DESC")
    fun getTransactionsBetweenDateRange(startDate: String, endDate: String): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE substr(terminalTransactionDateTime,0,9)  = substr(:date,0,9)  ORDER BY dateTime DESC")
    fun getTransactionsByDate(date: String?): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE  transactionState = 'NORMAL' ORDER BY dateTime DESC")
    fun getTotal(): List<TransactionEntity>

    @Query("DELETE FROM transactions")
    fun clearAllTransactions(): Int

}