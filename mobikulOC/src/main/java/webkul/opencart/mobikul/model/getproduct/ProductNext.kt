package webkul.opencart.mobikul.model.getproduct


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class ProductNext  {

    @SerializedName("product_id")
    @Expose
    var productId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null

}