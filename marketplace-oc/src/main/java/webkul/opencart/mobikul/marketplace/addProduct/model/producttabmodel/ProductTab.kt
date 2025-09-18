package webkul.opencart.mobikul.marketplace.addProduct.model.producttabmodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel

/**
Webkul Software. *
@Mobikul
@OpenCartMobikul
@author Webkul
@copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
@license https://store.webkul.com/license.html
 */
class ProductTab : BaseModel() {
    @SerializedName("mp_allowed_product_tab")
    @Expose
    var mpAllowedProductTab: MpAllowedProductTab? = null

}