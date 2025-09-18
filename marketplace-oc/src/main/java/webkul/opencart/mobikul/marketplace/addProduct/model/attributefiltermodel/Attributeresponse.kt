package webkul.opencart.mobikul.marketplace.addProduct.model.attributefiltermodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel

class Attributeresponse : BaseModel() {

@SerializedName("result")
@Expose
var result: List<AttributeFilter>? = null

}