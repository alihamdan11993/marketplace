package webkul.opencart.mobikul.marketplace.addProduct.model.attributemodel


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class AttributeDescription {

    @SerializedName("language_id")
    @Expose
    var languageId: String? = null

    @SerializedName("name")
    @Expose
    var name: String? = null

    @SerializedName("text")
    @Expose
    var text: String? = null

}
