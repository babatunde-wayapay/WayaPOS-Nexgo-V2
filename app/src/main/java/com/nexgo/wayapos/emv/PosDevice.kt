package com.nexgo.wayapos.emv

import android.os.Handler
import android.os.Looper
import android.os.Message
import android.util.Log
import com.nexgo.common.ByteUtils
import com.nexgo.oaf.apiv3.DeviceEngine
import com.nexgo.oaf.apiv3.SdkResult
import com.nexgo.oaf.apiv3.device.pinpad.OnPinPadInputListener
import com.nexgo.oaf.apiv3.device.pinpad.PinAlgorithmModeEnum
import com.nexgo.oaf.apiv3.device.pinpad.WorkKeyTypeEnum
import com.nexgo.oaf.apiv3.device.reader.CardInfoEntity
import com.nexgo.oaf.apiv3.device.reader.CardSlotTypeEnum
import com.nexgo.oaf.apiv3.device.reader.OnCardInfoListener
import com.nexgo.oaf.apiv3.emv.AidEntity
import com.nexgo.oaf.apiv3.emv.CandidateAppInfoEntity
import com.nexgo.oaf.apiv3.emv.CapkEntity
import com.nexgo.oaf.apiv3.emv.EmvDataSourceEnum
import com.nexgo.oaf.apiv3.emv.EmvHandler2
import com.nexgo.oaf.apiv3.emv.EmvProcessResultEntity
import com.nexgo.oaf.apiv3.emv.OnEmvProcessListener2
import com.nexgo.oaf.apiv3.emv.PromptEnum
import com.nexgo.wayapos.core.postemplate.Pos
import com.nexgo.wayapos.core.postemplate.emv.CardReaderState
import com.nexgo.wayapos.core.postemplate.emv.EMVProcess
import com.nexgo.wayapos.core.postemplate.models.CardInfo
import com.nexgo.wayapos.core.postemplate.models.CardSlotType
import com.nexgo.wayapos.core.postemplate.models.TerminalKeyType
import com.nexgo.wayapos.core.postemplate.models.TransactionInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.Json
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject

