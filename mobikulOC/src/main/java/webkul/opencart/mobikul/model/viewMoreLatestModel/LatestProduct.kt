package webkul.opencart.mobikul.model.viewMoreLatestModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class LatestProduct {

    @SerializedName("dominant_color")
    @Expose
    var dominant_color: String? = null

    @SerializedName("product_id")
    @Expose
    var productId: String? = null
    @SerializedName("thumb")
    @Expose
    var thumb: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("price")
    @Expose
    var price: String? = null
    @SerializedName("quantity")
    @Expose
    var quantity: String? = null
    @SerializedName("special")
    @Expose
    var special: Double? = null
    @SerializedName("formatted_special")
    @Expose
    var formattedSpecial: String? = null
    @SerializedName("tax")
    @Expose
    var tax: String? = null
    @SerializedName("rating")
    @Expose
    var rating: Int = 0
    @SerializedName("reviews")
    @Expose
    var reviews: String? = null
    @SerializedName("hasOption")
    @Expose
    var isHasOption: Boolean = false

    @SerializedName("is_ar")
    @Expose
    var isAR: Boolean?=null
    @SerializedName("wishlist_status")
    @Expose
    var isWishlistStatus: Boolean = false

    fun getSpecial(): Int? {
        return special?.toInt()
    }

    fun setSpecial(special: Int) {
        this.special = special.toDouble()
    }
}
