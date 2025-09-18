package webkul.opencart.mobikul.model.getwishlist



import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

import webkul.opencart.mobikul.model.basemodel.BaseModel

class GetWishlist : BaseModel() {

    @SerializedName("wishlistData")
    @Expose
    var wishlistData: List<WishlistDatum>? = null
        get() = if (field == null) {
            null
        } else {
            field

        }
}
