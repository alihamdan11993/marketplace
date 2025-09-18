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

class Sort {

    @SerializedName("text")
    @Expose
    var text: String? = null
    @SerializedName("sort")
    @Expose
    var sort: String? = null
    @SerializedName("order")
    @Expose
    var order: String? = null

}
