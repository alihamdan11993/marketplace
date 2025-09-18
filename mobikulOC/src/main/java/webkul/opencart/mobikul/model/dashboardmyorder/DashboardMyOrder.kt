package webkul.opencart.mobikul.model.dashboardmyorder

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

import webkul.opencart.mobikul.model.basemodel.BaseModel

class DashboardMyOrder : BaseModel() {

    @SerializedName("orderData")
    @Expose
    var orderData: List<OrderDatum>? = null
    @SerializedName("orderTotals")
    @Expose
    var orderTotals: String? = null

}