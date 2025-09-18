package webkul.opencart.mobikul.marketplace.addProduct.model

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
class AddProductModel : BaseModel() {
    @SerializedName("general")
    @Expose
    var general: Boolean? = false

    @SerializedName("data")
    @Expose
    var data: Boolean? = false

    @SerializedName("links")
    @Expose
    var links: Boolean? = false

}
