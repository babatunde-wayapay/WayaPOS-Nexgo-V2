package com.nexgo.wayapos.presentation.billpayment.section

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexgo.wayapos.R
import com.nexgo.wayapos.presentation.billpayment.model.BillsCategory
import com.nexgo.wayapos.presentation.billpayment.model.BillsItemModel
import com.nexgo.wayapos.ui.theme.WayaBlack
import com.nexgo.wayapos.ui.theme.WayaOrange
import com.nexgo.wayapos.ui.theme.White


@Composable
internal fun BillsItem(
    model: BillsItemModel,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .background(color = White, shape = RoundedCornerShape(8.dp))
            .padding(8.dp)
            .clickable{
                onClick.invoke()
            }
        ,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(id = model.icon),
            tint = WayaOrange,
            contentDescription = model.name,
            modifier = Modifier.padding(8.dp).size(30.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = model.name,
            fontWeight = FontWeight.Bold,
            color = WayaBlack.copy(alpha = 0.8f),
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

    }
}

@Preview
@Composable
fun MenuItemPreview() {
    BillsItem(
        model = BillsItemModel("Card", BillsCategory.BETTING, R.drawable.transfer_icon)
    ) {

    }
}