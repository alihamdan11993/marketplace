package webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Action {

    @SerializedName("text")
    @Expose
    var text: String? = null
    @SerializedName("href")
    @Expose
    var href: String? = null

}