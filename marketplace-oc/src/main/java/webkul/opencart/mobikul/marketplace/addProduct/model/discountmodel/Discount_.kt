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
class Discount_ {

    @SerializedName("product_discounts")
    @Expose
    var productDiscounts: List<ProductDiscount>? = null
    @SerializedName("customer_groups")
    @Expose
    var customerGroups: List<CustomerGroup>? = null

}
