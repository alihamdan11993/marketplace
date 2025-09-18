package webkul.opencart.mobikul.model.getproduct

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Attribute {

    @SerializedName("attribute_id")
    @Expose
    var attributeId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("text")
    @Expose
    var text: String? = null
}
