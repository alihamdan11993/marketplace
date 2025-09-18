package webkul.opencart.mobikul.Model.MpSellerLatestProductModel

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
import webkul.opencart.mobikul.marketplace.model.mpSellerLatestProductModel.Product
import webkul.opencart.mobikul.model.basemodel.BaseModel

class SellerLatestProductModel : BaseModel() {
    @SerializedName("products")
    @Expose
    var products: ArrayList<Product>? = null
    @SerializedName("total")
    @Expose
    var total: Int? = null

}