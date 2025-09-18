package webkul.opencart.mobikul

import android.graphics.drawable.ColorDrawable
import android.text.Html

class Product(var mProductName: String?, var img_url: String?, var price: String?,
              var mShortDescription: String?, p_rating: Int?, var btnTitle: String,
              var wishlist: String?, var discount: String, var min: String, var max: String?,
              var priceView: String, var isFormatedSpecialPrice: String?, var range: String,
              var model: String?, var productId: String?,
              var isHasOptions: Boolean?, var isWishlist_status: Boolean?,
              var inStock: String, var formatedSpecial: String?,
              var dominantColor: String?, var ar: Boolean?) {

    var typeId: String? = null
    var id: String? = ""
    var linksPurchasedSeparately: String? = ""
    var sellerString = ""

    var rating = 0

    var img_bitmap: ColorDrawable? = null

    fun getShortDescription(): String {
        return mShortDescription?.let { webkul.opencart.mobikul.helper.Utils.fromHtml(it).toString() }!!
    }

    init {
        rating = p_rating!!
    }

    fun getProductName(): String {
        return Html.fromHtml(mProductName).toString()
    }

    fun setProductName(productName: String) {
        this.mProductName = productName
    }

}


