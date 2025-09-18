package webkul.opencart.mobikul.marketplace.addProduct.handler

import android.content.Context
import android.content.Intent
import webkul.opencart.mobikul.marketplace.addProduct.activity.*

class AddProductHandler(val mContext: Context) {

    fun onClickGeneralTab() {
        mContext.startActivity(Intent(mContext, General::class.java))
    }

    fun onClickDataTab() {
        mContext.startActivity(Intent(mContext, Data::class.java))
    }

    fun onClickLinksTab() {
        mContext.startActivity(Intent(mContext, Links::class.java))
    }

    fun onClickAttributeTab() {
        mContext.startActivity(Intent(mContext, Attribute::class.java))
    }

    fun onClickOptionTab() {
        mContext.startActivity(Intent(mContext, Option::class.java))
    }

    fun onClickDisountTab() {
        mContext.startActivity(Intent(mContext, Discount::class.java))
    }

    fun onClickSpecialTab() {
        val intent = Intent(mContext, Discount::class.java)
        intent.putExtra("Special", "special")
        mContext.startActivity(intent)
    }

    fun onClickImagesTab() {
        mContext.startActivity(Intent(mContext, Images::class.java))
    }

    fun onClickCustomFieldTab() {

    }


}