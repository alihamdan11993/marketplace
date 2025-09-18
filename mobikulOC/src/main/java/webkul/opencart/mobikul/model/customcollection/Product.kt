package webkul.opencart.mobikul.model.customcollection

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Product {

    @SerializedName("product_id")
    @Expose
    var productId: String? = null
    @SerializedName("is_ar")
    @Expose
    var isAr: Boolean? = null
    @SerializedName("thumb")
    @Expose
    var thumb: String? = null
    @SerializedName("dominant_color")
    @Expose
    var dominantColor: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("description")
    @Expose
    var description: String? = null
    @SerializedName("price")
    @Expose
    var price: String? = null
    @SerializedName("special")
    @Expose
    var special: Int? = null
    @SerializedName("formatted_special")
    @Expose
    var formattedSpecial: String? = null
    @SerializedName("tax")
    @Expose
    var tax: String? = null
    @SerializedName("minimum")
    @Expose
    var minimum: String? = null
    @SerializedName("rating")
    @Expose
    var rating: Int? = null
    @SerializedName("hasOption")
    @Expose
    var hasOption: Boolean? = null
    @SerializedName("stock")
    @Expose
    var stock: String? = null
    @SerializedName("wishlist_status")
    @Expose
    var wishlistStatus: Boolean? = null

}