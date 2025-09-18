package webkul.opencart.mobikul.marketplace.model.mpSellerLatestProductModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Webkul Software. *
 *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class Product {

    @SerializedName("product_id")
    @Expose
    var productId: String? = null
    @SerializedName("customer_id")
    @Expose
    var customerId: String? = null
    @SerializedName("seller_name")
    @Expose
    var sellerName: String? = null
    @SerializedName("country")
    @Expose
    var country: String? = null
    @SerializedName("avatar")
    @Expose
    var avatar: String? = null
    @SerializedName("avatar_dominant_color")
    @Expose
    var avatarDominantColor: String? = null
    @SerializedName("backgroundcolor")
    @Expose
    var backgroundcolor: String? = null
    @SerializedName("sellerHref")
    @Expose
    var sellerHref: String? = null
    @SerializedName("thumb")
    @Expose
    var thumb: String? = null
    @SerializedName("dominant_color")
    @Expose
    var dominantColor: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("description")
    @Expose
    var description: String? = null
    @SerializedName("price")
    @Expose
    var price: String? = null
    @SerializedName("special")
    @Expose
    var special: Int? = null
    @SerializedName("formatted_special")
    @Expose
    var formattedSpecial: String? = null
    @SerializedName("tax")
    @Expose
    var tax: Boolean? = null
    @SerializedName("hasOption")
    @Expose
    var hasOption: Boolean? = null
    @SerializedName("stock")
    @Expose
    var stock: String? = null
    @SerializedName("rating")
    @Expose
    var rating: Any? = null
    @SerializedName("href")
    @Expose
    var href: String? = null

}
