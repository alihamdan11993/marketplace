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
class StockStatus {

    @SerializedName("stock_status_id")
    @Expose
    var stockStatusId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null

}
