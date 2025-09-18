package webkul.opencart.mobikul

import android.annotation.SuppressLint
import android.content.Context
import androidx.databinding.DataBindingUtil
import android.graphics.Point
import android.graphics.drawable.LayerDrawable
import android.net.ConnectivityManager
import android.os.Bundle
import android.view.Menu
import android.view.View
import android.widget.ProgressBar
import java.util.ArrayList
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.adapter.WishlistRvAdapter
import webkul.opencart.mobikul.adapterModel.GetWishlistAdapterModel
import webkul.opencart.mobikul.model.getwishlist.GetWishlist
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.databinding.ActivityMyWishlistBinding
import webkul.opencart.mobikul.helper.launchActivity
import webkul.opencart.mobikul.helper.setToolbar


class MyWishlistActivity : BaseActivity() {
    internal lateinit var mSpinner: ProgressBar
    var mBinding: ActivityMyWishlistBinding? = null
    private var mWishlistCallback: Callback<GetWishlist>? = null
    private var mAdapter: WishlistRvAdapter? = null

    override fun isOnline() {
        val conMgr = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        isInternetAvailable = !(netInfo == null || !netInfo.isConnected || !netInfo.isAvailable)
    }

    override fun onResume() {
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
        if (!isInternetAvailable) {
            showDialog(this)
        } else {
            mBinding = DataBindingUtil.setContentView(this, R.layout.activity_my_wishlist)
            mMobikulApplication = application as MobikulApplication
            setToolbar(mBinding?.toolbar?.findViewById(R.id.toolbar), getString(R.string.mywishlist_action_title), true)
            if (!AppSharedPreference.isLogin(this)) {
                SweetAlertBox().showWarningWishlistPopUp(this@MyWishlistActivity, "", resources.getString(R.string.guest_wishlist_msg))
            } else {
                makeApiCall()
                AppSharedPreference.updateWishlistStatus(this, true)
                mBinding?.movetohomepage?.setOnClickListener {
                    finish()
                    launchActivity((application as MobikulApplication).getMainActivity())
                }
            }
        }
    }

    private fun makeApiCall() {
        mWishlistCallback = object : Callback<GetWishlist> {
            override fun onResponse(call: Call<GetWishlist>, response: Response<GetWishlist>) {
                setWishlistData(response.body())
            }
            override fun onFailure(call: Call<GetWishlist>, t: Throwable) {
                t.printStackTrace()
            }
        }
        RetrofitCallback.getWishlistCall(this@MyWishlistActivity, RetrofitCustomCallback(mWishlistCallback, this@MyWishlistActivity))
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        menu?.findItem(R.id.action_wishlist)?.setVisible(false)
        return super.onPrepareOptionsMenu(menu)
    }

    @SuppressLint("WrongConstant")
    private fun setWishlistData(wishlistData: GetWishlist?) {
        if (wishlistData?.wishlistData != null) {
            if (wishlistData.wishlistData!!.isNotEmpty()) {
                val list = ArrayList<GetWishlistAdapterModel>()
                val wishlistRecyclerview = mBinding!!.wishlistRecyclerview
                for (i in 0 until wishlistData.wishlistData!!.size) {
                    list.add(GetWishlistAdapterModel(
                            wishlistData.wishlistData!![i].productId,
                            wishlistData.wishlistData!![i].name!!,
                            wishlistData.wishlistData!![i].thumb,
                            wishlistData.wishlistData!![i].price!!,
                            wishlistData.wishlistData!![i].formattedSpecial,
                            wishlistData.wishlistData!![i].special,
                            wishlistData.wishlistData!![i].stock,
                            wishlistData.wishlistData!![i].hasOption!!,
                            wishlistData.wishlistData!![i].dominantColor,
                            wishlistData.wishlistData!![i].isAr,
                            wishlistData.wishlistData!![i].model))
                }
                mBinding?.mywishlistContainer?.visibility = View.VISIBLE
                mAdapter = WishlistRvAdapter(this@MyWishlistActivity, list)
                wishlistRecyclerview?.adapter = mAdapter
                wishlistRecyclerview?.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@MyWishlistActivity, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
                mSpinner = mBinding!!.mywishlistprogress
                mSpinner.visibility = View.GONE
            }
        } else {
            mBinding?.scrollView?.visibility = View.GONE
            mBinding?.emptyLayout?.visibility = View.VISIBLE
            mBinding?.emptyText?.text = wishlistData?.message
            mBinding?.emptyText?.visibility = View.VISIBLE
        }
        mSpinner = mBinding?.mywishlistprogress!!
        mSpinner.visibility = View.GONE
    }

    fun updateWishlist() {
        mSpinner.visibility = View.VISIBLE
        RetrofitCallback.getWishlistCall(this@MyWishlistActivity, RetrofitCustomCallback(mWishlistCallback, this@MyWishlistActivity))
    }

}
