package webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel

class ProductList : BaseModel() {

    @SerializedName("total")
    @Expose
    var total: Int? = null
    @SerializedName("products")
    @Expose
    var products: List<Product>? = null

}
