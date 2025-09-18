package webkul.opencart.mobikul.marketplace.model.sellerProductModel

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

class Category {

    @SerializedName("path")
    @Expose
    var path: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("children")
    @Expose
    var children: Boolean? = null

}
