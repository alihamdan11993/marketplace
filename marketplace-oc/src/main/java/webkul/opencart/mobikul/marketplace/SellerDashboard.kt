package webkul.opencart.mobikul.marketplace

import android.content.Context
import androidx.databinding.DataBindingUtil
import android.os.Bundle
import androidx.appcompat.widget.Toolbar
import android.view.View
import java.util.ArrayList
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.helper.setToolbar
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.marketplace.databinding.ActivitySellerDashboardBinding

class SellerDashboard : BaseActivity() {
    private var isSellerDashboardCreated = "no"
    private var mAdapter: ViewPagerAdapter? = null
    private var mBinding: ActivitySellerDashboardBinding? = null
    private val range = "month"
    private var sellerDashboard: webkul.opencart.mobikul.model.sellerdashboardmodel.SellerDashboard? = null
    private var mCheckAnalytics: androidx.fragment.app.Fragment? = null
    private var mGoogleMap: androidx.fragment.app.Fragment? = null
    private var mLatestOrders: androidx.fragment.app.Fragment? = null

    override fun onBackPressed() {
        overridePendingTransition(webkul.opencart.mobikul.R.anim.nothing, R.anim.fadeout)
        super.onBackPressed()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isOnline()
        if (!isInternetAvailable) {
            showDialog(this)
        } else {
            mBinding = DataBindingUtil.setContentView(this, R.layout.activity_seller_dashboard)
            setToolbar(mBinding!!.toolbar?.findViewById<Toolbar>(R.id.toolbar),getString(R.string.seller_dashboard),true)
            configShared = getSharedPreferences("configureView", Context.MODE_PRIVATE)
            mCheckAnalytics = OneFragment()
            mGoogleMap = TwoFragment()
            mLatestOrders = FourFragment()
            makeApiCall()
        }
    }

    private fun makeApiCall() {
        val sellerDashboardCallback = object : Callback<webkul.opencart.mobikul.model.sellerdashboardmodel.SellerDashboard> {
            override fun onResponse(call: Call<webkul.opencart.mobikul.model.sellerdashboardmodel.SellerDashboard>,
                                    response: Response<webkul.opencart.mobikul.model.sellerdashboardmodel.SellerDashboard>) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response.body()!!.error != 1) {
                    sellerDashboard = response.body()
                    findViewById<View>(R.id.main_progress_bar).visibility = View.GONE
                    if (isSellerDashboardCreated.equals("No", ignoreCase = true)) {
                        if (sellerDashboard != null) {
                            (mCheckAnalytics as OneFragment).getSellerDashboardData(this@SellerDashboard, sellerDashboard!!)
                            (mGoogleMap as TwoFragment).getSellerDashboardData(this@SellerDashboard, sellerDashboard!!)
                            (mLatestOrders as FourFragment).getSellerDashboardData(this@SellerDashboard, sellerDashboard!!)
                            setupViewPager(mBinding!!.viewpager!!)
                            mBinding!!.tabs!!.setupWithViewPager(mBinding!!.viewpager!!)
                            isSellerDashboardCreated = "yes"
                        }
                    }
                }
            }

            override fun onFailure(call: Call<webkul.opencart.mobikul.model.sellerdashboardmodel.SellerDashboard>, t: Throwable) {
                SweetAlertBox.dissmissSweetAlertBox()
                t.printStackTrace()
            }
        }
        RetrofitCallback.getSellerDashboardCall(this@SellerDashboard, range, RetrofitCustomCallback(sellerDashboardCallback, this@SellerDashboard))

    }


    private fun setupViewPager(viewPager: androidx.viewpager.widget.ViewPager) {
        mAdapter = ViewPagerAdapter(supportFragmentManager)
        (mCheckAnalytics as OneFragment).getPagerAdapter(mAdapter!!)
        mAdapter!!.addFrag(mCheckAnalytics, resources.getString(R.string.your_income))
        mAdapter!!.addFrag(mGoogleMap, resources.getString(R.string.world_map))
        mAdapter!!.addFrag(mLatestOrders, resources.getString(R.string.latest_order))
        viewPager.adapter = mAdapter
    }


    inner class ViewPagerAdapter(manager: androidx.fragment.app.FragmentManager) : androidx.fragment.app.FragmentStatePagerAdapter(manager) {
        private val mFragmentList = ArrayList<androidx.fragment.app.Fragment>()
        private val mFragmentTitleList = ArrayList<String>()

        override fun getItem(position: Int): androidx.fragment.app.Fragment {
            return mFragmentList[position]
        }

        override fun getCount(): Int {
            return mFragmentList.size
        }

        fun addFrag(fragment: androidx.fragment.app.Fragment?, title: String) {
            fragment?.let { mFragmentList.add(it) }
            mFragmentTitleList.add(title)
        }

        override fun getPageTitle(position: Int): CharSequence? {
            return mFragmentTitleList[position]
        }
    }
}
