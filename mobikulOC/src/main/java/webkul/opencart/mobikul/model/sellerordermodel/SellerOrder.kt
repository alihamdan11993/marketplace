package webkul.opencart.mobikul.model.sellerordermodel



import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

import webkul.opencart.mobikul.model.basemodel.BaseModel

class SellerOrder : BaseModel() {

    @SerializedName("data")
    @Expose
    var data: Data? = null

}
