package webkul.opencart.mobikul.marketplace.addProduct.model.discountmodel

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
class Tab {

    @SerializedName("discount")
    @Expose
    var discount: Discount_? = null

}
