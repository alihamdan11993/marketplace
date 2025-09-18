package webkul.opencart.mobikul.model.productsearch

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

import webkul.opencart.mobikul.model.basemodel.BaseModel

class ProductSearch : BaseModel {

    @SerializedName("heading_title")
    @Expose
    var headingTitle: String? = null
    @SerializedName("text_empty")
    @Expose
    var textEmpty: String? = null
    @SerializedName("text_search")
    @Expose
    var textSearch: String? = null
    @SerializedName("text_keyword")
    @Expose
    var textKeyword: String? = null
    @SerializedName("text_category")
    @Expose
    var textCategory: String? = null
    @SerializedName("text_sub_category")
    @Expose
    var textSubCategory: String? = null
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
    @SerializedName("entry_search")
    @Expose
    var entrySearch: String? = null
    @SerializedName("entry_description")
    @Expose
    var entryDescription: String? = null
    @SerializedName("button_search")
    @Expose
    var buttonSearch: String? = null
    @SerializedName("button_cart")
    @Expose
    var buttonCart: String? = null
    @SerializedName("button_wishlist")
    @Expose
    var buttonWishlist: String? = null
    @SerializedName("button_compare")
    @Expose
    var buttonCompare: String? = null
    @SerializedName("button_list")
    @Expose
    var buttonList: String? = null
    @SerializedName("button_grid")
    @Expose
    var buttonGrid: String? = null
    @SerializedName("mCategories")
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
    @SerializedName("limits")
    @Expose
    var limits: List<Limit>? = null

    /**
     * No args constructor for use in serialization
     *
     */
    constructor() {}

    /**
     *
     * @param productTotal
     * @param textSubCategory
     * @param textPoints
     * @param textQuantity
     * @param textSearch
     * @param entrySearch
     * @param buttonCompare
     * @param buttonGrid
     * @param products
     * @param buttonList
     * @param buttonWishlist
     * @param limits
     * @param buttonSearch
     * @param textManufacturer
     * @param textModel
     * @param textCategory
     * @param textTax
     * @param textSort
     * @param textEmpty
     * @param buttonCart
     * @param textPrice
     * @param headingTitle
     * @param textCompare
     * @param textLimit
     * @param entryDescription
     * @param categories
     * @param sorts
     * @param textKeyword
     */
    constructor(headingTitle: String, textEmpty: String, textSearch: String, textKeyword: String, textCategory: String, textSubCategory: String, textQuantity: String, textManufacturer: String, textModel: String, textPrice: String, textTax: String, textPoints: String, textCompare: String, textSort: String, textLimit: String, entrySearch: String, entryDescription: String, buttonSearch: String, buttonCart: String, buttonWishlist: String, buttonCompare: String, buttonList: String, buttonGrid: String, categories: List<Category>, products: List<Product>, productTotal: String, sorts: List<Sort>, limits: List<Limit>) : super() {
        this.headingTitle = headingTitle
        this.textEmpty = textEmpty
        this.textSearch = textSearch
        this.textKeyword = textKeyword
        this.textCategory = textCategory
        this.textSubCategory = textSubCategory
        this.textQuantity = textQuantity
        this.textManufacturer = textManufacturer
        this.textModel = textModel
        this.textPrice = textPrice
        this.textTax = textTax
        this.textPoints = textPoints
        this.textCompare = textCompare
        this.textSort = textSort
        this.textLimit = textLimit
        this.entrySearch = entrySearch
        this.entryDescription = entryDescription
        this.buttonSearch = buttonSearch
        this.buttonCart = buttonCart
        this.buttonWishlist = buttonWishlist
        this.buttonCompare = buttonCompare
        this.buttonList = buttonList
        this.buttonGrid = buttonGrid
        this.categories = categories
        this.products = products
        this.productTotal = productTotal
        this.sorts = sorts
        this.limits = limits
    }

}