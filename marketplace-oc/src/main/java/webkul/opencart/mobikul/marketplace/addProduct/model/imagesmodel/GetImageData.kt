package webkul.opencart.mobikul.marketplace.addProduct.model.imagesmodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel

class GetImageData : BaseModel() {
    @SerializedName("tab_name")
    @Expose
    var tabName: String? = null
    @SerializedName("tab")
    @Expose
    var tab: Tab? = null
}