package webkul.opencart.mobikul.activity

import android.content.Context
import android.net.ConnectivityManager
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import kotlinx.android.synthetic.main.activity_order_return_view.*
import org.greenrobot.eventbus.Subscribe
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.adapter.OrderReturnAdapter
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.eventbus.GlobalEventBus
import webkul.opencart.mobikul.model.orderreturnmodel.OrderReturn
import webkul.opencart.mobikul.model.orderreturnmodel.ReturnDatum
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.SealedClass
import webkul.opencart.mobikul.helper.setToolbar
import webkul.opencart.mobikul.utils.SweetAlertBox

class OrderReturnView : BaseActivity() {
    fun checkConn(): Boolean {
        val conMgr = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        return !(netInfo == null || !netInfo.isConnected || !netInfo.isAvailable)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_return_view)
        setToolbar(findViewById<ViewGroup>(R.id.toolbar).findViewById<android.widget.Toolbar>(R.id.toolbar) as androidx.appcompat.widget.Toolbar, getString(R.string.return_inforation), true)
        if (!checkConn()) {
            showDialog(this)
        } else {
            makeApiCall()
        }
    }

    private fun makeApiCall() {
        val callback = object : Callback<OrderReturn> {
            override fun onFailure(call: Call<OrderReturn>?, t: Throwable?) {
                t?.printStackTrace()
            }

            override fun onResponse(call: Call<OrderReturn>?, response: Response<OrderReturn>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response!!.body()!!.error != 1) {
                    if (response.body()!!.returnData!!.size != 0) {
                        setData(response.body()!!.returnData!!)
                    } else {
                        error_tv.visibility = View.VISIBLE
                        error_tv.text = resources.getString(R.string.no_return)
                    }
                } else {
                    error_tv.visibility = View.VISIBLE
                    error_tv.text = resources.getString(R.string.no_return)
                }
            }
        }
        SweetAlertBox().showProgressDialog(this)
        RetrofitCallback.orderReturnViewCall(this, RetrofitCustomCallback<OrderReturn>(callback, this))
    }

    override fun onStart() {
        super.onStart()
        GlobalEventBus.mEventBus?.register(this)
    }

    override fun onStop() {
        super.onStop()
        GlobalEventBus.mEventBus?.unregister(this)
    }

    @Subscribe
    fun getMessageEvent(message: String) {
//        Toast.makeText(this,message,Toast.LENGTH_LONG).show()
    }


    private fun setData(returnData: List<ReturnDatum>) {
        val recylcerView: androidx.recyclerview.widget.RecyclerView = findViewById(R.id.order_return) as androidx.recyclerview.widget.RecyclerView
        val list = ArrayList<SealedClass.OrderReview>()
        for (i in returnData.indices) {
            list.add(SealedClass.OrderReview(
                    returnData.get(i).returnId!!,
                    returnData.get(i).orderId!!,
                    returnData.get(i).name!!,
                    returnData.get(i).status!!,
                    returnData.get(i).dateAdded!!))
        }
        recylcerView.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
        recylcerView.adapter = OrderReturnAdapter(list, this)
    }
}
