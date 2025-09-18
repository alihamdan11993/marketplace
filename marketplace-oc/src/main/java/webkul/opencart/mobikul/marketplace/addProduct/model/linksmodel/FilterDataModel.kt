package webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel

class FilterDataModel:BaseModel() {
    @SerializedName("result")
    @Expose
    var result: List<FilterData>? = null
}
