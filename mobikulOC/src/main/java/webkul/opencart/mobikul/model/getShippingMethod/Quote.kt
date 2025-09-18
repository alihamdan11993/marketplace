package webkul.opencart.mobikul.Model.GetShippingMethod

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Quote {

    @SerializedName("code")
    @Expose
    var code: String? = null
    @SerializedName("title")
    @Expose
    var title: String? = null
    @SerializedName("cost")
    @Expose
    var cost: Int? = null
    @SerializedName("tax_class_id")
    @Expose
    var taxClassId: String? = null
    @SerializedName("text")
    @Expose
    var text: String? = null

}
