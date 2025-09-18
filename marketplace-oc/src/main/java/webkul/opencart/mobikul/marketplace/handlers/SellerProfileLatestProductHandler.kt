package webkul.opencart.mobikul.marketplace.handlers

import android.content.Context
import android.content.Intent
import android.graphics.drawable.LayerDrawable
import android.view.View
import android.widget.ImageView
import androidx.appcompat.content.res.AppCompatResources

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.Utils
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.marketplace.SellerProfile
import webkul.opencart.mobikul.marketplace.activity.SellerProductListing
import webkul.opencart.mobikul.model.addtocart.AddToCartModel
import webkul.opencart.mobikul.model.addtowishlist.AddtoWishlist
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.ViewProductSimple
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.marketplace.adapterModel.SellerProfileLatestProductAdapterModel

class SellerProfileLatestProductHandler(private val mContext: Context) {
    private var addtoWishlistCallback: Callback<AddtoWishlist>? = null

    fun onClickProduct(view: View, latestProductAdapterModel: SellerProfileLatestProductAdapterModel) {
        val intent = Intent(mContext, ((mContext as BaseActivity).application as MobikulApplication).viewProductSimple())
        intent.putExtra("idOfProduct", latestProductAdapterModel.productId)
        intent.putExtra("nameOfProduct", latestProductAdapterModel.name)
        intent.putExtra("IS_REQ_FROM_SELLER_PAGE", true)
        mContext.startActivity(intent)
    }

    fun onClickAddToCart(view: View, latestProductAdapterModel: SellerProfileLatestProductAdapterModel) {
        if (latestProductAdapterModel.isHasOption) {
            val intent = Intent(mContext, ((mContext as BaseActivity).application as MobikulApplication).viewProductSimple())
            intent.putExtra("idOfProduct", latestProductAdapterModel.productId)
            intent.putExtra("nameOfProduct", latestProductAdapterModel.name)
            intent.putExtra("IS_REQ_FROM_SELLER_PAGE", true)
            mContext.startActivity(intent)
        } else {
            val cartModelCallback = object : Callback<AddToCartModel> {
                override fun onResponse(call: Call<AddToCartModel>, response: Response<AddToCartModel>) {
                    SweetAlertBox.Companion.dissmissSweetAlertBox()
                    val total = response.body()?.total
                    MakeToast().shortToast(mContext, response.body()?.message)
                    AppSharedPreference.editSharedPreference(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME,
                            Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS, total)
                    if (mContext is SellerProfile) {
                        val icon = (mContext as SellerProfile).itemCart?.icon as LayerDrawable
                        Utils.setBadgeCount(mContext, icon, AppSharedPreference.getCartItems(mContext,
                                Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS))
                    } else if (mContext is SellerProductListing) {
                        val icon = (mContext as SellerProductListing).itemCart?.icon as LayerDrawable
                        Utils.setBadgeCount(mContext, icon, AppSharedPreference.getCartItems(mContext,
                                Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS))
                    }

                }

                override fun onFailure(call: Call<AddToCartModel>, t: Throwable) {
                    SweetAlertBox.Companion.dissmissSweetAlertBox()
                }
            }
            SweetAlertBox.instance.showProgressDialog(mContext)
            latestProductAdapterModel.productId?.let { RetrofitCallback.addToCartWithoutOptionCall(mContext, it, "1", null, cartModelCallback) }
        }
    }

    fun onClickAddToWishlist(view: View, latestProductAdapterModel: SellerProfileLatestProductAdapterModel) {

        val shared = mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Context.MODE_PRIVATE)
        val isLoggedIn = shared.getBoolean("isLoggedIn", false)

        if (isLoggedIn) {
            addtoWishlistCallback = object : Callback<AddtoWishlist> {
                override fun onResponse(call: Call<AddtoWishlist>, response: Response<AddtoWishlist>) {
                    SweetAlertBox.dissmissSweetAlertBox()
                    MakeToast().shortToast(mContext, response.body()?.message)
                    if (response.body()!!.error == 0 && AppSharedPreference.isLogin(mContext)) {
                        latestProductAdapterModel.wishlist_status?.let {
                            if (it) {
                                latestProductAdapterModel.wishlist_status = false
                                (view as ImageView).setImageDrawable(AppCompatResources.getDrawable(mContext, R.drawable.wishlist_v3_unselected))
                            } else {
                                latestProductAdapterModel.wishlist_status = true
                                (view as ImageView).setImageDrawable(AppCompatResources.getDrawable(mContext, R.drawable.wishlist_selected))
                            }
                        }
                    }
                }

                override fun onFailure(call: Call<AddtoWishlist>, t: Throwable) {

                }
            }
            SweetAlertBox().showProgressDialog(mContext)
            latestProductAdapterModel.productId?.let { RetrofitCallback.addToWishlistCall(mContext, it, RetrofitCustomCallback(addtoWishlistCallback, mContext)) }
        } else {
            latestProductAdapterModel.productId?.let { SweetAlertBox().showWarningPopUp(mContext, "", mContext.resources.getString(R.string.wishlist_msg), it) }
        }


    }
}
