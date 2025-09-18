package webkul.opencart.mobikul.handlers

import android.content.Context
import android.content.Intent
import android.graphics.drawable.LayerDrawable
import android.os.Handler
import android.util.Log
import android.view.animation.OvershootInterpolator
import android.view.animation.ScaleAnimation

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.adapterModel.GetWishlistAdapterModel
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.model.addtocart.AddToCartModel
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.SweetAlertBox

import com.facebook.login.widget.ProfilePictureView.TAG
import webkul.opencart.mobikul.*
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.databinding.ItemMyWishlistBinding
import webkul.opencart.mobikul.helper.putData


/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class GetWishlistHandler(private val mContext: Context) {
    private var baseModelCallback: Callback<BaseModel>? = null
    private var addToCartModelCallback: Callback<AddToCartModel>? = null
    private var wishlistBinding: ItemMyWishlistBinding? = null
    private var count: Int = 1


    fun setBinding(wishlistBinding: ItemMyWishlistBinding) {
        this.wishlistBinding = wishlistBinding
    }

    fun onClickAddtoCart(data: GetWishlistAdapterModel) {

        addToCartModelCallback = object : Callback<AddToCartModel> {
            override fun onResponse(call: Call<AddToCartModel>, response: Response<AddToCartModel>) {
                MakeToast().shortToast(mContext, response.body()!!.message)
                SweetAlertBox.dissmissSweetAlertBox()
                if (response.body()!!.error == 0) {
                    { { {} } }
                    val total = response.body()!!.total!!
                    Log.d(TAG, "TotalITems-------> $total")
                    AppSharedPreference.editSharedPreference(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS, total)
                    val icon = (mContext as MyWishlistActivity).itemCart!!.icon as LayerDrawable
                    Log.d(TAG, "CartCount-----> " + AppSharedPreference.getCartItems(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS))
                    Utils.setBadgeCount(mContext, icon, AppSharedPreference.getCartItems(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS))
                    val scale = ScaleAnimation(0f, 1f, 0f, 1f, ScaleAnimation.RELATIVE_TO_SELF, .5f, ScaleAnimation.RELATIVE_TO_SELF, .5f)
                    scale.duration = 700
                    scale.interpolator = OvershootInterpolator()
                    mContext.mBinding!!.toolbar!!.startAnimation(scale)
                }
            }

            override fun onFailure(call: Call<AddToCartModel>, t: Throwable) {

            }
        }
        if (data.isHasOption) {
            val intent = Intent(mContext, ((mContext as BaseActivity).application as MobikulApplication).viewProductSimple())
            intent.putExtra("idOfProduct", data.productId)
            intent.putExtra("nameOfProduct", data.productName)
            mContext.startActivity(intent)
        } else {
            println(" Count == " + count.toString())
            SweetAlertBox().showProgressDialog(mContext)
            RetrofitCallback.addToCartWithoutOptionCall(mContext, data.productId!!,
                    count.toString(),null,  RetrofitCustomCallback(addToCartModelCallback, mContext))
        }
    }

    fun onClickProduct(model: GetWishlistAdapterModel) {
        val intent = Intent(mContext, ((mContext as BaseActivity).application as MobikulApplication).viewProductSimple())
        intent.putExtra("idOfProduct", model.productId)
        intent.putExtra("nameOfProduct", model.productName)
        mContext.startActivity(intent)
    }


    fun onClickRemoveFromWishlist(data: GetWishlistAdapterModel) {
        SweetAlertBox().showAreYouSurePopUp(mContext, mContext.getString(R.string.delete), mContext.getString(R.string.are_you_sure))
        SweetAlertBox.sweetAlertDialog!!.setConfirmClickListener { sweetAlertDialog ->
            sweetAlertDialog.dismissWithAnimation()
            Handler().postDelayed({
                SweetAlertBox().showProgressDialog(mContext)
                RetrofitCallback.removeFromWishlist(mContext, data.productId!!, RetrofitCustomCallback(baseModelCallback, mContext))
            }, 200)
        }
        SweetAlertBox.sweetAlertDialog?.setOnCancelListener { }
        baseModelCallback = object : Callback<BaseModel> {
            override fun onResponse(call: Call<BaseModel>, response: Response<BaseModel>) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response.body()?.fault != 1) {
                    MakeToast().shortToast(mContext, response.body()!!.message)
                    addToPref(data.productId!!)
                    (mContext as MyWishlistActivity).updateWishlist()
                }
            }

            override fun onFailure(call: Call<BaseModel>, t: Throwable) {

            }
        }
    }

    private fun addToPref(productId: String) {
        mContext as MyWishlistActivity
        val set = setOf(productId)
        AppSharedPreference.getWishListDelSet(mContext)?.map {
            set.plus(it)
        }
        (mContext as MyWishlistActivity).putData(Constant.WISHLIST_PREF) {
            putStringSet(Constant.WISHLIST_DEL_KEY, set)
        }
    }
}
