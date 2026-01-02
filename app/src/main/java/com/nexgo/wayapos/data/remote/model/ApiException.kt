package com.nexgo.wayapos.data.remote.model

/**
 * A wrapper exception used to consolidate network errors.
 * It carries the original throwable and a user-friendly or localized message.
 * @param userMessage A simple, localized message suitable for display (e.g., "Connection lost").
 * @param cause The original Throwable (e.g., HttpException, SocketTimeoutException).
 */
class ApiException(
    val userMessage: String,
    cause: Throwable? = null
) : Exception(userMessage, cause)