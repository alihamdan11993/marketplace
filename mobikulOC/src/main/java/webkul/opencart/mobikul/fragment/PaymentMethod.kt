package webkul.opencart.mobikul.fragment

import android.app.Dialog
import androidx.databinding.DataBindingUtil
import android.graphics.Color
import android.os.Bundle
import android.view.*
import androidx.appcompat.content.res.AppCompatResources
import android.webkit.WebView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.RelativeLayout
import kotlinx.android.synthetic.main.fragment_payment_method.*

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.CheckoutActivity
import webkul.opencart.mobikul.handlers.PaymethodMethodHandler
import webkul.opencart.mobikul.helper.ResponseHelper
import webkul.opencart.mobikul.helper.Utils
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.databinding.FragmentPaymentMethodBinding
import webkul.opencart.mobikul.model.paymentmethodmodel.PaymentMethod

class PaymentMethod : androidx.fragment.app.Fragment(), webkul.opencart.mobikul.callback.ShippingMethod {
    private var mBinding: FragmentPaymentMethodBinding? = null
    private val FUNCTION = "paymentMethod"
    private var mShippingMethod: String? = null
    private var mHandler: PaymethodMethodHandler? = null
    private var comment: String? = null
    private var paymentMethod: webkul.opencart.mobikul.model.paymentmethodmodel.PaymentMethod? = null
    private var isFocusOnEditText = false

    fun getPaymentMethod(paymentMethod: webkul.opencart.mobikul.model.paymentmethodmodel.PaymentMethod) {
        this.paymentMethod = paymentMethod
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_payment_method, container, false)
        mHandler = PaymethodMethodHandler(activity!!)
        mHandler!!.getPaymentBinding(mBinding!!)
        mBinding!!.handler = mHandler
        addTermsListener()
        setDrawable()
        makeApiCall()
        return mBinding!!.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        mBinding!!.comment.setOnTouchListener(object: View.OnTouchListener{
            override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                if (event?.getAction() == MotionEvent.ACTION_UP) {
                    isFocusOnEditText = true;
                }
                return false
            }
        })
        scrollView.viewTreeObserver.addOnScrollChangedListener(object: ViewTreeObserver.OnScrollChangedListener{
            override fun onScrollChanged() {
                if (isFocusOnEditText) {
                    isFocusOnEditText = false
                    scrollView.smoothScrollTo(0,scrollView.scrollY + (mBinding!!.checkoutContinue.getHeight()));
                }
            }
        })


    }

    private fun addTermsListener() {
        mBinding!!.termsTxt?.setOnClickListener {
            if (paymentMethod != null) {
                val mDialog = Dialog(activity!!)
                mDialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
                mDialog.setContentView(R.layout.terms_and_conditions_text)
                val webView = mDialog.findViewById<View>(R.id.webView) as WebView
                webView.settings.displayZoomControls = true
                mDialog.findViewById<View>(R.id.container).layoutParams = RelativeLayout.LayoutParams(Utils.deviceScreenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
                webView.loadData(paymentMethod!!.paymentMethods!!.textAgreeInfo?:"", "text/html; charset=UTF-8", null)
                mDialog.findViewById<View>(R.id.button3).setOnClickListener { mDialog.dismiss() }
                mDialog.findViewById<View>(R.id.close).setOnClickListener { mDialog.dismiss() }
                mDialog.show()
            }
        }
    }

    private fun setDrawable() {
        val block = AppCompatResources.getDrawable(activity!!, R.drawable.checkout_selected)
        (activity as CheckoutActivity).mBinding!!.paymentPipeView.setBackgroundColor(Color.parseColor("#1D89E3"))
        (activity as CheckoutActivity).mBinding!!.paymentMethodImage.background = block
        val select = AppCompatResources.getDrawable(activity!!, R.drawable.checkout_selected)
        (activity as CheckoutActivity).mBinding!!.billingPipeView.setBackgroundColor(Color.parseColor("#1D89E3"))
        (activity as CheckoutActivity).mBinding!!.billingPipeView1.setBackgroundColor(Color.parseColor("#1D89E3"))
        (activity as CheckoutActivity).mBinding!!.shippingAddressImage.background = select
        (activity as CheckoutActivity).mBinding!!.billingAddressImage1.background = select
    }

    private fun makeApiCall() {
        val paymentMethodCallback = object : Callback<webkul.opencart.mobikul.model.paymentmethodmodel.PaymentMethod> {
            override fun onResponse(call: Call<webkul.opencart.mobikul.model.paymentmethodmodel.PaymentMethod>,
                                    response: Response<webkul.opencart.mobikul.model.paymentmethodmodel.PaymentMethod>) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (ResponseHelper.isValidResponse(activity, response, false)) {
                    paymentMethod = response.body()
                    val radioGroup = RadioGroup(activity)
                    if (response.body()?.paymentMethods?.paymentMethods!!.size != 0) {
                        mBinding?.errorTv?.visibility = View.GONE
                        for (i in 0 until response.body()?.paymentMethods?.paymentMethods!!.size) {
                            val radioButton = RadioButton(activity)
                            radioButton.text = response.body()!!.paymentMethods!!.paymentMethods!![i].title
                            radioButton.tag = response.body()!!.paymentMethods!!.paymentMethods!![i].code
                            radioGroup.addView(radioButton)
                        }
                        radioGroup.setOnCheckedChangeListener { group, checkedId -> mHandler!!.getPaymentMethod(group.findViewById<View>(checkedId).tag as String) }
                        mBinding!!.paymentMethod?.addView(radioGroup)
                    } else {
                        mBinding?.checkoutContinue?.isClickable = false
                        mBinding?.errorTv?.visibility = View.VISIBLE
                    }
                }
            }

            override fun onFailure(call: Call<webkul.opencart.mobikul.model.paymentmethodmodel.PaymentMethod>, t: Throwable) {

            }
        }
        if (paymentMethod != null) {
            val radioGroup = RadioGroup(activity)
            if (paymentMethod?.paymentMethods?.paymentMethods!!.size != 0) {
                for (i in 0 until paymentMethod?.paymentMethods?.paymentMethods!!.size) {
                    val radioButton = RadioButton(activity)
                    radioButton.text = paymentMethod?.paymentMethods?.paymentMethods!![i].title
                    radioButton.tag = paymentMethod?.paymentMethods?.paymentMethods!![i].code
                    radioGroup.addView(radioButton)
                }
                radioGroup.setOnCheckedChangeListener { group, checkedId ->
                    mHandler?.getPaymentMethod(group.findViewById<View>(checkedId).tag as String)
                }
                mBinding!!.paymentMethod?.addView(radioGroup)
            } else {
                mBinding?.checkoutContinue?.isClickable = false
                mBinding?.checkoutContinue?.isEnabled = false
                mBinding?.errorTv?.visibility = View.VISIBLE
            }
        } else if (mShippingMethod != null) {
            SweetAlertBox().showProgressDialog(activity!!)
            RetrofitCallback.paymentMethodCheckoutCall(activity!!, FUNCTION, comment!!,
                    mShippingMethod!!, RetrofitCustomCallback<PaymentMethod>(paymentMethodCallback, activity as CheckoutActivity))
        }
        mBinding?.comment?.setText(this.arguments?.getString("comment", ""))
    }

    override fun getShippingMethod(shippingMethod: String, comment: String) {
        this.mShippingMethod = shippingMethod
        this.comment = comment
    }
}
