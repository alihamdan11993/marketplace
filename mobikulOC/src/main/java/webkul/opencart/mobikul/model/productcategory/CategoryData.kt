package webkul.opencart.mobikul.model.productcategory


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class CategoryData {

    @SerializedName("thumb")
    @Expose
    var thumb: String? = null
    @SerializedName("description")
    @Expose
    var description: String? = null
    @SerializedName("categories")
    @Expose
    var categories: List<Category>? = null
    @SerializedName("products")
    @Expose
    var products: List<Product>? = null
    @SerializedName("product_total")
    @Expose
    var productTotal: String? = null
    @SerializedName("sorts")
    @Expose
    var sorts: List<Sort>? = null

    /**
     * No args constructor for use in serialization
     */
    constructor() {}

    /**
     * @param description
     * @param productTotal
     * @param categories
     * @param sorts
     * @param products
     * @param thumb
     */
    constructor(thumb: String, description: String, categories: List<Category>, products: List<Product>, productTotal: String, sorts: List<Sort>) : super() {
        this.thumb = thumb
        this.description = description
        this.categories = categories
        this.products = products
        this.productTotal = productTotal
        this.sorts = sorts
    }

}