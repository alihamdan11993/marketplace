package webkul.opencart.mobikul.fragment

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.NewAddressForm
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.adapter.GetAddressAdapter
import webkul.opencart.mobikul.adapterModel.GetAddressAdaperModel
import webkul.opencart.mobikul.databinding.FragmentDashboardMyAddressBinding
import webkul.opencart.mobikul.model.getaddressmodel.GetAddress
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import java.util.*


class DashboardMyAddress : androidx.fragment.app.Fragment() {
    private var addressBinding: FragmentDashboardMyAddressBinding? = null
    internal var REQUEST_CODE_ADDRESS = 1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        addressBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_dashboard_my_address, container, false)
        addressBinding!!.newAddress.setOnClickListener {
            val i = Intent(activity, NewAddressForm::class.java)
            i.putExtra("activity_title", resources.getString(R.string.add_new_add))
            startActivityForResult(i, REQUEST_CODE_ADDRESS)
        }
        addressBinding!!.addrbookContainer.visibility = View.GONE
        makeApiCall()
        return addressBinding!!.root
    }

    private fun makeApiCall() {
        val getAddressCallback = object : Callback<webkul.opencart.mobikul.model.getaddressmodel.GetAddress> {
            override fun onResponse(call: Call<webkul.opencart.mobikul.model.getaddressmodel.GetAddress>, response: Response<webkul.opencart.mobikul.model.getaddressmodel.GetAddress>) {
                if (response.body()?.error != 1) {
                    setData(response.body())
                    addressBinding!!.errorTv!!.visibility = View.GONE
                } else {
                    addressBinding!!.errorTv!!.text = response.body()?.message
                    addressBinding!!.errorTv!!.visibility = View.VISIBLE
                    addressBinding!!.addrbookprogress!!.visibility = View.GONE
                    addressBinding!!.addrbookContainer!!.visibility = View.GONE
                }
            }

            override fun onFailure(call: Call<webkul.opencart.mobikul.model.getaddressmodel.GetAddress>, t: Throwable) {
                t.printStackTrace()
            }
        }
        RetrofitCallback.getAddressCall(activity!!, RetrofitCustomCallback(getAddressCallback, activity!!))
    }

    @SuppressLint("WrongConstant")
    private fun setData(address: GetAddress?) {
        val list = ArrayList<GetAddressAdaperModel>()
        addressBinding!!.addrbookprogress!!.visibility = View.GONE
        addressBinding!!.addrbookContainer!!.visibility = View.VISIBLE
        addressBinding!!.addressLayout.removeAllViews()
        addressBinding!!.addressLayout!!.isNestedScrollingEnabled = false
        if (list.size != 0) {
            list.clear()
        }
        if (address!!.addressData != null) {
            for (i in 0 until address!!.addressData!!.size) {
                list!!.add(GetAddressAdaperModel(address!!.addressData!![i].addressId, address!!.addressData!![i].value!!, address!!.default))
                if (isAdded)
                    addressBinding!!.addressLayout!!.layoutManager =
                            androidx.recyclerview.widget.LinearLayoutManager(activity, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL,
                                    false)
                addressBinding!!.addressLayout!!.adapter = GetAddressAdapter(activity!!, list!!)
            }
        }
    }


}// Required empty public constructor


