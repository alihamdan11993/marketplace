package webkul.opencart.mobikul.model.addCustomerModel


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

import webkul.opencart.mobikul.model.basemodel.BaseModel

class AddCustomer : BaseModel() {

    @SerializedName("customer_id")
    @Expose
    var customerId: Int? = null
    @SerializedName("partner")
    @Expose
    var partner: Int = 0

    @SerializedName("approve_required")
    @Expose
    var approveRequired: Boolean? = null

}