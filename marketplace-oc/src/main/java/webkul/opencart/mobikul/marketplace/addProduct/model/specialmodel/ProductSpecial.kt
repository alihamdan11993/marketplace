package webkul.opencart.mobikul.marketplace.addProduct.model.specialmodel


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class ProductSpecial {
    @SerializedName("product_special_id")
    @Expose
    var productSpecialId: String? = null

    @SerializedName("product_id")
    @Expose
    var productId: String? = null

    @SerializedName("customer_group_id")
    @Expose
    var customerGroupId: String? = null

    @SerializedName("priority")
    @Expose
    var priority: String? = null

    @SerializedName("price")
    @Expose
    var price: String? = null

    @SerializedName("date_start")
    @Expose
    var dateStart: String? = null

    @SerializedName("date_end")
    @Expose
    var dateEnd: String? = null

}
