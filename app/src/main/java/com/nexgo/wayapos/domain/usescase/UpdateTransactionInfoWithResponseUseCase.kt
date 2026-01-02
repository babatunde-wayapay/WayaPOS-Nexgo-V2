package com.nexgo.wayapos.domain.usescase

import com.nexgo.wayapos.iso8583.IsoResponseConstants
import com.nexgo.wayapos.core.postemplate.models.TransactionInfo
import com.nexgo.wayapos.core.postemplate.models.TransactionResponseInfo
import com.nexgo.wayapos.core.postemplate.models.TransactionType
import com.nexgo.wayapos.core.postemplate.models.TxState
import com.nexgo.wayapos.utils.Field54Parser
import com.nexgo.wayapos.utils.isApprovedCompletely
import org.jpos.iso.ISOMsg
import javax.inject.Inject

class UpdateTransactionInfoWithResponseUseCase @Inject constructor(
) : BaseUseCase<Pair<TransactionInfo, ISOMsg>, TransactionInfo> {
    override suspend fun invoke(input: Pair<TransactionInfo, ISOMsg>): TransactionInfo {
        val (transactionInfo, isoResponse) = input
        val responseCode = isoResponse.getString(39)
        transactionInfo.responseInfo = TransactionResponseInfo(
            responseCode = responseCode,
            stan = isoResponse.getString(11),
            authCode = isoResponse.getString(38) ?: "",
            isApproved = IsoResponseConstants.Companion.DEFAULT_APPROVED_CODES.contains(responseCode)
        )
        transactionInfo.processingCode = transactionInfo.processingCodeFromInfo

        if (isoResponse.isApprovedCompletely()) {
            transactionInfo.updateBy(isoResponse)
        }
        return transactionInfo
    }

    private fun TransactionInfo.updateBy(isoResponse: ISOMsg) {
        when (transactionType) {
            TransactionType.BALANCE -> {
                val f54 = isoResponse.getValue(54) as? String ?: return
                val balance =
                    Field54Parser(f54).getAccountBalanceIn2dp()
                amount = balance.toDoubleOrNull() ?: 0.0
            }

            TransactionType.REVERSAL -> {
                transactionState = TxState.REVERSED
            }

            TransactionType.PREAUTHCOMPLETE -> {
                transactionState = TxState.COMPLETED
            }

            else -> Unit
        }
    }
}