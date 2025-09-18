package webkul.opencart.mobikul.marketplace.addProduct.model.imagesmodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Images {
    @SerializedName("thumb")
    @Expose
    var thumb: String? = null
    @SerializedName("product_images")
    @Expose
    var product_images: List<ProductImage>? = null
    @SerializedName("no_image")
    @Expose
    var noImage: String? = null

}