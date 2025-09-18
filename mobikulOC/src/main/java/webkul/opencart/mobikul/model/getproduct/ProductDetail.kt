package webkul.opencart.mobikul.model.getproduct

import android.content.Context
import android.text.Html

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.R

import webkul.opencart.mobikul.model.basemodel.BaseModel

class ProductDetail : BaseModel(){

    @SerializedName("time_slots")
    @Expose
    var time_slots:TimeSlot?=null

    @SerializedName("ar_url")
    @Expose
    var arUrl:String?=null
    @SerializedName("is_ar")
    var isAr:Boolean?=null
    @SerializedName("langArray")
    @Expose
    var langArray: LangArray? = null
    @SerializedName("tab_review")
    @Expose
    var tabReview: String? = null
    @SerializedName("product_id")
    @Expose
    var productId: Int? = null
    @SerializedName("name")
    @Expose
    private var name: String? = null
    @SerializedName("manufacturer")
    @Expose
    var manufacturer: String? = null
    @SerializedName("manufacturer_id")
    @Expose
    var manufacturerId: String? = null
    @SerializedName("model")
    @Expose
    var model: String? = null
    @SerializedName("reward")
    @Expose
    var reward: String? = null
    @SerializedName("points")
    @Expose
    var points: String? = null
    @SerializedName("stock")
    @Expose
    var stock: String? = null
    @SerializedName("popup")
    @Expose
    var popup: String? = null
    @SerializedName("thumb")
    @Expose
    var thumb: String? = null
    @SerializedName("wishlist_status")
    @Expose
    var wishlistStatus: Boolean? = null
    @SerializedName("images")
    @Expose
    var images: List<Image>? = null
    @SerializedName("price")
    @Expose
    var price: String? = null
    @SerializedName("special")
    @Expose
    var special: String? = null
    @SerializedName("formatted_special")
    @Expose
    var formattedSpecial: String? = null
    @SerializedName("tax")
    @Expose
    var tax: String? = null
    @SerializedName("discounts")
    @Expose
    var discounts: List<Discount>? = null
    @SerializedName("options")
    @Expose
    var options: List<Option>? = null
    @SerializedName("quantity")
    @Expose
    var quantity: String? = null
    @SerializedName("minimum")
    @Expose
    var minimum: String? = "1"
    @SerializedName("review_status")
    @Expose
    var reviewStatus: String? = null
    @SerializedName("review_guest")
    @Expose
    var reviewGuest: Boolean? = null
    @SerializedName("customer_name")
    @Expose
    var customerName: String? = null
    @SerializedName("reviews")
    @Expose
    var reviews: String? = null
    @SerializedName("rating")
    @Expose
    var rating: Int = 0
    @SerializedName("description")
    @Expose
    var description: String? = null
    @SerializedName("attribute_groups")
    @Expose
    var attributeGroups: List<AttributeGroup>? = null
    @SerializedName("relatedProducts")
    @Expose
    var relatedProducts: List<RelatedProduct>? = null
    @SerializedName("tags")
    @Expose
    var tags: List<Any>? = null
    @SerializedName("href")
    @Expose
    var href: String? = null
    @SerializedName("text_payment_recurring")
    @Expose
    var textPaymentRecurring: String? = null
    @SerializedName("text_minimum")
    @Expose
    var text_minimum: String? = ""
    @SerializedName("recurrings")
    @Expose
    var recurrings: List<Any>? = null
    @SerializedName("reviewData")
    @Expose
    var reviewData: ReviewData? = null
    @SerializedName("productPrev")
    @Expose
    var productPrev: List<ProductPrev>? = null
    @SerializedName("productNext")
    @Expose
    var productNext: List<ProductNext>? = null

    @SerializedName("gdpr_status")
    @Expose
    var gdprStatus: Int? = 101

    @SerializedName("gdpr_content")
    @Expose
    var gdprContent: String? = null

    fun getName(): String {
        return Html.fromHtml(name).toString()
    }

    fun setName(name: String) {
        this.name = name
    }

    fun showReview(context:Context): String {
        if (reviewData != null) {
            if (reviewData!!.reviews != null) {
                return "(${reviewData!!.reviews!!.size}) "+context.getString(R.string.title_activity_review)+" |"
            }
        } else {
            return ""
        }
        return ""
    }

    @SerializedName("dominant_color")
    @Expose
    var dominantColor: String? = null

    @SerializedName("seller_id")
    @Expose
    var sellerId: String? = null

    @SerializedName("seller_name")
    @Expose
    var sellerName: String? = null

    fun getFirstImage() : String {
        return if (images?.size?:0 > 0) images!!.get(0)?.thumb?.toString()?:"" else ""
    }
}