package webkul.opencart.mobikul.marketplace.addProduct.model.attributemodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class ProductAttribute {
    @SerializedName("attribute_id")
    @Expose
    var attributeId: String? = null
    @SerializedName("name")
    @Expose
    var attributeName: String? = null
    @SerializedName("product_attribute_description")
    @Expose
    var attributeDescription: List<AttributeDescription>? = null

}
