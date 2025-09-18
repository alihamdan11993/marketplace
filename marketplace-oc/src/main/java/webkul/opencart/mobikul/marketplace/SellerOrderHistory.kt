package webkul.opencart.mobikul.marketplace

import android.app.Activity
import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Context
import android.content.Intent
import androidx.databinding.DataBindingUtil
import android.graphics.drawable.LayerDrawable
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ProgressBar

import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Calendar
import java.util.Locale

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.adapter.SellerOrderAdapter
import webkul.opencart.mobikul.adapterModel.SellerOrderAdapterModel
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.LoginActivity
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.model.sellerordermodel.SellerOrder
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.Utils
import webkul.opencart.mobikul.databinding.ActivityMyorderBinding
import webkul.opencart.mobikul.helper.setToolbar
import webkul.opencart.mobikul.marketplace.databinding.ActivitySellerOrderFilterBinding
import webkul.opencart.mobikul.utils.AppSharedPreference
import java.lang.Exception

class SellerOrderHistory : BaseActivity(), View.OnClickListener {
    var orderFilterArray: Array<String>? = arrayOf("", "", "", "")
    protected var pageNumber = 1
    private var spinner: ProgressBar? = null
    private var mTotalItems = 0
    private var mBinding: ActivityMyorderBinding? = null
    private var mOrderRv: androidx.recyclerview.widget.RecyclerView? = null
    private var sellerOrderAdapter: SellerOrderAdapter? = null
    private var mOrderArrayList: ArrayList<SellerOrderAdapterModel>? = null
    private var dialog: Dialog? = null
    private var filterButton: Button? = null
    private var orderStatus: ArrayList<String>? = null
    private var filterOrder = ""
    private var filterDate = ""
    private var filterName = ""
    private var filterStatus = ""
    private var totalOrder: Int = 0
    private var mLoading = false


    override fun onBackPressed() {
        overridePendingTransition(webkul.opencart.mobikul.R.anim.nothing, R.anim.fadeout)
        super.onBackPressed()
    }

