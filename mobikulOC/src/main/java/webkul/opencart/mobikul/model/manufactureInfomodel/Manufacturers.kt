package webkul.opencart.mobikul.model.manufactureInfomodel


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Manufacturers {

    @SerializedName("heading_title")
    @Expose
    var headingTitle: String? = null
    @SerializedName("text_empty")
    @Expose
    var textEmpty: String? = null
    @SerializedName("text_quantity")
    @Expose
    var textQuantity: String? = null
    @SerializedName("text_manufacturer")
    @Expose
    var textManufacturer: String? = null
    @SerializedName("text_model")
    @Expose
    var textModel: String? = null
    @SerializedName("text_price")
    @Expose
    var textPrice: String? = null
    @SerializedName("text_tax")
    @Expose
    var textTax: String? = null
    @SerializedName("text_points")
    @Expose
    var textPoints: String? = null
    @SerializedName("text_compare")
    @Expose
    var textCompare: String? = null
    @SerializedName("text_sort")
    @Expose
    var textSort: String? = null
    @SerializedName("text_limit")
    @Expose
    var textLimit: String? = null
    @SerializedName("button_cart")
    @Expose
    var buttonCart: String? = null
    @SerializedName("button_wishlist")
    @Expose
    var buttonWishlist: String? = null
    @SerializedName("button_compare")
    @Expose
    var buttonCompare: String? = null
    @SerializedName("button_continue")
    @Expose
    var buttonContinue: String? = null
    @SerializedName("button_list")
    @Expose
    var buttonList: String? = null
    @SerializedName("button_grid")
    @Expose
    var buttonGrid: String? = null
    @SerializedName("products")
    @Expose
    var products: List<Product>? = null
    @SerializedName("sorts")
    @Expose
    var sorts: List<Sort>? = null
    @SerializedName("product_total")
    @Expose
    var productTotal: String? = null
    @SerializedName("limits")
    @Expose
    var limits: List<Limit>? = null
    @SerializedName("results")
    @Expose
    var results: String? = null
    @SerializedName("sort")
    @Expose
    var sort: String? = null
    @SerializedName("order")
    @Expose
    var order: String? = null
    @SerializedName("limit")
    @Expose
    var limit: String? = null

    /**
     * No args constructor for use in serialization
     *
     */
    constructor() {}

    /**
     *
     * @param sort
     * @param productTotal
     * @param textPoints
     * @param textQuantity
     * @param results
     * @param order
     * @param buttonCompare
     * @param buttonGrid
     * @param products
     * @param buttonList
     * @param buttonWishlist
     * @param limit
     * @param limits
     * @param textManufacturer
     * @param textModel
     * @param textTax
     * @param textSort
     * @param textEmpty
     * @param buttonCart
     * @param textPrice
     * @param headingTitle
     * @param textCompare
     * @param buttonContinue
     * @param textLimit
     * @param sorts
     */
    constructor(headingTitle: String, textEmpty: String, textQuantity: String, textManufacturer: String, textModel: String, textPrice: String, textTax: String, textPoints: String, textCompare: String, textSort: String, textLimit: String, buttonCart: String, buttonWishlist: String, buttonCompare: String, buttonContinue: String, buttonList: String, buttonGrid: String, products: List<Product>, sorts: List<Sort>, productTotal: String, limits: List<Limit>, results: String, sort: String, order: String, limit: String) : super() {
        this.headingTitle = headingTitle
        this.textEmpty = textEmpty
        this.textQuantity = textQuantity
        this.textManufacturer = textManufacturer
        this.textModel = textModel
        this.textPrice = textPrice
        this.textTax = textTax
        this.textPoints = textPoints
        this.textCompare = textCompare
        this.textSort = textSort
        this.textLimit = textLimit
        this.buttonCart = buttonCart
        this.buttonWishlist = buttonWishlist
        this.buttonCompare = buttonCompare
        this.buttonContinue = buttonContinue
        this.buttonList = buttonList
        this.buttonGrid = buttonGrid
        this.products = products
        this.sorts = sorts
        this.productTotal = productTotal
        this.limits = limits
        this.results = results
        this.sort = sort
        this.order = order
        this.limit = limit
    }


}