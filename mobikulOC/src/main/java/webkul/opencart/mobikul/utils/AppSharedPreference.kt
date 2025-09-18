package webkul.opencart.mobikul.utils

import android.content.Context
import webkul.opencart.mobikul.helper.Constant
import android.content.Context.MODE_PRIVATE

object AppSharedPreference {
    //    ADD PRODUCT
    fun addProductGeneral(context: Context, check: Boolean) {
        context.getSharedPreferences("addProduct", MODE_PRIVATE).edit().putBoolean("general", check).apply()
    }

    fun addProductData(context: Context, check: Boolean) {
        context.getSharedPreferences("addProduct", MODE_PRIVATE).edit().putBoolean("data", check).apply()
    }

    fun addProductLinks(context: Context, check: Boolean) {
        context.getSharedPreferences("addProduct", MODE_PRIVATE).edit().putBoolean("links", check).apply()
    }

    fun addProductLinksStatus(context: Context): Boolean {
        return context.getSharedPreferences("addProduct", MODE_PRIVATE).getBoolean("links", false)
    }

    fun addProductAttribute(context: Context, check: Boolean) {
        context.getSharedPreferences("addProduct", MODE_PRIVATE).edit().putBoolean("attribute", check).apply()
    }

    fun addProductAttributeStatus(context: Context): Boolean {
        return context.getSharedPreferences("addProduct", MODE_PRIVATE).getBoolean("attribute", false)
    }

    fun addProductOptions(context: Context, check: Boolean) {
        context.getSharedPreferences("addProduct", MODE_PRIVATE).edit().putBoolean("options", check).apply()
    }

    fun addProductOptionsStatus(context: Context): Boolean {
        return context.getSharedPreferences("addProduct", MODE_PRIVATE).getBoolean("options", false)
    }

    fun addProductDiscount(context: Context, check: Boolean) {
        context.getSharedPreferences("addProduct", MODE_PRIVATE).edit().putBoolean("discount", check).apply()
    }

    fun addProductDiscountStatus(context: Context): Boolean {
        return context.getSharedPreferences("addProduct", MODE_PRIVATE).getBoolean("discount", false)
    }

    fun addProductSpecial(context: Context, check: Boolean) {
        context.getSharedPreferences("addProduct", MODE_PRIVATE).edit().putBoolean("special", check).apply()
    }

    fun addProductSpecialStatus(context: Context): Boolean {
        return context.getSharedPreferences("addProduct", MODE_PRIVATE).getBoolean("special", false)
    }

    fun addProductImages(context: Context, check: Boolean) {
        context.getSharedPreferences("addProduct", MODE_PRIVATE).edit().putBoolean("images", check).apply()
    }

    fun addProductImagesStatus(context: Context): Boolean {
        return context.getSharedPreferences("addProduct", MODE_PRIVATE).getBoolean("images", false)
    }
//    ADD PRODUCT


    fun getLanguageCode(mContext: Context): String? {
        return mContext.getSharedPreferences(Constant.KEY_LANGUAGE_CODE, MODE_PRIVATE).getString(Constant.KEY_LANGUAGE_CODE, "")
    }

    fun setLanguageCode(mContext: Context, languageCode: String?) {
        mContext.getSharedPreferences(Constant.KEY_LANGUAGE_CODE, MODE_PRIVATE).edit().putString(Constant.KEY_LANGUAGE_CODE, languageCode).commit()
    }

