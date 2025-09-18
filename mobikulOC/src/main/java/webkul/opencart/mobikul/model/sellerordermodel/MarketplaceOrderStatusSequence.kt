package webkul.opencart.mobikul.model.sellerordermodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class MarketplaceOrderStatusSequence {
    @SerializedName("order_status_id")
    @Expose
    var orderStatusId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
}