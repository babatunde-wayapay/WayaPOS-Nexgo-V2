package com.nexgo.wayapos.data.remote.api

//class TokenAuthenticator(
//    private val apiService: WayaPOSApi,
//    private val sessionManager: SessionManager
//) : Authenticator {
//
//    override fun authenticate(route: Route?, response: Response): Request? {
//        synchronized(this) { // Prevent multiple refresh calls
//
////            val currentAccessToken = sessionManager.getAuthToken()
////            val refreshToken = sessionManager.getAuthRefreshToken() ?: return null
////
////            // If the access token changed since the first failed request, retry with new token
////            if (currentAccessToken != response.request.header("Authorization")?.removePrefix("Bearer ")) {
////                return response.request.newBuilder()
////                    .header("Authorization", "Bearer $currentAccessToken")
////                    .build()
////            }
////
////            // Fetch new tokens synchronously
////            val newTokensResponse = apiService
////            if (!newTokensResponse.isSuccessful) {
////                return null // Refresh failed, trigger logout
////            }
////
////            val newTokens = newTokensResponse.body() ?: return null
////
////            // Save new tokens
////            sessionManager.setAuthToken()
////
////            // Retry the original request with new token
////            return response.request.newBuilder()
////                .header("Authorization", "Bearer ${newTokens.accessToken}")
////                .build()
//        }
//    }
//}