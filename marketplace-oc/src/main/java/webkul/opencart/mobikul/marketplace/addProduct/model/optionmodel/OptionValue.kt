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

class OptionValue {

    @SerializedName("option_id")
    @Expose
    var optionId: String? = null
    @SerializedName("option_values")
    @Expose
    var optionValues: List<OptionValue_>? = null

}
