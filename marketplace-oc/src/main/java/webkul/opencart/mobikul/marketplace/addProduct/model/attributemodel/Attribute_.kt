package webkul.opencart.mobikul.marketplace.addProduct.model.attributemodel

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
class Attribute_ {

    @SerializedName("languages")
    @Expose
    var languages: Languages? = null
    @SerializedName("product_attributes")
    @Expose
    var productAttributes: List<ProductAttribute>? = null

}
