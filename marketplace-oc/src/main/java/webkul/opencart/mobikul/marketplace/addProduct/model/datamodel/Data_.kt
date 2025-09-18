package webkul.opencart.mobikul.marketplace.addProduct.model.datamodel

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.marketplace.BR


/**
 * Webkul Software. *
 *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class Data_ : BaseObservable() {

    @SerializedName("tax_classes")
    @Expose
    var taxClasses: List<TaxClass>? = null
    @SerializedName("stock_statuses")
    @Expose
    var stockStatuses: List<StockStatus>? = null
    @SerializedName("weight_classes")
    @Expose
    var weightClasses: List<WeightClass>? = null
    @SerializedName("length_classes")
    @Expose
    var lengthClasses: List<LengthClass>? = null

    @get:Bindable("model")
    @SerializedName("model")
    @Expose
    var model: String? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.model)
        }
        get() = field

    var is_sku = false
    @get:Bindable("sku")
    @SerializedName("sku")
    @Expose
    var sku: Any? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.sku)
        }
        get() = field

    var is_upc = false
    @get:Bindable("upc")
    @SerializedName("upc")
    @Expose
    var upc: Any? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.upc)
        }
        get() = field

    var is_ean = false
    @get:Bindable("ean")
    @SerializedName("ean")
    @Expose
    var ean: Any? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.ean)
        }
        get() = field

    var is_jan = false
    @get:Bindable("jan")
    @SerializedName("jan")
    @Expose
    var jan: Any? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.jan)
        }
        get() = field

    var is_isbn = false
    @get:Bindable("isbn")
    @SerializedName("isbn")
    @Expose
    var isbn: Any? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.isbn)
        }
        get() = field

    var is_mpn = false
    @get:Bindable("mpn")
    @SerializedName("mpn")
    @Expose
    var mpn: Any? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.mpn)
        }
        get() = field

    var is_location = false
    @get:Bindable("location")
    @SerializedName("location")
    @Expose
    var location: Any? = null
        set(value) {
            field = value
        }
        get() = field


    var is_quantity = false
    @get:Bindable("quantity")
    @SerializedName("quantity")
    @Expose
    var quantity: Any? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.quantity)
        }
        get() = field

    @get:Bindable("quantityString")
    var quantityString: String = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.quantityString)
        }
        get() = field

    var is_stock_status_id = false
    @SerializedName("stock_status_id")
    @Expose
    var stockStatusId: Any? = null

    var is_image = false
    @SerializedName("image")
    @Expose
    var image: String? = null
    @SerializedName("thumb_img")
    @Expose
    var thumbImg: String? = null
    @SerializedName("thumb")
    @Expose
    var thumb: String? = null

    var is_manufacturer_id = false
    @SerializedName("manufacturer_id")
    @Expose
    var manufacturerId: Any? = null

    var is_shipping = false
    @SerializedName("shipping")
    @Expose
    var shipping: Any? = null

    var is_price = false
    @get:Bindable("price")
    @SerializedName("price")
    @Expose
    var price: String? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.price)
        }
        get() = field

    var is_points = false
    @SerializedName("points")
    @Expose
    var points: Any? = null

    var is_tax_class_id = false
    @SerializedName("tax_class_id")
    @Expose
    var taxClassId: Any? = null

    @SerializedName("status")
    @Expose
    var status: Int? = null

    var is_date_available = false
    @get:Bindable("dateAvailable")
    @SerializedName("date_available")
    @Expose
    var dateAvailable: Any? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.dateAvailable)
        }
        get() = field

    var is_weight = false
    @get:Bindable("weight")
    @SerializedName("weight")
    @Expose
    var weight: Any? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.weight)
        }
        get() = field

    var is_weight_class_id = false
    @SerializedName("weight_class_id")
    @Expose
    var weightClassId: Any? = null

    var is_length = false
    @get:Bindable("length")
    @SerializedName("length")
    @Expose
    var length: Any? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.length)
        }
        get() = field

    var is_width = false
    @get:Bindable("width")
    @SerializedName("width")
    @Expose
    var width: Any? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.width)
        }
        get() = field

    var is_height = false
    @get:Bindable("height")
    @SerializedName("height")
    @Expose
    var height: Any? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.height)
        }
        get() = field

    var is_length_class_id = false
    @SerializedName("lengthClassId")
    @Expose
    var lengthClassId: Any? = null

    @SerializedName("is_subtract")
    @Expose
    var is_subtract = false
    @SerializedName("subtract")
    @Expose
    var subtract: String? = null

    var is_minimum = false
    @get:Bindable("minimum")
    @SerializedName("minimum")
    @Expose
    var minimum: Any? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.minimum)
        }
        get() = field

    var is_sort_order = false
    @get:Bindable("sortOrder")
    @SerializedName("sort_order")
    @Expose
    var sortOrder: Any? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.sortOrder)
        }
        get() = field

    @get:Bindable("keyword")
    @SerializedName("keyword")
    @Expose
    var keyword: Any? = null
        set(value) {
            field = value
        }
        get() = field

    //    @SerializedName("product_store")
//    @Expose
//    var productStore: List<Int>? = null
    @SerializedName("expiry_date")
    @Expose
    var expiryDate: String? = null
    @SerializedName("relist_duration")
    @Expose
    var relistDuration: String? = null
    @SerializedName("auto_relist")
    @Expose
    var autoRelist: String? = null

    var imageFileCode: String? = ""
    var taxSpinnerClassId: String? = ""
    var subtractSpinnerClassId: String? = "1"
    var subtractStockSpinnerClassId: String? = ""
    var stockSpinnerClassId: String? = ""
    var shippingRequired: String? = ""
    var lengthSpinnerClassId: String? = ""
    var weightSpinnerClassId: String? = ""
}
