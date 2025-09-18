package webkul.opencart.mobikul

import android.app.ActionBar.LayoutParams
import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.LayerDrawable
import android.net.ConnectivityManager
import android.os.Bundle
import android.text.Html
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.google.gson.Gson
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.activity.ReturnOrderRequest
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.databinding.*
import webkul.opencart.mobikul.deliveryboy.DeliveryBoy
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.helper.launchActivity
import webkul.opencart.mobikul.model.addtocart.AddToCartModel
import webkul.opencart.mobikul.model.basemodel.AddHistory
import webkul.opencart.mobikul.model.dashboardorderInfo.OrderInfo
import webkul.opencart.mobikul.model.sellerordermodel.DataSellerHistory
import webkul.opencart.mobikul.model.sellerordermodel.SellerOrderHistory
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.SweetAlertBox

class ViewMyOrderActivity : BaseActivity() {
    internal var mOrderId: String? = null
    internal var mContainer: LinearLayout? = null
    private var mSpinner: ProgressBar? = null
    lateinit var mBinding: ActivityViewMyOrderBinding
    private var mOrderInfoCallback: Callback<webkul.opencart.mobikul.model.dashboardorderInfo.OrderInfo>? = null
    private var mIsSeller: Boolean = false
    private var selectedStatus = 0
    private var mSelectedOrderStatusId: String? = null
    private var mChild: CustomOrderViewPageBinding? = null
    private var mOrderedProductView: OrderedProductsInfBinding? = null
    private var mSellerOrderCallback: Callback<SellerOrderHistory>? = null
    private var mAddHistoryCallback: Callback<AddHistory>? = null
    private var listSelectedProdId = ArrayList<String>()
    private var dropdown : Spinner ?= null

    override fun onBackPressed() {
        setResult(222)
        super.onBackPressed()
    }

    fun isInternetOnline(): Boolean {
        val conMgr = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        return !(netInfo == null || !netInfo.isConnected || !netInfo.isAvailable)
    }


    override fun onResume() {
        Log.d(TAG, " onResume: in ViewMyOrderActivity ==== ")
        if (itemCart != null) {
            val customerDataShared = getSharedPreferences("customerData", Context.MODE_PRIVATE)
            val icon = itemCart!!.icon as LayerDrawable
            customerDataShared.getString("cartItems", "0")?.let { Utils.setBadgeCount(this, icon, it) }
        }
        super.onResume()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isOnline()
        if (!isInternetOnline()) {
            showDialog(this)
        } else {
            mBinding = DataBindingUtil.setContentView(this, R.layout.activity_view_my_order)
            toolbarLoginActivity = mBinding.toolbar?.findViewById<Toolbar>(R.id.toolbar)
            setSupportActionBar(toolbarLoginActivity)
            val actionBar = supportActionBar
            if (actionBar != null) {
                actionBar?.setDisplayHomeAsUpEnabled(true)
            }
            mOrderId = getIntent().extras!!.getString("mOrderId")
            if (getIntent().extras!!.containsKey("isSeller")) {
                mIsSeller = true
            }
            val title = mBinding.toolbar?.findViewById<TextView>(R.id.title)
            title!!.text = resources.getString(R.string.order_no) + mOrderId!!
            supportActionBar!!.setDisplayHomeAsUpEnabled(true)
            supportActionBar!!.setTitle(resources.getString(R.string.order_no) + mOrderId!!)
            val viewOrderLayout = mBinding.viewOrderLayout
            viewOrderLayout.visibility = View.GONE
            val myOrderHeading = mBinding.viewmyorderheading
            myOrderHeading.setText(R.string.order_information)
            myOrderHeading.textSize = 25f
            makeApiCall()
        }
    }

