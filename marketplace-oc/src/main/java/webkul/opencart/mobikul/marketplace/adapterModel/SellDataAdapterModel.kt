package webkul.opencart.mobikul.marketplace.adapterModel

import android.content.Context


class SellDataAdapterModel(private val mContext: Context, var imageUrl: String?, var sellerLocation: String?, var sellerName: String?, private var sellerTotalProducts: Int, var customerId: String?) {

    fun getSellerTotalProducts(): String {
        return mContext.getResources().getString(webkul.opencart.mobikul.R.string.total_products) + " " + sellerTotalProducts.toString()
    }

    fun setSellerTotalProducts(sellerTotalProducts: Int) {
        this.sellerTotalProducts = sellerTotalProducts
    }
}
