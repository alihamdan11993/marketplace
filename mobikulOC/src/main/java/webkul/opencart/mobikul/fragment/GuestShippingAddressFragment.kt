package webkul.opencart.mobikul.fragment

import androidx.databinding.DataBindingUtil
import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.content.res.AppCompatResources
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.CheckoutActivity
import webkul.opencart.mobikul.handlers.GuestShippingAddressHandler
import webkul.opencart.mobikul.helper.ResponseHelper
import webkul.opencart.mobikul.callback.GetGuestCheckoutModel
import webkul.opencart.mobikul.model.guestshippingaddressmodel.GuestShippingAddress
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.twoWayBindingModel.GuestCheckoutModel
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.databinding.FragmentGuestShippingAddressBinding

class GuestShippingAddressFragment : androidx.fragment.app.Fragment(), GetGuestCheckoutModel {

    private var mBinding: FragmentGuestShippingAddressBinding? = null
    private var mGuestCheckoutModel: GuestCheckoutModel? = null
    private var mShippingaddressId: String? = null
    private var mCountryID: String? = null
    private var mZoneID: String? = null
    private var mStateDropdown: Spinner? = null
    private var mGuestShippingAddress: GuestShippingAddress? = null
    private val FUNCTION = "saveGuest"
    private var mCountryPosition: Int = 0
    private var mStateId: String? = null
    private var mStatePosition: Int = 0
    private var mCountryId: String? = null
    private val mStateName: String? = null
    private var mHandler: GuestShippingAddressHandler? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_guest_shipping_address, container, false)
        mHandler = GuestShippingAddressHandler(activity!!)
        mBinding!!.handler = mHandler
        mBinding!!.data = GuestCheckoutModel()
        setDrawable()
        mHandler!!.getGuestShippingFragmentBinding(mBinding!!)
        makeApiCall()
        return mBinding!!.root
    }

    private fun setDrawable() {
        val select = AppCompatResources.getDrawable(activity!!, R.drawable.checkout_selected)
        val step5 = AppCompatResources.getDrawable(activity!!, R.drawable.ic_checkout_step_befor_5)
        (activity as CheckoutActivity).mBinding!!.billingAddressImage1.background = select
        (activity as CheckoutActivity).mBinding!!.billingPipeView.setBackgroundColor(Color.parseColor("#1D89E3"))
    }

    private fun makeApiCall() {
        val guestShippingAddressCallback = object : Callback<GuestShippingAddress> {
            override fun onResponse(call: Call<GuestShippingAddress>, response: Response<GuestShippingAddress>) {
                mGuestShippingAddress = response.body()
                SweetAlertBox.dissmissSweetAlertBox()
                if (ResponseHelper.isValidResponse(activity, response, false) && response.body()!!.shippingAddress!!.countryData != null) {
                    val countries = arrayOfNulls<String>(mGuestShippingAddress!!.shippingAddress!!.countryData!!.size)
                    if (mGuestShippingAddress!!.shippingAddress!!.countryId != null) {
                        mCountryId = mGuestShippingAddress!!.shippingAddress!!.countryId
                    }
                    for (i in 0 until mGuestShippingAddress!!.shippingAddress!!.countryData!!.size) {
                        countries[i] = mGuestShippingAddress!!.shippingAddress!!.countryData!![i].name
                        if (mCountryId != null) {
                            if (mCountryId == mGuestShippingAddress!!.shippingAddress!!.countryData!![i].countryId) {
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
                                mCountryId = mGuestShippingAddress!!.shippingAddress!!.countryId
                                mHandler?.getCountryId(mCountryId!!)
                                if (mGuestShippingAddress!!.shippingAddress!!.countryData!![position].zone!!.size != 0) {
                                    val states = arrayOfNulls<String>(mGuestShippingAddress!!.shippingAddress!!.countryData!![position].zone!!.size)
                                    for (i in 0 until mGuestShippingAddress!!.shippingAddress!!.countryData!![position].zone!!.size) {
                                        states[i] = mGuestShippingAddress!!.shippingAddress!!.countryData!![position].zone!![i].name
                                        if (mStateName != null && states[i].equals(mStateName!!, ignoreCase = true))
                                            mStatePosition = i
                                    }

                                    val temp = position
                                    mStateDropdown!!.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                                        override fun onItemSelected(parent: AdapterView<*>, v: View, position: Int, id: Long) {
                                            mStateId = mGuestShippingAddress!!.shippingAddress!!.countryData!![temp].zone!![position].zoneId
                                            mHandler!!.getZoneId(mStateId!!)
                                        }

                                        override fun onNothingSelected(
                                                parent: AdapterView<*>) {
                                            Log.d("jsonErrorStates", "Inside state dropDown")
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

            override fun onFailure(call: Call<GuestShippingAddress>, t: Throwable) {

            }
        }
        if (mGuestCheckoutModel != null && mShippingaddressId != null && mCountryID != null && mZoneID != null) {
            SweetAlertBox().showProgressDialog(activity!!)
            RetrofitCallback.guestCheckoutForShippingAddress(activity!!, mShippingaddressId!!, FUNCTION, mGuestCheckoutModel!!.email, mGuestCheckoutModel!!.telephone,
                    mGuestCheckoutModel!!.fax, mGuestCheckoutModel!!.firstName, mGuestCheckoutModel!!.lastName, mGuestCheckoutModel!!.company, mGuestCheckoutModel!!.address1, mGuestCheckoutModel!!.address2,
                    mGuestCheckoutModel!!.city, mGuestCheckoutModel!!.zip, mCountryID!!, mZoneID!!, RetrofitCustomCallback(guestShippingAddressCallback, activity as CheckoutActivity))
        }
    }

    override fun getGuestCheckoutModel(model: GuestCheckoutModel) {
        this.mGuestCheckoutModel = model
    }

    override fun getShippingAddress(id: String, countryID: String, zoneID: String) {
        mShippingaddressId = id
        this.mCountryID = countryID
        this.mZoneID = zoneID
    }

}
