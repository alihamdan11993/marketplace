package webkul.opencart.mobikul.handlers

import android.content.Context
import android.content.Intent
import android.view.View

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.activity.PaymentWebViewActivity
import webkul.opencart.mobikul.CheckoutActivity
import webkul.opencart.mobikul.callback.ConfirmOrderCall
import webkul.opencart.mobikul.callback.GetPaymentGatewayData
import webkul.opencart.mobikul.model.confirmmodel.Apgsenangpay
import webkul.opencart.mobikul.model.confirmordermodel.ConfirmOrder
import webkul.opencart.mobikul.OrderPlaceActivity
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox

class ConfirmOrderhandler(private val mcontext: Context) : ConfirmOrderCall, GetPaymentGatewayData {
    private var confirmOrderCallback: Callback<ConfirmOrder>? = null
    private var checked: Boolean = false
    private val Check = 200
    private var apgsenangpay: Apgsenangpay? = null
    private var state: String? = null

    fun onClickedContinue(view: View) {

        confirmOrderCallback = object : Callback<ConfirmOrder> {
            override fun onResponse(call: Call<ConfirmOrder>, response: Response<ConfirmOrder>) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response.body()!!.error != 1) {
                    val i = Intent(mcontext, OrderPlaceActivity::class.java)
                    i.putExtra("heading", response.body()!!.success!!.headingTitle)
                    i.putExtra("message", response.body()!!.success!!.textMessage)
                    (mcontext as CheckoutActivity).startActivity(i)
                    mcontext.finish()
                }
            }

            override fun onFailure(call: Call<ConfirmOrder>, t: Throwable) {
                SweetAlertBox.dissmissSweetAlertBox()
            }
        }

        if (apgsenangpay != null) {
            val i = Intent(mcontext, PaymentWebViewActivity::class.java)
           // i.putExtra("long_url", apgsenangpay!!.apgsenangpayUrl)
            i.putExtra("long_url", apgsenangpay!!.redirectURL)
            i.putExtra("success",apgsenangpay!!.success)
            i.putExtra("cancel",apgsenangpay!!.cancel)
            mcontext.startActivity(i)

            //            i.putExtra("order_id",)
            //            i.putExtra("callback_url",apgsenangpay.getCallbackUrl());
            //            i.putExtra("success_redirect_url", mainObjectForOrderReview.getJSONObject("continue").getJSONObject("paysbuy").getString("reqURL"));
            //            i.putExtra("fail_redirect_url", mainObjectForOrderReview.getJSONObject("continue").getJSONObject("paysbuy").getString("postURL"));
           // mcontext.startActivity(i)
        } else {
            SweetAlertBox().showProgressDialog(mcontext)
            RetrofitCallback.confirmOrderCall(mcontext, state, RetrofitCustomCallback(confirmOrderCallback, mcontext))
        }
    }

    override fun shipChecked(checked: Boolean) {
        this.checked = checked
    }

    override fun getData(apgsenangpay: Apgsenangpay, orderId: String) {
        if (apgsenangpay != null) {
            this.apgsenangpay = apgsenangpay
        }
    }
}
