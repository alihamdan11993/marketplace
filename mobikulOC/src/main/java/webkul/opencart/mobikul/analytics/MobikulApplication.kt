package webkul.opencart.mobikul.analytics

import android.app.Activity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ProcessLifecycleOwner
import android.content.Context
import androidx.multidex.MultiDex
import androidx.multidex.MultiDexApplication
import android.util.Log
import androidx.fragment.app.Fragment
import com.google.android.gms.analytics.GoogleAnalytics
import com.google.android.gms.analytics.Tracker
import com.google.firebase.analytics.FirebaseAnalytics
import webkul.opencart.mobikul.CategoryActivity
import webkul.opencart.mobikul.MainActivity
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.ViewProductSimple
import webkul.opencart.mobikul.fragment.ProfileFragment

open class MobikulApplication : MultiDexApplication(), LifecycleObserver {

    private var mTracker: Tracker? = null
    var mFirebaseAnalyticsInstance : FirebaseAnalytics ?= null

    // To enable debug logging use: adb shell setprop log.tag.GAv4 DEBUG
    val defaultTracker: Tracker?
        @Synchronized get() {
            if (mTracker == null) {
               /* val analytics = GoogleAnalytics.getInstance(this)
                mTracker = analytics.newTracker(R.xml.app_tracker)
                mTracker!!.enableExceptionReporting(true)*/
            }
            return mTracker
        }

    @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
    internal fun onStop() {
        Log.d("OnLifecycleEvent", "===MobikulApplication====ON_STOP==>Application")
        //        Intent intent = new Intent(getApplicationContext(), CartBroadCast.class);
        //        PendingIntent pendingIntent = PendingIntent.getBroadcast(
        //                getApplicationContext(),
        //                0,
        //                intent,
        //                PendingIntent.FLAG_ONE_SHOT);
        //        AlarmManager mgr = (AlarmManager) getApplicationContext()
        //                .getSystemService(Context.ALARM_SERVICE);
        //        if (mgr != null) {
        //            mgr.setRepeating(AlarmManager.RTC_WAKEUP,
        //                    System.currentTimeMillis() + 6000,
        //                    System.currentTimeMillis() + 6000,
        //                    pendingIntent);
        //        }
    }


    @OnLifecycleEvent(Lifecycle.Event.ON_START)
    internal fun onStart() {
        Log.d("OnLifecycleEvent", "===MobikulApplication====ON_START==>Application")
    }


    //    private lateinit var refWatcher: RefWatcher
    override fun onCreate() {
        super.onCreate()
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
        instance = this
        mFirebaseAnalyticsInstance = FirebaseAnalytics.getInstance(this);
//        if (LeakCanary.isInAnalyzerProcess(this)) {
//            return
//        }
//        refWatcher = LeakCanary.install(this)
    }


    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        Log.d("ApplicationClass", "onTrimMemory: ")
        getSharedPreferences(Constant.SYNC_STATUS, Context.MODE_PRIVATE).edit().putBoolean(Constant.SYNC_STATUS, true).apply()
    }

    fun viewCategoryList(): Class<*> {
        return CategoryActivity::class.java
    }

    open fun viewCategoryGrid(): Class<*> {
        return CategoryActivity::class.java
    }

    open fun viewProductSimple(): Class<*> {
        return ViewProductSimple::class.java
    }

    open fun viewMarketPlaceHome(): Class<*>? {
        return null
    }

    open fun addProduct(): Class<*>? {
        return null
    }

    open fun productList(): Class<*>? {
        return null
    }

    open fun viewSellerDashBoard(): Class<*>? {
        return null
    }

    open fun viewSellerOrderHistory(): Class<*>? {
        return null
    }

    open fun viewSellerProfile(): Class<*>? {
        // TODO Auto-generated method stub
        return null
    }

    open fun sellerReview(): Class<*>? {
        return null
    }


    open fun sellerTransaction(): Class<*>? {
        return null
    }

    open fun getMainActivity() : Class<*>{
        return MainActivity::class.java
    }

    open fun sellerInvoice() : Class<*>? {
        return null
    }

    open fun getProfileFragment() : Class<*>? {
        return ProfileFragment::class.java
    }

    open fun getProfileFragmentInstance() : Fragment{
        return ProfileFragment()
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        MultiDex.install(this)
    }

    companion object {
//        @JvmStatic
//        public fun getRefWatcher(context: Context): RefWatcher {
//            val applicationContext = context.applicationContext as MobikulApplication
//            return applicationContext.refWatcher
//        }

        @get:Synchronized
        var instance: MobikulApplication? = null
            private set
        var activity: Activity? = null
    }

}