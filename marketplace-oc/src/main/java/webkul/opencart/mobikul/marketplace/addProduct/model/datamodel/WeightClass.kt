package webkul.opencart.mobikul.marketplace.addProduct.model.datamodel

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
class WeightClass {

    @SerializedName("weight_class_id")
    @Expose
    var weightClassId: String? = null
    @SerializedName("value")
    @Expose
    var value: String? = null
    @SerializedName("language_id")
    @Expose
    var languageId: String? = null
    @SerializedName("title")
    @Expose
    var title: String? = null
    @SerializedName("unit")
    @Expose
    var unit: String? = null

}
