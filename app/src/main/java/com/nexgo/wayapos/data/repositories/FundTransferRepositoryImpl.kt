package com.nexgo.wayapos.data.repositories

import com.nexgo.wayapos.data.remote.api.WayaPOSApi
import com.nexgo.wayapos.data.remote.model.ApiException
import com.nexgo.wayapos.data.remote.model.InnerResponse
import com.nexgo.wayapos.data.remote.model.fundtransfer.WayaNameEnquiryResponse
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.AccountNameEnquiry
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.CommercialBank
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.InterBankFundTransferRequest
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.InterBankNameEnquiry
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.InterBankTransferFundResponse
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.WayaBankFundTransferRequest
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.WayaBankTransferFundResponse
import kotlinx.serialization.SerializationException
import okio.IOException
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

class FundTransferRepositoryImpl @Inject constructor(
    private val wayaPOSApi: WayaPOSApi,
): FundTransferRepository {
    override suspend fun wayaBankNameEnquiry(nameEnquiry: AccountNameEnquiry): Result<WayaNameEnquiryResponse?> {
        return try {
        val response = wayaPOSApi.wayaBankNameEnquiry(nameEnquiry)
        Result.success(response.data?.innerResponseData)
    } catch (e: Exception) {
        when (e) {
            // 1. HTTP Errors (Non-2xx Status Codes from the Server)
            is HttpException -> {
                val statusCode = e.code()
                val errorBody = e.response()?.errorBody()?.string()


                when (statusCode) {
                    400 -> println("❌ Status $statusCode: Bad Request. Check your request parameters. Error Body: $errorBody")
                    401 -> println("❌ Status $statusCode: Unauthorized. Token may be missing or expired.")
                    403 -> println("❌ Status $statusCode: Forbidden. You don't have permission to access this resource.")
                    404 -> println("❌ Status $statusCode: Not Found. The resource does not exist.")
                    500 -> println("❌ Status $statusCode: Internal Server Error. The server had an unexpected issue.")
                    else -> println("❌ Status $statusCode: Unhandled HTTP Error. Message: ${e.message}")
                }
                Result.failure(ApiException(
                    userMessage = errorBody!!,
                    e
                ))
            }

            // 2. Network/Connectivity Errors (No connection to the Server)
            is UnknownHostException -> {
                // Thrown if the host name cannot be resolved (e.g., no internet connection, or wrong URL)
                println("🚨 Network Error: Check your internet connection or the API URL.")
                Result.failure(e)

            }
            is SocketTimeoutException -> {
                // Thrown when the connection times out (either connection or read timeout)
                println("🚨 Timeout Error: The server took too long to respond.")
                Result.failure(e)
            }
            is IOException -> {
                // A general class for IO issues (could include broken pipe, connection reset, etc.)
                println("🚨 IO Error: A generic network connectivity issue occurred.")
                Result.failure(e)
            }

            // 3. Serialization/Parsing Errors
            is SerializationException -> {
                // Thrown if the server returns a response body that cannot be parsed into your data model
                println("⚠️ Parsing Error: Failed to deserialize the response. Model mismatch or bad data.")
                Result.failure(e)
            }
            // 4. Fallback (Any other unexpected exception)
            else -> {
                println("❓ Unknown Error: An unexpected exception occurred. Details: ${e.message}")
                Result.failure(e)
            }
        }
    }
}

    override suspend fun wayaBankFundTransfer(wayaBankFundTransferRequest: WayaBankFundTransferRequest): Result<InnerResponse<WayaBankTransferFundResponse?>?> {
        return try {
            val response = wayaPOSApi.wayaBankFundTransfer(wayaBankFundTransferRequest)
            Result.success(response.data)
        } catch (e: Exception) {
            when (e) {
                // 1. HTTP Errors (Non-2xx Status Codes from the Server)
                is HttpException -> {
                    val statusCode = e.code()
                    val errorBody = e.response()?.errorBody()?.string()


                    when (statusCode) {
                        400 -> println("❌ Status $statusCode: Bad Request. Check your request parameters. Error Body: $errorBody")
                        401 -> println("❌ Status $statusCode: Unauthorized. Token may be missing or expired.")
                        403 -> println("❌ Status $statusCode: Forbidden. You don't have permission to access this resource.")
                        404 -> println("❌ Status $statusCode: Not Found. The resource does not exist.")
                        500 -> println("❌ Status $statusCode: Internal Server Error. The server had an unexpected issue.")
                        else -> println("❌ Status $statusCode: Unhandled HTTP Error. Message: ${e.message}")
                    }
                    Result.failure(ApiException(
                        userMessage = errorBody!!,
                        e
                    ))
                }

                // 2. Network/Connectivity Errors (No connection to the Server)
                is UnknownHostException -> {
                    // Thrown if the host name cannot be resolved (e.g., no internet connection, or wrong URL)
                    println("🚨 Network Error: Check your internet connection or the API URL.")
                    Result.failure(e)

                }
                is SocketTimeoutException -> {
                    // Thrown when the connection times out (either connection or read timeout)
                    println("🚨 Timeout Error: The server took too long to respond.")
                    Result.failure(e)
                }
                is IOException -> {
                    // A general class for IO issues (could include broken pipe, connection reset, etc.)
                    println("🚨 IO Error: A generic network connectivity issue occurred.")
                    Result.failure(e)
                }

                // 3. Serialization/Parsing Errors
                is SerializationException -> {
                    // Thrown if the server returns a response body that cannot be parsed into your data model
                    println("⚠️ Parsing Error: Failed to deserialize the response. Model mismatch or bad data.")
                    Result.failure(e)
                }
                // 4. Fallback (Any other unexpected exception)
                else -> {
                    println("❓ Unknown Error: An unexpected exception occurred. Details: ${e.message}")
                    Result.failure(e)
                }
            }
        }
    }

    override suspend fun getCommercialBanks(): Result<List<CommercialBank>?> {
        return try {
            val response = wayaPOSApi.getCommercialBanks()
            Result.success(response.data?.innerResponseData)
        } catch (e: Exception) {
            when (e) {
                // 1. HTTP Errors (Non-2xx Status Codes from the Server)
                is HttpException -> {
                    val statusCode = e.code()
                    val errorBody = e.response()?.errorBody()?.string()


                    when (statusCode) {
                        400 -> println("❌ Status $statusCode: Bad Request. Check your request parameters. Error Body: $errorBody")
                        401 -> println("❌ Status $statusCode: Unauthorized. Token may be missing or expired.")
                        403 -> println("❌ Status $statusCode: Forbidden. You don't have permission to access this resource.")
                        404 -> println("❌ Status $statusCode: Not Found. The resource does not exist.")
                        500 -> println("❌ Status $statusCode: Internal Server Error. The server had an unexpected issue.")
                        else -> println("❌ Status $statusCode: Unhandled HTTP Error. Message: ${e.message}")
                    }
                    Result.failure(ApiException(
                        userMessage = errorBody!!,
                        e
                    ))
                }

                // 2. Network/Connectivity Errors (No connection to the Server)
                is UnknownHostException -> {
                    // Thrown if the host name cannot be resolved (e.g., no internet connection, or wrong URL)
                    println("🚨 Network Error: Check your internet connection or the API URL.")
                    Result.failure(e)

                }
                is SocketTimeoutException -> {
                    // Thrown when the connection times out (either connection or read timeout)
                    println("🚨 Timeout Error: The server took too long to respond.")
                    Result.failure(e)
                }
                is IOException -> {
                    // A general class for IO issues (could include broken pipe, connection reset, etc.)
                    println("🚨 IO Error: A generic network connectivity issue occurred.")
                    Result.failure(e)
                }

                // 3. Serialization/Parsing Errors
                is SerializationException -> {
                    // Thrown if the server returns a response body that cannot be parsed into your data model
                    println("⚠️ Parsing Error: Failed to deserialize the response. Model mismatch or bad data.")
                    Result.failure(e)
                }
                // 4. Fallback (Any other unexpected exception)
                else -> {
                    println("❓ Unknown Error: An unexpected exception occurred. Details: ${e.message}")
                    Result.failure(e)
                }
            }
        }
    }

    override suspend fun interbankNameEnquiry(nameEnquiry: AccountNameEnquiry): Result<InterBankNameEnquiry?> {
        return try {
            val response = wayaPOSApi.commercialBankNameEnquiry(nameEnquiry)
            Result.success(response.data?.innerResponseData)
        } catch (e: Exception) {
            when (e) {
                // 1. HTTP Errors (Non-2xx Status Codes from the Server)
                is HttpException -> {
                    val statusCode = e.code()
                    val errorBody = e.response()?.errorBody()?.string()


                    when (statusCode) {
                        400 -> println("❌ Status $statusCode: Bad Request. Check your request parameters. Error Body: $errorBody")
                        401 -> println("❌ Status $statusCode: Unauthorized. Token may be missing or expired.")
                        403 -> println("❌ Status $statusCode: Forbidden. You don't have permission to access this resource.")
                        404 -> println("❌ Status $statusCode: Not Found. The resource does not exist.")
                        500 -> println("❌ Status $statusCode: Internal Server Error. The server had an unexpected issue.")
                        else -> println("❌ Status $statusCode: Unhandled HTTP Error. Message: ${e.message}")
                    }
                    Result.failure(ApiException(
                        userMessage = errorBody!!,
                        e
                    ))
                }

                // 2. Network/Connectivity Errors (No connection to the Server)
                is UnknownHostException -> {
                    // Thrown if the host name cannot be resolved (e.g., no internet connection, or wrong URL)
                    println("🚨 Network Error: Check your internet connection or the API URL.")
                    Result.failure(e)

                }
                is SocketTimeoutException -> {
                    // Thrown when the connection times out (either connection or read timeout)
                    println("🚨 Timeout Error: The server took too long to respond.")
                    Result.failure(e)
                }
                is IOException -> {
                    // A general class for IO issues (could include broken pipe, connection reset, etc.)
                    println("🚨 IO Error: A generic network connectivity issue occurred.")
                    Result.failure(e)
                }

                // 3. Serialization/Parsing Errors
                is SerializationException -> {
                    // Thrown if the server returns a response body that cannot be parsed into your data model
                    println("⚠️ Parsing Error: Failed to deserialize the response. Model mismatch or bad data.")
                    Result.failure(e)
                }
                // 4. Fallback (Any other unexpected exception)
                else -> {
                    println("❓ Unknown Error: An unexpected exception occurred. Details: ${e.message}")
                    Result.failure(e)
                }
            }
        }
    }

    override suspend fun interBankTransferFund(interBankFundTransferRequest: InterBankFundTransferRequest):
            Result<InnerResponse<InterBankTransferFundResponse>?> {
        return try {
            val response = wayaPOSApi.interBankFundTransfer(interBankFundTransferRequest)
            Result.success(response.data)
        } catch (e: Exception) {
            when (e) {
                // 1. HTTP Errors (Non-2xx Status Codes from the Server)
                is HttpException -> {
                    val statusCode = e.code()
                    val errorBody = e.response()?.errorBody()?.string()


                    when (statusCode) {
                        400 -> println("❌ Status $statusCode: Bad Request. Check your request parameters. Error Body: $errorBody")
                        401 -> println("❌ Status $statusCode: Unauthorized. Token may be missing or expired.")
                        403 -> println("❌ Status $statusCode: Forbidden. You don't have permission to access this resource.")
                        404 -> println("❌ Status $statusCode: Not Found. The resource does not exist.")
                        500 -> println("❌ Status $statusCode: Internal Server Error. The server had an unexpected issue.")
                        else -> println("❌ Status $statusCode: Unhandled HTTP Error. Message: ${e.message}")
                    }
                    Result.failure(ApiException(
                        userMessage = errorBody!!,
                        e
                    ))
                }

                // 2. Network/Connectivity Errors (No connection to the Server)
                is UnknownHostException -> {
                    // Thrown if the host name cannot be resolved (e.g., no internet connection, or wrong URL)
                    println("🚨 Network Error: Check your internet connection or the API URL.")
                    Result.failure(e)

                }
                is SocketTimeoutException -> {
                    // Thrown when the connection times out (either connection or read timeout)
                    println("🚨 Timeout Error: The server took too long to respond.")
                    Result.failure(e)
                }
                is IOException -> {
                    // A general class for IO issues (could include broken pipe, connection reset, etc.)
                    println("🚨 IO Error: A generic network connectivity issue occurred.")
                    Result.failure(e)
                }

                // 3. Serialization/Parsing Errors
                is SerializationException -> {
                    // Thrown if the server returns a response body that cannot be parsed into your data model
                    println("⚠️ Parsing Error: Failed to deserialize the response. Model mismatch or bad data.")
                    Result.failure(e)
                }
                // 4. Fallback (Any other unexpected exception)
                else -> {
                    println("❓ Unknown Error: An unexpected exception occurred. Details: ${e.message}")
                    Result.failure(e)
                }
            }
        }
    }
}