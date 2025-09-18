package webkul.opencart.mobikul.model.getproduct


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class AttributeGroup  {

    @SerializedName("attribute_group_id")
    @Expose
    var attributeGroupId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("attribute")
    @Expose
    var attribute: List<Attribute>? = null

}