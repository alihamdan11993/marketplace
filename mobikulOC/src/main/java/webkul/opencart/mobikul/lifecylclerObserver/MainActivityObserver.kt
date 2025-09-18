package webkul.opencart.mobikul.lifecylclerObserver

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.appcompat.content.res.AppCompatResources
import android.util.Log
import android.view.View
import cn.pedant.SweetAlert.SweetAlertDialog
import webkul.opencart.mobikul.*
import webkul.opencart.mobikul.activity.SubCategoryV3Theme
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.databinding.ActivityMainBinding
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.roomdatabase.AppDataBaseController
import webkul.opencart.mobikul.roomdatabase.RecentViewedTable
import webkul.opencart.mobikul.utils.AppSharedPreference

/**
 * Webkul Software. *
 *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */

class MainActivityObserver(val mContext: Context?, val mMainActivityBinding: ActivityMainBinding?) : LifecycleObserver {
    private var latestVersion = "1.0"
    private var currentVersion = "1.0"
    @OnLifecycleEvent(Lifecycle.Event.ON_CREATE)
    fun onCreate() {
        for (i in mFragmentNameArray.indices) {
            map.put(mFragmentNameArray[i]!!, i)
        }
        createBrowserUri()
        mContext as MainActivity
        deepLinking(mContext.intent)
        mContext.getSharedPreferences(Constant.WISHLIST_PREF, MODE_PRIVATE)?.edit()?.clear()?.apply()
    }

