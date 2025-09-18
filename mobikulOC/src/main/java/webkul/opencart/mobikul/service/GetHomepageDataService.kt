package webkul.opencart.mobikul.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.google.gson.GsonBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.ApiLoginModel
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.model.gethomepage.HomeDataModel
import webkul.opencart.mobikul.networkManager.NetworkErrorHandler
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.offline.database.DataBaseHandler
import webkul.opencart.mobikul.utils.AppSharedPreference

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */

class GetHomepageDataService : Service() {

    companion object {
        val TAG = this::class.java.simpleName
    }

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onCreate() {
        Log.d(TAG, "OnCreate======>")
        makeHomeDataCall()
        super.onCreate()
    }

    private fun makeHomeDataCall() {
        Log.d(TAG, "makeHomeDataCall======>")
        val apiCallback = object : Callback<ApiLoginModel> {
            override fun onFailure(call: Call<ApiLoginModel>?, t: Throwable?) {
                NetworkErrorHandler.showErrorDialog(this@GetHomepageDataService, t)
                t?.printStackTrace()
            }

            override fun onResponse(call: Call<ApiLoginModel>?, response: Response<ApiLoginModel>?) {

                if (response?.body()!!.fault == 0 && response.body()?.error != 1) {
                    AppSharedPreference.editSharedPreference(this@GetHomepageDataService,
                            Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_WK_TOKEN, response.body()!!.wkToken.toString())
                    AppSharedPreference.setStoreCode(this@GetHomepageDataService, response.body()?.language!!)
                    AppSharedPreference.setCurrencyCode(this@GetHomepageDataService, response.body()?.currency!!)
                    makeHomeDataCall()
                } else {
                    makeHomeDataCall()
                }
            }
        }

        val callback = object : Callback<HomeDataModel> {
            override fun onFailure(call: Call<HomeDataModel>?, t: Throwable?) {
                NetworkErrorHandler.showErrorDialog(this@GetHomepageDataService, t)
                t?.printStackTrace()
            }

            override fun onResponse(call: Call<HomeDataModel>?, response: Response<HomeDataModel>?) {
                Log.d(TAG, "onResponse======>")
                if (response?.body()?.fault != 1) {
                    if (response?.body()?.error != 1) {
                        val mOfflineDataBaseHandler = DataBaseHandler(this@GetHomepageDataService)
                        val homeData = GsonBuilder().create().toJson(response?.body())
                        val intent = Intent(Constant.LOCAL_HOME_RECIVER)
                        intent.putExtra("data", homeData)
                        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(this@GetHomepageDataService).sendBroadcast(intent)
                        mOfflineDataBaseHandler.updateIntoOfflineDB("getHomepage", homeData, null)
                        mOfflineDataBaseHandler.close()
                        AppSharedPreference.homeUpdate(this@GetHomepageDataService, true)
                        stopSelf()
                    } else {
                        val intent = Intent(Constant.LOCAL_HOME_RECIVER)
                        intent.putExtra("update", false)
                        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(this@GetHomepageDataService).sendBroadcast(intent)
                        stopSelf()
                    }
                } else {
                    RetrofitCallback.apiLoginCall(this@GetHomepageDataService,
                            RetrofitCustomCallback(apiCallback,
                                    this@GetHomepageDataService))
                }
            }
        }
        RetrofitCallback.getHomePageCall(this,
                RetrofitCustomCallback(callback, this))
    }
}
