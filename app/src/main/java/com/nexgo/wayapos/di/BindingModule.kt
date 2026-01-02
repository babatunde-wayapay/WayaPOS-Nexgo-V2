package com.nexgo.wayapos.di


import com.nexgo.wayapos.core.postemplate.Pos
import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.data.local.SessionManagerImpl
import com.nexgo.wayapos.data.remote.ISO8583Service
import com.nexgo.wayapos.data.remote.ISO8583ServiceImpl
import com.nexgo.wayapos.data.repositories.AccountRepository
import com.nexgo.wayapos.data.repositories.AccountRepositoryImpl
import com.nexgo.wayapos.data.repositories.AuthRepository
import com.nexgo.wayapos.data.repositories.AuthRepositoryImpl
import com.nexgo.wayapos.data.repositories.BillsPaymentRepository
import com.nexgo.wayapos.data.repositories.BillsPaymentRepositoryImpl
import com.nexgo.wayapos.data.repositories.FundTransferRepository
import com.nexgo.wayapos.data.repositories.FundTransferRepositoryImpl
import com.nexgo.wayapos.data.repositories.TransactionRepository
import com.nexgo.wayapos.data.repositories.TransactionRepositoryImpl
import com.nexgo.wayapos.emv.PosDevice
import com.nexgo.wayapos.keyexchange.KeyExchangeRequest
import com.nexgo.wayapos.keyexchange.KeyExchangeRequestImpl
import com.nexgo.wayapos.printing.ReceiptPrinter
import com.nexgo.wayapos.printing.ReceiptPrinterImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BindingModule {
    @Singleton
    @Binds
    abstract fun bindsISOService(isO8583ServiceImpl: ISO8583ServiceImpl): ISO8583Service

    @Singleton
    @Binds
    abstract fun bindsKeyExchangeRequest(keyExchangeRequestImpl: KeyExchangeRequestImpl): KeyExchangeRequest

    @Singleton
    @Binds
    abstract fun bindsSessionManager(sessionManagerImpl: SessionManagerImpl): SessionManager

    @Singleton
    @Binds
    abstract fun bindsPos(posDevice: PosDevice): Pos

    @Singleton
    @Binds
    abstract fun bindsReceiptPrinter(receiptPrinterImpl: ReceiptPrinterImpl): ReceiptPrinter

    @Singleton
    @Binds
    abstract fun bindsTransactionRepo(transactionRepositoryImpl: TransactionRepositoryImpl): TransactionRepository

    @Singleton
    @Binds
    abstract fun bindsAuthRepository(authRepositoryImpl: AuthRepositoryImpl): AuthRepository

    @Singleton
    @Binds
    abstract fun bindsFundTransferRepository(fundTransferRepositoryImpl: FundTransferRepositoryImpl): FundTransferRepository

    @Singleton
    @Binds
    abstract fun bindsBillsPaymentRepository(billsPaymentRepositoryImpl: BillsPaymentRepositoryImpl): BillsPaymentRepository

    @Singleton
    @Binds
    abstract fun bindsAccountRepository(accountRepositoryImpl: AccountRepositoryImpl): AccountRepository

}