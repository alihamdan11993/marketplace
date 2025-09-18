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

class OptionValue_ {

    @SerializedName("option_value_id")
    @Expose
    var optionValueId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("image")
    @Expose
    var image: String? = null
    @SerializedName("sort_order")
    @Expose
    var sortOrder: String? = null

}
