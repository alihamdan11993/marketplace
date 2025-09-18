package webkul.opencart.mobikul.model.gethomepage

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

import webkul.opencart.mobikul.model.basemodel.BaseModel

class HomeDataModel : BaseModel() {

    @SerializedName("marketplace_status")
    @Expose
    val marketplace_status: Boolean? = null
    @SerializedName("hyperlocal_status")
    @Expose
    val hyperlocal_status: Boolean? = null

    @SerializedName("banners")
    @Expose
    val banners: java.util.ArrayList<Banner>? = null
    @SerializedName("best_product")
    @Expose
    val best_product: java.util.ArrayList<Featured> ?= null
    @SerializedName("carousel")
    @Expose
    val carousel: java.util.ArrayList<Carousel>?= null
    @SerializedName("latest_product")
    @Expose
    val latest_product: java.util.ArrayList<Featured>?= null
    @SerializedName("popular_product")
    @Expose
    val popular_product: java.util.ArrayList<Featured>?= null
    @SerializedName("featured_product")
    @Expose
    val featured_product: java.util.ArrayList<Featured>?= null
    @SerializedName("categories")
    @Expose
    val categories: List<Category>? = null
    @SerializedName("home_sequence")
    @Expose
    val home_sequence: List<String> = ArrayList<String>()

    @SerializedName("partner")
    @Expose
    var partner: Int = 0
    @SerializedName("partner_approve_required")
    @Expose
    var partnerApproveRequired: Boolean? = null
    @SerializedName("gdpr_status")
    @Expose
    var gdprStatus: Int = 0
    @SerializedName("gdpr_notification_status")
    @Expose
    var gdprNotificationStatus: Int = 0
    @SerializedName("gdpr_notification_description")
    @Expose
    var gdprDescription: String? = ""
    @SerializedName("guest_status")
    @Expose
    var isGuestStatus: Boolean = false
    /*@SerializedName("banners")
    @Expose
    var banners: ArrayList<Banner>? = null*/
    @SerializedName("modules")
    @Expose
    var modules: ArrayList<Modules>? = null
    /*@SerializedName("categories")
    @Expose
    var categories: List<Category>? = null*/
    @SerializedName("languages")
    @Expose
    var languages: Languages? = null
    @SerializedName("currencies")
    @Expose
    var currencies: Currencies? = null
    @SerializedName("cart")
    @Expose
    var cart: Int? = 0
    @SerializedName("language")
    @Expose
    var language: String? = null
    @SerializedName("banner_status")
    @Expose
    var bannerStatus: String? = null
    @SerializedName("notification_status")
    @Expose
    var notificationStatus: String? = null
    @SerializedName("carousel_status")
    @Expose
    var carouselStatus: String? = null/*
    @SerializedName("carousel")
    @Expose
    var carousalList: ArrayList<Carousel>? = null*/
    @SerializedName("featured_status")
    @Expose
    var featuredStatus: String? = null
    @SerializedName("latestProducts")
    @Expose
    var latestProducts: LatestProducts? = null

    @SerializedName("footerMenu")
    @Expose
    var footerMenu: ArrayList<FooterMenu>? = null
    @SerializedName("location")
    @Expose
    var location: Any? = null

}
