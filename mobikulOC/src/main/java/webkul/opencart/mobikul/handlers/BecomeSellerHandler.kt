package webkul.opencart.mobikul.handlers

import android.app.Activity
import android.app.Dialog
import android.content.Context
import kotlinx.android.synthetic.main.become_a_seller.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.MainActivity
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.dagger.AppModule
import webkul.opencart.mobikul.dagger.ContextModule
import webkul.opencart.mobikul.dagger.DaggerAppComponent
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.helper.showToast
import webkul.opencart.mobikul.model.becomeSellerApiModel.BecomeSellerModel
import webkul.opencart.mobikul.model.becomeSellerModel.BecomeSeller
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference

class BecomeSellerHandler(val mContext: Context, val dialog: Dialog) {

    fun onClickSubmit(model: BecomeSeller) {
        val callback = object : Callback<BecomeSellerModel> {

            override fun onFailure(call: Call<BecomeSellerModel>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(call: Call<BecomeSellerModel>, response: Response<BecomeSellerModel>) {
                (mContext as Activity).showToast(response.body()?.message)
                (mContext as BaseActivity).hideKeyword(mContext)
                if (response.body()?.error != 1) {
                    (mContext as MainActivity).updateHomeData()
                    dialog.dismiss()
                } else {
                }
            }
        }
        if (model.shopName == null || model.shopName!!.trim().equals("")){
            dialog.shop.error = mContext.getString(R.string.shop_name_validation)
            dialog.shop.requestFocus()
        } else if (model.description == null || model.description!!.trim().equals("")) {
            dialog.desc.error = mContext.getString(R.string.desciption_validation)
            dialog.desc.requestFocus()
        } else {
            DaggerAppComponent.builder()
                    .appModule(AppModule())
                    .contextModule(ContextModule(mContext))
                    .build()
                    .getApiInterface()
                    ?.becomeSeller(
                            AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                            model.shopName,
                            model.description)
                    ?.enqueue(RetrofitCustomCallback(callback, mContext))
        }
    }
}
