package com.nexgo.wayapos.domain.usescase


import com.nexgo.wayapos.core.postemplate.models.TransactionInfo
import com.nexgo.wayapos.core.postemplate.models.TransactionType
import com.nexgo.wayapos.core.postemplate.models.TxState
import com.nexgo.wayapos.data.repositories.TransactionRepository
import javax.inject.Inject

class PersistTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val getTransactionApprovalStatusUseCase: GetTransactionApprovalStatusUseCase,
) : BaseUseCase<TransactionInfo, Boolean> {
    override suspend fun invoke(input: TransactionInfo): Boolean {
        return when (input.transactionType) {
            TransactionType.BALANCE -> true

            TransactionType.REVERSAL -> {
                if (input.isTransactionApproved) {
                    transactionRepository.updateTransactionStatusByRRN(
                        input.terminalInfo.terminalId,
                        input.stan,
                        input.rrn,
                        TxState.REVERSED
                    )
                } else {
                    true
                }
            }

            TransactionType.PREAUTHCOMPLETE -> {
                if (input.isTransactionApproved) {
                    transactionRepository.updateTransactionStatusByRRN(
                        input.terminalInfo.terminalId,
                        input.stan,
                        input.rrn,
                        TxState.COMPLETED
                    )
                } else {
                    true
                }
            }

            else -> transactionRepository.saveTransaction(input.updateApprovalStatus())
        }
    }

    private suspend fun TransactionInfo.updateApprovalStatus(): TransactionInfo {
        val approvalStatus = getTransactionApprovalStatusUseCase(responseInfo?.responseCode.orEmpty())
        responseInfo = responseInfo?.copy(isApproved = approvalStatus)
        return this
    }

}