    private fun makeApiCall() {
        mOrderInfoCallback = object : Callback<OrderInfo> {
            override fun onResponse(call: Call<OrderInfo>, response: Response<OrderInfo>) {
                mContainer = mBinding.viewOrderLayout
                mChild = CustomOrderViewPageBinding.inflate(layoutInflater)
                mContainer?.addView(mChild!!.root)
                val myOrderHeading = mChild!!.tvOrderId
                val order_id = "<B>#$mOrderId</B>"
                myOrderHeading.text = getString(R.string.order_id) + " " + Html.fromHtml(order_id)
                //to show invoice number
                val invoiceNoTv = mChild!!.tvInvoceNo
                if (!response.body()?.invoiceNo.isNullOrBlank()) {

                    val inVoice = "<B>${response.body()?.invoiceNo}</B>"
                    invoiceNoTv.text = getString(R.string.invoice_no) + " " + Html.fromHtml(inVoice)
                    invoiceNoTv.visibility = View.VISIBLE
                } else {
                    invoiceNoTv.visibility = View.GONE
                }
                val viewDate = mChild!!.tvOrderDate
                viewDate.text = getString(R.string.placed_on) + " " + response.body()!!.dateAdded
                val order_status = mChild!!.orderStatus
                order_status.text = getIntent().getStringExtra("status")
                val shippingMethod = mChild!!.shippingMethod
                if (AppSharedPreference.getGdprStatus(this@ViewMyOrderActivity) == "1" && response.body()!!.gdprRequestStatus == 1) {
                    mBinding.changePasswordInfo.visibility = View.GONE
                } else {
                    mBinding.changePasswordInfo.visibility = View.GONE
                }
                if (response.body()!!.shippingMethod != null && response.body()!!.shippingMethod!!.length > 1) {
                    shippingMethod.text = response.body()!!.shippingMethod
                } else {
                    mChild!!.shippingMethod.visibility = View.GONE
                    mChild!!.shippingMethodTitle.visibility = View.GONE
                }

                if (response.body()!!.shippingAddress != null && response.body()!!.shippingAddress!!.length > 1) {
                    val shippingHeading = mChild!!.tvOrderShippingaddressheading
                    shippingHeading.setText(R.string.shipping_address_)
                    val shippingAddressDetails = mChild!!.tvOrderShippingaddress
                    shippingAddressDetails.text = Html.fromHtml(response.body()!!.shippingAddress)
                } else {
                    mChild!!.tvOrderShippingaddressheading.visibility = View.GONE
                    mChild!!.tvOrderShippingaddress.visibility = View.GONE
                }

                if (!TextUtils.isEmpty(response.body()!!.boyId) && response.body()!!.boyName!!.length > 1) {
                    val mDboybinding = DeliveryBoyLayoutBinding
                            .inflate(LayoutInflater.from(this@ViewMyOrderActivity))
                    Glide.with(this@ViewMyOrderActivity)
                            .load(response.body()!!.boyImage)
                            .into(mDboybinding.dboyImage)
                    mDboybinding.dboyContact.text = response.body()!!.boyTelephone
                    mDboybinding.dboyName.text = response.body()!!.boyName
                    mDboybinding.dboyVehicle.text = response.body()!!.boyVehicle
                    mDboybinding.dboyOtp.text = response.body()!!.deliveryBoyCode
                    mDboybinding.track.setOnClickListener {
                        val intent = Intent(
                                this@ViewMyOrderActivity,
                                DeliveryBoy::class.java)
                        intent.putExtra("id", response.body()!!.boyId)
                        intent.putExtra("address", response.body()!!.customerShipping)
                        startActivity(intent)
                    }
                    mChild!!.dboy.addView(mDboybinding.root)
                }
                val billingHeading = mChild!!.tvOrderBillingaddressheading
                billingHeading.setText(R.string.billing_address_)

                val billingAddressDetails = mChild!!.tvOrderBillingaddress
                billingAddressDetails.text = Html.fromHtml(response.body()!!.paymentAddress!! + "\n")

                val bellingMethodheading = mChild!!.tvOrderPaymentmethodheading
                bellingMethodheading.setText(R.string.payment_method_)

                val bellingMethod = mChild!!.tvOrderPaymentmethod
                bellingMethod.text = response.body()!!.paymentMethod
                for (i in 0 until response.body()!!.products!!.size) {
                    mOrderedProductView = OrderedProductsInfBinding.inflate(layoutInflater)
                    mChild!!.productLayout.addView(mOrderedProductView!!.root)
                    val productName = mOrderedProductView!!.tvOrderPaymentName
                    productName.text = Html.fromHtml(response.body()!!.products!![i].name)
                    val productCode = mOrderedProductView!!.model
                    if (!response.body()!!.products!![i].model!!.equals("", ignoreCase = true)) {
                        productCode.text = response.body()!!.products!![i].model
                    } else {
                        productCode.visibility = View.GONE
                    }

                    if (response.body()!!.products!![i].option != null && response.body()!!.products!![i].option!!.size != 0) {
                        for (opt in 0 until response.body()!!.products!![i].option!!.size) {
                            val binding1 = CartOptionLayoutBinding.inflate(LayoutInflater.from(this@ViewMyOrderActivity))
                            binding1.title.text = response.body()!!.products!![i].option!![opt].name
                            binding1.value.text = response.body()!!.products!![i].option!![opt].value
                            mOrderedProductView!!.option.addView(binding1.root)
                        }
                    }

                    mOrderedProductView!!.returnOrder.setOnClickListener { view ->
                        val intent = Intent(this@ViewMyOrderActivity, ReturnOrderRequest::class.java)
                        try {
                            intent.putExtra(Constant.ORDER_ID, response.body()!!.orderId)
                            intent.putExtra(Constant.PRODUCT_ID, response.body()!!.products!![i].productiId)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }

                        startActivity(intent)
                    }
                    mOrderedProductView!!.reorder.setOnClickListener {
                        val callback = object : Callback<AddToCartModel> {
                            override fun onResponse(call: Call<AddToCartModel>, response: Response<AddToCartModel>) {
                                SweetAlertBox.dissmissSweetAlertBox()
                                if (response.body()!!.error != 1) {
                                    startActivity(Intent(this@ViewMyOrderActivity, Cart::class.java))
                                }
                                MakeToast.instance.shortToast(this@ViewMyOrderActivity, response.body()!!.message)
                            }

                            override fun onFailure(call: Call<AddToCartModel>, t: Throwable) {
                                SweetAlertBox.dissmissSweetAlertBox()
                            }
                        }
                        SweetAlertBox.instance.showProgressDialog(this@ViewMyOrderActivity)
                        RetrofitCallback.reOrderProduct(this@ViewMyOrderActivity,
                                response.body()!!.orderId!!,
                                response.body()!!.products!![i].order_product_id!!,
                                RetrofitCustomCallback(callback, this@ViewMyOrderActivity))
                    }

                    val productPrice = mOrderedProductView!!.tvOrderProductPrice
                    productPrice.text = response.body()!!.products!![i].price

                    val bellingQty = mOrderedProductView!!.tvOrderProductQty
                    bellingQty.text = response.body()!!.products!![i].quantity

                    val bellingSubTotal = mOrderedProductView!!.tvOrderProductSubtotal
                    bellingSubTotal.text = response.body()!!.products!![i].total

                    //                        mOrderedProductView.arrowImage.setVisibility(View.GONE);
                }
                val tableParams = TableLayout.LayoutParams(TableLayout.LayoutParams.MATCH_PARENT, TableLayout.LayoutParams.WRAP_CONTENT)

                if (response.body()!!.histories != null && response.body()!!.histories!!.size != 0) {
                    mChild!!.orderHistory.visibility = View.VISIBLE
                    val tableLayoutForOrderHistory = TableLayout(this@ViewMyOrderActivity)
                    tableLayoutForOrderHistory.layoutParams = tableParams
                    tableLayoutForOrderHistory.setBackgroundColor(Color.parseColor("#EEEEEE"))

                    val childTotal = TableRowLayoutBinding.inflate(layoutInflater)
                    tableLayoutForOrderHistory.addView(childTotal.root)

                    val dateValueHeading = childTotal.tableData1
                    dateValueHeading.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, .5.toInt().toFloat())
                    dateValueHeading.setText(R.string.date_added)
                    dateValueHeading.setTypeface(null, Typeface.BOLD)

                    val orderStatusHeading = childTotal.tableData2
                    orderStatusHeading.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, .5.toInt().toFloat())
                    orderStatusHeading.setText(R.string.order_status)
                    orderStatusHeading.setTypeface(null, Typeface.BOLD)

                    val CommentHeading = childTotal.tableData3
                    CommentHeading.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, 1f)
                    CommentHeading.setText(R.string.comment)
                    CommentHeading.setTypeface(null, Typeface.BOLD)

                    for (i in 0 until response.body()!!.histories!!.size) {
                        val child1 = TableRowLayoutBinding.inflate(layoutInflater)
                        tableLayoutForOrderHistory.addView(child1.root)
                        val dateValue = child1.tableData1
                        dateValue.text = response.body()!!.histories!![i].dateAdded

                        dateValue.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, .5.toInt().toFloat())
                        val orderStatus = child1.tableData2
                        orderStatus.text = response.body()!!.histories!![i].status
                        orderStatus.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, .5.toInt().toFloat())

