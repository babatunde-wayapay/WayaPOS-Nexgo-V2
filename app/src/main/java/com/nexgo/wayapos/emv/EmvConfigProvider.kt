package com.nexgo.wayapos.emv

import com.nexgo.oaf.apiv3.emv.EmvEntryModeEnum
import com.nexgo.oaf.apiv3.emv.EmvProcessFlowEnum
import com.nexgo.oaf.apiv3.emv.EmvTransConfigurationEntity
import com.nexgo.wayapos.core.postemplate.models.CardSlotType
import com.nexgo.wayapos.core.postemplate.models.TransactionInfo
import com.nexgo.wayapos.utils.isoAmountFromAmount
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object EmvConfigProvider {

    fun getEmvTransConfigurationEntity(transactionInfo: TransactionInfo): EmvTransConfigurationEntity {
        val date = Date()
        val emvTransConfigurationEntity = EmvTransConfigurationEntity()
        emvTransConfigurationEntity.transAmount = transactionInfo.isoAmount(2)
        emvTransConfigurationEntity.termId = transactionInfo.terminalInfo.terminalId
        if (transactionInfo.cashbackAmount > 0.0) {
            emvTransConfigurationEntity.cashbackAmount = isoAmountFromAmount(transactionInfo.cashbackAmount)
        }
        emvTransConfigurationEntity.emvTransType = 0x00
        emvTransConfigurationEntity.countryCode = transactionInfo.terminalInfo.countryCode
        emvTransConfigurationEntity.currencyCode = transactionInfo.terminalInfo.currencyCode
        emvTransConfigurationEntity.traceNo = transactionInfo.stan
        emvTransConfigurationEntity.transDate = SimpleDateFormat("yyMMdd", Locale.getDefault()).format(date)
        emvTransConfigurationEntity.transTime = SimpleDateFormat("hhmmss", Locale.getDefault()).format(date)
        emvTransConfigurationEntity.setEmvProcessFlowEnum(EmvProcessFlowEnum.EMV_PROCESS_FLOW_STANDARD)
        if (transactionInfo.cardInfo?.cardSlotType == CardSlotType.RF) {
            emvTransConfigurationEntity.emvEntryModeEnum = EmvEntryModeEnum.EMV_ENTRY_MODE_CONTACTLESS
        } else {
            emvTransConfigurationEntity.emvEntryModeEnum = EmvEntryModeEnum.EMV_ENTRY_MODE_CONTACT
        }

       return emvTransConfigurationEntity
    }
}