    override fun onResume() {
        if (itemCart != null) {
            val customerDataShared = getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Context.MODE_PRIVATE)
            val icon = itemCart!!.icon as LayerDrawable
            Utils.setBadgeCount(this, icon, customerDataShared.getString("cartItems", "0")?.toString()?:"")
        }
        super.onResume()
    }

    private fun refreshLayout() {
        mBinding!!.myorderprogress.visibility = View.VISIBLE
        mBinding!!.myorderContainer.visibility = View.GONE
        makeApiCall()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isOnline()
        if (!isInternetAvailable) {
            showDialog(this)
        } else {
            mBinding = DataBindingUtil.setContentView(this, R.layout.activity_myorder)
            setToolbar(mBinding!!.toolbar?.findViewById(R.id.toolbar),getString(R.string.seller_order),true)
            filterButton = mBinding!!.sellerOrderFilter
            filterButton!!.setOnClickListener(this)
            val myorderContainer = mBinding!!.myorderContainer
            myorderContainer.visibility = View.GONE
            shared = getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Context.MODE_PRIVATE)
            mBinding!!.myorderheading.visibility = View.GONE
            if (!AppSharedPreference.isLogin(this)) {
                val intent = Intent(this, LoginActivity::class.java)
                this.startActivity(intent)
            }
            makeApiCall()
        }
    }

    private fun makeApiCall() {
        val sellerOrderCallback = object : Callback<SellerOrder> {
            override fun onResponse(call: Call<SellerOrder>, response: Response<SellerOrder>) {
                try {

                    mOrderArrayList = ArrayList()
                    SweetAlertBox.dissmissSweetAlertBox()
                    if (mOrderArrayList!!.size != 0) {
                        mOrderArrayList!!.clear()
                    }
                    if (response.body()!!.error != 1) {
                        if (response.body()!!.data!!.orders!!.size != 0) {
                            mBinding!!.sellerOrderFilter.visibility = View.VISIBLE
                            mBinding!!.errorTv.visibility = View.GONE
                            mBinding!!.myorderLayout.visibility = View.VISIBLE
                            orderStatus = ArrayList()
                            for (i in 0 until response.body()!!.data!!.orders!!.size) {
                                mOrderArrayList!!.add(SellerOrderAdapterModel(response.body()!!.data!!.orders!![i].orderId,
                                        response.body()!!.data!!.orders!![i].orderstatus, response.body()!!.data!!.orders!![i].dateAdded,
                                        response.body()!!.data!!.orders!![i].productname,
                                        response.body()!!.data!!.orders!![i].name,
                                        response.body()!!.data!!.orders!![i].total))
                            }
                            totalOrder = response.body()!!.data!!.orderTotals!!
                            mTotalItems = response.body()!!.data!!.orders!!.size
                            orderStatus!!.add(getString(R.string.status))
                            response.body()!!.data!!.orderStatuses?.let {
                                for (i in 0 until it.size) {
                                    it[i].name?.let { orderStatus!!.add(it) }
                                }
                            }
                            sellerOrderAdapter = SellerOrderAdapter(this@SellerOrderHistory, mOrderArrayList!!)
                            mOrderRv = mBinding!!.myorderLayout
                            mOrderRv!!.adapter = sellerOrderAdapter
                            mOrderRv!!.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@SellerOrderHistory, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
                            mOrderRv!!.addOnScrollListener(object : androidx.recyclerview.widget.RecyclerView.OnScrollListener() {
                                override fun onScrolled(recyclerView: androidx.recyclerview.widget.RecyclerView, dx: Int, dy: Int) {
                                    super.onScrolled(recyclerView, dx, dy)
                                    val lastCompletelyVisibleItemPosition = (recyclerView.layoutManager as androidx.recyclerview.widget.LinearLayoutManager).findLastVisibleItemPosition()
                                    if (lastCompletelyVisibleItemPosition == mTotalItems - 1 && mTotalItems < totalOrder) {
                                        if (!mLoading) {
                                            mLoading = true
                                            pageNumber++
                                            makeLazyCall()
                                        }
                                    }
                                }
                            })
                        } else {
                            mBinding!!.sellerOrderFilter.visibility = View.GONE
                            mBinding!!.errorTv.visibility = View.VISIBLE
                            mBinding!!.myorderLayout.visibility = View.GONE
                        }
                        spinner = mBinding!!.myorderprogress
                        spinner!!.visibility = View.GONE
                        val myorderContainer = mBinding!!.myorderContainer
                        myorderContainer.visibility = View.VISIBLE
                    }
                } catch (ex:Exception) {
                    ex.printStackTrace()
                }
            }

            override fun onFailure(call: Call<SellerOrder>, t: Throwable) {

            }
        }
        RetrofitCallback.getSellerOrderCall(this@SellerOrderHistory, pageNumber.toString(),
                filterOrder, filterDate, filterName,
                filterStatus,
                RetrofitCustomCallback(sellerOrderCallback, this@SellerOrderHistory))
    }

    private fun makeLazyCall() {
        val sellerOrderCallback = object : Callback<SellerOrder> {
            override fun onResponse(call: Call<SellerOrder>, response: Response<SellerOrder>) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response.body()!!.data!!.orders!!.size != 0) {
                    mTotalItems = mTotalItems + response.body()!!.data!!.orders!!.size
                    val list = ArrayList<SellerOrderAdapterModel>()
                    for (i in 0 until response.body()!!.data!!.orders!!.size) {
                        list.add(SellerOrderAdapterModel(response.body()!!.data!!.orders!![i].orderId,
                                response.body()!!.data!!.orders!![i].orderstatus, response.body()!!.data!!.orders!![i].dateAdded,
                                response.body()!!.data!!.orders!![i].productname,
                                response.body()!!.data!!.orders!![i].name,
                                response.body()!!.data!!.orders!![i].total))
                    }
                    mLoading = false
                    sellerOrderAdapter!!.addAll(list)
                }
            }

            override fun onFailure(call: Call<SellerOrder>, t: Throwable) {
                SweetAlertBox.dissmissSweetAlertBox()
            }
        }
        SweetAlertBox.instance.showProgressDialog(this)
        RetrofitCallback.getSellerOrderCall(this@SellerOrderHistory, pageNumber.toString(),
                filterOrder, filterDate, filterName,
                filterStatus,
                RetrofitCustomCallback(sellerOrderCallback, this@SellerOrderHistory))
    }

    override fun onStop() {
        pageNumber = 1
        super.onStop()
    }

    public override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == 1) {
            if (resultCode == Activity.RESULT_OK) {
                Log.d("mAdapterList", data!!.toString() + "")
                if (data != null && data.extras != null && data.extras!!.containsKey("orderFilterArray")) {
                    orderFilterArray = data.extras!!.getStringArray("orderFilterArray")
                } else
                    orderFilterArray = arrayOf("", "", "", "")
            }
        }
        if (resultCode == 222) {
            refreshLayout()
        }
    }

    override fun onClick(view: View) {
        val id = view.id
        if (id == mBinding!!.sellerOrderFilter.id) {
            val orderFilterBinding = ActivitySellerOrderFilterBinding.inflate(LayoutInflater.from(this@SellerOrderHistory))
            dialog = Dialog(this@SellerOrderHistory)
            setdialoginContent(orderFilterBinding, dialog!!)
            dialog!!.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog!!.window!!.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE or WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            dialog!!.setContentView(orderFilterBinding.root)
            dialog?.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT)
            dialog!!.show()
        }
    }

    private fun setdialoginContent(orderFilterBinding: ActivitySellerOrderFilterBinding, dialog: Dialog) {
        val fromDate = orderFilterBinding.fromDate
        val orderStatusSpinner = orderFilterBinding.orderStatusSpinner
        val orderId = orderFilterBinding.orderId
        val customerName = orderFilterBinding.customer
        val reset: Button
        val submit: Button
        val orderStatusAdapter = ArrayAdapter(this@SellerOrderHistory,
                android.R.layout.simple_spinner_dropdown_item, orderStatus!!)
        orderStatusSpinner.adapter = orderStatusAdapter
        orderStatusSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(adapterView: AdapterView<*>, view: View, i: Int, l: Long) {
                orderStatusSpinner.tag = i
            }

            override fun onNothingSelected(adapterView: AdapterView<*>) {

            }
        }
        setPreviousData(orderFilterBinding)
        val resetDate = orderFilterBinding.resetDate
        resetDate.setOnClickListener { fromDate.setText("") }
        reset = orderFilterBinding.reset
        submit = orderFilterBinding.submit
        val myCalendar1 = Calendar.getInstance()
        val date1 = DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
            myCalendar1.set(Calendar.YEAR, year)
            myCalendar1.set(Calendar.MONTH, monthOfYear)
            myCalendar1.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            val myFormat = "yyyy-MM-dd"
            val sdf = SimpleDateFormat(myFormat, Locale.US)
            fromDate.setText(sdf.format(myCalendar1.time))
        }

        fromDate.setOnClickListener {
            DatePickerDialog(this@SellerOrderHistory, R.style.AlertDialogTheme, date1, myCalendar1.get(Calendar.YEAR),
                    myCalendar1.get(Calendar.MONTH), myCalendar1.get(Calendar.DAY_OF_MONTH)).show()
        }

        reset.setOnClickListener {
            orderId.setText("")
            fromDate.setText("")
            customerName.setText("")
            orderStatusSpinner.setSelection(0)
            filterOrder = ""
            filterDate = ""
            filterName = ""
            filterStatus = getString(R.string.status)
        }

        val sellerOrderCallback = object : Callback<SellerOrder> {
            override fun onResponse(call: Call<SellerOrder>, response: Response<SellerOrder>) {
                mOrderArrayList = ArrayList()
                SweetAlertBox.dissmissSweetAlertBox()
                if (mOrderArrayList!!.size != 0) {
                    mOrderArrayList!!.clear()
                }
                if (response.body()!!.data!!.orders!!.size != 0) {
                    mBinding!!.sellerOrderFilter.visibility = View.VISIBLE
                    mBinding!!.errorTv.visibility = View.GONE
                    mBinding!!.myorderLayout.visibility = View.VISIBLE
                    orderStatus = ArrayList()
                    for (i in 0 until response.body()!!.data!!.orders!!.size) {
                        mOrderArrayList!!.add(SellerOrderAdapterModel(response.body()!!.data!!.orders!![i].orderId,
                                response.body()!!.data!!.orders!![i].orderstatus, response.body()!!.data!!.orders!![i].dateAdded,
                                response.body()!!.data!!.orders!![i].productname,
                                response.body()!!.data!!.orders!![i].name,
                                response.body()!!.data!!.orders!![i].total))
                    }

                    orderStatus!!.add(getString(R.string.status))
                    for (i in 0 until response.body()!!.data!!.orderStatuses!!.size) {
                        response.body()!!.data!!.orderStatuses!![i].name?.let { orderStatus!!.add(it) }
                    }

                    sellerOrderAdapter = SellerOrderAdapter(this@SellerOrderHistory, mOrderArrayList!!)
                    mOrderRv = mBinding!!.myorderLayout
                    mOrderRv!!.adapter = sellerOrderAdapter
                    mOrderRv!!.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@SellerOrderHistory, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL,
                            false)
                } else {
                    mBinding!!.sellerOrderFilter.visibility = View.VISIBLE
                    mBinding!!.errorTv.visibility = View.VISIBLE
                    mBinding!!.myorderLayout.visibility = View.GONE
                }
                spinner = mBinding!!.myorderprogress
                spinner!!.visibility = View.GONE
                val myorderContainer = mBinding!!.myorderContainer
                myorderContainer.visibility = View.VISIBLE
            }

            override fun onFailure(call: Call<SellerOrder>, t: Throwable) {
                t.printStackTrace()
                SweetAlertBox.dissmissSweetAlertBox()
            }
        }
        submit.setOnClickListener {
            this@SellerOrderHistory.dialog!!.dismiss()
            if (!orderStatusSpinner.selectedItem.toString().equals(getString(R.string.status), ignoreCase = true)) {
                filterStatus = orderStatusSpinner.selectedItem.toString()
            } else {
                filterStatus = ""
            }
            filterOrder = orderId.text.toString()
            filterDate = fromDate.text.toString()
            filterName = customerName.text.toString()
            SweetAlertBox().showProgressDialog(this@SellerOrderHistory)
            RetrofitCallback.getSellerOrderCall(this@SellerOrderHistory,
                    pageNumber.toString(), filterOrder, filterDate, filterName,
                    filterStatus,
                    RetrofitCustomCallback(sellerOrderCallback, this@SellerOrderHistory))
        }
    }

    private fun setPreviousData(orderFilterBinding: ActivitySellerOrderFilterBinding) {
        orderFilterBinding.orderId.setText(filterOrder)
        orderFilterBinding.fromDate.setText(filterDate)
        orderFilterBinding.customer.setText(filterName)
        if (orderStatus != null && orderStatus!!.size != 0)
            orderFilterBinding.orderStatusSpinner.setSelection(orderStatus!!.indexOf(filterStatus))
    }

}