                        val Comment = child1.tableData3
                        Comment.text = Html.fromHtml(response.body()!!.histories!![i].comment)
                        Comment.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, 1f)
                    }
                    mChild!!.historyContainer.addView(tableLayoutForOrderHistory)
                }
                if (response.body()!!.totals!!.size != 0 && response.body()!!.totals!![0].title != null)
                    for (i in 0 until response.body()!!.totals!!.size) {
                        val childTotal = TableRowBinding.inflate(layoutInflater)
                        if (i == response.body()!!.totals!!.size - 1) {
                            val totalTextHeading = childTotal.heading
                            totalTextHeading.text = response.body()!!.totals!![i].title
                            totalTextHeading.setTypeface(null, Typeface.BOLD)
                            val totalTextValue = childTotal.value
                            totalTextValue.text = response.body()!!.totals!![i].text
                            totalTextHeading.setTextColor(ContextCompat.getColor(this@ViewMyOrderActivity, R.color.black))
                            totalTextValue.setTextColor(ContextCompat.getColor(this@ViewMyOrderActivity, R.color.black))
                            totalTextValue.setTypeface(null, Typeface.BOLD)
                            totalTextValue.setPadding(10, 0, 0, 0)
                            val line = View(this@ViewMyOrderActivity)
                            val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 2)
                            line.layoutParams = params
                            line.setBackgroundColor(Color.parseColor("#CCCCCC"))
                            mChild!!.tableLayout.addView(line)
                            mChild!!.tableLayout.addView(childTotal.root)
                        } else {
                            childTotal.root.setPadding(0, 5, 0, 10)
                            mChild!!.tableLayout.addView(childTotal.root)
                            val totalTextHeading = childTotal.heading
                            totalTextHeading.text = response.body()!!.totals!![i].title
                            totalTextHeading.setTypeface(null, Typeface.BOLD)
                            val totalTextValue = childTotal.value
                            totalTextValue.text = response.body()!!.totals!![i].text!!.toString()
                            totalTextValue.setPadding(10, 0, 0, 0)
                        }
                    }


                val tableLayoutForOrderHistory = TableLayout(this@ViewMyOrderActivity)
                tableLayoutForOrderHistory.layoutParams = tableParams
                tableLayoutForOrderHistory.setBackgroundColor(Color.parseColor("#EEEEEE"))

                val childTotal = TableRowLayoutBinding.inflate(layoutInflater)
                tableLayoutForOrderHistory.addView(childTotal.root)

                val dateValueHeading = childTotal.tableData1
                dateValueHeading.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, .5.toInt().toFloat())
                dateValueHeading.setText(R.string.date_added)
                dateValueHeading.setTypeface(null, Typeface.BOLD)

                val orderStatusHeading = childTotal.tableData2
                orderStatusHeading.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, .5.toInt().toFloat())
                orderStatusHeading.setText(R.string.order_status)
                orderStatusHeading.setTypeface(null, Typeface.BOLD)

                val CommentHeading = childTotal.tableData3
                CommentHeading.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, 1f)
                CommentHeading.setText(R.string.comment)
                CommentHeading.setTypeface(null, Typeface.BOLD)

                for (i in 0 until response.body()!!.histories!!.size) {
                    val child1 = TableRowLayoutBinding.inflate(layoutInflater)
                    tableLayoutForOrderHistory.addView(child1.root)
                    val dateValue = child1.tableData1
                    dateValue.text = response.body()!!.histories!![i].dateAdded

                    dateValue.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, .5.toInt().toFloat())
                    val orderStatus = child1.tableData2
                    orderStatus.text = response.body()!!.histories!![i].status
                    orderStatus.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, .5.toInt().toFloat())

                    val Comment = child1.tableData3
                    Comment.text = Html.fromHtml(response.body()!!.histories!![i].comment)
                    Comment.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, 1f)
                }

                mSpinner = mBinding.myproreviewprogress
                mSpinner!!.visibility = View.GONE
                mContainer?.visibility = View.VISIBLE
            }

            override fun onFailure(call: Call<OrderInfo>, t: Throwable) {

            }
        }
        callApi()
    }

    fun callApi() {
        val jo = JSONObject()
        shared = getSharedPreferences("customerData", Context.MODE_PRIVATE)
        mSellerOrderCallback = object : Callback<SellerOrderHistory> {
            override fun onResponse(call: Call<SellerOrderHistory>, response: Response<SellerOrderHistory>) {
                Log.d(TAG, "callApi onResponse: " + response.body()!!.error)
                SweetAlertBox.dissmissSweetAlertBox()
                viewDetails(response.body()!!)
            }

            override fun onFailure(call: Call<SellerOrderHistory>, t: Throwable) {

            }
        }
        try {
            if (!mIsSeller) {
                Log.d(TAG, "callApi: in seller if ")
                jo.put("order_id", mOrderId)
                RetrofitCallback.dashboardOrderInfoCall(this, mOrderId!!, mOrderInfoCallback!!)
            } else {
                Log.d(TAG, "callApi: in seller ELSE ")
                jo.put("id", mOrderId)
                RetrofitCallback.getSellerOrderNewCall(this@ViewMyOrderActivity, mOrderId!!, RetrofitCustomCallback(mSellerOrderCallback, this@ViewMyOrderActivity))
            }
        } catch (e: JSONException) {
            e.printStackTrace()
        }

    }

    private fun viewDetails(sellerOrder: SellerOrderHistory) {
        try {
            responseObject = JSONObject(Gson().toJson(sellerOrder.data, DataSellerHistory::class.java))
        } catch (e: JSONException) {
            e.printStackTrace()
        }

        try {
            mContainer = mBinding.viewOrderLayout
            mChild = CustomOrderViewPageBinding.inflate(layoutInflater)
            mContainer?.addView(mChild!!.root)
            val myOrderHeading = mChild!!.tvOrderId
            val order_id = "<B>#$mOrderId</B>"
            myOrderHeading.text = getString(R.string.order_id) + " " + Html.fromHtml(order_id)

            //to show invoice number
            val invoiceNoTv = mChild!!.tvInvoceNo
            if (!sellerOrder.data?.invoiceNo.isNullOrBlank()) {

                val inVoice = "<B>${sellerOrder.data?.invoiceNo}</B>"
                invoiceNoTv.text = getString(R.string.invoice_no) + " " + Html.fromHtml(inVoice)
                invoiceNoTv.visibility = View.VISIBLE
            } else {
                invoiceNoTv.visibility = View.GONE
            }
            //to show order date
            val viewDate = mChild!!.tvOrderDate
            viewDate.text = getString(R.string.placed_on) + " " + sellerOrder.data!!.dateAdded
            val order_status = mChild!!.orderStatus
            if (sellerOrder.data!!.orderStatus != null) {
                order_status.text = sellerOrder.data!!.orderStatus
            }
            //            if (getResponseObject().has("histories")) {
            //                if (getResponseObject().getJSONArray("histories").length() != 0) {
            //                    order_status.setText(getResponseObject().getJSONArray("histories").getJSONObject(0).getString("status"));
            //                }
            //            }
            val shipping_method = mChild!!.shippingMethod
            if (sellerOrder.data!!.shippingMethod != null && sellerOrder.data!!.shippingMethod!!.length > 1) {
                shipping_method.text = sellerOrder.data!!.shippingMethod
            } else {
                mChild!!.shippingMethod.visibility = View.GONE
                mChild!!.shippingMethodTitle.visibility = View.GONE
            }
            if (sellerOrder.data!!.shippingAddress != null && sellerOrder.data!!.shippingAddress!!.length > 1) {
                val shippingHeading = mChild!!.tvOrderShippingaddressheading
                shippingHeading.setText(R.string.shipping_address_)
                val shippingAddressDetails = mChild!!.tvOrderShippingaddress
                shippingAddressDetails.text = Html.fromHtml(sellerOrder.data!!.shippingAddress)
            } else {
                mChild!!.tvOrderShippingaddressheading.visibility = View.GONE
                mChild!!.tvOrderShippingaddress.visibility = View.GONE
            }

            val billingHeading = mChild!!.tvOrderBillingaddressheading
            billingHeading.setText(R.string.billing_address_)

            val billingAddressDetails = mChild!!.tvOrderBillingaddress
            billingAddressDetails.text = Html.fromHtml(sellerOrder.data!!.paymentAddress!! + "\n")

            val bellingMethodheading = mChild!!.tvOrderPaymentmethodheading
            bellingMethodheading.setText(R.string.payment_method_)

            val bellingMethod = mChild!!.tvOrderPaymentmethod
            bellingMethod.text = sellerOrder.data!!.paymentMethod

            println(" ********************** order activity "+sellerOrder?.data?.invoice_link)
            val invoiceOption = mChild!!.ivInvoice
            invoiceOption.visibility = View.VISIBLE
            invoiceOption.setOnClickListener {
                (applicationContext as MobikulApplication).sellerInvoice()?.let {
                    launchActivity(it, {
                        putExtra("invocie_link", sellerOrder?.data?.invoice_link?.toString()?:"")
                    })

                }
            }

            for (i in 0 until sellerOrder.data!!.products!!.size) {
                mOrderedProductView = OrderedProductsInfBinding.inflate(layoutInflater)
                mChild!!.productLayout.addView(mOrderedProductView!!.root)

                val productName = mOrderedProductView!!.tvOrderPaymentName
                mOrderedProductView!!.returnOrder.visibility = View.GONE
                mOrderedProductView!!.reorder.visibility = View.GONE
                //                Log.d(TAG, " viewDetails: Product name ==== " + sellerOrder.getData().getProducts().get(i).getName());
                if (sellerOrder.data!!.products!![i].name != null)
                    productName.text = Html.fromHtml(sellerOrder.data!!.products!![i].name)
                productName.tag = i
                if (mIsSeller) {
                    var isSellerCanModifyStatus = false
                    sellerOrder.data!!.order_modify_status?.let {
                        isSellerCanModifyStatus = it
                    }
                    sellerOrder.data!!.products!![i].orderProductStatus?.let {
                        if (it != sellerOrder.data!!.cancel_order_status && it != sellerOrder.data!!.complete_order_status && isSellerCanModifyStatus) {
                            mOrderedProductView!!.cbOrderProduct.visibility = View.VISIBLE
                            mOrderedProductView!!.cbOrderProduct.setTag(sellerOrder.data!!.products!![i].productId)
                        }
                    }
                    mOrderedProductView!!.cbOrderProduct.setOnCheckedChangeListener { buttonView, isChecked ->
                        if (isChecked) {
                            listSelectedProdId.add(buttonView.getTag().toString())
                        } else {
                            listSelectedProdId.remove(buttonView.getTag().toString())
                        }

                        var statusPosition = 0
                        var currentStatus=""
                        if (listSelectedProdId.size > 0) {
                            for (item in sellerOrder.data!!.products!!) {
                                if (listSelectedProdId.contains(item.productId)) {

                                    currentStatus=item.order_product_status_name!!
/*                                    if (statusPosition < item.orderProductStatus!!) {
                                        statusPosition = item.orderProductStatus!!
                                    }*/
                                }
                            }
                        }


                        val status = ArrayList<String>()
                        for (item in sellerOrder.data!!.marketplaceOrderStatusSequence!!) {
                            if (item.name.equals(currentStatus)){
                                statusPosition=sellerOrder.data!!.marketplaceOrderStatusSequence!!.indexOf(item)
                            }
                        }

                        for (item in (statusPosition)..sellerOrder.data!!.marketplaceOrderStatusSequence!!.size-1){

                            status.add(sellerOrder.data!!.marketplaceOrderStatusSequence!![item].name!!)
                        }


                        // get maxProdStatusId
                        /*  var maxProdStatusId = 0
                          if (listSelectedProdId.size > 0) {
                              for (item in sellerOrder.data!!.products!!) {
                                  if (listSelectedProdId.contains(item.productId)) {
                                      if (maxProdStatusId < item.orderProductStatus!!) {
                                          maxProdStatusId = item.orderProductStatus!!
                                      }
                                  }
                              }
                          }
                          val status = ArrayList<String>()
                          for (item in sellerOrder.data!!.marketplaceOrderStatusSequence!!) {
                              if (item.orderStatusId!!.toInt() >= maxProdStatusId) {
                                  status.add(item.name!!)
                              }
                              *//*if (orderStatusId!!.equals(sellerOrder.data!!.orderStatusId!!, ignoreCase = true)) {
                                selectedStatus = i
                            }*//*
                        }*/
                        selectedStatus = 0
                        val adapter = ArrayAdapter<String>(this@ViewMyOrderActivity,
                                android.R.layout.simple_spinner_dropdown_item, status)
                        dropdown!!.adapter = adapter
                        dropdown!!.setSelection(selectedStatus)
                    }
                    mOrderedProductView!!.returnOrder.visibility = View.GONE
                    mOrderedProductView!!.reorder.visibility = View.GONE
                    mOrderedProductView!!.viewReturnAddCart.visibility = View.GONE
                }
                mOrderedProductView!!.returnOrder.setOnClickListener { view ->
                    val intent = Intent(this@ViewMyOrderActivity, ReturnOrderRequest::class.java)
                    try {
                        intent.putExtra(Constant.ORDER_ID, sellerOrder.data!!.textOrderId)
                        intent.putExtra(Constant.PRODUCT_ID, sellerOrder.data!!.products!![i].productId)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    startActivity(intent)
                }
                if (sellerOrder.data!!.products!![i].option != null && sellerOrder.data!!.products!![i].option!!.size != 0) {
                    for (opt in 0 until sellerOrder.data!!.products!![i].option!!.size) {
                        val binding1 = CartOptionLayoutBinding.inflate(LayoutInflater.from(this@ViewMyOrderActivity))
                        binding1.title.text = sellerOrder.data!!.products!![i].option!![opt].name
                        binding1.value.text = sellerOrder.data!!.products!![i].option!![opt].value
                        mOrderedProductView!!.option.addView(binding1.root)
                    }
                }
                mOrderedProductView!!.reorder.setOnClickListener {
                    val callback = object : Callback<AddToCartModel> {
                        override fun onResponse(call: Call<AddToCartModel>, response: Response<AddToCartModel>) {
                            SweetAlertBox.dissmissSweetAlertBox()
                            if (response.body()!!.error != 1) {
                                startActivity(Intent(this@ViewMyOrderActivity, Cart::class.java))
                            }
                            MakeToast.instance.shortToast(this@ViewMyOrderActivity, response.body()!!.message)
                        }

                        override fun onFailure(call: Call<AddToCartModel>, t: Throwable) {
                            SweetAlertBox.dissmissSweetAlertBox()
                        }
                    }
                    if (sellerOrder.data!!.textOrderId != null && sellerOrder.data!!.products!![i].orderProductId != null) {
                        SweetAlertBox.instance.showProgressDialog(this@ViewMyOrderActivity)
                        RetrofitCallback.reOrderProduct(this@ViewMyOrderActivity, mOrderId!!,
                                sellerOrder.data!!.products!![i].orderProductId!!,
                                RetrofitCustomCallback<AddToCartModel>(callback, this@ViewMyOrderActivity))
                    }
                }
                productName.setOnClickListener { v ->
                    try {
                        val index = v.tag as Int
                        val intent = Intent(this@ViewMyOrderActivity, (application as MobikulApplication).viewProductSimple())
                        intent.putExtra("idOfProduct", sellerOrder.data!!.products!![index].productId)
                        intent.putExtra("nameOfProduct", sellerOrder.data!!.products!![index].name)
                        startActivity(intent)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                val productCode = mOrderedProductView!!.model
                if (sellerOrder.data!!.products!![i].model != null && !sellerOrder.data!!.products!![i].model!!.equals("", ignoreCase = true)) {
                    productCode.text = sellerOrder.data!!.products!![i].model!!.toString()
                } else {
                    productCode.visibility = View.GONE
                }

                val productPrice = mOrderedProductView!!.tvOrderProductPrice
                productPrice.text = sellerOrder.data!!.products!![i].price

                val bellingQty = mOrderedProductView!!.tvOrderProductQty
                bellingQty.text = sellerOrder.data!!.products!![i].quantity

                val bellingSubTotal = mOrderedProductView!!.tvOrderProductSubtotal
                bellingSubTotal.text = sellerOrder.data!!.products!![i].total

                mOrderedProductView!!.tvOrderProductStatus.text = sellerOrder.data!!.products!![i].order_product_status_name
                sellerOrder.data!!.products!![i].order_product_status_name?.let {
                    if (!it.trim().equals("")) {
                        mOrderedProductView!!.llOrderStatus.visibility = View.VISIBLE
                        mOrderedProductView!!.tvOrderProductStatus.text = it
                    }
                }
                sellerOrder.data!!.products!![i].paid_status?.let {
                    if(!it.trim().equals("")) {
                        mOrderedProductView!!.llTransactionStatus.visibility = View.VISIBLE
                        mOrderedProductView!!.tvOrderProductTransactionStatus.text = it
                    }
                }

                if (sellerOrder.data!!.products!![i].tracking != null && !sellerOrder.data!!.products!![i].tracking!!.trim().equals("")) {
                    mOrderedProductView!!.llTrackingNumber.visibility = View.VISIBLE
                    mOrderedProductView!!.tvOrderProductTrackingNumber.text = sellerOrder.data!!.products!![i].tracking
                } else {
                    mOrderedProductView!!.llTrackingNumber.visibility = View.GONE
                }
            }


            val tableParams = TableLayout.LayoutParams(TableLayout.LayoutParams.MATCH_PARENT, TableLayout.LayoutParams.WRAP_CONTENT)
            if (sellerOrder.data!!.totals!!.size != 0 /*&& totals.getJSONObject(0).has("title")*/)
                for (i in 0 until sellerOrder.data!!.totals!!.size) {
                    val childTotal = TableRowBinding.inflate(layoutInflater)
                    if (i == sellerOrder.data!!.totals!!.size - 1) {
                        val totalTextHeading = childTotal.heading
                        totalTextHeading.text = sellerOrder.data!!.totals!![i].title!!.toString()
                        totalTextHeading.setTypeface(null, Typeface.BOLD)
                        val totalTextValue = childTotal.value
                        totalTextValue.text = sellerOrder.data!!.totals!![i].text!!.toString()
                        totalTextValue.setPadding(10, 0, 0, 0)
                        val line = View(this@ViewMyOrderActivity)
                        val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 2)
                        line.layoutParams = params
                        line.setBackgroundColor(Color.parseColor("#CCCCCC"))
                        mChild!!.tableLayout.addView(line)
                        mChild!!.tableLayout.addView(childTotal.root)
                    } else {
                        childTotal.root.setPadding(0, 5, 0, 10)
                        mChild!!.tableLayout.addView(childTotal.root)
                        val totalTextHeading = childTotal.heading
                        totalTextHeading.text = sellerOrder.data!!.totals!![i].title!!.toString()
                        totalTextHeading.setTypeface(null, Typeface.BOLD)
                        val totalTextValue = childTotal.value
                        totalTextValue.text = sellerOrder.data!!.totals!![i].text!!.toString()
                        totalTextValue.setPadding(10, 0, 0, 0)
                    }
                }
            var isSellerCanModifyStatus = false
            sellerOrder.data!!.order_modify_status?.let {
                isSellerCanModifyStatus = it
            }
            if (mIsSeller && isSellerCanModifyStatus) {
                val commentToAdmin = CommentToOrdersBinding.inflate(layoutInflater)
                mContainer?.addView(commentToAdmin.root)
                commentToAdmin.root.setPadding(0, 10, 0, 0)
                val status = arrayOfNulls<String>(sellerOrder.data!!.marketplaceOrderStatusSequence!!.size)
                for (i in status.indices) {
                    val orderStatusId = sellerOrder.data!!.marketplaceOrderStatusSequence!![i].orderStatusId
                    status[i] = sellerOrder.data!!.marketplaceOrderStatusSequence!![i].name
                    Log.d("status", status[i] + "")
                    if (orderStatusId!!.equals(sellerOrder.data!!.orderStatusId!!, ignoreCase = true)) {
                        selectedStatus = i
                    }
                }
                dropdown = commentToAdmin.statusSpinner

                dropdown!!.isEnabled = isSellerCanModifyStatus
                val adapter = ArrayAdapter<String>(this@ViewMyOrderActivity,
                        android.R.layout.simple_spinner_dropdown_item, status)
                dropdown!!.adapter = adapter
                dropdown!!.setSelection(selectedStatus)
                val addHistory = commentToAdmin.addHistory
                dropdown!!.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                        if (position < selectedStatus) {
                            val dialogClickListener = DialogInterface.OnClickListener { dialog, which ->
                                when (which) {
                                    DialogInterface.BUTTON_POSITIVE -> {
                                    }
                                }
                            }

                            val builder = AlertDialog.Builder(this@ViewMyOrderActivity,
                                    R.style.AlertDialogTheme)
                            builder.setTitle("Warning")
                            builder.setMessage(resources.getString(R.string.cant_change_status)).setPositiveButton(resources.getString(android.R.string.ok), dialogClickListener)
                                    .show()
                            addHistory.isClickable = false
                            addHistory.setBackgroundColor(resources.getColor(R.color.light_gray_color))
                            addHistory.setTextColor(Color.parseColor("#CCCCCC"))
                        } else {
                            try {
                                for (item in sellerOrder.data!!.marketplaceOrderStatusSequence!!) {
                                    if (item.name!!.equals((view as TextView).text)) {
                                        mSelectedOrderStatusId = item.orderStatusId
                                    }
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }

                            addHistory.isClickable = true
                            addHistory.setBackgroundColor(resources.getColor(R.color.dark_primary_color))
                            addHistory.setTextColor(Color.parseColor("#FFFFFF"))
                        }
                    }

                    override fun onNothingSelected(parent: AdapterView<*>) {

                    }
                }

                addHistory.setOnClickListener {
                    try {
                        if (listSelectedProdId.size > 0 || !commentToAdmin.editText.text.toString().trim().equals("")) {
                            val notifyAdmin: String
                            val notify: String
                            var prodId = ""
                            for (item in listSelectedProdId) {
                                if (prodId.isEmpty())
                                    prodId = item
                                else
                                    prodId += ","+item
                            }
                            println(prodId+" ***************  "+mSelectedOrderStatusId!!)
                            mAddHistoryCallback = object : Callback<AddHistory> {
                                override fun onResponse(call: Call<AddHistory>, response: Response<AddHistory>) {
                                    SweetAlertBox.sweetAlertDialog!!.dismiss()
                                    addHistoryResponse(response.body())
                                }

                                override fun onFailure(call: Call<AddHistory>, t: Throwable) {

                                }
                            }
                            SweetAlertBox().showProgressDialog(this@ViewMyOrderActivity)
                            RetrofitCallback.addHistory(this@ViewMyOrderActivity, mOrderId!!,
                                    mSelectedOrderStatusId!!, prodId, commentToAdmin.editText.text.toString(),
                                    RetrofitCustomCallback(mAddHistoryCallback, this@ViewMyOrderActivity))
                        } else {
                            Toast.makeText(this@ViewMyOrderActivity, R.string.validation_seller_product_status_changes, Toast.LENGTH_SHORT).show()
                        }

                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            //					---------------- Reorder button and return button ----------------
            val tableLayoutForOrderHistory = TableLayout(this@ViewMyOrderActivity)
            tableLayoutForOrderHistory.layoutParams = tableParams
            tableLayoutForOrderHistory.setBackgroundColor(Color.parseColor("#EEEEEE"))
            if (responseObject.has("histories")) {
                val histories = responseObject.getJSONArray("histories")
                for (i in 0 until histories.length()) {
                    val child1 = TableRowLayoutBinding.inflate(layoutInflater)
                    tableLayoutForOrderHistory.addView(child1.root)
                    val dateValue = child1.tableData1
                    dateValue.text = histories.getJSONObject(i).getString("date_added")

                    dateValue.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, .5.toInt().toFloat())
                    val orderStatus = child1.tableData2
                    orderStatus.text = histories.getJSONObject(i).getString("status")
                    orderStatus.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, .5.toInt().toFloat())

                    val Comment = child1.tableData3
                    Comment.text = Html.fromHtml(histories.getJSONObject(i).getString("comment"))
                    Comment.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, 1f)
                }
            }

            val childTotal = TableRowLayoutBinding.inflate(layoutInflater)
            tableLayoutForOrderHistory.addView(childTotal.root)

            val dateValueHeading = childTotal.tableData1
            dateValueHeading.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, .5.toInt().toFloat())
            dateValueHeading.setText(R.string.date_added)
            dateValueHeading.setTypeface(null, Typeface.BOLD)

            val orderStatusHeading = childTotal.tableData2
            orderStatusHeading.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, .5.toInt().toFloat())
            orderStatusHeading.setText(R.string.order_status)
            orderStatusHeading.setTypeface(null, Typeface.BOLD)

            val CommentHeading = childTotal.tableData3
            CommentHeading.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, 1f)
            CommentHeading.setText(R.string.comment)
            CommentHeading.setTypeface(null, Typeface.BOLD)
            //            ((CardView) mChild.cardViewHistory).addView(tableLayoutForOrderHistory);
            mSpinner = mBinding.myproreviewprogress
            mSpinner!!.visibility = View.GONE
            mContainer?.visibility = View.VISIBLE
        } catch (e: Exception) {
            Log.d("ExceptionPost", e.toString())
            e.printStackTrace()
        }

    }

    fun addHistoryResponse(backresult: AddHistory?) {
        if (backresult!!.error == 0) {
            Toast.makeText(applicationContext, backresult.message, Toast.LENGTH_LONG).show()
            startActivity(intent)
            finish()
        } else if (backresult.error == 1) {
            Toast.makeText(applicationContext, backresult.message, Toast.LENGTH_LONG).show()
        }
    }

    companion object {
        private val TAG = ViewMyOrderActivity::class.java.simpleName
    }

    /* **********************************************************************
    * **************************** UNUSED METHOD ***************************
    * **********************************************************************/



    /*fun getSellerOrdersResponse(backresult: String) {
        Log.d(TAG, "getSellerOrdersResponse: $backresult")
        try {
            val jo = JSONObject(backresult)
            responseObject = jo.getJSONObject("data")
            viewDetails()
        } catch (e: JSONException) {
            e.printStackTrace()
        }

    }

    fun getOrderInfoResponse(backresult: String) {
        try {
            Log.d(TAG, "getOrderInfoResponse: $backresult")
            responseObject = JSONObject(backresult)
            viewDetails()
        } catch (e: JSONException) {
            e.printStackTrace()
        }

    }

    private fun viewDetails() {
        try {
            mContainer = mBinding.viewOrderLayout
            mChild = CustomOrderViewPageBinding.inflate(layoutInflater)
            mContainer?.addView(mChild!!.root)
            val myOrderHeading = mChild!!.tvOrderId
            val order_id = "<B>#$mOrderId</B>"
            myOrderHeading.text = getString(R.string.order_id) + " " + Html.fromHtml(order_id)
            val viewDate = mChild!!.tvOrderDate
            viewDate.text = getString(R.string.placed_on) + " " + responseObject.getString("date_added")
            val order_status = mChild!!.orderStatus
            order_status.text = getIntent().getStringExtra("status")
            //            if (getResponseObject().has("histories")) {
            //                if (getResponseObject().getJSONArray("histories").length() != 0) {
            //                    order_status.setText(getResponseObject().getJSONArray("histories").getJSONObject(0).getString("status"));
            //                }
            //            }
            val shipping_method = mChild!!.shippingMethod
            shipping_method.text = responseObject.getString("shipping_method")
            if (responseObject.has("shipping_address")) {
                val shippingHeading = mChild!!.tvOrderShippingaddressheading
                shippingHeading.setText(R.string.shipping_address_)
                val shippingAddressDetails = mChild!!.tvOrderShippingaddress
                shippingAddressDetails.text = Html.fromHtml(responseObject.getString("shipping_address"))
            }

            val billingHeading = mChild!!.tvOrderBillingaddressheading
            billingHeading.setText(R.string.billing_address_)

            val billingAddressDetails = mChild!!.tvOrderBillingaddress
            billingAddressDetails.text = Html.fromHtml(responseObject.getString("payment_address") + "\n")

            val bellingMethodheading = mChild!!.tvOrderPaymentmethodheading
            bellingMethodheading.setText(R.string.payment_method_)

            val bellingMethod = mChild!!.tvOrderPaymentmethod
            bellingMethod.text = responseObject.getString("payment_method")

            for (i in 0 until responseObject.getJSONArray("products").length()) {

                mOrderedProductView = OrderedProductsInfBinding.inflate(layoutInflater)
                mChild!!.productLayout.addView(mOrderedProductView!!.root)
                //                mOrderedProductView.arrowImage.setVisibility(View.GONE);
                val productName = mOrderedProductView!!.tvOrderPaymentName
                productName.text = Html.fromHtml(responseObject.getJSONArray("products").getJSONObject(i).getString("name"))
                productName.tag = i
                mOrderedProductView!!.returnOrder.setOnClickListener { view ->
                    val intent = Intent(this@ViewMyOrderActivity, ReturnOrderRequest::class.java)
                    try {
                        intent.putExtra(Constant.ORDER_ID, responseObject.getString("order_id"))
                        intent.putExtra(Constant.PRODUCT_ID, responseObject.getJSONArray("products")
                                .getJSONObject(i).getString("product_id"))
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }

                    startActivity(intent)
                }

                productName.setOnClickListener { v ->
                    try {
                        val index = v.tag as Int
                        val intent = Intent(this@ViewMyOrderActivity, ViewProductSimple::class.java)
                        intent.putExtra("idOfProduct", responseObject.getJSONArray("products").getJSONObject(index).getString("product_id"))
                        intent.putExtra("nameOfProduct", responseObject.getJSONArray("products").getJSONObject(index).getString("name"))
                        startActivity(intent)
                    } catch (e: JSONException) {
                        // TODO Auto-generated catch block
                        e.printStackTrace()
                    }
                }

                val productCode = mOrderedProductView!!.model
                if (!responseObject.getJSONArray("products").getJSONObject(i).getString("model").equals("", ignoreCase = true)) {
                    productCode.text = responseObject.getJSONArray("products").getJSONObject(i).getString("model").toString()
                } else {
                    productCode.visibility = View.GONE
                }

                val productPrice = mOrderedProductView!!.tvOrderProductPrice
                productPrice.text = responseObject.getJSONArray("products").getJSONObject(i).getString("price")

                val bellingQty = mOrderedProductView!!.tvOrderProductQty
                bellingQty.text = responseObject.getJSONArray("products").getJSONObject(i).getString("quantity")

                val bellingSubTotal = mOrderedProductView!!.tvOrderProductSubtotal
                bellingSubTotal.text = responseObject.getJSONArray("products").getJSONObject(i).getString("total")
            }


            val tableParams = TableLayout.LayoutParams(TableLayout.LayoutParams.MATCH_PARENT, TableLayout.LayoutParams.WRAP_CONTENT)
            val totals = responseObject.getJSONArray("totals")
            if (totals.length() != 0 && totals.getJSONObject(0).has("title"))
                for (i in 0 until totals.length()) {
                    val childTotal = TableRowBinding.inflate(layoutInflater)
                    if (i == totals.length() - 1) {
                        val totalTextHeading = childTotal.heading
                        totalTextHeading.text = totals.getJSONObject(i).getString("title").toString()
                        totalTextHeading.setTypeface(null, Typeface.BOLD)
                        val totalTextValue = childTotal.value
                        totalTextValue.text = totals.getJSONObject(i).getString("text").toString()
                        totalTextValue.setPadding(10, 0, 0, 0)
                        val line = View(this@ViewMyOrderActivity)
                        val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 2)
                        line.layoutParams = params
                        line.setBackgroundColor(Color.parseColor("#CCCCCC"))
                        mChild!!.tableLayout.addView(line)
                        mChild!!.tableLayout.addView(childTotal.root)
                    } else {
                        childTotal.root.setPadding(0, 5, 0, 10)
                        mChild!!.tableLayout.addView(childTotal.root)
                        val totalTextHeading = childTotal.heading
                        totalTextHeading.text = totals.getJSONObject(i).getString("title").toString()
                        totalTextHeading.setTypeface(null, Typeface.BOLD)
                        val totalTextValue = childTotal.value
                        totalTextValue.text = totals.getJSONObject(i).getString("text").toString()
                        totalTextValue.setPadding(10, 0, 0, 0)
                    }
                }

            if (mIsSeller) {
                val commentToAdmin = CommentToOrdersBinding.inflate(layoutInflater)
                mContainer?.addView(commentToAdmin.root)
                commentToAdmin.root.setPadding(0, 10, 0, 0)
                val statusArray = responseObject.getJSONArray("marketplace_order_status_sequence")

                val status = arrayOfNulls<String>(statusArray.length())
                for (i in status.indices) {
                    val statusName = statusArray.getJSONObject(i)
                    status[i] = statusName.getString("name")
                    Log.d("status", status[i] + "")
                    val code = statusName.getString("order_status_id")
                    if (code.equals(responseObject.getString("order_status_id"), ignoreCase = true)) {
                        selectedStatus = i
                    }
                }
                val dropdown = commentToAdmin.statusSpinner
                val adapter = ArrayAdapter<String>(this@ViewMyOrderActivity, android.R.layout.simple_spinner_dropdown_item, status)
                dropdown.adapter = adapter
                dropdown.setSelection(selectedStatus)
                val addHistory = commentToAdmin.addHistory
                dropdown.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                        if (position < selectedStatus) {
                            val dialogClickListener = DialogInterface.OnClickListener { dialog, which ->
                                when (which) {
                                    DialogInterface.BUTTON_POSITIVE -> {
                                    }
                                }
                            }

                            val builder = AlertDialog.Builder(this@ViewMyOrderActivity, R.style.AlertDialogTheme)
                            builder.setTitle("Warning")
                            builder.setMessage(resources.getString(R.string.cant_change_status)).setPositiveButton(resources.getString(android.R.string.ok), dialogClickListener)
                                    .show()

                            addHistory.isClickable = false
                            addHistory.setBackgroundColor(resources.getColor(R.color.light_gray_color))
                            addHistory.setTextColor(Color.parseColor("#CCCCCC"))
                        } else {
                            try {
                                mSelectedOrderStatusId = responseObject.getJSONArray("marketplace_order_status_sequence").getJSONObject(position).getString("order_status_id")
                            } catch (e: JSONException) {
                                e.printStackTrace()
                            }

                            addHistory.isClickable = true
                            addHistory.setBackgroundColor(resources.getColor(R.color.dark_primary_color))
                            addHistory.setTextColor(Color.parseColor("#FFFFFF"))
                        }
                    }

                    override fun onNothingSelected(parent: AdapterView<*>) {

                    }
                }

                addHistory.setOnClickListener {
                    try {
                        val notifyAdmin: String
                        val notify: String
                        val jo = JSONObject()
                        jo.put("order_id", mOrderId)
                        jo.put("order_status_id", mSelectedOrderStatusId)
                        if (commentToAdmin.notifyAdmin.isChecked) {
                            jo.put("notifyAdmin", 1)
                            notifyAdmin = "1"
                        } else {
                            jo.put("notifyAdmin", 0)
                            notifyAdmin = "0"
                        }


                        if (commentToAdmin.notifyCustomer.isChecked) {
                            jo.put("notify", 1)
                            notify = "1"
                        } else {
                            jo.put("notify", 0)
                            notify = "0"
                        }

                        jo.put("comment", commentToAdmin.editText.text.toString())
                        Log.d(TAG, "onClick: from this ")
                        mAddHistoryCallback = object : Callback<AddHistory> {
                            override fun onResponse(call: Call<AddHistory>, response: Response<AddHistory>) {
                                //                                    Log.d(TAG, "onResponse: " + response.body().transactionsTotal);
                                if (SweetAlertBox.sweetAlertDialog != null) {
                                    SweetAlertBox.sweetAlertDialog!!.dismissWithAnimation()
                                }
                                addHistoryResponse(response.body())
                            }

                            override fun onFailure(call: Call<AddHistory>, t: Throwable) {

                            }
                        }
                        SweetAlertBox().showProgressDialog(this@ViewMyOrderActivity)
                        RetrofitCallback.addHistory(this@ViewMyOrderActivity, mOrderId!!, mSelectedOrderStatusId!!, notifyAdmin, notify, commentToAdmin.editText.text.toString(), RetrofitCustomCallback(mAddHistoryCallback, this@ViewMyOrderActivity))
                        //                            progress = ProgressDialog.show(ViewMyOrderActivity.this, getResources().getString(webkul.opencart.mobikul.R.string.please_wait), getResources().getString(webkul.opencart.mobikul.R.string.processing_request_response), true);
                        //                            progress.setCanceledOnTouchOutside(false);
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            //					---------------- Reorder button and return button ----------------

            val tableLayoutForOrderHistory = TableLayout(this@ViewMyOrderActivity)
            tableLayoutForOrderHistory.layoutParams = tableParams
            tableLayoutForOrderHistory.setBackgroundColor(Color.parseColor("#EEEEEE"))
            if (responseObject.has("histories")) {
                val histories = responseObject.getJSONArray("histories")
                for (i in 0 until histories.length()) {
                    val child1 = TableRowLayoutBinding.inflate(layoutInflater)
                    tableLayoutForOrderHistory.addView(child1.root)
                    val dateValue = child1.tableData1
                    dateValue.text = histories.getJSONObject(i).getString("date_added")

                    dateValue.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, .5.toInt().toFloat())
                    val orderStatus = child1.tableData2
                    orderStatus.text = histories.getJSONObject(i).getString("status")
                    orderStatus.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, .5.toInt().toFloat())

                    val Comment = child1.tableData3
                    Comment.text = Html.fromHtml(histories.getJSONObject(i).getString("comment"))
                    Comment.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, 1f)
                }
            }

            val childTotal = TableRowLayoutBinding.inflate(layoutInflater)
            tableLayoutForOrderHistory.addView(childTotal.root)

            val dateValueHeading = childTotal.tableData1
            dateValueHeading.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, .5.toInt().toFloat())
            dateValueHeading.setText(R.string.date_added)
            dateValueHeading.setTypeface(null, Typeface.BOLD)

            val orderStatusHeading = childTotal.tableData2
            orderStatusHeading.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, .5.toInt().toFloat())
            orderStatusHeading.setText(R.string.order_status)
            orderStatusHeading.setTypeface(null, Typeface.BOLD)

            val CommentHeading = childTotal.tableData3
            CommentHeading.layoutParams = TableRow.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, 1f)
            CommentHeading.setText(R.string.comment)
            CommentHeading.setTypeface(null, Typeface.BOLD)

            mSpinner = mBinding.myproreviewprogress
            mSpinner!!.visibility = View.GONE
            mContainer?.visibility = View.VISIBLE
        } catch (e: Exception) {
            log(e.toString())
            e.printStackTrace()
        }

    }*/

}
