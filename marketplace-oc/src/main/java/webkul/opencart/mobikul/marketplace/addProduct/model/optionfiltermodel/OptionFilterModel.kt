package webkul.opencart.mobikul.marketplace.addProduct.model.optionfiltermodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel

class OptionFilterModel : BaseModel() {
    @SerializedName("result")
    @Expose
    val list: List<OptionFilter>? = null

}
