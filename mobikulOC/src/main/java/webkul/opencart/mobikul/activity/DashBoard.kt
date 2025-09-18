package webkul.opencart.mobikul.activity

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import androidx.databinding.DataBindingUtil
import android.graphics.Color
import android.net.ConnectivityManager
import androidx.core.content.ContextCompat
import android.os.Bundle
import com.google.android.material.appbar.AppBarLayout
import androidx.appcompat.widget.Toolbar
import android.util.Log
import android.view.Menu
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.fragment.app.Fragment
import org.json.JSONObject
import java.util.ArrayList
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.fragment.DashBoardMyOrders
import webkul.opencart.mobikul.fragment.DashBoardMyReview
import webkul.opencart.mobikul.fragment.DashboardMyAddress
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.databinding.ActivityDashBoardNewBinding

/**
Webkul Software. *
@Mobikul
@OpencartMobikul
@author Webkul
@copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
@license https://store.webkul.com/license.html
 */
class DashBoard : BaseActivity() {
    private var mBinding: ActivityDashBoardNewBinding? = null
    private var mTitle: TextView? = null


    override fun onBackPressed() {
        overridePendingTransition(R.anim.nothing, R.anim.fadeout)
        super.onBackPressed()
        this.finish()
    }

    fun checkConn(): Boolean {
        val conMgr = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        return !(netInfo == null || !netInfo.isConnected || !netInfo.isAvailable)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            val intent = intent
            this.finish()
            startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_dash_board_new)
        hideSoftKeyboard(mBinding!!.root)
        this.window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)
        val toolbarDashboard = mBinding!!.toolbar
        val appBarLayout = mBinding!!.appbar
        appBarLayout.addOnOffsetChangedListener(object : AppBarLayout.OnOffsetChangedListener {
            override fun onOffsetChanged(p0: AppBarLayout?, p1: Int) {
                if (p1 <= -216) {
                    toolbarDashboard!!.setBackgroundColor(ContextCompat.getColor(this@DashBoard, R.color.light_gray_color1))
                    menu!!.findItem(R.id.action_bell).isVisible = false
                    menu!!.findItem(R.id.action_cart).isVisible = true
                } else {
                    toolbarDashboard!!.setBackgroundColor(ContextCompat.getColor(this@DashBoard, R.color.light_gray_color1))
                    if (menu != null) {
                        menu!!.findItem(R.id.action_bell).isVisible = false
                        menu!!.findItem(R.id.action_cart).isVisible = true
                    }
                }
            }
        })
        setSupportActionBar(toolbarDashboard)
        val actionBar = supportActionBar
        actionBar?.setDisplayHomeAsUpEnabled(true)
        mTitle = mBinding!!.toolbar.findViewById<View>(R.id.title) as TextView
        mTitle!!.text = getString(R.string.dashboard_action_title)
        mTitle!!.setTextColor(ContextCompat.getColor(this@DashBoard, R.color.gray))
        if (!checkConn()) {
            showDialog(this)
        } else {
          setData()
        }
    }

    private fun setData() {
        val fragmentArrayList = ArrayList<Fragment>()
        val tabLayout = mBinding!!.dashboardTablayout
        val dashboad_pager = mBinding!!.dashboardPager
        val dashboardMyAddress = DashboardMyAddress()
        val dashBoardMyOrders = DashBoardMyOrders()
        val dashBoardMyReview = DashBoardMyReview()
        fragmentArrayList!!.add(dashboardMyAddress!!)
        fragmentArrayList!!.add(dashBoardMyOrders!!)
        fragmentArrayList!!.add(dashBoardMyReview!!)
        val titles = arrayOf(resources.getString(R.string.myaddress), resources.getString(R.string.myorders), resources.getString(R.string.myreviews))
        dashboad_pager!!.adapter = DashboardPagerAdapter(supportFragmentManager, fragmentArrayList!!, titles!!)
        tabLayout?.setupWithViewPager(dashboad_pager)
        tabLayout?.setTabTextColors(ContextCompat.getColor(this@DashBoard, R.color.light_gray_color1), Color.parseColor("#FFFFFF"))
        val view = this.currentFocus
        if (view != null) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.action_bell).isVisible = false
        return super.onPrepareOptionsMenu(menu)
    }

    private inner class DashboardPagerAdapter(fm: androidx.fragment.app.FragmentManager, internal var fragmentArrayList: ArrayList<androidx.fragment.app.Fragment>, internal var titles: Array<String>) : androidx.fragment.app.FragmentPagerAdapter(fm) {

        override fun getItem(position: Int): androidx.fragment.app.Fragment {
            return fragmentArrayList[position]
        }

        override fun getCount(): Int {
            return 2
        }

        override fun getPageTitle(position: Int): CharSequence? {
            return titles[position]
        }
    }


}
