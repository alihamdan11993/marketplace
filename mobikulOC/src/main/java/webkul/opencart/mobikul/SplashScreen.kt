package webkul.opencart.mobikul

import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.res.Configuration
import androidx.databinding.DataBindingUtil
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.StrictMode
import androidx.appcompat.app.AppCompatActivity
import android.view.View
import android.view.Window
import androidx.core.text.HtmlCompat
import com.google.gson.GsonBuilder
import cn.pedant.SweetAlert.SweetAlertDialog
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.helper.*
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.model.gethomepage.HomeDataModel
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.databinding.ActivitySplashscreenBinding
import webkul.opencart.mobikul.offline.database.DataBaseHandler
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.networkManager.NetworkErrorHandler
import webkul.opencart.mobikul.service.GetHomepageDataService
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.SweetAlertBox
import java.util.*

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */

class SplashScreen : AppCompatActivity() {
    private var isInternetAvailable: Boolean? = false
    private var mOfflineDataBaseHandler: DataBaseHandler? = null
    private var mBinding: ActivitySplashscreenBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseCustomEvents.sendAppOpenEvent(this)
        mOfflineDataBaseHandler = DataBaseHandler(this)

        this.requestWindowFeature(Window.FEATURE_NO_TITLE)
        isOnline()
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_splashscreen)
        if (!isInternetAvailable!!) {
            offlineDatabase()
        } else {
            mBinding?.progressBar2?.visibility = View.VISIBLE
            Handler().postDelayed(object : Runnable {
                override fun run() {
                    loadHomePage()
                }
            }, 1000)
        }
    }

    fun loadHomePage() {
        val databaseCursor = mOfflineDataBaseHandler?.selectFromOfflineDB("getHomepage", null)
        if (databaseCursor != null && databaseCursor.count != 0 && !intent.hasExtra("type") && !intent.hasExtra("notification_id")) {
            mBinding?.progressBar2?.visibility = View.VISIBLE
            startService(Intent(this@SplashScreen, GetHomepageDataService::class.java))
            databaseCursor.moveToFirst()
            val responseData = databaseCursor.getString(0)
            setLocale(getLangeCode(responseData))
            (application as MobikulApplication).getMainActivity()?.let {
                launchActivity(it, {
                    putExtra("data", responseData)
                    putExtra("service", "r")
                })

            }
            finish()
        } else {
            if (intent.hasExtra("type") || intent.hasExtra("notification_id")) {
                setNotification(intent)
            } /*else if (BuildConfig.isDemo) {
                mBinding?.progressBar2?.visibility = View.GONE
                if (!AppSharedPreference.getStoreTime(this).equals("")) {
                    val time = AppSharedPreference.getStoreTime(this)!!.toLong()
                    val currentTime = Date().time
                    if (AppSharedPreference.getStoreCode(this).equals("") || (currentTime - time) > 10800000)
                        setupLanguageLayout()
                    else {
                        openMainActivity()
                    }
                } else if (AppSharedPreference.getStoreTime(this).equals("")) {
                    setupLanguageLayout()
                } else {
                    openMainActivity()
                }
            } */else {
                openMainActivity()
            }
        }
    }

    private fun getLangeCode(responseData: String?): String? {
        try {
            return if (AppSharedPreference.getLocale(this@SplashScreen) != null) AppSharedPreference.getLocale(this@SplashScreen)
            else Gson().fromJson(responseData, HomeDataModel::class.java).languages?.code
        } catch (ex:Exception) {
            return "en"
        }
    }

    private fun setLocale(code: String?) {
        if (code != null) {
            val locale = Locale(code)
            Locale.setDefault(locale)
            val config = Configuration()
            config.locale = locale
            resources.updateConfiguration(config, resources.displayMetrics)
            if (Build.VERSION.SDK_INT >= 25) {
                val configuration = resources.configuration
                getApplicationContext().createConfigurationContext(configuration);
                createConfigurationContext(configuration);
            }
        }
    }

    private fun setNotification(intent: Intent) {
        var notificationType = ""
        if (intent.hasExtra("type")) {
            notificationType = intent.extras!!.get("type") as String
        }
        //intent.extras!!.get("type") as String
        val intent1: Intent
        if (notificationType == "product") {
            intent1 = Intent(this, (application as MobikulApplication).viewProductSimple())
            intent1.putExtra("idOfProduct", intent.extras!!.get("id") as String)
            intent1.putExtra("nameOfProduct", intent.extras!!.get("title") as String)
            intent1.putExtra("isNotification", intent.extras!!.get("title") as String)
            this.finish()
            startActivity(intent1)
        } else if (notificationType == "category") {
            intent1 = Intent(this, CategoryActivity::class.java)
            intent1.putExtra("ID", intent.extras!!.get("id") as String)
            intent1.putExtra("CATEGORY_NAME", intent.extras!!.get("title") as String)
            intent1.putExtra("type", "category")
            intent1.putExtra("isNotification", intent.extras!!.get("title") as String)
            intent1.putExtra("isNotification", intent.extras!!.get("title") as String)
            this.finish()
            startActivity(intent1)
        } else if (notificationType.equals("Custom", ignoreCase = true)) {
            intent1 = Intent(this, CategoryActivity::class.java)
            intent1.putExtra("type", "custom")
            intent1.putExtra("id", intent.extras!!.get("id") as String)
            intent1.putExtra("isNotification", intent.extras!!.get("title") as String)
            this.finish()
            startActivity(intent1)
        }  else {
            intent1 = Intent(this, otherActivty::class.java)
            var message = intent.extras!!.get("content") as String
            if (intent.hasExtra("comment")) {
                var comment = intent.extras!!.get("comment") as String
                message = message+". "+comment
            }
            intent1.putExtra("title", intent.extras!!.get("title") as String)
            intent1.putExtra("shortDiscription", message)
            intent1.putExtra("type", "other")
            this.finish()
            startActivity(intent1)
        }
    }

    private fun openMainActivity() {
        mBinding?.llLangauge?.visibility = View.GONE
        mBinding?.progressBar2?.visibility = View.VISIBLE
        if (android.os.Build.VERSION.SDK_INT > 9) {
            val policy = StrictMode.ThreadPolicy.Builder().permitAll().build()
            StrictMode.setThreadPolicy(policy)
        }
        initilizingData(this@SplashScreen)
    }

    private fun initilizingData(splashScreen: SplashScreen) {
        val apiLoginModelCallback = object : Callback<ApiLoginModel> {
            override fun onResponse(call: Call<ApiLoginModel>, response: Response<ApiLoginModel>) {

                if (!(response.body().isFault(response.body())!! && response.body().isError(response.body())!!)) {
                    AppSharedPreference.editSharedPreference(this@SplashScreen,
                            Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_WK_TOKEN, response.body()!!.wkToken.toString())
                    AppSharedPreference.setStoreCode(this@SplashScreen, response.body()?.language!!)
                    AppSharedPreference.setCurrencyCode(this@SplashScreen, response.body()?.currency!!)
                    initilizingData(splashScreen)
                } else {
                    initilizingData(splashScreen)
                }
            }

            override fun onFailure(call: Call<ApiLoginModel>, t: Throwable) {
                NetworkErrorHandler.showErrorDialog(this@SplashScreen,t)
            }
        }

        val homeDataModelCallback = object : Callback<HomeDataModel> {
            override fun onResponse(call: Call<HomeDataModel>, response: Response<HomeDataModel>) {
                val homeModel = response
                if (!response.body().isFault(response.body())!!) {
                    AppSharedPreference.setLanguageCode(this@SplashScreen, homeModel?.body()?.languages?.code)
                    checkForVerstion(response)
                } else {
                    apiLoginModelCallback?.let { RetrofitCallback.apiLoginCall(splashScreen, it) }
                }
            }

            override fun onFailure(call: Call<HomeDataModel>, t: Throwable) {
                NetworkErrorHandler.showErrorDialog(this@SplashScreen,t)
            }
        }

        homeDataModelCallback?.let {
            RetrofitCallback.getHomePageCall(this@SplashScreen,
                    it)
        }
    }


    private fun setupLanguageLayout() {
        mBinding?.llLangauge?.visibility = View.VISIBLE
       // mBinding?.backgroundImage?.alpha = .5f
        mBinding?.setIsLoading(false)
        mBinding?.englishRb?.setChecked(true)
        mBinding?.continueBtn?.setOnClickListener(View.OnClickListener {
            mBinding?.llLangauge?.visibility = View.GONE
            mBinding?.progressBar2?.visibility = View.VISIBLE
            val baseModelCallback = object : Callback<BaseModel> {
                override fun onResponse(call: Call<BaseModel>, response: Response<BaseModel>) {
                    if (response.body()!!.error == 0) {
                        SweetAlertBox.dissmissSweetAlertBox()
                        openMainActivity()
                    }
                }

                override fun onFailure(call: Call<BaseModel>, t: Throwable) {

                }
            }
            if (mBinding?.englishRb?.isChecked()!!) {
                saveTime("en")
                RetrofitCallback.languageCall(this@SplashScreen, "en-gb", RetrofitCustomCallback(baseModelCallback, this))
            } else if (mBinding!!.arabicRb.isChecked()) {
                saveTime("ar")
                RetrofitCallback.languageCall(this@SplashScreen, "ar", RetrofitCustomCallback(baseModelCallback, this))
            } else {
                MakeToast.instance.longToast(this@SplashScreen, "Please Choose Language.")
            }
        })
    }

    private fun saveTime(code: String) {
        AppSharedPreference.setStoreCode(this@SplashScreen, code)
        mBinding?.llLangauge?.visibility = View.GONE
       // mBinding?.backgroundImage?.alpha = 1.0f
        AppSharedPreference.setStoreTime(this@SplashScreen, Date().time.toString())
    }

    private fun checkForVerstion(response: Response<HomeDataModel>) {
        val homeData = GsonBuilder().create().toJson(response.body())
        setLocale(response.body()?.languages?.code)
        mOfflineDataBaseHandler?.updateIntoOfflineDB("getHomepage", homeData, null)
        (application as MobikulApplication).getMainActivity()?.let {
            launchActivity(it, {
                putExtra("data", homeData)
            })

        }
        finish()
    }

    private fun offlineDatabase() {
        val databaseCursor = mOfflineDataBaseHandler?.selectFromOfflineDB("getHomepage", null)
        if (databaseCursor != null) {
            if (databaseCursor.count != 0) {
                databaseCursor.moveToFirst()
                val responseData = databaseCursor.getString(0)
                databaseCursor.close()
                setContentView(R.layout.activity_splashscreen)
                if (android.os.Build.VERSION.SDK_INT > 9) {
                    val policy = StrictMode.ThreadPolicy.Builder().permitAll().build()
                    StrictMode.setThreadPolicy(policy)
                }
                (application as MobikulApplication).getMainActivity()?.let {
                    launchActivity(it, {
                        putExtra("data", responseData)
                    })

                }
                finish()
            } else {
                val noInternet = SweetAlertDialog(this@SplashScreen, SweetAlertDialog.WARNING_TYPE)
                noInternet.setTitleText(getString(R.string.warning))
                        .setContentText(resources.getString(R.string.intenet_unavailable))
                        .setConfirmText(resources.getString(R.string.retry))
                        .setConfirmClickListener {
                            finish()
                            startActivity(intent)
                            noInternet.dismissWithAnimation()
                        }
                        .show()
            }
        } else {
            val dialogClickListener = DialogInterface.OnClickListener { dialog, which ->
                when (which) {
                    DialogInterface.BUTTON_POSITIVE -> if (Build.VERSION.SDK_INT >= 11) {
                        recreate()
                    } else {
                        finish()
                        startActivity(intent)
                    }
                }
            }
            val builder = AlertDialog.Builder(this@SplashScreen, R.style.AlertDialogTheme)
            builder.setMessage(resources.getString(R.string.intenet_unavailable))
                    .setPositiveButton(resources.getString(R.string.retry),
                            dialogClickListener).setCancelable(false)
                    .show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RC_UPDATE_APP_FROM_PLAYSTORE) {
            val intent = intent
            finish()
            startActivity(intent)
        }

    }

    fun isOnline() {
        val conMgr = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        isInternetAvailable = !(netInfo == null || !netInfo.isConnected || !netInfo.isAvailable)
    }

    companion object {
        private val RC_UPDATE_APP_FROM_PLAYSTORE = 100
    }
}