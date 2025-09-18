package webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class OptionData {
    @SerializedName("product_option_id")
    @Expose
    var productOptionId: String? = null
    @SerializedName("option_id")
    @Expose
    var optionId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("type")
    @Expose
    var type: String? = null
    @SerializedName("value")
    @Expose
    var value: String? = null
    @SerializedName("required")
    @Expose
    var required: String? = null
    @SerializedName("product_option_value")
    @Expose
    var productOptionValue: List<Any>? = null
}