package com.nexgo.wayapos.domain.usescase

import com.nexgo.wayapos.iso8583.IsoResponseConstants
import com.nexgo.wayapos.data.local.SessionManager
import javax.inject.Inject

class GetTransactionApprovalStatusUseCase @Inject constructor(
    private val sessionManager: SessionManager
) : BaseUseCase<String, Boolean> {
    override suspend fun invoke(input: String): Boolean {

//        sessionManager.getReversalCodes()?.let {
//            if (it.contains(input)) return false
//        }
//
//        sessionManager.getApprovedCodes()?.takeIf { it.isNotEmpty() }?.let {
//            return it.contains(input)
//        }

        return IsoResponseConstants.DEFAULT_APPROVED_CODES.contains(input)
    }
}