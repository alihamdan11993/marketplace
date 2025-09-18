package webkul.opencart.mobikul.marketplace.addProduct.model.imagesmodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class ProductImage {

    @SerializedName("image")
    @Expose
    var image: String? = null
    @SerializedName("thumg_img")
    @Expose
    var thumgImg: String? = null
    @SerializedName("thumb")
    @Expose
    var thumb: String? = null
    @SerializedName("sort_order")
    @Expose
    var sortOrder: String? = null

}