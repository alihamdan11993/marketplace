package webkul.opencart.mobikul.marketplace.handlers

import android.content.Context
import android.content.Intent
import android.view.View

import webkul.opencart.mobikul.marketplace.adapterModel.SellDataAdapterModel
import webkul.opencart.mobikul.marketplace.SellerProfile


/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class SellDataHandler(private val mContext: Context) {
    fun onClickSellData(v: View, dataAdapterModel: SellDataAdapterModel) {
        val i = Intent(mContext, SellerProfile::class.java)
        i.putExtra("id", dataAdapterModel.customerId)
        mContext.startActivity(i)
    }
}
