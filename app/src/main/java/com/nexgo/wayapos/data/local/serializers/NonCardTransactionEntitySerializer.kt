package com.nexgo.wayapos.data.local.serializers

import com.nexgo.wayapos.data.local.entity.NonCardTransactionEntity
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.serializer
import org.joda.money.CurrencyUnit
import org.joda.money.Money
import java.math.RoundingMode
import java.util.Date

@OptIn(InternalSerializationApi::class)
class NonCardTransactionEntitySerializer : KSerializer<NonCardTransactionEntity> {
    @OptIn(InternalSerializationApi::class)
    override fun deserialize(decoder: Decoder): NonCardTransactionEntity {
        val surrogate: NonCardTransactionEntitySurrogate =
            decoder.decodeSerializableValue(NonCardTransactionEntitySurrogate.serializer())
        return NonCardTransactionEntity(
            amount = Money.of(
                CurrencyUnit.of(surrogate.currency),
                surrogate.amount,
                RoundingMode.HALF_DOWN
            ),
            id = surrogate.id,
            date = Date(surrogate.date),
            reference = surrogate.reference,
            transactionStatus = surrogate.transactionStatus,
            paymentChannelKey = surrogate.paymentChannelKey,
            transactionData = surrogate.transactionData,
            terminalId = surrogate.terminalId,
            merchantName = surrogate.merchantName,
            merchantId = surrogate.merchantId,
            merchantLocation = surrogate.merchantLocation,
            appVersion = surrogate.appVersion,
            printStatus = surrogate.printStatus,
        )
    }

    override val descriptor: SerialDescriptor
        get() = NonCardTransactionEntitySurrogate.serializer().descriptor

    @OptIn(InternalSerializationApi::class)
    override fun serialize(encoder: Encoder, value: NonCardTransactionEntity) {
        val surrogate = NonCardTransactionEntitySurrogate(
            amount = value.amount.amount.toDouble(),
            currency = value.amount.currencyUnit.code,
            id = value.id,
            date = value.date.time,
            reference = value.reference,
            transactionStatus = value.transactionStatus,
            paymentChannelKey = value.paymentChannelKey,
            transactionData = value.transactionData,
            terminalId = value.terminalId,
            merchantName = value.merchantName,
            merchantId = value.merchantId,
            merchantLocation = value.merchantLocation,
            appVersion = value.appVersion,
            printStatus = value.printStatus,
        )
        encoder.encodeSerializableValue(serializer(), surrogate)
    }
}