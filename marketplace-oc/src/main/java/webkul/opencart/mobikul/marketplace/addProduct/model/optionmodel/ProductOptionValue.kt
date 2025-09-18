package webkul.opencart.mobikul.marketplace.addProduct.model.optionmodel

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

class ProductOptionValue {

    @SerializedName("product_option_value_id")
    @Expose
    var productOptionValueId: String? = null
    @SerializedName("option_value_id")
    @Expose
    var optionValueId: String? = null
    @SerializedName("quantity")
    @Expose
    var quantity: String? = null
    @SerializedName("subtract")
    @Expose
    var subtract: String? = null
    @SerializedName("price")
    @Expose
    var price: String? = null
    @SerializedName("price_prefix")
    @Expose
    var pricePrefix: String? = null
    @SerializedName("points")
    @Expose
    var points: String? = null
    @SerializedName("points_prefix")
    @Expose
    var pointsPrefix: String? = null
    @SerializedName("weight")
    @Expose
    var weight: String? = null
    @SerializedName("weight_prefix")
    @Expose
    var weightPrefix: String? = null

}
