package webkul.opencart.mobikul.networkManager

import android.app.Activity
import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.widget.Button
import android.widget.LinearLayout
import cn.pedant.SweetAlert.SweetAlertDialog
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.ApiLoginModel
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.Cart
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.helper.Utils
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.service.GetHomepageDataService
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.SweetAlertBox


class RetrofitCustomCallback<Z : BaseModel>(private val mCallback: Callback<Z>?, private val mContext: Context) : Callback<Z> {

    override fun onResponse(call: Call<Z>, response: Response<Z>) {
        mOldCall = call

        if (mContext is Activity && mContext.isFinishing) {
            call.cancel()
            return
        }

        if (!response.isSuccessful) {
            SweetAlertBox.dissmissSweetAlertBox()
            NetworkErrorHandler.showErrorDialog(mContext)
            return
        }

        if (response.body() != null) {
            if (response.body()!!.fault == 1) {
                AppSharedPreference.editSharedPreference(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_WK_TOKEN, "1")
                RetrofitCallback.apiLoginCall(mContext, object : Callback<ApiLoginModel> {
                    override fun onResponse(call: Call<ApiLoginModel>, response: Response<ApiLoginModel>) {
                        if (response.body()!!.fault == 1) {
                        } else {
                            AppSharedPreference.editSharedPreference(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME,
                                    Constant.CUSTOMER_SHARED_PREFERENCE_KEY_WK_TOKEN, response.body()?.wkToken?.toString()
                                    ?: "")
                            AppSharedPreference.setStoreCode(mContext, response.body()!!.language?.toString()
                                    ?: "")
                            AppSharedPreference.setCurrencyCode(mContext, response.body()!!.currency?.toString()
                                    ?: "")
                            if (mOldCall != null) {
                                mOldCall!!.clone().enqueue(RetrofitCustomCallback(mCallback, mContext))
                            }
                        }
                    }

                    override fun onFailure(call: Call<ApiLoginModel>, t: Throwable) {
                        t.printStackTrace()
                    }
                })
            } else {
                if (response.body()!!.error == 1 && response.body()!!.redirect != null && response.body()!!.redirect!!.equals("cart", ignoreCase = true)) {
                    if (mContext is Activity)
                        (mContext as Activity).finish()
                    mContext.startActivity(Intent(mContext, Cart::class.java))
                } else {
                    mCallback?.onResponse(call, response)
                }
            }
        } else {
            if (mContext is Activity && mContext.isFinishing) {
                return
            }
            if (mContext is Service) {
                return
            }
            somethingWentWrong()
        }
    }

    private fun somethingWentWrong() {
        val sweetAlertDialog = SweetAlertDialog(mContext, SweetAlertDialog.WARNING_TYPE)
        sweetAlertDialog.setTitleText(mContext.getString(R.string.warning))
                .setTitleText(mContext.getString(R.string.warning))
                .setContentText(mContext.resources.getString(R.string.something_went_wrong))
                .setConfirmText(mContext.resources.getString(R.string.ok))
                .setConfirmClickListener { sDialog ->
                    sDialog.dismissWithAnimation()
                    val intent = Intent(mContext, ((mContext as BaseActivity).application as MobikulApplication).getMainActivity())
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
                    intent.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
                    mContext.startActivity(intent)
                }
                .show()
        val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, Utils.deviceScreenWidth / 7)
        params.setMargins(8, 8, 8, 8)
        val confirmButton = sweetAlertDialog.findViewById<Button>(R.id.confirm_button)
        val cancelButton = sweetAlertDialog.findViewById<Button>(R.id.cancel_button)
        confirmButton.layoutParams = params
        cancelButton.layoutParams = params
        sweetAlertDialog.setCancelable(false)
    }

    override fun onFailure(call: Call<Z>, t: Throwable) {
        SweetAlertBox.dissmissSweetAlertBox()

        if (mContext is Activity && !(mContext as Activity).isDestroyed) {
            println("******************************ActivityContext " + (mContext is Activity))
            /* if (!checkConn(mContext)) {
                     (mContext as Activity).showSnackBar(mContext.getString(R.string.intenet_unavailable), Snackbar.LENGTH_LONG)
             }*/

            //  call.cancel()
            NetworkErrorHandler.showErrorDialog(mContext, t)
            mCallback?.onFailure(call, t)


        } else {
            println("******************************getHomepageData " + (mContext is GetHomepageDataService))
        }


        /* if (!checkConn(mContext)) {
             println("******************************inside " )
             if (mContext is Activity && (mContext as Activity).isDestroyed){
                 println("******************************showSnack "  )
                 (mContext as Activity).showSnackBar(mContext.getString(R.string.intenet_unavailable), Snackbar.LENGTH_LONG)}
         }
         if (mContext is Activity && (mContext as Activity).isDestroyed) {
             println("******************************cancelCall "  )
             call.cancel()
             return
         }
         NetworkErrorHandler.showErrorDialog(mContext, t)
         mCallback?.onFailure(call, t)*/
    }

    fun checkConn(context: Context): Boolean {
        println("******************************inside check coneection, ActivityContext   " + (mContext is Activity) + " service context " + (mContext is GetHomepageDataService))
        val conMgr = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        return !(netInfo == null || !netInfo.isConnected || !netInfo.isAvailable)
    }

    private var mOldCall: Call<Z>? = null

}


