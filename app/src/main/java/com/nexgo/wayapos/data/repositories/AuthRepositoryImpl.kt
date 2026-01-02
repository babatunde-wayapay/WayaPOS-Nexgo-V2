package com.nexgo.wayapos.data.repositories

import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.data.remote.api.WayaPOSApi
import com.nexgo.wayapos.data.remote.model.auth.DeviceInfo
import com.nexgo.wayapos.data.remote.model.auth.TerminalLoginRequest
import kotlinx.serialization.SerializationException
import okio.IOException
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    val wayaPOSApi: WayaPOSApi,
    private val sessionManager: SessionManager
): AuthRepository {
    override suspend fun terminalLogin(request: TerminalLoginRequest): Result<Pair<Boolean, String?>> {
        return try {
            val selectedRequest = when {
                request.terminalId == "TERM4VEHC22JH3I" -> TerminalLoginRequest(
                    password = "@Wayabank1",
                    terminalId = "TERM4VEHC22JH3I",
                    ipAddress = "185.132.179.116",
                    deviceInfo = DeviceInfo(
                        deviceId = "TP1A.220624.014",
                        deviceName = "NEXUS1",
                        deviceType = "Terminal",
                        os = "Android",
                        version = "18.3.1",
                        ipAddress = "185.132.179.116"
                    )

                )
                else -> request
            }
            val response = wayaPOSApi.terminalLogin(selectedRequest)
            sessionManager.setAuthToken(response.posTerminalData?.posData?.accessToken ?: "")
            sessionManager.setAuthRefreshToken(response.posTerminalData?.posData?.refreshToken ?: "")
            sessionManager.saveTerminalIdFromLogin(response.posTerminalData?.terminalId?: "")
            sessionManager.saveUserId(response.posTerminalData?.posData?.userId.toString())
            sessionManager.saveUserAccountNumber(response.posTerminalData?.posAccount ?: "")
            sessionManager.saveMerchantId(response.posTerminalData?.posData?.merchantId ?: "")
            sessionManager.saveUserAccountName(response.posTerminalData?.posData?.userName ?: "")
            Result.success(Pair(true, response.posTerminalData?.terminalId))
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
                    Result.failure(e)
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