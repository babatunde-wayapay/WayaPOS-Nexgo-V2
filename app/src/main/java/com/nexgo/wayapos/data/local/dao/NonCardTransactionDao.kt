package com.nexgo.wayapos.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nexgo.wayapos.data.local.entity.NonCardTransactionEntity
import com.nexgo.wayapos.data.models.TransactionStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface NonCardTransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNonCardTransactionEntity(entity: NonCardTransactionEntity): Long

    @Query("SELECT * FROM non_card_transactions WHERE paymentChannelKey = :paymentChannelKey ORDER BY date DESC")
    fun getNonCardTransactionEntity(paymentChannelKey: String): Flow<List<NonCardTransactionEntity>>

    @Query("SELECT * FROM non_card_transactions WHERE id = :id AND paymentChannelKey = :paymentChannelKey ORDER BY date DESC")
    suspend fun getNonCardTransactionEntityByTransactionId(id: Long, paymentChannelKey: String): NonCardTransactionEntity?

    @Query("SELECT * FROM non_card_transactions WHERE reference = :reference AND paymentChannelKey = :paymentChannelKey ORDER BY date DESC")
    suspend fun getNonCardTransactionEntityByReference(reference: String, paymentChannelKey: String): NonCardTransactionEntity?

    @Query("SELECT * FROM non_card_transactions WHERE date >= substr(:date,0,9) ORDER BY date DESC")
    fun getNonCardTransactionEntityByDate(date: String): List<NonCardTransactionEntity>

    @Query("SELECT * FROM non_card_transactions WHERE date >= :startDate AND date <= :endDate")
    fun getNonCardTransactionsForToday(startDate: Long, endDate: Long): List<NonCardTransactionEntity>

    @Query("SELECT * FROM non_card_transactions WHERE date >= substr(:startDate,0,9) AND date <= substr(:endDate,0,9) ORDER BY date DESC")
    fun getNonCardTransactionEntityWithinDateRange(startDate: String, endDate: String): List<NonCardTransactionEntity>

    @Query("SELECT * FROM non_card_transactions ORDER BY date DESC")
    fun getAllNonCardTransactionEntitiesAsFlow(): Flow<List<NonCardTransactionEntity>>

    @Query("SELECT * FROM non_card_transactions ORDER BY date DESC")
    fun getAllNonCardTransactionEntities(): List<NonCardTransactionEntity>

    @Query("UPDATE non_card_transactions SET printStatus = :printStatus WHERE reference = :reference AND paymentChannelKey = :paymentChannelKey")
    suspend fun updatePrintStatus(reference: String, paymentChannelKey: String, printStatus: Boolean): Int

    @Query("UPDATE non_card_transactions SET transactionStatus = :status WHERE reference = :reference AND paymentChannelKey = :paymentChannelKey")
    suspend fun updateTransactionStatusByReference(reference: String, paymentChannelKey: String, status: TransactionStatus): Int

    @Query("SELECT * FROM non_card_transactions ORDER BY date DESC limit 1")
    fun getLastTransaction(): NonCardTransactionEntity?

    @Query("DELETE FROM non_card_transactions")
    suspend fun deleteAllNonCardTransactionEntities(): Int


}