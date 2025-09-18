package webkul.opencart.mobikul

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.databinding.DataBindingUtil
import android.graphics.drawable.LayerDrawable
import android.net.ConnectivityManager
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import kotlinx.android.synthetic.main.activity_addr_book.*
import kotlinx.android.synthetic.main.delivery_boy_layout.*

import java.util.ArrayList

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.adapter.GetAddressAdapter
import webkul.opencart.mobikul.adapterModel.GetAddressAdaperModel
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.model.getaddressmodel.GetAddress
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.databinding.ActivityAddrBookBinding
import webkul.opencart.mobikul.helper.launchActivity
import webkul.opencart.mobikul.helper.setToolbar
import webkul.opencart.mobikul.utils.AppSharedPreference

class AddrBookActivity : BaseActivity() {
    internal var REQUEST_CODE_ADDRESS = 1
    internal lateinit var mAddrbookdataContainer: LinearLayout
    private var mIsInternetAvailableAddressBook: Boolean = false
    private var mBinding: ActivityAddrBookBinding? = null
    private val ADDRESS_RETURN = 201
    private var mAddressCallback: Callback<GetAddress>? = null
    private var mAdapter: GetAddressAdapter? = null
    private var mList: ArrayList<GetAddressAdaperModel>? = null

    override fun isOnline() {
        val conMgr = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        mIsInternetAvailableAddressBook = !(netInfo == null || !netInfo.isConnected || !netInfo.isAvailable)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.nothing, R.anim.fadeout)
        setResult(ADDRESS_RETURN)
    }

    override fun onResume() {
        if (itemCart != null) {
            val customerDataShared = getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Context.MODE_PRIVATE)
            val icon = itemCart!!.icon as LayerDrawable
            customerDataShared.getString("cartItems", "0")?.let { Utils.setBadgeCount(this, icon, it) }
        }
        super.onResume()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isOnline()
        if (!mIsInternetAvailableAddressBook) {
            showDialog(this)
        } else {
            mBinding = DataBindingUtil.setContentView(this, R.layout.activity_addr_book)
            setToolbar(mBinding?.toolbar?.findViewById(R.id.toolbar), getString(R.string.addrbook_action_title), true)
            mBinding?.addressLayout?.isNestedScrollingEnabled = true
            mBinding?.addrbookContainer!!.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            if (!AppSharedPreference.isLogin(this)) {
                launchActivity(LoginActivity::class.java)
            }
            mList = ArrayList()
            makeApiCall()
        }
    }

    private fun makeApiCall() {
        mAddressCallback = object : Callback<GetAddress> {
            @SuppressLint("WrongConstant")
            override fun onResponse(call: Call<GetAddress>, response: Response<GetAddress>) {
                if (response.body()!!.error != 1) {
                    mBinding?.addrbookprogress!!.visibility = View.GONE
                    mBinding?.addrbookContainer!!?.visibility = View.VISIBLE
                    mBinding?.addressLayout?.removeAllViews()
                    if (mList!!.size != 0) {
                        mList!!.clear()
                    }
                    if (response.body()?.addressData?.size == 0) {
                        error_tv?.visibility = View.VISIBLE
                    } else {
                        error_tv?.visibility = View.GONE
                    }
                    for (i in 0 until response.body()?.addressData!!.size) {
                        mList?.add(GetAddressAdaperModel(response.body()!!.addressData!![i].addressId, response.body()!!.addressData!![i].value!!, response.body()!!.default))
                        mAdapter = GetAddressAdapter(this@AddrBookActivity, mList!!)
                        mBinding?.addressLayout?.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@AddrBookActivity, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
                        mBinding?.addressLayout?.adapter = mAdapter
                    }
                } else if (response.body()?.error!! == 1) {
                    mBinding?.addrbookprogress!!.visibility = View.GONE
                    error_tv?.visibility = View.VISIBLE
                    error_tv?.text = response.body()?.message
                } else {
                    mBinding?.addrbookprogress!!.visibility = View.GONE
                }
            }

            override fun onFailure(call: Call<GetAddress>, t: Throwable) {
                t.printStackTrace()
            }
        }
        RetrofitCallback.getAddressCall(this@AddrBookActivity, RetrofitCustomCallback(mAddressCallback, this@AddrBookActivity))
    }

    fun addNewAddress(v: View) {
        launchActivity(NewAddressForm::class.java, { putExtra("activity_title", resources.getString(R.string.add_new_add)) }, REQUEST_CODE_ADDRESS)
    }

    fun changeAddress(v: View) {
        launchActivity(NewAddressForm::class.java, {
            putExtra("mAddressId", v.tag.toString())
            putExtra("activity_title", resources.getString(R.string.add_new_add))
        }, REQUEST_CODE_ADDRESS)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == REQUEST_CODE_ADDRESS && resultCode == Activity.RESULT_OK) {
            setResult(Activity.RESULT_OK)
            RetrofitCallback.getAddressCall(this@AddrBookActivity, RetrofitCustomCallback(mAddressCallback, this@AddrBookActivity))
        }
    }
}
