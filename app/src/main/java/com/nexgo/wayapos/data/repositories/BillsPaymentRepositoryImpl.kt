package com.nexgo.wayapos.data.repositories

import com.nexgo.wayapos.data.remote.api.WayaPOSApi
import com.nexgo.wayapos.data.remote.model.ApiException
import com.nexgo.wayapos.data.remote.model.InnerDataResponse
import com.nexgo.wayapos.data.remote.model.InnerResponse
import com.nexgo.wayapos.data.remote.model.billpayment.AirtimeProviders
import com.nexgo.wayapos.data.remote.model.billpayment.AirtimePurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.BettingProviders
import com.nexgo.wayapos.data.remote.model.billpayment.BettingPurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.CablePurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.CableTvBouquet
import com.nexgo.wayapos.data.remote.model.billpayment.CableTvProviders
import com.nexgo.wayapos.data.remote.model.billpayment.DataBundlesResponse
import com.nexgo.wayapos.data.remote.model.billpayment.DataProviders
import com.nexgo.wayapos.data.remote.model.billpayment.DataPurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.EPinBundle
import com.nexgo.wayapos.data.remote.model.billpayment.EPinProviders
import com.nexgo.wayapos.data.remote.model.billpayment.ElectricityProvider
import com.nexgo.wayapos.data.remote.model.billpayment.ElectricityPurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.EpinPurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.responses.AirtimePurchaseResponse
import com.nexgo.wayapos.data.remote.model.billpayment.responses.BettingPaymentResponse
import com.nexgo.wayapos.data.remote.model.billpayment.responses.CableTvPurchaseResponse
import com.nexgo.wayapos.data.remote.model.billpayment.responses.DataPurchaseResponse
import com.nexgo.wayapos.data.remote.model.billpayment.responses.EPinPurchaseResponse
import com.nexgo.wayapos.data.remote.model.billpayment.responses.ElectricityPurchaseResponse
import com.nexgo.wayapos.data.remote.model.billpayment.validation.BillPaymentValidationRequest
import com.nexgo.wayapos.data.remote.model.billpayment.validation.BillPaymentValidationResponse
import kotlinx.serialization.SerializationException
import okio.IOException
import retrofit2.HttpException
import timber.log.Timber
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

class BillsPaymentRepositoryImpl @Inject constructor(
    private val wayaPOSApi: WayaPOSApi,
    ): BillsPaymentRepository {
    override suspend fun validateCustomerDetails(validationRequest: BillPaymentValidationRequest):
            Result<InnerResponse<BillPaymentValidationResponse>?> {
        return try {
            val response = wayaPOSApi.validateBillsPayment(validationRequest)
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

    override suspend fun getAirtimeProviders(): Result<AirtimeProviders?> {
        return try {
            val response = wayaPOSApi.getAirtimeProviders()
            Result.success(response.data?.innerResponseData?.responseData)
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

    override suspend fun getDataProviders(): Result<DataProviders?> {
        return try {
            val response = wayaPOSApi.getDataProviders()
            Result.success(response.data?.innerResponseData?.responseData)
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

    override suspend fun getCableProviders(): Result<CableTvProviders?> {
        return try {
            val response = wayaPOSApi.getCableProviders()
            Result.success(response.data?.innerResponseData?.responseData)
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

    override suspend fun getBettingProviders(): Result<BettingProviders?> {
        return try {
            val response = wayaPOSApi.getBettingProviders()
            Result.success(response.data?.innerResponseData?.responseData)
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

    override suspend fun getElectricityProviders(): Result<List<ElectricityProvider>?> {
        return try {
            val response = wayaPOSApi.getElectricityProviders()
            Result.success(response.data?.innerResponseData?.responseData)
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

    override suspend fun getEPinProviders(): Result<InnerDataResponse<EPinProviders>?> {
        return try {
            val response = wayaPOSApi.getEPinProviders()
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

    override suspend fun makeAirtimePurchase(airtimePurchaseRequest: AirtimePurchaseRequest): Result<InnerResponse<AirtimePurchaseResponse>?> {
        return try {
            val response = wayaPOSApi.makeAirtimePurchase(airtimePurchaseRequest)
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

    override suspend fun makeDataBundlePurchase(dataPurchaseRequest: DataPurchaseRequest): Result<InnerResponse<DataPurchaseResponse>?> {
        return try {
            val response = wayaPOSApi.makeDataPurchase(dataPurchaseRequest)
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

    override suspend fun makeElectricityPurchase(electricityPurchaseRequest: ElectricityPurchaseRequest): Result<InnerResponse<ElectricityPurchaseResponse>?> {
        return try {
            val response = wayaPOSApi.makeElectricityPurchase(electricityPurchaseRequest)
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
                    Timber.e(e)
                    Timber.e(e.message)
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

    override suspend fun makeCablePurchase(cablePurchaseRequest: CablePurchaseRequest): Result<InnerResponse<CableTvPurchaseResponse>?> {
        return try {
            val response = wayaPOSApi.makeCablePurchase(cablePurchaseRequest)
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
                    Timber.e(e)
                    Timber.e(e.message)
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

    override suspend fun makeBettingPurchase(bettingPurchaseRequest: BettingPurchaseRequest): Result<InnerResponse<BettingPaymentResponse>?> {
        return try {
            val response = wayaPOSApi.makeBettingPayment(bettingPurchaseRequest)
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
                    Timber.e(e)
                    Timber.e(e.message)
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

    override suspend fun makeEPinPurchase(ePinPurchaseRequest: EpinPurchaseRequest): Result<InnerResponse<InnerDataResponse<EPinPurchaseResponse>>?> {
        return try {
            val response = wayaPOSApi.makeEPinPayment(ePinPurchaseRequest)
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
                    Timber.e(e)
                    Timber.e(e.message)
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

    override suspend fun getDataBundles(serviceType: String): Result<DataBundlesResponse?> {
        return try {
            val response = wayaPOSApi.getDataBundles(serviceType)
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
                    Timber.e(e)
                    Timber.e(e.message)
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

    override suspend fun getCableProviderBouquets(serviceType: String): Result<InnerDataResponse<List<CableTvBouquet>>?> {
        return try {
            val response = wayaPOSApi.getCableBouquets(serviceType)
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
                    Timber.e(e)
                    Timber.e(e.message)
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

    override suspend fun getEPinProviderBundles(serviceType: String): Result<InnerDataResponse<List<EPinBundle>>?> {
        return try {
            val response = wayaPOSApi.getEPinBundles(serviceType)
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
                    Timber.e(e)
                    Timber.e(e.message)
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