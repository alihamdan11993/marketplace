package webkul.opencart.mobikul.marketplace.addProduct.model.attributefiltermodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel


class AttributeFilter : BaseModel() {

    @SerializedName("attribute_id")
    @Expose
    var attributeId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("attribute_group")
    @Expose
    var attributeGroup: String? = null

}