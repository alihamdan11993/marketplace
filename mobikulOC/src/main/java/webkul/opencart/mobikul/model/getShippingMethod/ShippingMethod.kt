package webkul.opencart.mobikul.Model.GetShippingMethod

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class ShippingMethod {

    @SerializedName("title")
    @Expose
    var title: String? = null
    @SerializedName("code")
    @Expose
    var code: String? = null

    @SerializedName("cost")
    @Expose
    var cost: String? = null

    @SerializedName("tax_class_id")
    @Expose
    var tax_class_id: String? = null


    @SerializedName("text")
    @Expose
    var text: String? = null

    @SerializedName("quote")
    @Expose
    var quote: ArrayList<Quote>? = null
    @SerializedName("sort_order")
    @Expose
    var sortOrder: Any? = null

}