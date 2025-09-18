package webkul.opencart.mobikul.marketplace.addProduct.model.optionfiltermodel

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

class OptionFilter {

    @SerializedName("option_id")
    @Expose
    var optionId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("category")
    @Expose
    var category: String? = null
    @SerializedName("type")
    @Expose
    var type: String? = null
    @SerializedName("option_value")
    @Expose
    var optionValue: List<OptionValue>? = null

}