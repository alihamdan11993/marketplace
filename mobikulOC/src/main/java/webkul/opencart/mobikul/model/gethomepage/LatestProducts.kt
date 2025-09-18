package webkul.opencart.mobikul.model.gethomepage

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class LatestProducts {

    @SerializedName("products")
    @Expose
    var products: List<Product>? = null

}