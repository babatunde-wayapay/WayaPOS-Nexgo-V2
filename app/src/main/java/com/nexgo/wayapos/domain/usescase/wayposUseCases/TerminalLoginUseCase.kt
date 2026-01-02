package com.nexgo.wayapos.domain.usescase.wayposUseCases

import com.nexgo.wayapos.domain.usescase.BaseUseCase
import com.nexgo.wayapos.data.remote.model.auth.TerminalLoginRequest
import com.nexgo.wayapos.data.repositories.AuthRepository
import javax.inject.Inject

class TerminalLoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
): BaseUseCase<TerminalLoginRequest, Result<Pair<Boolean, String?>>> {
    override suspend fun invoke(input: TerminalLoginRequest): Result<Pair<Boolean, String?>> {
        return authRepository.terminalLogin(input)
    }
}