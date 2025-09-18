package webkul.opencart.mobikul.Model.MPSellerListModel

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
import webkul.opencart.mobikul.marketplace.model.mpsellerListModel.Partner
import webkul.opencart.mobikul.model.basemodel.BaseModel

class SellerListModel : BaseModel() {

    @SerializedName("partners")
    @Expose
    var partners: ArrayList<Partner>? = null
    @SerializedName("total")
    @Expose
    var total: Int? = null

}
