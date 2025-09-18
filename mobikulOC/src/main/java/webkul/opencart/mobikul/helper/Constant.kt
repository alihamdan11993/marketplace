package webkul.opencart.mobikul.helper

import android.content.Context

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */

object Constant {
    fun getBaseUrl(): String = " https://www.liliuniform.com"
    val API_USERNAME: String = "liliuniform"
    val API_PASSWORD: String = "liliuniform" //
    val CART_TO_HOMEPAGE: String = "cart"
    fun getApplicationVersionCheckerUrl(context: Context) = "https://play.google.com/store/apps/details?id=" + context.applicationContext.packageName
    val CUSTOMER_SHARED_PREFERENCE_NAME: String = "customerData"
    val GUEST_STATUS = "isGuest"
    val GDPR_STATUS = "gdpr"
    val CONFIGUREVIEW_SHARED_PREFERENCE_NAME: String = "configureView"
    val CUSTOMER_SHARED_PREFERENCE_KEY_CUSTOMER_EMAIL: String = "customerEmail"
    val CUSTOMER_SHARED_PREFERENCE_KEY_CUSTOMER_NAME: String = "customerName"
    val CUSTOMER_SHARED_PREFERENCE_KEY_CUSTOMER_FIRST_NAME: String = "CUSTOMER_SHARED_PREFERENCE_KEY_CUSTOMER_FIRST_NAME"
    val CUSTOMER_SHARED_PREFERENCE_KEY_CUSTOMER_LAST_NAME: String = "customerName"
    val CUSTOMER_SHARED_PREFERENCE_KEY_CUSTOMER_ID: String = "customerId"
    val CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS: String = "cartItems"
    val CUSTOMER_SHARED_PREFERENCE_KEY_IS_LOGGED_IN: String = "isLoggedIn"
    val CUSTOMER_SHARED_PREFERENCE_KEY_IS_SELLER: String = "isSeller"
    val RECENT_SEARCH: String = "recentSearch"
    val CONFIGUREVIEW_SHARED_PREFERENCE_KEY_CURRENCY_CODE: String = "currencyCode"
    val CONFIGUREVIEW_SHARED_PREFERENCE_KEY_STORE_CODE: String = "storeCode"
    val CUSTOMER_SHARED_PREFERENCE_KEY_WK_TOKEN: String = "wk_token"
    val CONFIGURATION_PREFERENCE_NAME: String = "configurationPreference"
    val CONFIGURATION_PREFERENCE_KEY_STOREID_NAME: String = "storeId"
    val CONFIGURATION_PREFERENCE_KEY_STORECODE_NAME: String = "storeCode"
    val CONFIGURATION_PREFERENCE_KEY_STORELANGUAGE_NAME: String = "storeLanguage"
    val CATEGORYVIEW_PREFERENCE_NAME: String = "categoryView"
    val IS_SELLER: String = "isSeller"
    val RETURN_ID: String = "return_id"
    val ORDER_ID: String = "mOrderId"
    val SYNC_STATUS: String = "syncData"
    val PRODUCT_ID: String = "productID"
    val KEY_STORE_CODE = "storeCode"
    val KEY_STORE_TIME = "storeTime"
    val UPDATE_HOME = "updateHome"
    val IS_HYPERLOCAL_ENABLE = "IS_HYPERLOCAL_ENABLE"
    val IS_MARKETPLACE_ENABLE = "IS_MARKETPLACE_ENABLE"
    val DEFAULT_STORE_CODE = "en"
    val KEY_LANGUAGE_CODE = "langaugeCode"
    val LOCAL_HOME_RECIVER = "localhomereciver"
    val PARTNER_APPROVAL_REQUIRED = "partnerApprovalRequred"
    val WISHLIST_PREF = "wishlistPref"
    val WISHLIST_DEL_KEY = "wishlistDelete"

    val REVIEW_LIST_REQ_FROM_SELLER_PROFIE = "REVIEW_LIST_REQ_FROM_SELLER_PROFIE"
    val REVIEW_LIST_REQ_FROM_USER_PROFILE = "REVIEW_LIST_REQ_FROM_USER_PROFILE"
    val CUSTOMER_SHARED_PREFERENCE_KEY_FIREBASE_TOKEN: String = "customerFirebaseToken"

    val MAIN_PAGE_BANNER = "banner"
    val MAIN_PAGE_CATEGORY = "category"
    val MAIN_PAGE_POPULAR = "popular"
    val MAIN_PAGE_BEST = "best"
    val MAIN_PAGE_FEATURED = "featured"
    val MAIN_PAGE_LATEST = "latest"
    val MAIN_PAGE_CAROUSEL = "carousel"
    val MAIN_PAGE_RECENTLY = "recently"
    val MAIN_PAGE_PARTNERS = "partners"
    val MAIN_PAGE_CUSTOM_BANNER = "banner-"
    val MAIN_PAGE_CUSTOM_PRODUCT = "product-"


    val MAIN_PAGE_FEATURED_PRODUCT_ID = "featured"
    val MAIN_PAGE_POPULAR_PRODUCT_ID = "getPopularProducts"
    val MAIN_PAGE_LATEST_PRODUCT_ID = "latestProduct"
    val MAIN_PAGE_BEST_PRODUCT_ID = "getBestProducts"


    //Firebase Event Constant
    val CUSTOMER_NAME  = "customer_name"
    val CUSTOMER_EMAIL  = "customer_email"
    val CART_TOTAL ="cart_total"
    val VIEW_PRODUCT_ID="view_product_id"
    val SHARE_PRODUCT_ID="share_product_id"
    val SEARCH_PRODUCT_NAME="search_producr_name"
    val SEARCH_PRODUCT_TOTAL="search_producr_total"
    val WISH_LIST_TOTAL="wish_list_total"
    //FirbaseEvent keys
    val  APP_OPEN  = "APP_OPEN"
    val ADD_TO_WISHLIST  = "ADD_TO_WISHLIST"
    val ADD_TO_CART = "ADD_TO_CART"
    val BEGIN_CHECKOUT = "BEGIN_CHECKOUT"
    val LOGIN = "LOGIN"
    val SEARCH = "SEARCH"
    val SHARE = "SHARE"
    val SIGN_UP = "SIGN_UP"
    val VIEW_ITEM = "VIEW_ITEM"
    val ECOMMERCE_PURCHASE = "ECOMMERCE_PURCHASE"
    val SOCIAL_LOGIN = "SOCIAL_LOGIN"

    const val CAMERA_SELECTED_MODEL = "selectedModel"

}