    private fun deepLinking(intent: Intent?) {
        if (intent != null && intent.data != null) {
            val uri = intent.data
            try {
                val referId = uri?.getQueryParameter("product_id").toString()
                if (referId != null) {
                    val product_name = uri?.getQueryParameter("name")
                    val intent = Intent(mContext, ((mContext as BaseActivity).application as MobikulApplication).viewProductSimple())
                    intent.putExtra("idOfProduct", referId)
                    intent.putExtra("nameOfProduct", product_name)
                    mContext.startActivity(intent)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun createBrowserUri() {
        val intent = Intent(Constant.getBaseUrl())
        intent.addCategory(Intent.CATEGORY_DEFAULT)
        intent.addCategory(Intent.CATEGORY_BROWSABLE)
        val bundle = Bundle()
        bundle.putString("msg_from_browser", "Launched from Browser")
        intent.putExtras(bundle)
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    fun onActivityResume() {
        mContext as MainActivity
        if (BuildConfig.isDemo) {
        }
        checkRecenViewedProduct()
        if (mMainActivityBinding != null) {
            if (mContext.supportFragmentManager.backStackEntryCount == 0) {
                mMainActivityBinding.navigation?.bottomHomeTv?.setTextColor(ContextCompat.getColor(mContext, R.color.accent_color))
                mMainActivityBinding.navigation?.bottomHome?.setImageDrawable(AppCompatResources.getDrawable(mContext, R.drawable.bottom_home_select))
            }
            mContext.getSharedPreferences("configureView", Context.MODE_PRIVATE).edit().putBoolean("isMainCreated", true).apply()
        }
        if (mContext.intent.hasExtra(Constant.CART_TO_HOMEPAGE)) {
            mMainActivityBinding?.container?.visibility = View.GONE
            mMainActivityBinding?.refresh?.visibility = View.VISIBLE
            mContext.setBottomHomeDefaultView()
            mContext.setHomeBottomView()
        }
        setBottomNavigationHome()
        if (AppSharedPreference.isLogin(mContext) &&
                AppSharedPreference.getWishListDelSet(mContext) != null &&
                AppSharedPreference.getWishListDelSet(mContext)?.isNotEmpty()!!)
            checkWishListProduct()
    }
    
    private fun checkWishListProduct() {
        mContext as MainActivity
        mContext?.let {
            AppSharedPreference.getWishListDelSet(mContext)
                    ?.map { m -> mMainActivityBinding?.homedata?.modules?.map { it.productList?.filter { it.productId == m }?.map { f -> f.wishlist_status = false } } }
        }
        mMainActivityBinding?.homedata = mMainActivityBinding?.homedata
        mContext.getSharedPreferences(Constant.WISHLIST_PREF, MODE_PRIVATE)?.edit()?.clear()?.apply()
    }

    private fun checkRecenViewedProduct() {
        val list: List<RecentViewedTable>? = mContext?.let { AppDataBaseController.getRecentViewedProducts(it) }
    }
    private fun setBottomNavigationHome() {
        mContext as MainActivity
        var topOnStackFragment = ""
        if (mContext.supportFragmentManager.backStackEntryCount >= 1) {
            topOnStackFragment = mContext.supportFragmentManager
                    .findFragmentByTag(mContext.supportFragmentManager
                            .getBackStackEntryAt(mContext.supportFragmentManager.backStackEntryCount - 1)
                            .name)?.javaClass?.simpleName!!
        } else {
            topOnStackFragment = mFragmentNameArray[0]!!
        }

        when (map[topOnStackFragment]) {
            0 -> {
                mMainActivityBinding?.navigation?.bottomHomeTv?.setTextColor(ContextCompat.getColor(mContext, R.color.accent_color))
                mMainActivityBinding?.navigation!!.bottomHome.setImageDrawable(AppCompatResources.getDrawable(mContext, R.drawable.bottom_home_select))
            }
            1 -> {
                mMainActivityBinding?.navigation!!.bottomCategory.setImageDrawable(AppCompatResources.getDrawable(mContext, R.drawable.bottom_category_select))
                setBottomNavLayout(mFragmentNameArray[1]!!)
                mMainActivityBinding.navigation.bottomCategoryTv.setTextColor(ContextCompat.getColor(mContext, R.color.accent_color))
            }
            2 -> {
                mMainActivityBinding?.navigation!!.bottomNotification.setImageDrawable(AppCompatResources.getDrawable(mContext, R.drawable.bottom_notification_select))
                setBottomNavLayout(mFragmentNameArray[2]!!)
                mMainActivityBinding.navigation.bottomNotificationTv.setTextColor(ContextCompat.getColor(mContext, R.color.accent_color))
            }
            3 -> {
                mMainActivityBinding?.navigation!!.bottomAccount.setImageDrawable(AppCompatResources.getDrawable(mContext, R.drawable.bottom_user_select))
                setBottomNavLayout(mFragmentNameArray[3]!!)
                mMainActivityBinding.navigation.bottomProfileTv.setTextColor(ContextCompat.getColor(mContext, R.color.accent_color))
            }
        }
    }


    fun setBottomNavLayout(fragment: String) {
        mContext as MainActivity
        mMainActivityBinding?.refresh?.visibility = View.GONE
        mMainActivityBinding?.container?.visibility = View.VISIBLE
        mContext.supportFragmentManager.findFragmentByTag(fragment)?.let {
            mContext.supportFragmentManager.beginTransaction()
                    .replace(mMainActivityBinding!!.container.id, it, fragment)
                    .commit()
        }
    }

    companion object {
        fun versionCompare(str1: String, str2: String): Int {
            Log.d("VersionCompare", "======>" + str1 + "======>" + str2)
            if (str1 == str2) {
                return -1
            } else {
                val vals1 = str1.split("\\.".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                val vals2 = str2.split("\\.".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                var i = 0
                while (i < vals1.size && i < vals2.size && vals1[i] == vals2[i]) {
                    i++
                }
                if (i < vals1.size && i < vals2.size) {
                    val diff = Integer.valueOf(vals1[i])!!.compareTo(Integer.valueOf(vals2[i]))
                    return Integer.signum(diff)
                }
                return Integer.signum(vals1.size - vals2.size)
            }
        }

        val map = HashMap<String, Int>()
    }

    val mFragmentNameArray = arrayOf(
            MainActivity::class.java.simpleName,
            SubCategoryV3Theme::class.java.simpleName,
            NotificationActivity::class.java.simpleName,
            ((mContext as BaseActivity).application as MobikulApplication).getProfileFragment()?.simpleName)
}
