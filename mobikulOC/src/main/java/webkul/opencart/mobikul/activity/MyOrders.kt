package webkul.opencart.mobikul.activity

import android.content.Context
import android.content.res.Resources
import androidx.databinding.DataBindingUtil
import android.net.ConnectivityManager
import android.os.Bundle
import android.view.Menu
import android.view.View
import android.widget.Toast

import java.util.ArrayList

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.adapter.DashBoardMyOrderAdapter
import webkul.opencart.mobikul.adapterModel.DashBoardOrderAdapterModel
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.model.dashboardmyorder.DashboardMyOrder
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.databinding.ActivityMyOrdersBinding
import webkul.opencart.mobikul.helper.setToolbar

class MyOrders : BaseActivity() {
    private var mBinding: ActivityMyOrdersBinding? = null
    protected var pageNumber = 1
    private var mAdapter: DashBoardMyOrderAdapter? = null
    protected var mToast: Toast? = null
    private var mLoading = false
    private var mProductTotal: Int = 0
    private var mTotalItems: Int = 0

    fun checkConn(): Boolean {
        val conMgr = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        return !(netInfo == null || !netInfo.isConnected || !netInfo.isAvailable)
    }

    override fun onBackPressed() {
        overridePendingTransition(R.anim.nothing, R.anim.fadeout)
        super.onBackPressed()
        this.finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_my_orders)
        setToolbar(mBinding?.toolbar?.findViewById(R.id.toolbar), getString(R.string.myorder_action_title), true)
        makeApiCall()
    }


    private fun makeApiCall() {
        val dashBoardMyOrdersCallback = object : Callback<DashboardMyOrder> {
            override fun onResponse(call: Call<DashboardMyOrder>, response: Response<DashboardMyOrder>) {
                mBinding?.progressBar?.visibility = View.GONE
                if (response.body()?.error!! == 1) {
                    mBinding?.errorTv?.visibility = View.VISIBLE
                } else if (response.body()?.error == 0) {
                    if (response.body()?.orderData != null) {
                        mBinding!!.errorTv.visibility = View.GONE
                        val dataHolderArrayList = ArrayList<DashBoardOrderAdapterModel>()
                        for (i in 0 until response.body()!!.orderData!!.size) {
                            dataHolderArrayList.add(DashBoardOrderAdapterModel(this@MyOrders,
                                    response.body()!!.orderData!![i].orderId!!,
                                    response.body()!!.orderData!![i].name,
                                    response.body()!!.orderData!![i].status,
                                    response.body()!!.orderData!![i].dateAdded!!,
                                    response.body()!!.orderData!![i].products!!,
                                    response.body()!!.orderData!![i].total!!))
                        }
                        mAdapter = DashBoardMyOrderAdapter(dataHolderArrayList, this@MyOrders)
                        mBinding?.myorderRecylcerview!!.adapter = mAdapter
                        mBinding?.myorderRecylcerview!!.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@MyOrders)
                        mBinding?.myorderRecylcerview!!.addOnScrollListener(ScrollListener)
                        mTotalItems = mTotalItems + response.body()!!.orderData!!.size
                        mProductTotal = Integer.parseInt(response.body()!!.orderTotals!!)
                    } else {
                        mBinding?.errorTv?.visibility = View.VISIBLE
                    }
                }

            }

            override fun onFailure(call: Call<DashboardMyOrder>, t: Throwable) {

            }
        }
        if (!checkConn()) {
            showDialog(this)
        } else {
            RetrofitCallback.dashboardMyOrderCall(this@MyOrders,
                    pageNumber.toString(),
                    RetrofitCustomCallback(dashBoardMyOrdersCallback, this@MyOrders))
        }
    }

    private val ScrollListener = object : androidx.recyclerview.widget.RecyclerView.OnScrollListener() {

        override fun onScrolled(recyclerView: androidx.recyclerview.widget.RecyclerView, dx: Int, dy: Int) {
            super.onScrolled(recyclerView, dx, dy)
            var lastCompletelyVisibleItemPosition = 0

            try {
                lastCompletelyVisibleItemPosition = (recyclerView!!.layoutManager as androidx.recyclerview.widget.LinearLayoutManager).findLastVisibleItemPosition()
            } catch (exception: Exception) {
                lastCompletelyVisibleItemPosition = (recyclerView!!.layoutManager as androidx.recyclerview.widget.GridLayoutManager).findLastVisibleItemPosition()
            }

            try {
                if (mToast != null)
                    mToast!!.setText((lastCompletelyVisibleItemPosition + 1).toString() + resources.getString(R.string.of_toast_for_no_of_item) + mProductTotal)
                else
                    mToast = Toast.makeText(this@MyOrders, (lastCompletelyVisibleItemPosition + 1).toString() + resources.getString(R.string.of_toast_for_no_of_item) + mProductTotal, Toast.LENGTH_SHORT)
            } catch (e1: Resources.NotFoundException) {
                e1.printStackTrace()
            }

            if (dy > 5) {
                mToast!!.show()
            }

            try {
                if (lastCompletelyVisibleItemPosition == mTotalItems - 1 && mTotalItems < mProductTotal) {
                    if (!mLoading) {
                        mLoading = true
                        pageNumber++
                        setLazyLoad()

                    }
                }
            } catch (e: NumberFormatException) {
                e.printStackTrace()
            }

        }
    }

    private fun setLazyLoad() {
        val callback = object : Callback<DashboardMyOrder> {
            override fun onResponse(call: Call<DashboardMyOrder>, response: Response<DashboardMyOrder>) {
                SweetAlertBox.sweetAlertDialog!!.dismissWithAnimation()
                if (response.body()!!.error == 1) {
                    mBinding!!.errorTv.visibility = View.VISIBLE
                } else if (response.body()!!.error == 0) {
                    if (response.body()!!.orderData != null) {
                        mBinding!!.errorTv.visibility = View.GONE
                        val dataHolderArrayList = ArrayList<DashBoardOrderAdapterModel>()
                        for (i in 0 until response.body()!!.orderData!!.size) {
                            dataHolderArrayList.add(DashBoardOrderAdapterModel(this@MyOrders,
                                    response.body()?.orderData!![i].orderId!!,
                                    response.body()?.orderData!![i].name,
                                    response.body()?.orderData!![i].status,
                                    response.body()?.orderData!![i].dateAdded!!,
                                    response.body()?.orderData!![i].products!!,
                                    response.body()?.orderData!![i].total!!))
                        }
                        mAdapter?.addAll(dataHolderArrayList)
                        mAdapter?.notifyDataSetChanged()
                        mTotalItems = mTotalItems + response.body()!!.orderData!!.size
                        mProductTotal = Integer.parseInt(response.body()!!.orderTotals!!)
                        mLoading = false
                    } else {
                        mBinding?.errorTv?.visibility = View.VISIBLE
                    }
                }
            }

            override fun onFailure(call: Call<DashboardMyOrder>, t: Throwable) {
                t.printStackTrace()
            }
        }
        SweetAlertBox().showProgressDialog(this@MyOrders)
        RetrofitCallback.dashboardMyOrderCall(this@MyOrders,
                pageNumber.toString(),
                RetrofitCustomCallback(callback, this@MyOrders))
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.action_bell).isVisible = false
        return super.onPrepareOptionsMenu(menu)
    }
}
