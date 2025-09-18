package webkul.opencart.mobikul.model.getproduct


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Discount  {

    @SerializedName("quantity")
    @Expose
    var quantity: String? = null
    @SerializedName("price")
    @Expose
    var price: String? = null
}