package webkul.opencart.mobikul.model.productcategory


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Product {

    @SerializedName("product_id")
    @Expose
    var productId: String? = null
    @SerializedName("thumb")
    @Expose
    var thumb: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("description")
    @Expose
    var description: String? = null
    @SerializedName("price")
    @Expose
    var price: String? = null
    @SerializedName("special")
    @Expose
    var special: String? = null
    @SerializedName("tax")
    @Expose
    var tax: String? = null
    @SerializedName("minimum")
    @Expose
    var minimum: String? = null
    @SerializedName("rating")
    @Expose
    var rating: Int? = null
    @SerializedName("path")
    @Expose
    var path: String? = null

    @SerializedName("dominant_color")
    @Expose
    var dominantColor: String? = null

    @SerializedName("hasOption")
    @Expose
    var hasOption: Boolean? = null
    @SerializedName("formatted_special")
    @Expose
    var formattedSpecial: String?=null
    @SerializedName("wishlist_status")
    @Expose
    var wishlist_status: Boolean? = null

    @SerializedName("is_ar")
    @Expose
    var ar: Boolean? = null

    /**
     * No args constructor for use in serialization
     *
     *
     */

    constructor() {}

    /**
     * @param hasOption
     * @param price
     * @param tax
     * @param minimum
     * @param description
     * @param name
     * @param path
     * @param special
     * @param rating
     * @param thumb
     * @param productId
     */
    constructor(productId: String, thumb: String, name: String, description: String, price: String, special: String, tax: String, minimum: String, rating: Int?, path: String, hasOption: Boolean?, wishlist_status: Boolean?) : super() {
        this.productId = productId
        this.thumb = thumb
        this.name = name
        this.description = description
        this.price = price
        this.special = special
        this.tax = tax
        this.minimum = minimum
        this.rating = rating
        this.path = path
        this.hasOption = hasOption
        this.wishlist_status = wishlist_status
    }


}
