package webkul.opencart.mobikul.fragment

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.*
import android.webkit.WebView
import android.widget.*
import androidx.appcompat.content.res.AppCompatResources
import androidx.databinding.DataBindingUtil
import kotlinx.android.synthetic.main.fragment_shipping_method.*
import kotlinx.android.synthetic.main.item_shipping_method.view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.CheckoutActivity
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.callback.BillingAddressId
import webkul.opencart.mobikul.databinding.FragmentShippingMethodBinding
import webkul.opencart.mobikul.handlers.ShippingHandler
import webkul.opencart.mobikul.model.shippingmethodmodel.ShippingMethod
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.SweetAlertBox


open class ShippingMethod : androidx.fragment.app.Fragment(), BillingAddressId, CompoundButton.OnCheckedChangeListener {
    var mBinding: FragmentShippingMethodBinding? = null
    private val FUNCTION = "shippingMethod"
    private var mAddressID: String? = null
    private var shippingMethod: webkul.opencart.mobikul.model.shippingmethodmodel.ShippingMethod? = null
    private var mHandler: ShippingHandler? = null
    private var mGroup: RadioGroup? = null
    private var isFocusOnEditText = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_shipping_method, container, false)
        mGroup = RadioGroup(activity)
        mHandler = ShippingHandler(activity!!)
        mBinding!!.handler = mHandler
        mHandler!!.setBinding(mBinding!!)
        setDrawable()
        makeApiCall()
        return mBinding!!.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        mBinding!!.comment.setOnTouchListener(object : View.OnTouchListener {
            override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                if (event?.getAction() == MotionEvent.ACTION_UP) {
                    isFocusOnEditText = true;
                }
                return false
            }
        })
        mBinding!!.scrollView.viewTreeObserver.addOnScrollChangedListener(object : ViewTreeObserver.OnScrollChangedListener {
            override fun onScrollChanged() {
                if (isFocusOnEditText) {
                    isFocusOnEditText = false
                    mBinding!!.scrollView.smoothScrollTo(0, mBinding!!.scrollView.scrollY + (mBinding!!.checkoutContinue.getHeight()));
                }
            }
        })


    }

    private fun setDrawable() {
        (activity as CheckoutActivity).mBinding!!.billingPipeView.setBackgroundColor(Color.parseColor("#1D89E3"))
        (activity as CheckoutActivity).mBinding!!.billingPipeView1.setBackgroundColor(Color.parseColor("#1D89E3"))
        (activity as CheckoutActivity).mBinding!!.shippingAddressImage.background = AppCompatResources.getDrawable(activity!!, R.drawable.checkout_selected)
        (activity as CheckoutActivity).mBinding!!.billingAddressImage1.background = AppCompatResources.getDrawable(activity!!, R.drawable.checkout_selected)
    }

    private fun makeApiCall() {
        val shippingAddressCallback = object : Callback<webkul.opencart.mobikul.model.shippingmethodmodel.ShippingMethod> {
            override fun onResponse(call: Call<webkul.opencart.mobikul.model.shippingmethodmodel.ShippingMethod>,
                                    response: Response<webkul.opencart.mobikul.model.shippingmethodmodel.ShippingMethod>) {
                SweetAlertBox.dissmissSweetAlertBox()
                shippingMethod = response.body()
                if (isAdded) {
                    setShippingMethod(shippingMethod)
                }
            }

            override fun onFailure(call: Call<webkul.opencart.mobikul.model.shippingmethodmodel.ShippingMethod>, t: Throwable) {
            }
        }
        if (shippingMethod != null) {
            if (isAdded) {
                setShippingMethod(shippingMethod)
            }
        }
        if (mAddressID != null) {
            SweetAlertBox().showProgressDialog(activity!!)
            RetrofitCallback.shippingMethodCheckoutCall(activity!!, FUNCTION, mAddressID!!, RetrofitCustomCallback<ShippingMethod>(shippingAddressCallback, activity as CheckoutActivity))
        }
    }

    private fun setGdprSpannable(mobikulGdprShippingMethodDescription: String?) {
        val gdprValue = resources.getString(R.string.gdpr_check_value)
        val ss = SpannableString(gdprValue)
        val clickableSpan = object : ClickableSpan() {
            override fun onClick(textView: View) {
                val mDialog = Dialog(activity!!)
                mDialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
                mDialog.setContentView(R.layout.terms_and_conditions_text)
                val webView = mDialog.findViewById<View>(R.id.webView) as WebView
                webView.settings.displayZoomControls = true
                mDialog.findViewById<View>(R.id.container).layoutParams = RelativeLayout.LayoutParams(
                        webkul.opencart.mobikul.helper.Utils.deviceScreenWidth,
                        webkul.opencart.mobikul.helper.Utils.deviceScrenHeight)
                mDialog.findViewById<View>(R.id.close).setOnClickListener { mDialog.dismiss() }
                try {
                    webView.loadData(mobikulGdprShippingMethodDescription?:"", "text/html; charset=UTF-8", null)
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                mDialog.findViewById<View>(R.id.button3).setOnClickListener { mDialog.dismiss() }
                mDialog.show()
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.isUnderlineText = true
            }
        }
        ss.setSpan(clickableSpan, 32, gdprValue.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        mBinding?.gdprCheckbox?.setText(ss)
        mBinding?.gdprCheckbox?.setMovementMethod(LinkMovementMethod.getInstance())
    }

    private fun setShippingMethod(shippingMethod: webkul.opencart.mobikul.model.shippingmethodmodel.ShippingMethod?) {
        if (shippingMethod!!.shippingMethods != null) {
            if (context != null && AppSharedPreference.getGdprStatus(context!!) == "1" && shippingMethod?.shippingMethods?.gdprStatus == 1) {
                mBinding?.gdprCheckbox?.visibility = View.VISIBLE
                setGdprSpannable(shippingMethod.shippingMethods?.gdprContent)
            } else {
                mBinding?.gdprCheckbox?.visibility = View.GONE
            }
            if (shippingMethod.shippingMethods?.shippingMethods == null) {
                mBinding?.checkoutContinue?.isClickable = false
                mBinding?.errorTv?.visibility = View.VISIBLE
            } else {
                if (shippingMethod.shippingMethods!!.shippingMethods!!.size == 0) {
                    mBinding?.checkoutContinue?.isClickable = false
                    mBinding?.checkoutContinue?.isEnabled = false
                    mBinding?.errorTv?.visibility = View.VISIBLE
                } else {
                    mBinding?.checkoutContinue?.isClickable = true
                    mBinding?.errorTv?.visibility = View.GONE
                    for (i in 0 until shippingMethod.shippingMethods!!.shippingMethods!!.size) {
                        for (j in 0 until shippingMethod.shippingMethods!!.shippingMethods!![i].quote!!.size) {
                            val radio = RadioButton(activity)
                            radio.setPadding(0, 10, 0, 10)
                            radio.text = shippingMethod.shippingMethods!!.shippingMethods!![i].quote!![j].title
                            radio.tag = shippingMethod.shippingMethods!!.shippingMethods!![i].quote!![j].code


                            val child: View = layoutInflater.inflate(R.layout.item_shipping_method, null)
                            child.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                            child.radioButton.text = shippingMethod.shippingMethods!!.shippingMethods!![i].quote!![j].title
                            child.radioButton.tag = shippingMethod.shippingMethods!!.shippingMethods!![i].quote!![j].code
                            child.text.setText(shippingMethod.shippingMethods!!.shippingMethods!![i].quote!![j].text)
                            child.radioButton.setOnCheckedChangeListener(this)


                            mGroup?.addView(child)
                            // mGroup?.setOnCheckedChangeListener(this)
                            /*mGroup?.setOnCheckedChangeListener { group, checkedId ->
                                println(" *************** ")
                                mHandler?.getShippingMethod(group.findViewById<View>(checkedId).tag as String, mBinding!!.comment.text.toString())
                            }*/
                        }
                    }
                }
                if (mBinding!!.shippingMethodLl!!.parent != null) {
                    mBinding!!.shippingMethodLl!!.removeAllViews()
                    mBinding!!.shippingMethodLl!!.addView(mGroup)
                } else {
                    mBinding!!.shippingMethodLl!!.addView(mGroup)
                }
                /* for (i in 0 until shippingMethod.shippingMethods!!.shippingMethods!!.size) {
                     for (j in 0 until shippingMethod.shippingMethods!!.shippingMethods!![i].quote!!.size) {
                         val textView = TextView(activity)
                         textView.textSize = 15f
                         textView.gravity = View.TEXT_ALIGNMENT_TEXT_END
                         val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                         params.setMargins(5, 15, 5, 5)
                         textView.layoutParams = params
                         textView.text = shippingMethod.shippingMethods!!.shippingMethods!![i].quote!![j].text
                         mBinding!!.shippingMethodCostLl!!.addView(textView)
                     }
                 }*/

            }
        }
    }


    override fun getAddressID(id: String) {
        mAddressID = id
        if (id == "guest") {
            mAddressID = null
        }
    }

    override fun getGuestShippingMethod(shippingMethod: webkul.opencart.mobikul.model.shippingmethodmodel.ShippingMethod) {
        this.shippingMethod = shippingMethod
    }

    override fun onPause() {
        super.onPause()
//        shippingMethod = null
    }

    override fun onStop() {
        super.onStop()
        shippingMethod = null
    }

    override fun onCheckedChanged(buttonView: CompoundButton?, isChecked: Boolean) {
        println(" ***************     " + isChecked)
        for (count in 0..(mGroup!!.childCount - 1)) {
            var child = mGroup!!.getChildAt(count)
            var radioBtn: RadioButton = (child as LinearLayout).getChildAt(0) as RadioButton
            radioBtn.isChecked = false
            // ((mGroup!!.getChildAt(0).rootView as FrameLayout).getChildAt(0) as LinearLayout).getChildAt(0).isSelected=false

        }
        if (isChecked) {
            buttonView?.isChecked = true
            mHandler?.getShippingMethod(buttonView?.tag as String, mBinding!!.comment.text.toString())
        }
    }
}
