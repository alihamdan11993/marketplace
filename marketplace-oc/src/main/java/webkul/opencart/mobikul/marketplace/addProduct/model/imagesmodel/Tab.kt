package webkul.opencart.mobikul.marketplace.addProduct.model.imagesmodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Tab {

    @SerializedName("images")
    @Expose
    var images: Images? = null
}