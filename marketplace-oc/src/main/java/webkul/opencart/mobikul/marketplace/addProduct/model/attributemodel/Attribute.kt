package webkul.opencart.mobikul.marketplace.addProduct.model.attributemodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel

/**
 * Webkul Software. *
 *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class Attribute : BaseModel() {
    @SerializedName("tab_name")
    @Expose
    var tabName: String? = null
    @SerializedName("tab")
    @Expose
    var tab: Tab? = null

}
