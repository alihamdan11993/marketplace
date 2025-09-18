package webkul.opencart.mobikul.marketplace.addProduct.model.optionmodel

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
class ProductOption {

    @SerializedName("product_option_id")
    @Expose
    var productOptionId: String? = null
    @SerializedName("option_id")
    @Expose
    var optionId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("type")
    @Expose
    var type: String? = null
    @SerializedName("option_value")
    @Expose
    var optionValue: String? = null
    @SerializedName("required")
    @Expose
    var required: String? = null
    @SerializedName("product_option_value")
    @Expose
    var productOptionValue: List<ProductOptionValue>? = null

}
