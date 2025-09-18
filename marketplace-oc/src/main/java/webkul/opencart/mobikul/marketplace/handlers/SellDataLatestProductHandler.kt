package webkul.opencart.mobikul.marketplace.handlers

import android.content.Context
import android.content.Intent
import android.graphics.drawable.LayerDrawable
import android.view.View

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.model.addtocart.AddToCartModel
import webkul.opencart.mobikul.model.addtowishlist.AddtoWishlist
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.Utils
import webkul.opencart.mobikul.ViewProductSimple
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.marketplace.adapterModel.SellDataLatestProductAdapterModel
import webkul.opencart.mobikul.marketplace.MarketPlaceHome
import webkul.opencart.mobikul.marketplace.SellerProfile


class SellDataLatestProductHandler(private val mContext: Context) {
    private var cartModelCallback: Callback<AddToCartModel>? = null
    private var addtoWishlistCallback: Callback<AddtoWishlist>? = null

    fun onClickProduct(view: View, productAdapterModel: SellDataLatestProductAdapterModel) {
        val intent = Intent(mContext, ((mContext as BaseActivity).application as MobikulApplication).viewProductSimple())
        intent.putExtra("idOfProduct", productAdapterModel.productId)
        intent.putExtra("nameOfProduct", productAdapterModel.productName)
        mContext.startActivity(intent)
    }

    fun onClickSellerProfile(view: View, productAdapterModel: SellDataLatestProductAdapterModel) {
        val i = Intent(mContext, SellerProfile::class.java)
        i.putExtra("id", productAdapterModel.customerId)
        mContext.startActivity(i)
    }

    fun onClickAddToCart(view: View, latestProductAdapterModel: SellDataLatestProductAdapterModel) {
        cartModelCallback = object : Callback<AddToCartModel> {
            override fun onResponse(call: Call<AddToCartModel>, response: Response<AddToCartModel>) {
                val total = response.body()?.total
                MakeToast().shortToast(mContext, response.body()?.message)
                AppSharedPreference.editSharedPreference(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME,
                        Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS, total)
                val icon = (mContext as MarketPlaceHome).itemCart?.icon as LayerDrawable
                Utils.setBadgeCount(mContext, icon, AppSharedPreference.getCartItems(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS))
                SweetAlertBox.Companion.dissmissSweetAlertBox()
            }

            override fun onFailure(call: Call<AddToCartModel>, t: Throwable) {

            }
        }

        if (!latestProductAdapterModel.hasOption) {
            SweetAlertBox().showProgressDialog(mContext)
            latestProductAdapterModel.productId?.let { RetrofitCallback.addToCartWithoutOptionCall(mContext, it, "1", null, RetrofitCustomCallback(cartModelCallback, mContext)) }
        } else {
            val intent = Intent(mContext, ((mContext as BaseActivity).application as MobikulApplication).viewProductSimple())
            intent.putExtra("idOfProduct", latestProductAdapterModel.productId)
            intent.putExtra("nameOfProduct", latestProductAdapterModel.productName)
            mContext.startActivity(intent)
        }
    }

    fun onClickAddToWishlist(view: View, latestProductAdapterModel: SellDataLatestProductAdapterModel) {
        addtoWishlistCallback = object : Callback<AddtoWishlist>{
            override fun onResponse(call: Call<AddtoWishlist>, response: Response<AddtoWishlist>) {
                SweetAlertBox.dissmissSweetAlertBox()
                MakeToast().shortToast(mContext, response.body()?.message)
            }

            override fun onFailure(call: Call<AddtoWishlist>, t: Throwable) {

            }
        }
        SweetAlertBox().showProgressDialog(mContext)
        latestProductAdapterModel.productId?.let { RetrofitCallback.addToWishlistCall(mContext, it, RetrofitCustomCallback(addtoWishlistCallback, mContext)) }
    }
}
