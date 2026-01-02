package com.nexgo.wayapos.data.remote.model.fundtransfer.accounthistory


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TransactionHistoryData(
    @SerialName("amount")
    val amount: Double?,
    @SerialName("billerCategoryId")
    val billerCategoryId: String?,
    @SerialName("billerCategoryName")
    val billerCategoryName: String?,
    @SerialName("billerId")
    val billerId: String?,
    @SerialName("billerName")
    val billerName: String?,
    @SerialName("cbaReferenceId")
    val cbaReferenceId: String?,
    @SerialName("cbaSessionId")
    val cbaSessionId: String?,
    @SerialName("cbaUniqueIdentifier")
    val cbaUniqueIdentifier: String?,
    @SerialName("channel")
    val channel: String?,
    @SerialName("completedAt")
    val completedAt: String?,
    @SerialName("createdAt")
    val createdAt: String?,
    @SerialName("customerDepositSlipNumber")
    val customerDepositSlipNumber: String?,
    @SerialName("customerEmail")
    val customerEmail: String?,
    @SerialName("customerId")
    val customerId: String?,
    @SerialName("customerName")
    val customerName: String?,
    @SerialName("customerPhone")
    val customerPhone: String?,
    @SerialName("fee")
    val fee: Double?,
    @SerialName("fromAccountNumber")
    val fromAccountNumber: String?,
    @SerialName("glCode")
    val glCode: String?,
    @SerialName("id")
    val id: Int?,
    @SerialName("ipAddress")
    val ipAddress: String?,
    @SerialName("narration")
    val narration: String?,
    @SerialName("otpVerified")
    val otpVerified: Boolean?,
    @SerialName("payerName")
    val payerName: String?,
    @SerialName("paymentItemId")
    val paymentItemId: String?,
    @SerialName("paymentItemName")
    val paymentItemName: String?,
    @SerialName("receiverBankCode")
    val receiverBankCode: String?,
    @SerialName("receiverName")
    val receiverName: String?,
    @SerialName("reference")
    val reference: String?,
    @SerialName("requiresOtp")
    val requiresOtp: Boolean?,
    @SerialName("responseCode")
    val responseCode: String?,
    @SerialName("responseMessage")
    val responseMessage: String?,
    @SerialName("status")
    val status: String?,
    @SerialName("toAccountNumber")
    val toAccountNumber: String?,
    @SerialName("transactionId")
    val transactionId: String?,
    @SerialName("transactionNature")
    val transactionNature: String?,
    @SerialName("transactionType")
    val transactionType: String?,
    @SerialName("updatedAt")
    val updatedAt: String?,
    @SerialName("userAgent")
    val userAgent: String?,
    @SerialName("userId")
    val userId: String?
)