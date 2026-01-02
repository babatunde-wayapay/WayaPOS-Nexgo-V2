package com.nexgo.wayapos.domain.usescase

interface BaseUseCase<I, T> {
    suspend operator fun invoke(input: I): T
}