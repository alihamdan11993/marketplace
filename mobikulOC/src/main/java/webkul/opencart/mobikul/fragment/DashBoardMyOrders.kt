package webkul.opencart.mobikul.fragment

import androidx.databinding.DataBindingUtil
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import java.util.ArrayList

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.adapter.DashBoardMyOrderAdapter
import webkul.opencart.mobikul.adapterModel.DashBoardOrderAdapterModel
import webkul.opencart.mobikul.model.dashboardmyorder.DashboardMyOrder
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.databinding.FragmentDashBoardMyOrdersBinding


class DashBoardMyOrders : androidx.fragment.app.Fragment() {
    var mBinding: FragmentDashBoardMyOrdersBinding? = null
    protected var pageNumber = 1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_dash_board_my_orders, container, false)
        makeApiCall()
        return mBinding!!.root
    }

    private fun makeApiCall() {
        val dashBoardMyOrdersCallback = object : Callback<DashboardMyOrder> {
            override fun onResponse(call: Call<DashboardMyOrder>, response: Response<DashboardMyOrder>) {
                if (response.body()!!.orderData != null) {
                    setData(response.body()!!)
                }

            }

            override fun onFailure(call: Call<DashboardMyOrder>, t: Throwable) {
                t.printStackTrace()
            }
        }
        RetrofitCallback.dashboardMyOrderCall(activity!!, pageNumber.toString(), RetrofitCustomCallback(dashBoardMyOrdersCallback, activity!!))
    }

    private fun setData(body: DashboardMyOrder) {
        val dataHolderArrayList = ArrayList<DashBoardOrderAdapterModel>()
        if (body!!.orderData!!.size != 0) {
            for (i in 0 until body!!.orderData!!.size) {
                dataHolderArrayList.add(DashBoardOrderAdapterModel(activity!!,
                        body!!.orderData!![i].orderId!!,
                        body!!.orderData!![i].name,
                        body!!.orderData!![i].status,
                        body!!.orderData!![i].dateAdded!!,
                        body!!.orderData!![i].products!!,
                        body!!.orderData!![i].total!!))
            }
            if (isAdded)
                mBinding!!.myorderRecylcerview!!.adapter = DashBoardMyOrderAdapter(dataHolderArrayList, activity!!)
            mBinding!!.myorderRecylcerview!!.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(activity)
            mBinding!!.myorderRecylcerview!!.hasFixedSize()
        } else {
            mBinding!!.errorTv.visibility = View.VISIBLE
        }
    }


}// Required empty public constructor
