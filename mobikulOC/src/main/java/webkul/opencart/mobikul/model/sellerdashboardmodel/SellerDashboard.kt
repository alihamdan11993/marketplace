package webkul.opencart.mobikul.model.sellerdashboardmodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

import webkul.opencart.mobikul.model.basemodel.BaseModel

class SellerDashboard : BaseModel() {

    @SerializedName("data")
    @Expose
    var data: Data? = null

}