package com.nexgo.wayapos.data.local

import androidx.room.Database
import androidx.room.ProvidedTypeConverter
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.nexgo.wayapos.data.local.dao.NonCardTransactionDao
import com.nexgo.wayapos.data.local.dao.TransactionDao
import com.nexgo.wayapos.data.local.entity.NonCardTransactionEntity
import com.nexgo.wayapos.data.local.entity.TransactionEntity
import com.nexgo.wayapos.data.models.TransactionStatus
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import org.joda.money.Money
import java.util.Date
import javax.inject.Inject





@Database(
    entities = [TransactionEntity::class, NonCardTransactionEntity::class],
    version = 1,
    exportSchema = true,
    autoMigrations = []
)
@TypeConverters(DateConverter::class, TransactionDataConverters::class)
abstract class WayaPosDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun nonCardTransactionDao(): NonCardTransactionDao
}

class DateConverter {

    @TypeConverter
    fun from(date: Date): Long = date.time

    @TypeConverter
    fun toDate(time: Long): Date = Date(time)
}


@ProvidedTypeConverter
class TransactionDataConverters @Inject constructor(private val json: Json) {

    @TypeConverter
    fun fromMap(mapData: Map<String, String>): String {
        val serializer = MapSerializer(String.serializer(), String.serializer())
        return json.encodeToString(serializer, mapData)
    }

    @TypeConverter
    fun toMap(serializedData: String): Map<String, String> {
        val serializer = MapSerializer(String.serializer(), String.serializer())

        return json.decodeFromString(serializer, serializedData)
    }

    @TypeConverter
    fun fromMoney(money: Money): String = money.toString()

    @TypeConverter
    fun toMoney(amountAndCurrency: String): Money = Money.parse(amountAndCurrency)

    @TypeConverter
    fun fromTransactionStatus(transactionStatus: TransactionStatus): String = transactionStatus.name

    @TypeConverter
    fun toTransactionStatus(value: String): TransactionStatus = TransactionStatus.valueOf(value)
}