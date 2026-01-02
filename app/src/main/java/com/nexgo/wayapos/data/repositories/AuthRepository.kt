package com.nexgo.wayapos.data.repositories

import com.nexgo.wayapos.data.remote.model.auth.TerminalLoginRequest

interface AuthRepository {
    suspend fun terminalLogin(request: TerminalLoginRequest): Result<Pair<Boolean, String?>>
}