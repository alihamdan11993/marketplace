package webkul.opencart.mobikul.fragment

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.content.res.AppCompatResources
import androidx.databinding.DataBindingUtil
import com.google.android.material.bottomsheet.BottomSheetDialog
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.*
import webkul.opencart.mobikul.adapterModel.BottomCheckoutAddressModel
import webkul.opencart.mobikul.callback.GetAddressIdBottomSheet
import webkul.opencart.mobikul.databinding.CheckoutBottomSheetAddressLayoutBinding
import webkul.opencart.mobikul.databinding.CheckoutBottomSheetBinding
import webkul.opencart.mobikul.databinding.FragmentBillingAddressBinding
import webkul.opencart.mobikul.handlers.BillingHandler
import webkul.opencart.mobikul.handlers.CheckoutBottomSheetAddressHandler
import webkul.opencart.mobikul.helper.ResponseHelper
import webkul.opencart.mobikul.helper.Utils
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import java.util.*

class PaymentAddress : androidx.fragment.app.Fragment(), GetAddressIdBottomSheet {
    var mBinding: FragmentBillingAddressBinding? = null
    private val FUNCTION = "paymentAddress"
    private val mNewAddressIntentCode = 101
    private var paymentAddress: webkul.opencart.mobikul.model.paymentaddressmodel.PaymentAddress? = null
    private var mBottomSheetBinding: CheckoutBottomSheetBinding? = null
    private var mSheetDialog: BottomSheetDialog? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val current: Locale = resources.configuration.locale
        println(">>>>>>>>>>>> locale"+current.displayCountry)
        (activity as BaseActivity).setLocale()
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_billing_address, container, false)

        println(">>>>>>>>>>>> locale"+current.displayCountry)
        val handler = BillingHandler(activity!!)
        mBinding?.handler = handler
        val block = AppCompatResources.getDrawable(activity!!, R.drawable.checkout_selected)
        (activity as CheckoutActivity).mBinding?.billingAddressImage?.background = block
        addBottomShee()
        setAddNewAddressListener()
        mBinding?.newaddress?.setOnClickListener { startActivity(Intent(activity, AddrBookActivity::class.java)) }
        mBinding?.shipToThisAddress?.setOnCheckedChangeListener { buttonView, isChecked ->
            if (mBinding?.shipToThisAddress?.isChecked!! && paymentAddress != null) {
                mBinding?.shipToThisAddress?.tag = mBinding?.address?.tag
            }
        }
        makeApiCall()
        return mBinding?.root
    }

    private fun addBottomShee() {
        mBottomSheetBinding = CheckoutBottomSheetBinding.inflate(LayoutInflater.from(activity))
        mSheetDialog = BottomSheetDialog(activity!!)
        mBottomSheetBinding?.bottomLayout?.setOnClickListener { view -> onClickNewAddress(view) }
        mSheetDialog?.setContentView(mBottomSheetBinding?.root!!)
    }

    private fun setAddNewAddressListener() {
        mBinding?.defaultAddress?.setOnClickListener {
            if (paymentAddress != null) {
                if (mBottomSheetBinding?.addressLayout?.parent != null) {
                    mBottomSheetBinding?.addressLayout?.removeAllViews()
                }
                val width = (Utils.deviceScreenWidth / 2.2).toInt()
                for (i in 0 until (paymentAddress?.paymentAddress?.addresses?.size?:0)) {
                    val binding = CheckoutBottomSheetAddressLayoutBinding.inflate(LayoutInflater.from(activity!!))
                    val params = LinearLayout.LayoutParams(width, LinearLayout.LayoutParams.WRAP_CONTENT)
                    binding.root
                    binding.ll.setPadding(10, 10, 10, 10)
                    binding.ll.layoutParams = params
                    params.setMargins(10, 0, 10, 0)
                    binding.data = BottomCheckoutAddressModel(
                            paymentAddress?.paymentAddress?.addresses!![i].address?.firstname?:"" + " " +
                            paymentAddress?.paymentAddress?.addresses!![i].address?.lastname?:"",
                            paymentAddress?.paymentAddress?.addresses!![i].address?.address1?:"" + " ," +
                            paymentAddress?.paymentAddress?.addresses!![i].address?.city?:"" + " ," +
                            paymentAddress?.paymentAddress?.addresses!![i].address?.zone?:"" + " ," +
                            paymentAddress?.paymentAddress?.addresses!![i].address?.country?:"",
                            paymentAddress?.paymentAddress?.addresses!![i].address?.lastname?:"",
                            PaymentAddress::class.java.simpleName,
                            paymentAddress?.paymentAddress?.addresses!![i].address?.postcode?:"",
                            paymentAddress?.paymentAddress?.addresses!![i].addressId?:"",
                            paymentAddress?.paymentAddress?.addresses!![i].address?.zone?:""
                    )
                    binding.handler = CheckoutBottomSheetAddressHandler(activity!!, mSheetDialog!!)
                    binding.root.setPadding(10, 0, 10, 0)
                    mBottomSheetBinding?.addressLayout?.addView(binding.root)
                }
                mSheetDialog?.show()
            }
        }
    }

    private fun makeApiCall() {
        val paymentAddressCallback = object : Callback<webkul.opencart.mobikul.model.paymentaddressmodel.PaymentAddress> {
            override fun onResponse(call: Call<webkul.opencart.mobikul.model.paymentaddressmodel.PaymentAddress>,
                                    response: Response<webkul.opencart.mobikul.model.paymentaddressmodel.PaymentAddress>) {
                paymentAddress = response.body()
                if (ResponseHelper.isValidResponse(activity, response, false)) {
                    if (paymentAddress?.paymentAddress != null) {
                        mBinding!!.handler?.shipingRequired(response.body()?.shippingRequired!!)
                        if (paymentAddress?.paymentAddress?.addresses?.size != 0) {
                            /*setPaymentAddress(paymentAddress?.paymentAddress?.loginData?.firstname,
                                    paymentAddress?.paymentAddress?.loginData?.lastname,
                                    paymentAddress?.paymentAddress?.loginData?.email,
                                    paymentAddress?.paymentAddress?.loginData?.phone,
                                    paymentAddress?.paymentAddress?.addresses!![0].address?.postcode,
                                    paymentAddress?.paymentAddress?.addresses!![0].addressId,
                                    paymentAddress?.paymentAddress?.addresses!![0].address?.address1 + ", " +
                                            paymentAddress?.paymentAddress?.addresses!![0].address?.city + ", " +
                                            paymentAddress?.paymentAddress?.addresses!![0].address?.zone + ", " +
                                            paymentAddress?.paymentAddress?.addresses!![0].address?.country)*/
                            filterDefaultAddress()
                            val paymentAddresslist = ArrayList<String>()
                            val len = paymentAddress?.paymentAddress?.addresses?.size
                            val addressList = paymentAddress?.paymentAddress?.addresses
                            val defaultAddPosition = 0
                            if (paymentAddresslist?.size == 0) {
                                for (i in 0 until len!!) {
                                    paymentAddresslist?.add(paymentAddress?.paymentAddress?.addresses!![i].formatted!!)
                                }
                                val adapter = ArrayAdapter(activity!!, android.R.layout.simple_spinner_dropdown_item, paymentAddresslist)
                                mBinding?.countrySpinner?.adapter = adapter
                            }
                        } else {
                            mBinding?.errorTv?.visibility = View.VISIBLE
                            mBinding?.billingCheckoutContinue?.isClickable = false
                        }
                    }
                }
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onFailure(call: Call<webkul.opencart.mobikul.model.paymentaddressmodel.PaymentAddress>, t: Throwable) {
                SweetAlertBox.dissmissSweetAlertBox()
            }
        }
        Handler().postDelayed(object : Runnable {
            override fun run() {
                SweetAlertBox().showProgressDialog(activity!!)
            }
        }, 100)
        RetrofitCallback.paymentAddressCheckoutCall(activity!!, FUNCTION, RetrofitCustomCallback(paymentAddressCallback, activity as CheckoutActivity))
    }

    fun setPaymentAddress(firstName: String?, lastName: String?, emailAddress: String?, telephone: String?, postCode: String?, tag: String?, address: String) {
        mBinding?.address?.removeAllViews()
        val heading = TextView(activity)
        val customer_name = TextView(activity)
        val email = TextView(activity)
        val phone_number = TextView(activity)
        val checkoutAddress = TextView(activity)
        checkoutAddress.text = address
        heading.text = getString(R.string.default_address)
        heading.textSize = resources.getDimension(R.dimen.heading_extra_small)
        customer_name.text = "$firstName $lastName"
        email.text = emailAddress
        if (telephone != "") {
            phone_number.text = activity?.resources?.getString(R.string.telephone) + " -" + telephone
        } else if (postCode != "") {
            phone_number.text = activity?.resources?.getString(R.string.zip) + " -" + postCode
        } else {
            phone_number.text = ""
        }
        mBinding?.address?.addView(heading)
        mBinding?.address?.addView(customer_name)
        if (!email.equals("")) {
            mBinding?.address?.addView(email)
        }
        if (address != "") {
            mBinding?.address?.addView(checkoutAddress)
        }
        mBinding?.address?.addView(phone_number)
        mBinding?.address?.tag = tag
        mBinding?.shipToThisAddress?.tag = tag
    }

    override fun onPause() {
        super.onPause()
        mBinding?.shipToThisAddress?.isChecked = false
    }


    override fun getAddressIdBottomSheet(firstName: String, lastName: String, emailAddress: String, telephone: String, postCode: String, tag: String) {
        setPaymentAddress(firstName, lastName, emailAddress, telephone, postCode, tag, "")
    }

    fun onClickNewAddress(v: View) {
        val intent = Intent(activity, NewAddressForm::class.java)
        activity?.startActivityForResult(intent, mNewAddressIntentCode)
    }
    private fun filterDefaultAddress() {
        for (model in paymentAddress?.paymentAddress?.addresses!!) {
            if (model.addressId == paymentAddress?.paymentAddress?.addressId) {
                setPaymentAddress("${model.address?.firstname} ", model.address?.lastname, paymentAddress?.paymentAddress?.loginData?.email, "", model.address!!.postcode, model.addressId!!, model.address?.address1!!)
                break;
            }
        }
    }

}


