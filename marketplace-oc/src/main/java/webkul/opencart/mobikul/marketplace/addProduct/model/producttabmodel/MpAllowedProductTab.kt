package webkul.opencart.mobikul.marketplace.addProduct.model.producttabmodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
Webkul Software. *
@Mobikul
@PrestashopMobikulAndMarketplace
@author Webkul
@copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
@license https://store.webkul.com/license.html
 */

class MpAllowedProductTab {

    @SerializedName("general")
    @Expose
    var general: Boolean = false
    @SerializedName("data")
    @Expose
    var data: Boolean = false
    @SerializedName("links")
    @Expose
    var links: Boolean = false
    @SerializedName("attribute")
    @Expose
    var attribute: Boolean = false
    @SerializedName("options")
    @Expose
    var options: Boolean = false
    @SerializedName("discount")
    @Expose
    var discount: Boolean = false
    @SerializedName("special")
    @Expose
    var special: Boolean = false
    @SerializedName("images")
    @Expose
    var images: Boolean = false
    @SerializedName("custom-field")
    @Expose
    var customField: Boolean? = false

}
