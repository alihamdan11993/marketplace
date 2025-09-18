package webkul.opencart.mobikul.fragment

import android.os.Bundle
import androidx.appcompat.content.res.AppCompatResources
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.RadioGroup
import android.widget.Spinner
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.CheckoutActivity
import webkul.opencart.mobikul.handlers.GuestCheckoutHandler
import webkul.opencart.mobikul.helper.ResponseHelper
import webkul.opencart.mobikul.model.guestcheckoutmodel.GuestCheckout
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.twoWayBindingModel.GuestCheckoutModel
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.databinding.FragmentGuestBinding


class GuestFragment : androidx.fragment.app.Fragment() {
    var mBinding: FragmentGuestBinding? = null
    private val FUNCTION = "guest"
    private var mGuestCheckoutModel: GuestCheckout? = null
    private var mStatePosition: Int = 0
    private val mStateName: String? = null
    private var mStateDropdown: Spinner? = null
    private var mCountryPosition: Int = 0
    private var country_id: String? = null
    private var mStateId: String? = null
    private var mIsSubscribeRadioGrp: RadioGroup? = null
    private var mGuestCheckoutHandler: GuestCheckoutHandler? = null
    private var mCountryId: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mBinding = FragmentGuestBinding.inflate(LayoutInflater.from(activity), container, false)
        mIsSubscribeRadioGrp = mBinding!!.isSubscribed
        mGuestCheckoutHandler = GuestCheckoutHandler(activity!!)
        mBinding!!.handler = mGuestCheckoutHandler
        val select = AppCompatResources.getDrawable(activity!!, R.drawable.checkout_selected)
        (activity as CheckoutActivity).mBinding!!.billingAddressImage.background = select
        mBinding!!.data = GuestCheckoutModel()
        mGuestCheckoutHandler!!.getBinding(mBinding!!)
        mIsSubscribeRadioGrp!!.setOnCheckedChangeListener { group, checkedId ->
            if (group.checkedRadioButtonId == mBinding!!.yes.id) {
                mGuestCheckoutHandler!!.getShippingAddress("1")
            } else if (group.checkedRadioButtonId == mBinding!!.no.id) {
                mGuestCheckoutHandler!!.getShippingAddress("0")
            }
        }
        if (mIsSubscribeRadioGrp!!.checkedRadioButtonId == mBinding!!.yes.id) {
            mGuestCheckoutHandler!!.getShippingAddress("1")
        }
        makeApiCall()
        return mBinding?.root
    }

    private fun makeApiCall() {
        val guestCheckoutCallback = object : Callback<GuestCheckout> {
            override fun onResponse(call: Call<GuestCheckout>, response: Response<GuestCheckout>) {
                SweetAlertBox.dissmissSweetAlertBox()
                mGuestCheckoutModel = response.body()
                if (ResponseHelper.isValidResponse(activity, response, false)) {
                    val countries = arrayOfNulls<String>(response.body()!!.guest!!.countryData!!.size)
                    if (response.body()!!.guest!!.countryId != null) {
                        mCountryId = response.body()!!.guest!!.countryId
                    }
                    for (i in 0 until response.body()!!.guest!!.countryData!!.size) {
                        countries[i] = response.body()!!.guest!!.countryData!![i].name
                        if (mCountryId != null) {
                            if (mCountryId == response.body()!!.guest!!.countryData!![i].countryId) {
                                mCountryPosition = i
                            }
                        }
                    }
                    val dropdown = mBinding!!.countrySpinner
                    mStateDropdown = mBinding!!.statesSpinner
                    val adapter = ArrayAdapter<String>(activity!!, android.R.layout.simple_spinner_dropdown_item, countries)
                    dropdown.adapter = adapter
                    dropdown.setSelection(mCountryPosition)
                    dropdown.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {

                        override fun onItemSelected(parent: AdapterView<*>, v: View, position: Int, id: Long) {
                            try {
                                country_id = mGuestCheckoutModel!!.guest!!.countryId
                                mGuestCheckoutHandler?.getCountryId(country_id!!)
                                if (mGuestCheckoutModel!!.guest!!.countryData!![position].zone!!.size != 0) {
                                    val states = arrayOfNulls<String>(mGuestCheckoutModel!!.guest!!.countryData!![position].zone!!.size)
                                    for (i in 0..mGuestCheckoutModel!!.guest!!.countryData!![position].zone!!.size - 1) {
                                        states[i] = mGuestCheckoutModel!!.guest!!.countryData!![position].zone!![i].name
                                        if (mStateName != null && states[i].equals(mStateName!!, ignoreCase = true))
                                            mStatePosition = i
                                    }
                                    val temp = position
                                    mStateDropdown!!.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                                        override fun onItemSelected(parent: AdapterView<*>, v: View, position: Int, id: Long) {
                                            mStateId = mGuestCheckoutModel!!.guest!!.countryData!![temp].zone!![position].zoneId
                                            mGuestCheckoutHandler!!.getZoneId(mStateId!!)
                                        }

                                        override fun onNothingSelected(
                                                parent: AdapterView<*>) {
                                        }
                                    }
                                    val adapter = ArrayAdapter<String>(activity!!, android.R.layout.simple_spinner_dropdown_item, states)
                                    mStateDropdown!!.adapter = adapter
                                    mStateDropdown!!.setSelection(mStatePosition)
                                    mStatePosition = 0
                                } else {
                                    val states = arrayOf("None")
                                    val adapter = ArrayAdapter(activity!!, android.R.layout.simple_spinner_dropdown_item, states)
                                    mStateDropdown!!.adapter = adapter
                                    mStateId = "0"
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                                Log.d("Error", "Inside dropDown$e")
                            }

                        }

                        override fun onNothingSelected(parent: AdapterView<*>) {
                            // TODO Auto-generated method stub
                        }
                    }
                }


            }

            override fun onFailure(call: Call<GuestCheckout>, t: Throwable) {
                SweetAlertBox.dissmissSweetAlertBox()
            }
        }
        SweetAlertBox().showProgressDialog(activity!!)
        RetrofitCallback.guestCheckoutCall(activity!!, FUNCTION, RetrofitCustomCallback(guestCheckoutCallback, activity as CheckoutActivity))
    }

}