class PosDevice @Inject constructor(
    private val json: Json,
    private val deviceEngine: DeviceEngine,
    private val emvHandler: EmvHandler2
): Pos {

    private val _cardReaderStateFlow: MutableStateFlow<CardReaderState> = MutableStateFlow(CardReaderState.Searching)
    override val cardReaderStateFlow: StateFlow<CardReaderState> = _cardReaderStateFlow

    companion object {
        const val CARD_RESPONSE = 0
        const val PIN_REQD = 1
        const val PIN_UPDATED = 2
        const val ONLINE_REQUIRED = 3
        const val ERROR = -1
    }

    private var cardReaderThread: Thread? = null
    private var emvProcessThread: Thread? = null

    private lateinit var emvProcessListener: (EMVProcess) -> Unit

    private var posTransactionInfo: TransactionInfo? = null

    val processHandler = Handler(Looper.getMainLooper()) { msg ->
        when (msg.what) {
            PIN_REQD -> {
                emvProcessListener(
                    EMVProcess.OnCardHolderInputPinRequired(
                        msg.arg1 == 1,
                        msg.arg2
                    )
                )
                posTransactionInfo?.cardInfo?.isOnlinePin = msg.arg1 == 1
            }

            PIN_UPDATED -> {
                emvProcessListener(EMVProcess.OnPinValueUpdated(msg.arg1))
            }

            CARD_RESPONSE -> {
                val cardInfoEntity = msg.obj as CardInfoEntity
                val retCode = msg.arg1
                if (retCode == SdkResult.Success) {
                    val cardInfo = CardInfo(
                        pan = "",
                        expiry = "",
                        track2 = "",
                        cardSlotType = if (cardInfoEntity.cardExistslot == CardSlotTypeEnum.ICC1) CardSlotType.ICC else CardSlotType.RF,
                        cardHolderName = "",
                        sequenceNumber = "",
                        iccData = ""
                    )
                    posTransactionInfo = posTransactionInfo?.copy(cardInfo = cardInfo)
                    Timber.d("Card Response: ${json.encodeToString(posTransactionInfo)}")
                    _cardReaderStateFlow.value = CardReaderState.CardFound(cardInfo)
                } else {
                    _cardReaderStateFlow.value =  CardReaderState.OnError(Throwable("Could not read card"))
                }
            }

            ONLINE_REQUIRED -> {
                val transactionInfo = msg.obj as TransactionInfo
                emvProcessListener(EMVProcess.OnlineProcessRequired(transactionInfo))
            }

            ERROR -> {
                emvProcessListener(EMVProcess.OnError(Throwable(msg.obj.toString())))
            }

        }
        true
    }


    override fun initialize(): Boolean {
        return true
    }

    override fun loadCAPKs(pks: List<CapkEntity>): Boolean {
        emvHandler.delAllCapk()
        if (pks.isEmpty()) {
            Timber.d("CAPKS Empty $pks")
            return false
        }
        val result = emvHandler.setCAPKList<CapkEntity>(pks)
        Timber.d("CAPK Result: $result")
        return result == SdkResult.Success
    }

    override fun loadAIDs(aids: List<AidEntity>): Boolean {
        emvHandler.delAllCapk()
        if (aids.isEmpty()) {
            Timber.d("AIDS Empty $aids")
            return false
        }
        val result = emvHandler.setAidParaList(aids)
        Timber.d("AID Result: $result")
        return result == SdkResult.Success
    }

    override suspend fun readCard(cardSlotTypes: List<CardSlotType>) {
        val slotTypes = HashSet<CardSlotTypeEnum>()
        if (cardSlotTypes.contains(CardSlotType.ICC)) {
            slotTypes.add(CardSlotTypeEnum.ICC1)
        }
        if (cardSlotTypes.contains(CardSlotType.RF)) {
            slotTypes.add(CardSlotTypeEnum.RF)
        }

        deviceEngine.cardReader.searchCard(slotTypes, 60, getCardInfoListener())
    }

    private fun getCardInfoListener() = object : OnCardInfoListener {

        override fun onCardInfo(resultCode: Int, cardInfo: CardInfoEntity?) {
            if (resultCode == SdkResult.Success && cardInfo != null) {
                val message = Message()
                message.what = CARD_RESPONSE
                message.obj = cardInfo
                message.arg1 = resultCode
                processHandler.sendMessage(message)
            } else {

            }
        }

        override fun onSwipeIncorrect() {
            TODO("Not yet implemented")
        }

        override fun onMultipleCards() {
            TODO("Not yet implemented")
        }

    }

    override fun stopCardReading() {
        deviceEngine.cardReader.stopSearch()
    }



    override fun startEmvProcess(transactionInfo: TransactionInfo) {
        Timber.d("Start EMV Transaction Info $transactionInfo")
        emvProcessThread
        emvProcessThread = Thread {
            Timber.d("Starting the EMV Process")
            Timber.d("XXXXX SETTTING LISTENER IN NEW THREAD")

            posTransactionInfo = transactionInfo
            emvHandler.emvProcess(EmvConfigProvider.getEmvTransConfigurationEntity(transactionInfo), getOnEmvProcessListener())
        }
        emvProcessThread?.start()
    }

    private fun getOnEmvProcessListener() = object: OnEmvProcessListener2 {
        override fun onSelApp(
            appNameList: List<String?>?,
            appInfoList: List<CandidateAppInfoEntity?>?,
            isFirstSelect: Boolean
        ) {
            Timber.d("On Select Application Called")
            emvHandler.onSetSelAppResponse(1)
        }

        override fun onTransInitBeforeGPO() {

            Timber.d("Transaction Init before GPO Called")

            val aid: ByteArray? = emvHandler.getTlv(byteArrayOf(0x4F), EmvDataSourceEnum.FROM_KERNEL)

            if (posTransactionInfo?.cardInfo?.cardSlotType == CardSlotType.RF) {
                aid?.let {
                    if (ByteUtils.byteArray2HexString(aid).uppercase(Locale.getDefault()).contains("A000000004")) {
                        //Paypass
                        configPaypassParameter(aid)
                    } else if (ByteUtils.byteArray2HexString(aid).uppercase(Locale.getDefault()).contains("A000000003")) {
                        //Paywave
//                    configPaywaveParameters();
                    } else if (ByteUtils.byteArray2HexString(aid).uppercase(Locale.getDefault()).contains("A000000025")) {
                        //ExpressPay
//                    configExpressPayParameter();
                    } else if (ByteUtils.byteArray2HexString(aid).uppercase(Locale.getDefault()).contains("A000000541")) {
                        //configPureContactlessParameter();
                    } else if (ByteUtils.byteArray2HexString(aid).uppercase(Locale.getDefault()).contains("A000000065")) {
                        //configJcbContactlessParameter();
                    }
                }
            } else {

                //contact terminal capability ; if different card brand(depend on aid) have different terminal capability
                if (ByteUtils.byteArray2HexString(aid).uppercase(Locale.getDefault()).contains("A0000003710001")) {
                    emvHandler.setTlv(byteArrayOf(0x9F.toByte(), 0x33.toByte()), byteArrayOf(0xE0.toByte(), 0x40.toByte(), 0xC8.toByte()))
                }
            }

            emvHandler.onSetTransInitBeforeGPOResponse(true)
        }



        override fun onConfirmCardNo(cardInfo: CardInfoEntity?) {
            Timber.d("On Confirm Card Number Called")
            stopCardReading()
            try {
                if (posTransactionInfo?.cardInfo?.cardSlotType == CardSlotType.RF) {
                    emvHandler.onSetConfirmCardNoResponse(true)
                } else {
                    cardInfo?.let { cardInfo ->
                        Timber.d("Card No ${cardInfo.cardNo}")
                        posTransactionInfo?.cardInfo?.pan = cardInfo.cardNo
                        posTransactionInfo?.cardInfo?.track2 = cardInfo.tk2
                        posTransactionInfo?.cardInfo?.sequenceNumber = cardInfo.csn
                        Timber.d("Card Trans card confirm info: ${json.encodeToString(posTransactionInfo)}")
                        emvHandler.onSetConfirmCardNoResponse(true)
                    }
                }

            } catch (e: Exception) {
                Timber.e(e)
            }
        }



        override fun onContactlessTapCardAgain() {
            Timber.d("On ContactlessTapCardAgain")

            //this method only used for EMV contactless card if the host response the script. Such as paywave , AMEX...
            //for paywave, onOnlineProc-->onSetOnlineProcResponse->onContactlessTapCardAgain--> search contactless card ->onReadCardAgainResponse->onFinish
            // emvHandler.onSetReadCardAgainResponse(true);
        }

        override fun onOnlineProc() {
            Timber.d("On Online Processing Called")
            Timber.d("Contactless Mode :${emvHandler.emvContactlessMode}")
            Timber.d("EMV CMV Result  :${emvHandler.emvCvmResult}")
            Timber.d("is Sign Needed  :${emvHandler.signNeed}")

            val iccData = buildICCData()

            val cardLabel = HexUtil.bytesToHexString(emvHandler.getTlv(byteArrayOf(0x50), EmvDataSourceEnum.FROM_KERNEL))

            Timber.d("Card Label: $cardLabel")
            Timber.d("Card Label: ${HexUtils.hex2Ascii(cardLabel)}")

            val cardHolderName = HexUtil.bytesToHexString(emvHandler.getTlv(byteArrayOf(0x5F, 0x20), EmvDataSourceEnum.FROM_KERNEL))
            Timber.d("CardHolder Name: $cardHolderName")

            val track2Data = HexUtil.bytesToHexString(emvHandler.getTlv(byteArrayOf(0x57), EmvDataSourceEnum.FROM_KERNEL))
            Timber.d("Track 2 Data: $track2Data")

            val aid = HexUtil.bytesToHexString(emvHandler.getTlv(byteArrayOf(0x4F), EmvDataSourceEnum.FROM_KERNEL))
            Timber.d("AID: $aid")


            posTransactionInfo?.cardInfo?.iccData = iccData
            posTransactionInfo?.cardInfo?.cardLabel = HexUtils.hex2Ascii(cardLabel)
            posTransactionInfo?.cardInfo?.cardHolderName = HexUtils.hex2Ascii(cardHolderName)
            posTransactionInfo?.cardInfo?.expiry = cardExpiryFromTrack2(track2Data)
            posTransactionInfo?.cardInfo?.aid = aid


            val message = Message()
            message.what = ONLINE_REQUIRED
            message.obj = posTransactionInfo
            processHandler.sendMessage(message)

        }

        private fun buildICCData(): String {
            val emvTags = arrayOf(
                "9F26",
                "9F27",
                "9F10",
                "9F37",
                "9F36",
                "95",
                "9A",
                "9C",
                "9F02",
                "5F2A",
                "82",
                "9F1A",
                "9F03",
                "9F33",
                "9F34",
                "9F35",
                "9F1E",
                "9F09",
                "84",
                "82",
                "9F41",
                "9F6E",
                "5F34"
            )

            val iccData = emvHandler.getTlvByTags(emvTags)
            Timber.d("EMV Tags: $iccData")
            return iccData.orEmpty()
        }

        override fun onPrompt(promptEnum: PromptEnum?) {
            Timber.d("On Prompt Enum Called")

            when(promptEnum) {
                PromptEnum.OFFLINE_PIN_CORRECT -> {
                    Timber.d("OFFLINE PIN CORRECT")
                }
                PromptEnum.OFFLINE_PIN_INCORRECT -> {
                    Timber.d("OFFLINE PIN INCORRECT")
                }
                PromptEnum.OFFLINE_PIN_INCORRECT_TRY_AGAIN -> {
                    Timber.d("OFFLINE PIN INCORRECT TRY AGAIN")
                }
                PromptEnum.APP_SELECTION_IS_NOT_ACCEPTED -> {
                    Timber.d("APP APPLICATION IS NOT ACCEPTED")
                }

                null -> null
            }
            emvHandler.onSetPromptResponse(true)
        }

        override fun onRemoveCard() {
            Timber.d("On Remove Card Called")

        }

        override fun onFinish(resultCode: Int, emvProcessResultEntity: EmvProcessResultEntity?) {
            Timber.d("On Finish Process Called")
            Timber.d("On Finish Result Code: $resultCode")
            try {
                emvHandler.emvProcessAbort()
                when(resultCode) {
                    SdkResult.Emv_Candidatelist_Empty, SdkResult.Emv_FallBack -> {
                        val message = Message()
                        message.what = ERROR
                        message.obj = "PIN PAD CANCEL"
                        processHandler.sendMessage(message)
                    }
                    SdkResult.Emv_Other_Interface -> {
                        //Error Read Card Again
                    }
                    SdkResult.Fail, SdkResult.Emv_Command_Fail, SdkResult.Emv_Communicate_Timeout -> {
                        //Error Read Card Again
                    }
                    SdkResult.Emv_Card_Block -> {

                    }
                    SdkResult.Emv_App_Block -> {

                    }

                    SdkResult.Emv_Offline_Declined -> {

                    }
                    SdkResult.Emv_Script_Fail,
                    SdkResult.Success, SdkResult.Emv_Arpc_Fail -> {

                    }
                    SdkResult.Emv_Terminate -> {

                    }
                    SdkResult.Emv_Plz_See_Phone -> {

                    }

                    SdkResult.Emv_Cancel -> {
                        val message = Message()
                        message.what = ERROR
                        message.obj = "Process Cancelled, Remove Card and Try Again"
                        processHandler.sendMessage(message)
                    }

                    else -> {
                        val message = Message()
                        message.what = ERROR
                        message.obj = "Read Card Error, Try Again"
                        processHandler.sendMessage(message)
                    }


                }
            } catch (e: Exception) {

            }

        }

        override fun onCardHolderInputPin(isOnlinePin: Boolean, leftTimes: Int) {
            Timber.d("On CardHolder Input pin Called")
            Timber.d("Online pin $isOnlinePin")
            Timber.d("left Times $leftTimes")

            val msg = Message()
            msg.what = PIN_REQD
            msg.arg1 = if (isOnlinePin) 1 else 0
            msg.arg2 = leftTimes
            processHandler.sendMessage(msg)

            if (isOnlinePin) {
                Timber.d("ONLINE PIN")
                if (posTransactionInfo?.cardInfo?.pan != null) {
                    val cardNo = emvHandler.emvCardDataInfo.cardNo
                    val supperLen = intArrayOf(0x04, 0x05, 0x06)
                    val pan = ByteUtils.string2ASCIIByteArray(cardNo)
                    deviceEngine.pinPad.inputOnlinePin(
                        supperLen,
                        60,
                        pan,
                        10,
                        PinAlgorithmModeEnum.ISO9564FMT0,
                        getOnPinPadInputListener()
                    )

                }
            } else {
                Timber.d("OFFLINE PIN")
                val supperLen = intArrayOf(0x04, 0x05, 0x06)
                deviceEngine.pinPad.inputOfflinePin(
                    supperLen,
                    60,
                    getOnPinPadInputListener()
                )

            }
        }

    }


    private fun getOnPinPadInputListener() = object : OnPinPadInputListener {
        var inputLength = 0

        override fun onInputResult(resultCode: Int, pinBlockData: ByteArray?) {

            when(resultCode) {
                SdkResult.Success, SdkResult.PinPad_No_Pin_Input, SdkResult.PinPad_Input_Cancel -> {
                    if (pinBlockData != null) {
                        val temp = ByteArray(8)
                        System.arraycopy(pinBlockData, 0, temp, 0, 8)
                    }
                    if (posTransactionInfo?.cardInfo?.isOnlinePin == true) {
                        posTransactionInfo?.cardInfo?.pinData = ByteUtils.byteArray2HexString(pinBlockData)
                    }
                    emvHandler.onSetPinInputResponse(resultCode != SdkResult.PinPad_Input_Cancel, resultCode == SdkResult.PinPad_No_Pin_Input)
                }
                else -> {
                    emvHandler.onSetPinInputResponse(false, false)
                }
            }

        }

        override fun onSendKey(keyCode: Byte) {
            Timber.d("KeyCode: ${keyCode.toInt()}")

            when {
                keyCode.toInt() == 42 -> {
                    inputLength++
                    val message = Message()
                    message.what = PIN_UPDATED
                    message.arg1 = inputLength
                    processHandler.sendMessage(message)
                }

                keyCode.toInt() == -2 -> {
                    if (inputLength > 0) {
                        inputLength--
                        val message = Message()
                        message.what = PIN_UPDATED
                        message.arg1 = inputLength
                        processHandler.sendMessage(message)
                    }
                }
            }

        }

    }



    override fun printReceipt() {
        TODO("Not yet implemented")
    }

    override fun selectApplicationPosition(index: Int) {
        TODO("Not yet implemented")
    }

    override fun getIccData(): String {
        TODO("Not yet implemented")
    }

    override fun getAppLabel(): String {
        TODO("Not yet implemented")
    }

    override fun getTagValue(tag: String): String {
        TODO("Not yet implemented")
    }

    override fun injectKey(
        key: String,
        terminalKeyType: TerminalKeyType,
        index: Int
    ): Boolean {
        return when(terminalKeyType) {
            TerminalKeyType.TMK -> {
                val masterKey = HexUtil.hexStringToByte(key)
                val masterKeyLength = masterKey.size
                val resultCode = deviceEngine.pinPad.writeMKey(index, masterKey, masterKeyLength)
                Timber.d("MasterKey Injected Result: $resultCode")
                return resultCode == SdkResult.Success
            }

            TerminalKeyType.TPK -> {
                val encryptedPinKey = HexUtil.hexStringToByte(key)
                val encryptedPinKeyLength = encryptedPinKey.size
                val resultCode = deviceEngine.pinPad.writeWKey(index, WorkKeyTypeEnum.PINKEY, encryptedPinKey, encryptedPinKeyLength)
                Timber.d("Pinkey Injected Result: $resultCode")
                return resultCode == SdkResult.Success
            }

            TerminalKeyType.TAK -> {
                false
            }
        }
    }

    override fun addEMVProcessListener(listener: (EMVProcess) -> Unit) {
        emvProcessListener = listener
        emvProcessListener(EMVProcess.Init)
    }

    override fun abortEMVProcess() {
        emvHandler.emvProcessCancel()
        stopCardReading()
    }

    override fun generateSecondAC(rspF55: String, isApproved: Boolean) {
        TODO("Not yet implemented")
    }

    fun cardExpiryFromTrack2(tk2: String): String{
        return tk2.substringAfter('D').take(4)
    }


    private fun configPaypassParameter(aid: ByteArray?) {
        //kernel configuration, enable RRP and cdcvm
        emvHandler.setTlv(byteArrayOf(0xDF.toByte(), 0x81.toByte(), 0x1B.toByte()), byteArrayOf(0x30.toByte()))

        //EMV MODE :amount >contactless cvm limit, set 60 = online pin and signature
        emvHandler.setTlv(byteArrayOf(0xDF.toByte(), 0x81.toByte(), 0x18.toByte()), byteArrayOf(0x60.toByte()))
        //EMV mode :amount < contactless cvm limit, set 08 = no cvm
        emvHandler.setTlv(byteArrayOf(0xDF.toByte(), 0x81.toByte(), 0x19.toByte()), byteArrayOf(0x08.toByte()))

        if (ByteUtils.byteArray2HexString(aid).uppercase(Locale.getDefault()).contains("A0000000043060")) {
            Log.d("nexgo", "======maestro===== ")
            //maestro only support online pin
            emvHandler.setTlv(byteArrayOf(0x9F.toByte(), 0x33.toByte()), byteArrayOf(0xE0.toByte(), 0x40.toByte(), 0xC8.toByte()))
            emvHandler.setTlv(byteArrayOf(0xDF.toByte(), 0x81.toByte(), 0x18.toByte()), byteArrayOf(0x40.toByte()))
            emvHandler.setTlv(byteArrayOf(0xDF.toByte(), 0x81.toByte(), 0x19.toByte()), byteArrayOf(0x08.toByte()))
        }

        //for MTIP paypass test case, can enable below lines for configuration
//        byte[] t_50 = emvHandler.getTlv(ByteUtils.hexString2ByteArray("50"), EmvDataSourceEnum.FROM_KERNEL);
//        if(t_50 != null){
//            if(ByteUtils.byteArray2HexString(t_50).toUpperCase().equalsIgnoreCase("4D434431392076312031")){
//                //MCD 19 V1.1
//                emvHandler.setTlv(new byte[]{(byte) 0x9F, (byte) 0x1d}, ByteUtils.hexString2ByteArray("6C00000000000000"));
//            }else if(ByteUtils.byteArray2HexString(t_50).toUpperCase().equalsIgnoreCase("4D534931392076312031")){
//                //MSI 19 V1.1
//                emvHandler.setTlv(new byte[]{(byte) 0x9F, (byte) 0x1d}, ByteUtils.hexString2ByteArray("4C00800000000000"));
//            }else if(ByteUtils.byteArray2HexString(t_50).toUpperCase().equalsIgnoreCase("4D534939322076312030")){
//                //MSI92 v1 0
//                emvHandler.setTlv(new byte[]{(byte) 0xDF, (byte) 0x81, (byte) 0x1B}, new byte[]{(byte) 0xB0});
//            }
//
//        }
    }

}