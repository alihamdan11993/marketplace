package webkul.opencart.mobikul.helper

import android.app.Activity
import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.analytics.MobikulApplication

object FirebaseCustomEvents {

    fun sendAppOpenEvent(context: Context) {
        getFirebaseAnalyticsInstance(context)?.logEvent(Constant.APP_OPEN, null)
    }

    fun sendWishListEvent(context: Context) {
        getFirebaseAnalyticsInstance(context)?.logEvent(Constant.ADD_TO_WISHLIST, null)
    }

    fun sendAddToCartEvent(context: Context) {
        getFirebaseAnalyticsInstance(context)?.logEvent(Constant.ADD_TO_CART, null)
    }

    fun sendStartCheckoutEvent(context: Context) {
        getFirebaseAnalyticsInstance(context)?.logEvent(Constant.BEGIN_CHECKOUT, null)
    }

    fun sendLoginEvent(context: Context) {
        getFirebaseAnalyticsInstance(context)?.logEvent(Constant.LOGIN, null)
    }

    fun sendSearchEvent(context: Context) {
        getFirebaseAnalyticsInstance(context)?.logEvent(Constant.SEARCH, null)
    }

    fun sendShareEvent(context: Context) {
        getFirebaseAnalyticsInstance(context)?.logEvent(Constant.SHARE, null)
    }

    fun sendSignupEvent(context: Context) {
        getFirebaseAnalyticsInstance(context)?.logEvent(Constant.SIGN_UP, null)
    }

    fun sendSocialLoginEvent(context: Context) {
        getFirebaseAnalyticsInstance(context)?.logEvent(Constant.SOCIAL_LOGIN, null)
    }

    fun sendPurchaseEvent(context: Context) {
        getFirebaseAnalyticsInstance(context)?.logEvent(Constant.ECOMMERCE_PURCHASE, null)
    }

    fun sendViewItemEvent(context: Context, productId: Int) {
        val parameters = Bundle()
        parameters.putInt(Constant.VIEW_PRODUCT_ID,productId)
        getFirebaseAnalyticsInstance(context)?.logEvent(Constant.VIEW_ITEM, parameters)
    }

    private fun getFirebaseAnalyticsInstance(context: Context) : FirebaseAnalytics? {
       return if (context is Activity) (context.application as MobikulApplication).mFirebaseAnalyticsInstance else null
    }
}