package com.nexgo.wayapos.presentation.billpayment

import androidx.lifecycle.ViewModel
import com.nexgo.wayapos.R
import com.nexgo.wayapos.presentation.billpayment.model.BillsCategory
import com.nexgo.wayapos.presentation.billpayment.model.BillsItemModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class BillPaymentViewModel @Inject constructor(

): ViewModel() {


    val billsMenu = listOf(
        BillsItemModel("Airtime", category = BillsCategory.AIRTIME, R.drawable.ic_airtime_icon),
        BillsItemModel("Data", category = BillsCategory.DATA,R.drawable.ic_data_icon),
        BillsItemModel("Electricity", category = BillsCategory.ELECTRICITY,R.drawable.ic_electricity_icon),
        BillsItemModel("Cable", category = BillsCategory.CABLE,R.drawable.ic_cable_icon),
        BillsItemModel("Betting", category = BillsCategory.BETTING,R.drawable.bill_payment_icon),
        BillsItemModel("E-PIN",category = BillsCategory.E_PIN, R.drawable.bill_payment_icon),
    )

    fun isWithinRange(value: String): Boolean {
        val number = value.toDoubleOrNull() ?: return false
        return number in 0.01..1_000_000.0
    }
}