package webkul.opencart.mobikul.model.gethomepage

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Modules {

    @SerializedName("products")
    @Expose
    var productList: ArrayList<Featured>? = null

    @SerializedName("name")
    @Expose
    var name: String? = null

    @SerializedName("id")
    @Expose
    var id: String? = null

}