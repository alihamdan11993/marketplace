package webkul.opencart.mobikul.handlers

import android.content.Context
import android.content.Intent
import webkul.opencart.mobikul.BaseActivity

import webkul.opencart.mobikul.adapterModel.HomePageBannerAdapterModel
import webkul.opencart.mobikul.CategoryActivity
import webkul.opencart.mobikul.ViewProductSimple
import webkul.opencart.mobikul.analytics.MobikulApplication


class HomePagePagerHandler(private val mcontext: Context) {

    fun onClickImage(dataHolder: HomePageBannerAdapterModel) {
        if (dataHolder.type == "product") {
            if (!dataHolder.link.isNullOrBlank()) {
                val intent = Intent(mcontext, ((mcontext as BaseActivity).application as MobikulApplication).viewProductSimple())
                intent.putExtra("idOfProduct", dataHolder.link)
                intent.putExtra("nameOfProduct", dataHolder.title)
                mcontext.startActivity(intent)
            }

        } else if (dataHolder.type == "category") {
            if (!dataHolder.link.isNullOrBlank()) {
                val intent = Intent(mcontext, CategoryActivity::class.java)
                intent.putExtra("ID", dataHolder.link)
                intent.putExtra("CATEGORY_NAME", dataHolder.title)
                mcontext.startActivity(intent)
            }
        } else if (dataHolder.type == "manufacturer") {
            if (!dataHolder.link.isNullOrBlank()) {
                val intent = Intent(mcontext, CategoryActivity::class.java)
                intent.putExtra("manufacturer_id", dataHolder.link)
                intent.putExtra("imageTitle", dataHolder.title)
                intent.putExtra("drawerData", "")
                mcontext.startActivity(intent)
            }
        }
    }
}
