package webkul.opencart.mobikul.model.getproduct

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName


class ProductOptionValue  {

    @SerializedName("product_option_value_id")
    @Expose
    var productOptionValueId: String? = null
    @SerializedName("option_value_id")
    @Expose
    var optionValueId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("image")
    @Expose
    var image: String? = null
    @SerializedName("price")
    @Expose
    var price: String? = null
    @SerializedName("price_prefix")
    @Expose
    var pricePrefix: String? = null

}