package webkul.opencart.mobikul.fragment

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import com.google.android.material.bottomsheet.BottomSheetDialog
import androidx.appcompat.content.res.AppCompatResources
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.util.ArrayList
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.*
import webkul.opencart.mobikul.adapterModel.BottomCheckoutAddressModel
import webkul.opencart.mobikul.handlers.CheckoutBottomSheetAddressHandler
import webkul.opencart.mobikul.handlers.ShippingAddressHandler
import webkul.opencart.mobikul.helper.Utils
import webkul.opencart.mobikul.callback.BillingAddressId
import webkul.opencart.mobikul.callback.GetAddressIdBottomSheet
import webkul.opencart.mobikul.model.shippingaddressmodel.Address
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.databinding.CheckoutBottomSheetAddressLayoutBinding
import webkul.opencart.mobikul.databinding.CheckoutBottomSheetBinding
import webkul.opencart.mobikul.databinding.FragmentShippingAddressBinding
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.model.shippingaddressmodel.ShippingAddress
import webkul.opencart.mobikul.utils.AppSharedPreference


class ShippingAddress : androidx.fragment.app.Fragment(), BillingAddressId, GetAddressIdBottomSheet {

    private val FUNCTION = "shippingAddress"
    private var mBinding: FragmentShippingAddressBinding? = null
    private var id: String? = null
    private var countrySpinner: Spinner? = null
    private var spinnerList: ArrayList<String>? = null
    private var addAddress: androidx.cardview.widget.CardView? = null
    private var list: MutableList<Address>? = null
    private var handler: ShippingAddressHandler? = null
    private var bottomSheetBinding: CheckoutBottomSheetBinding? = null
    private var sheetDialog: BottomSheetDialog? = null
    private var newAddress: TextView? = null
    private val newAddressIntent = 101
    private var shippingAddress: webkul.opencart.mobikul.model.shippingaddressmodel.ShippingAddress? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = FragmentShippingAddressBinding.inflate(inflater, container, false)
        list = ArrayList()
        handler = ShippingAddressHandler(activity!!)
        handler!!.setBinding(mBinding!!)
        countrySpinner = mBinding!!.countrySpinner
        mBinding?.handler = handler
        addAddress = mBinding?.newaddress
        addAddress?.setOnClickListener { startActivity(Intent(activity, AddrBookActivity::class.java)) }
        setDrawbale()
        newAddress = mBinding!!.defaultAddress
        bottomSheetBinding = CheckoutBottomSheetBinding.inflate(LayoutInflater.from(activity))
        sheetDialog = BottomSheetDialog(activity!!)
        sheetDialog?.setContentView(bottomSheetBinding!!.root)
        bottomSheetBinding?.bottomLayout?.setOnClickListener { view -> onClickNewAddress(view) }
        addNewAddressListener()
        makeApiCall()
        return mBinding!!.root
    }

    private fun addNewAddressListener() {
        newAddress?.setOnClickListener {
            if (shippingAddress != null) {
                if (bottomSheetBinding!!.addressLayout.parent != null) {
                    bottomSheetBinding!!.addressLayout.removeAllViews()
                }
                val width = (Utils.deviceScreenWidth / 2.2).toInt()
                for (i in 0 until shippingAddress!!.shippingAddress!!.addresses!!.size) {
                    val binding = CheckoutBottomSheetAddressLayoutBinding.inflate(LayoutInflater.from(activity!!))
                    val params = LinearLayout.LayoutParams(width, LinearLayout.LayoutParams.WRAP_CONTENT)
                    binding.root
                    binding.ll.setPadding(10, 10, 10, 10)
                    binding.ll.layoutParams = params
                    params.setMargins(10, 0, 10, 0)
                    binding.data = BottomCheckoutAddressModel(
                            shippingAddress!!.shippingAddress!!.addresses!![i].address!!.firstname + " " +
                                    shippingAddress!!.shippingAddress!!.addresses!![i].address!!.lastname,
                            shippingAddress!!.shippingAddress!!.addresses!![i].address!!.address1 + " ," +
                                    shippingAddress!!.shippingAddress!!.addresses!![i].address!!.city + " ," +
                                    shippingAddress!!.shippingAddress!!.addresses!![i].address!!.zone + " ," +
                                    shippingAddress!!.shippingAddress!!.addresses!![i].address!!.country,
                            shippingAddress!!.shippingAddress!!.addresses!![i].address!!.lastname,
                            ShippingMethod::class.java.simpleName,
                            shippingAddress!!.shippingAddress!!.addresses!![i].address!!.postcode,
                            shippingAddress!!.shippingAddress!!.addresses!![i].addressId,
                            shippingAddress!!.shippingAddress!!.addresses!![i].address!!.zone
                    )
                    binding.handler = CheckoutBottomSheetAddressHandler(activity!!, sheetDialog!!)
                    binding.root.setPadding(10, 0, 10, 0)
                    bottomSheetBinding!!.addressLayout.addView(binding.root)
                }
                sheetDialog!!.show()
            }
        }
    }

    private fun setDrawbale() {
        val select = AppCompatResources.getDrawable(activity!!, R.drawable.checkout_selected)
        (activity as CheckoutActivity).mBinding?.billingPipeView?.setBackgroundColor(Color.parseColor("#1D89E3"))
        (activity as CheckoutActivity).mBinding?.billingAddressImage1?.background = select
    }

    private fun makeApiCall() {
        val shippingAddressCallback = object : Callback<webkul.opencart.mobikul.model.shippingaddressmodel.ShippingAddress> {
            override fun onResponse(call: Call<webkul.opencart.mobikul.model.shippingaddressmodel.ShippingAddress>, response: Response<webkul.opencart.mobikul.model.shippingaddressmodel.ShippingAddress>) {
                if (activity != null) {
                    spinnerList = ArrayList()
                    shippingAddress = response.body()
                    if (response.body()!!.shippingAddress != null) {
                        if (response.body()!!.shippingAddress!!.addresses != null) {
                            list!!.addAll(response.body()!!.shippingAddress!!.addresses!!)
                            /*setPaymentAddress(response.body()!!.shippingAddress!!.addresses!![0].address!!.firstname,
                                    response.body()!!.shippingAddress!!.addresses!![0].address!!.lastname,
                                    response.body()!!.shippingAddress!!.addresses!![0].address!!.address1, "",
                                    response.body()!!.shippingAddress!!.addresses!![0].address!!.postcode,
                                    response.body()!!.shippingAddress!!.addresses!![0].address!!.addressId,
                                    response.body()!!.shippingAddress!!.addresses!![0].address!!.city + ", " +
                                            response.body()!!.shippingAddress!!.addresses!![0].address!!.zone + ", " +
                                            response.body()!!.shippingAddress!!.addresses!![0].address!!.country)*/
                            filterDefaultAddress()
                            if (spinnerList!!.size == 0) {
                                for (i in list!!.indices) {
                                    spinnerList!!.add(response.body()!!.shippingAddress!!.addresses!![i].formatted!!)
                                }
                                val adapter = ArrayAdapter(activity!!, android.R.layout.simple_spinner_dropdown_item, spinnerList!!)
                                countrySpinner!!.adapter = adapter
                            }
                        }
                    }
                }
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onFailure(call: Call<webkul.opencart.mobikul.model.shippingaddressmodel.ShippingAddress>, t: Throwable) {

            }
        }
        if (id != null) {
            SweetAlertBox().showProgressDialog(activity!!)
            RetrofitCallback.shippingAddressCheckoutCall(activity!!, FUNCTION, id!!, RetrofitCustomCallback<ShippingAddress>(shippingAddressCallback, activity as CheckoutActivity))
        }
    }

    fun setPaymentAddress(firstName: String?, lastName: String?,
                          emailAddress: String?, telephone: String,
                          postCode: String?, tag: String?, address: String) {
        mBinding!!.address.removeAllViews()
        val heading = TextView(activity)
        val customer_name = TextView(activity)
        val email = TextView(activity)
        val checkoutAddress = TextView(activity)
        checkoutAddress.text = address
        val phone_number = TextView(activity)
        heading.text = getString(R.string.default_address)
        heading.textSize = resources.getDimension(R.dimen.heading_extra_small)
        customer_name.text = "$firstName $lastName"
        email.text = emailAddress
        if (telephone != "") {
            phone_number.text = activity!!.resources.getString(R.string.telephone) + " -" + telephone
        } else {
            phone_number.text = activity!!.resources.getString(R.string.zip) + " -" + postCode
        }
        mBinding!!.address.addView(heading)
        mBinding!!.address.addView(customer_name)
        if (!email.equals("")) {
            mBinding!!.address.addView(email)
        }
        if (address != "") {
            mBinding!!.address.addView(checkoutAddress)
        }
        mBinding!!.address.addView(phone_number)
        handler!!.getAddressResponse(tag!!)
    }

    override fun getAddressID(id: String) {
        this.id = id
    }

    override fun getGuestShippingMethod(shippingMethod: webkul.opencart.mobikul.model.shippingmethodmodel.ShippingMethod) {

    }

    override fun getAddressIdBottomSheet(firstName: String, lastName: String, emailAddress: String, telephone: String, postCode: String, tag: String) {
        setPaymentAddress(firstName, lastName, emailAddress, telephone, postCode, tag, "")
    }

    fun onClickNewAddress(v: View) {
        val intent = Intent(activity, NewAddressForm::class.java)
        activity!!.startActivityForResult(intent, newAddressIntent)
    }

    private fun filterDefaultAddress() {
        for (model in shippingAddress?.shippingAddress?.addresses!!) {
            if (model.addressId == shippingAddress?.shippingAddress?.addressId) {
                setPaymentAddress("${model.address?.firstname} ", model.address?.lastname, AppSharedPreference.getcustomerEmail(requireContext(), Constant.CUSTOMER_SHARED_PREFERENCE_NAME), "", model.address!!.postcode,
                        model.addressId!!, model.address?.address1!!)
                break
            }
        }
    }

}
