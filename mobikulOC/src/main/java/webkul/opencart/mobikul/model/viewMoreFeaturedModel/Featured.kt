package webkul.opencart.mobikul.model.viewMoreFeaturedModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Featured {
    @SerializedName("product_id")
    @Expose
    var productId: String? = null
    @SerializedName("thumb")
    @Expose
    var thumb: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("description")
    @Expose
    var description: String? = null
    @SerializedName("price")
    @Expose
    var price: String? = null
    @SerializedName("quantity")
    @Expose
    var quantity: String? = null
    @SerializedName("special")
    @Expose
    var isSpecial: Boolean = false
    @SerializedName("tax")
    @Expose
    var tax: String? = null
    @SerializedName("rating")
    @Expose
    var rating: Int = 0
    @SerializedName("hasOption")
    @Expose
    var isHasOption: Boolean = false
    @SerializedName("wishlist_status")
    @Expose
    var isWishlistStatus: Boolean = false
}
