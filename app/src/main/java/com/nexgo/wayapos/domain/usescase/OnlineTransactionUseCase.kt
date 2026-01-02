package com.nexgo.wayapos.domain.usescase

import com.nexgo.wayapos.core.postemplate.models.TransactionInfo
import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.data.remote.ISO8583Service
import com.nexgo.wayapos.iso8583.RequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jpos.iso.ISOMsg
import timber.log.Timber
import javax.inject.Inject

class OnlineTransactionUseCase @Inject constructor(
    private val sessionManager: SessionManager,
    private val isO8583Service: ISO8583Service,
    private val updateTxWithResponseUseCase: UpdateTransactionInfoWithResponseUseCase,
    private val updatePersistedTransactionUseCase: UpdatePersistedTransactionUseCase,
    private val fetchTransactionByTidStanAndRrnUseCase: FetchTransactionByTidStanAndRrnUseCase
): BaseUseCase<TransactionInfo, Result<TransactionInfo>> {
    override suspend fun invoke(input: TransactionInfo): Result<TransactionInfo> {
        val isoRequest = RequestBody.getRequest(input, sessionManager)

        val result = try {
            withContext(Dispatchers.IO) {
                isO8583Service.sendRequest(
                    isoMsg = isoRequest,
                    sessionKey = sessionManager.getSessionKey()
                )
            }
        } catch (ex: Throwable) {
            Timber.e(ex)
            null
        }

        val isoResponse = result?.getOrNull() ?: run {
            Timber.d("KE NEEDED Called")
            sessionManager.setIsKeyExchangeRequired(true)
            buildISOResponseForTimedOutMessage(input, isoRequest)
        }
        updateTxWithResponseUseCase(Pair(input, isoResponse))

        val isTransactionSaved = updatePersistedTransactionUseCase.invoke(input)


        val transactionFromTheDatabase = fetchTransactionByTidStanAndRrnUseCase.invoke(
            tid = input.terminalInfo.terminalId,
            stan = input.stan,
            rrn = input.rrn
        ) ?: return Result.failure(Throwable("Cannot find transaction with rrn: ${input.rrn}"))

        if (isTransactionSaved.not()) {
            Timber.d("Transaction Not Saved ${transactionFromTheDatabase.rrn}")
        }

        Timber.d("Transaction From Database $transactionFromTheDatabase")

        return Result.success(transactionFromTheDatabase)
    }


    private fun buildISOResponseForTimedOutMessage(
        transactionInfo: TransactionInfo?,
        request: ISOMsg
    ): ISOMsg {
        return request.also {
            it.mti = transactionInfo?.transactionType?.mtiResponse
            it.set(38, "")
            it.set(39, "96")
        }
    }

}