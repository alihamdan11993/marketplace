package webkul.opencart.mobikul.model.customcollection

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel

class CustomCollectionModel : BaseModel() {

    @SerializedName("product_total")
    @Expose
    var productTotal: Int? = null
    @SerializedName("products")
    @Expose
    var products: ArrayList<Product>? = null

}
