package webkul.opencart.mobikul.marketplace.addProduct.model.manufacturefiltermodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel

class ManufactureModel : BaseModel() {

    @SerializedName("result")
    @Expose
    var result:ArrayList<Manufacture>? = null

}