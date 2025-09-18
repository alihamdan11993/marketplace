package webkul.opencart.mobikul.Model.GetShippingMethod

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel

class CartShippingMethod : BaseModel() {

    @SerializedName("shipping_method")
    @Expose
    var shippingMethod: ArrayList<ShippingMethod>? = null

}
