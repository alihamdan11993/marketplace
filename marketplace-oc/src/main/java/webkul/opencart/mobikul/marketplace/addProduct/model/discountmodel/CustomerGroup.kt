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
class CustomerGroup {

    @SerializedName("customer_group_id")
    @Expose
    var customerGroupId: String? = null
    @SerializedName("approval")
    @Expose
    var approval: String? = null
    @SerializedName("sort_order")
    @Expose
    var sortOrder: String? = null
    @SerializedName("language_id")
    @Expose
    var languageId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("description")
    @Expose
    var description: String? = null

}
