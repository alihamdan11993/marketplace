package webkul.opencart.mobikul.marketplace.model.mpsellerListModel

/**
 * Webkul Software. *
 *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Partner {

    @SerializedName("customer_id")
    @Expose
    var customerId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("companyname")
    @Expose
    var companyname: String? = null
    @SerializedName("backgroundcolor")
    @Expose
    var backgroundcolor: String? = null
    @SerializedName("country")
    @Expose
    var country: String? = null
    @SerializedName("thumb")
    @Expose
    var thumb: String? = null
    @SerializedName("dominant_color")
    @Expose
    var dominantColor: String? = null
    @SerializedName("total_products")
    @Expose
    var totalProducts: Int? = null

    var productCount:String?="0"
    get() = totalProducts?.toString()

}
