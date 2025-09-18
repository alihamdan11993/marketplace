package webkul.opencart.mobikul.model.addtocart

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

import webkul.opencart.mobikul.model.basemodel.BaseModel

class AddToCartModel : BaseModel() {

    @SerializedName("total")
    @Expose
    var total: String? = null

}