    fun updateWishlistStatus(mContext: Context, status: Boolean) {
        mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).edit().putBoolean("wishlist", status).apply()
    }

    fun getWishlistStatus(mContext: Context): Boolean {
        return mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).getBoolean("wishlist", false)
    }

    fun setPatner(mContext: Context, patner: Int) {
        mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).edit().putString(Constant.IS_SELLER, patner.toString()).apply()
    }

    fun isPatner(mContext: Context): Int {
        return mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).getString(Constant.IS_SELLER, "0")!!.toInt()
    }

    fun setGDPRStatus(mContext: Context, status: Boolean) {
        mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).edit().putBoolean(Constant.GDPR_STATUS, status).apply()
    }

    fun getGDPRStatus(mContext: Context): Boolean {
        return mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).getBoolean(Constant.GDPR_STATUS, false)
    }

    fun setGuestStatus(mContext: Context, isGuest: Boolean?) {
        mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).edit().putBoolean(Constant.GUEST_STATUS, isGuest!!).apply()
    }

    fun isGuest(mContext: Context): Boolean {
        return mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).getBoolean(Constant.GUEST_STATUS, false)
    }

    fun isLogin(context: Context): Boolean {
        return context.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).getBoolean("isLoggedIn", false)
    }

    fun getcustomerEmail(context: Context, prefName: String): String {
        return context.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).getString("customerEmail", "")!!
    }

    fun getWkToken(context: Context, prefName: String=""): String {
        return context.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).getString("wk_token", "Session_Not_Loggin")!!
    }

    fun isSeller(context: Context): Int {
        return Integer.parseInt(context.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).getString(Constant.IS_SELLER, "0")!!)
    }

    fun getCustomerName(context: Context, prefName: String): String {
        return context.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).getString("customerName", "").toString()
    }

    fun getCustomerId(context: Context, prefName: String): String {
        return context.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).getString("customerId", "").toString()
    }

    fun getCartItems(context: Context, prefName: String): String {
        return context.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).getString("cartItems", "0").toString()
    }

    fun addCartItems(context: Context, item: String?) {
        context.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).edit().putString("cartItems", item).apply()
    }

    fun getStoreCode(context: Context, prefName: String): String {
        return context.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).getString("storeCode", "").toString()
    }

    fun getCurrencyCode(context: Context, prefName: String): String {
        return context.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).getString("currencyCode", "").toString()
    }

    fun setCurrencyCode(mContext: Context, currencyCode: String) {
        mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).edit().putString("currencyCode", currencyCode).apply()
    }

    fun putRecentSearchData(mContext: Context, set: Set<String>) {
        mContext.getSharedPreferences(Constant.RECENT_SEARCH, MODE_PRIVATE).edit().putStringSet(Constant.RECENT_SEARCH, set).apply()
    }

    fun putGdprStatus(mContext: Context, set: String) {
        mContext.getSharedPreferences(Constant.RECENT_SEARCH, MODE_PRIVATE).edit().putString(Constant.GDPR_STATUS, set).apply()
    }

    fun getGdprStatus(mContext: Context): String? {
        return mContext.getSharedPreferences(Constant.RECENT_SEARCH, MODE_PRIVATE).getString(Constant.GDPR_STATUS, "100")
    }

    fun getRecentSearchData(mContext: Context): Set<String>? {
        return mContext.getSharedPreferences(Constant.RECENT_SEARCH, MODE_PRIVATE).getStringSet(Constant.RECENT_SEARCH, null)
    }

    fun removeRecentView(mContext: Context) {
        mContext.getSharedPreferences(Constant.RECENT_SEARCH, MODE_PRIVATE).edit().clear().apply()
    }

    fun editSharedPreference(context: Context, prefName: String, key: String, value: String?) {
        context.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).edit().putString(key, value).apply()
    }

    fun editBooleanSharedPreference(context: Context, prefName: String, key: String, value: Boolean) {
        context.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).edit().putBoolean(key, value).apply()
    }

    fun removeKeySharedPreference(context: Context, prefName: String, key: String) {
        context.getSharedPreferences(prefName, MODE_PRIVATE).edit().remove(key).apply()
    }

    fun clearSharedPreference(context: Context, prefName: String) {
        context.getSharedPreferences(prefName, MODE_PRIVATE).edit().clear().apply()
    }

    fun putSyncStatusData(mContext: Context, set: Boolean) {
        mContext.getSharedPreferences(Constant.SYNC_STATUS, MODE_PRIVATE).edit().putBoolean(Constant.SYNC_STATUS, set).apply()
    }

    fun getSyncStatusData(mContext: Context): Boolean? {
        return mContext.getSharedPreferences(Constant.SYNC_STATUS, MODE_PRIVATE).getBoolean(Constant.SYNC_STATUS, true)
    }


    fun getStoreCode(mContext: Context): String? {
        return mContext.getSharedPreferences(Constant.KEY_STORE_CODE, MODE_PRIVATE).getString(Constant.KEY_STORE_CODE, "")
    }

    fun setStoreCode(mContext: Context, languageCode: String) {
        mContext.getSharedPreferences(Constant.KEY_STORE_CODE, MODE_PRIVATE).edit().putString(Constant.KEY_STORE_CODE, languageCode).apply()
    }


    fun getStoreTime(mContext: Context): String? {
        return mContext.getSharedPreferences(Constant.KEY_STORE_TIME, MODE_PRIVATE).getString(Constant.KEY_STORE_TIME, "")
    }

    fun setStoreTime(mContext: Context, languageCode: String) {
        mContext.getSharedPreferences(Constant.KEY_STORE_TIME, MODE_PRIVATE).edit().putString(Constant.KEY_STORE_TIME, languageCode).apply()
    }

    fun homeUpdate(mContext: Context, update: Boolean) {
        mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).edit().putBoolean(Constant.UPDATE_HOME, update).apply()
    }

    fun homeUpdateAvailable(mContext: Context): Boolean {
        return mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).getBoolean(Constant.UPDATE_HOME, false)
    }

    fun setLocale(mContext: Context, code: String) {
        mContext.getSharedPreferences(LOCALE, MODE_PRIVATE).edit().putString(LL_LOCALE, code).apply()
    }

    fun getLocale(mContext: Context): String? {
        return mContext.getSharedPreferences(LOCALE, MODE_PRIVATE).getString(LL_LOCALE, null)
    }

    fun getPartnerApproval(context: Context): Boolean {
        return context.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).getBoolean(Constant.PARTNER_APPROVAL_REQUIRED, false)
    }

    fun getWishListDelSet(context: Context): Set<String>? {
        return context.getSharedPreferences(Constant.WISHLIST_PREF, MODE_PRIVATE).getStringSet(Constant.WISHLIST_DEL_KEY, null)
    }

    const val LOCALE = "languageLocale"

    const val LL_LOCALE = "localelang"
    fun setCustomerFirebaseToken(mContext: Context, token: String) {
        mContext.getSharedPreferences("firebaseToken", MODE_PRIVATE).edit().putString(Constant.CUSTOMER_SHARED_PREFERENCE_KEY_FIREBASE_TOKEN, token).apply()
    }

    fun getCustomerFirebaseToken(mContext: Context): String {
        return mContext.getSharedPreferences("firebaseToken", MODE_PRIVATE).getString(Constant.CUSTOMER_SHARED_PREFERENCE_KEY_FIREBASE_TOKEN, "").toString()
    }

    fun isOrderPlace(mContext: Context, value:Boolean) {
        mContext.getSharedPreferences("app_pref", MODE_PRIVATE).edit().putBoolean("isOrderPlace", value).apply()
    }

    fun getIsOrderPlace(mContext: Context) : Boolean{
        return mContext.getSharedPreferences("app_pref", MODE_PRIVATE).getBoolean("isOrderPlace", false)
    }

    fun isHyperlocalEnable(mContext: Context) : Boolean {
        return if (mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).
                getBoolean(Constant.IS_HYPERLOCAL_ENABLE, false) == null) false
        else mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).
                getBoolean(Constant.IS_HYPERLOCAL_ENABLE, false)
    }

    fun isMarketplaceEnable(mContext: Context) : Boolean {
        return if (mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).
                getBoolean(Constant.IS_MARKETPLACE_ENABLE, false) == null) false
        else mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).
        getBoolean(Constant.IS_MARKETPLACE_ENABLE, false)
    }

    fun setIsHyperlocalEnable(mContext: Context, value : Boolean?) {
        if (value == null)
            mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).edit().putBoolean(Constant.IS_HYPERLOCAL_ENABLE, false).apply()
        else
            mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).edit().putBoolean(Constant.IS_HYPERLOCAL_ENABLE, value).apply()
    }

    fun setIsMarketplaceEnable(mContext: Context, value : Boolean?) {
        if (value == null)
            mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).edit().putBoolean(Constant.IS_MARKETPLACE_ENABLE, false).apply()
        else
            mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE).edit().putBoolean(Constant.IS_MARKETPLACE_ENABLE, value).apply()
    }
}

