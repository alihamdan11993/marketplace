package webkul.opencart.mobikul.marketplace.model.sellerProductModel

/**
 * Webkul Software. *
 *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel

class SellerLatestProductModel : BaseModel() {
    @SerializedName("sorts")
    @Expose
    var sorts: ArrayList<Sort>? = null
    @SerializedName("product_total")
    @Expose
    var productTotal: Int? = null
    @SerializedName("products")
    @Expose
    var products: ArrayList<Product>? = null
    @SerializedName("categories")
    @Expose
    var categories: ArrayList<Category>? = null

}