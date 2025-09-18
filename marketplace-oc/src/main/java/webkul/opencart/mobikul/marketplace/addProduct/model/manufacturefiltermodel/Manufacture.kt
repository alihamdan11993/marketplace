package webkul.opencart.mobikul.marketplace.addProduct.model.manufacturefiltermodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Manufacture {
    @SerializedName("manufacturer_id")
    @Expose
    var manufactureId: String? = null


    @SerializedName("name")
    @Expose
    var name: String? = null

}
