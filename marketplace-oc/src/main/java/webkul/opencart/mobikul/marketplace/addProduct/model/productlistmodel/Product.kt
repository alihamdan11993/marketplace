package webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Product {

    @SerializedName("product_id")
    @Expose
    var productId: Int? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("description")
    @Expose
    var description: String? = null
    @SerializedName("meta_title")
    @Expose
    var metaTitle: String? = null
    @SerializedName("meta_description")
    @Expose
    var metaDescription: String? = null
    @SerializedName("meta_keyword")
    @Expose
    var metaKeyword: String? = null
    @SerializedName("tag")
    @Expose
    var tag: String? = null
    @SerializedName("model")
    @Expose
    var model: String? = null
    @SerializedName("sku")
    @Expose
    var sku: String? = null
    @SerializedName("upc")
    @Expose
    var upc: String? = null
    @SerializedName("ean")
    @Expose
    var ean: String? = null
    @SerializedName("jan")
    @Expose
    var jan: String? = null
    @SerializedName("isbn")
    @Expose
    var isbn: String? = null
    @SerializedName("mpn")
    @Expose
    var mpn: String? = null
    @SerializedName("location")
    @Expose
    var location: String? = null
    @SerializedName("quantity")
    @Expose
    var quantity: String? = null
    @SerializedName("stock_status")
    @Expose
    var stockStatus: String? = null

    @SerializedName("status")
    @Expose
    var status: String? = null
    @SerializedName("image")
    @Expose
    var image: String? = null
    @SerializedName("manufacturer_id")
    @Expose
    var manufacturerId: Any? = null
    @SerializedName("manufacturer")
    @Expose
    var manufacturer: Any? = null
    @SerializedName("price")
    @Expose
    var price: String? = null
    @SerializedName("special")
    @Expose
    var special: String? = null
    @SerializedName("reward")
    @Expose
    var reward: Any? = null
    @SerializedName("points")
    @Expose
    var points: String? = null
    @SerializedName("tax_class_id")
    @Expose
    var taxClassId: String? = null
    @SerializedName("date_available")
    @Expose
    var dateAvailable: String? = null
    @SerializedName("weight")
    @Expose
    var weight: String? = null
    @SerializedName("weight_class_id")
    @Expose
    var weightClassId: String? = null
    @SerializedName("length")
    @Expose
    var length: String? = null
    @SerializedName("width")
    @Expose
    var width: String? = null
    @SerializedName("height")
    @Expose
    var height: String? = null
    @SerializedName("length_class_id")
    @Expose
    var lengthClassId: String? = null
    @SerializedName("subtract")
    @Expose
    var subtract: String? = null
    @SerializedName("rating")
    @Expose
    var rating: Int? = null
    @SerializedName("reviews")
    @Expose
    var reviews: Int? = null
    @SerializedName("minimum")
    @Expose
    var minimum: String? = null
    @SerializedName("sort_order")
    @Expose
    var sortOrder: String? = null
    @SerializedName("date_added")
    @Expose
    var dateAdded: String? = null
    @SerializedName("date_modified")
    @Expose
    var dateModified: String? = null
    @SerializedName("viewed")
    @Expose
    var viewed: String? = null
    @SerializedName("shipping")
    @Expose
    var shipping: String? = null
    @SerializedName("stock_status_id")
    @Expose
    var stockStatusId: String? = null
    @SerializedName("expiry_date")
    @Expose
    var expiryDate: String? = null
    @SerializedName("relist_duration")
    @Expose
    var relistDuration: String? = null
    @SerializedName("auto_relist")
    @Expose
    var autoRelist: String? = null
    @SerializedName("current_status")
    @Expose
    var currentStatus: String? = null
    @SerializedName("thumb")
    @Expose
    var thumb: String? = null
    @SerializedName("sold")
    @Expose
    var sold: Int? = null
    var soldQty: String? = ""
        get() = sold.toString()
    @SerializedName("soldlink")
    @Expose
    var soldlink: String? = null
    @SerializedName("totalearn")
    @Expose
    var totalearn: String? = null
    @SerializedName("action")
    @Expose
    var action: List<Action>? = null

}