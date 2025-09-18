package webkul.opencart.mobikul.model.customerloginmodel



import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

import webkul.opencart.mobikul.model.basemodel.BaseModel

class CustomerLogin : BaseModel() {


    @SerializedName("customer_id")
    @Expose
    var customerId: Int? = null

}
