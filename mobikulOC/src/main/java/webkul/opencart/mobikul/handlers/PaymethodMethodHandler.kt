package webkul.opencart.mobikul.handlers

import android.content.Context
import android.view.View

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.CheckoutActivity
import webkul.opencart.mobikul.callback.PaymentMethod
import webkul.opencart.mobikul.model.confirmmodel.ConfirmOrder
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.databinding.FragmentPaymentMethodBinding
import webkul.opencart.mobikul.helper.Utils


/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */

class PaymethodMethodHandler(private val mContext: Context) : PaymentMethod {
    var code: String? = null
    private val FUNCTION = "confirm"
    private var mBinding: FragmentPaymentMethodBinding? = null

    fun onClickedContinue(view: View) {
        val confirmOrderCallback = object : Callback<ConfirmOrder> {
            override fun onResponse(call: Call<ConfirmOrder>, response: Response<ConfirmOrder>) {
                SweetAlertBox.dissmissSweetAlertBox()
                val confirmOrder = webkul.opencart.mobikul.fragment.ConfirmOrder()
                confirmOrder.getConfirmOrder(response.body()!!)
                confirmOrder.getPaymentcode(code!!)
                (mContext as CheckoutActivity).supportFragmentManager.beginTransaction()
                        .add(R.id.checkout_container, confirmOrder,
                                webkul.opencart.mobikul.fragment.ConfirmOrder::class.java.simpleName)
                        .addToBackStack(webkul.opencart.mobikul.fragment.ConfirmOrder::class.java.simpleName)
                        .commit()
            }

            override fun onFailure(call: Call<ConfirmOrder>, t: Throwable) {

            }
        }

        val comment = mBinding!!.comment.text.toString()

        if (code != null) {
            if (mBinding!!.termsCondition.isChecked) {
                SweetAlertBox().showProgressDialog(mContext)
                RetrofitCallback.confirmCheckoutCall(mContext, FUNCTION, Utils.deviceScreenWidth.toString(), code!!,
                        comment, "1", RetrofitCustomCallback(confirmOrderCallback, mContext))
            } else {
                SweetAlertBox().showWarningPopUpPaymentMethod(mContext, "", mContext.resources.getString(R.string.warning_terms_condition))
            }
        } else {
            SweetAlertBox().showWarningPopUpPaymentMethod(mContext, "", mContext.resources.getString(R.string.select_payment_method))
        }
    }


    override fun getPaymentMethod(code: String) {
        this.code = code
    }

    override fun getPaymentBinding(paymentMethodBinding: FragmentPaymentMethodBinding) {
        this.mBinding = paymentMethodBinding
    }
}
