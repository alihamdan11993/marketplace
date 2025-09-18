package webkul.opencart.mobikul

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Handler
import android.text.Html
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar

import com.bumptech.glide.Glide

import org.json.JSONObject

import java.util.HashSet

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.model.viewNotificationModel.ViewNotification
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.databinding.ActivityNotificationBinding
import webkul.opencart.mobikul.databinding.ItemNotificationBinding

class NotificationActivity : androidx.fragment.app.Fragment() {
    lateinit var mUnreadNotifications: HashSet<String>
    internal var notificationId: String? = null
    internal var response: Any? = null
    private var spinner: ProgressBar? = null
    lateinit var notificationLayout: LinearLayout
    lateinit var notificationShared: SharedPreferences
    private var mMobikulApplication: MobikulApplication? = null
    internal var drawerDataObject: JSONObject? = null
    lateinit var mBinding: ActivityNotificationBinding

    fun checkConn(): Boolean {
        val connectivityManager = activity!!
                .applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val networkInfo = connectivityManager.activeNetworkInfo
        return !(networkInfo == null || !networkInfo.isConnected || !networkInfo.isAvailable)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mBinding = ActivityNotificationBinding.inflate(inflater, container, false)
        mMobikulApplication = activity!!.application as MobikulApplication
        makeApiCall()
        return mBinding.root
    }

    private fun makeApiCall() {
        val notificationCallback = object : Callback<ViewNotification> {
            override fun onResponse(call: Call<ViewNotification>, response: Response<ViewNotification>) {
                if (SweetAlertBox.sweetAlertDialog != null) {
                    SweetAlertBox.sweetAlertDialog!!.dismissWithAnimation()
                }
                spinner = mBinding.mainProgressBar
                spinner!!.visibility = View.GONE
                notificationLayout = mBinding.notificationLayout
                notificationLayout.visibility = View.VISIBLE
                if (response.body()!!.notifications!!.size != 0 && isAdded) {
                    val notificationContainer = mBinding.notificationContainer
                    notificationShared = activity!!.getSharedPreferences("com.webkul.mobikul.notification", Context.MODE_MULTI_PROCESS)
                    mUnreadNotifications = notificationShared.getStringSet("mUnreadNotifications", HashSet()) as HashSet<String>
                    for (i in 0 until response.body()!!.notifications!!.size) {
                        val child = ItemNotificationBinding.inflate(LayoutInflater.from(activity!!))
                        notificationContainer.addView(child.root)
                        notificationId = response.body()!!.notifications!![i].notificationId
                        notificationShared = activity!!.getSharedPreferences("com.webkul.mobikul.notification", Context.MODE_MULTI_PROCESS)
                        val notificationImage = child.notificationImage
                        notificationImage.layoutParams = FrameLayout.LayoutParams(
                                webkul.opencart.mobikul.helper.Utils.deviceScreenWidth,
                                webkul.opencart.mobikul.helper.Utils.deviceScreenWidth / 2)
                        val notificationPanel = child.notificationPanel
                        if (mUnreadNotifications.contains(notificationId)) {
                            child.newNotificationTitle.visibility = View.VISIBLE
                            child.notificationPanel.setBackgroundColor(Color.parseColor("#ff0097a7"))
                            (child.notificationPanel.parent as View).setPadding(1, 1, 1, 1)
                            notificationPanel.tag = "$i/$notificationId/containnew"
                        } else {
                            notificationPanel.tag = "$i/"
                        }
                        if (notificationShared.contains("mUnreadNotifications")) {
                            val editor = notificationShared.edit()
                            editor.remove("mUnreadNotifications")
                            editor.apply()
                        }
                        Glide.with(activity)
                                .load(response.body()!!.notifications!![i].image)
                                .into(notificationImage)

                        if (response.body()!!.notifications!![i].type!!.equals("other", ignoreCase = true)) {
                            notificationPanel.setOnClickListener { v ->
                                val tag = v.tag as String
                                val tagArr = tag.split("/".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                                val index = Integer.parseInt(tagArr[0])
                                val intent: Intent
                                intent = Intent(activity, otherActivty::class.java)
                                intent.putExtra("title", response.body()!!.notifications!![index].title)
                                intent.putExtra("shortDiscription", response.body()!!.notifications!![index].content)
                                startActivityForResult(intent, 0)
                                Log.d("tag", tag + "")

                                if (tag.contains("containnew")) {
                                    val handler = Handler()
                                    handler.postDelayed({ removeNewPanel(v, tagArr[1]) }, 1000)
                                }
                            }
                        } else if (response.body()!!.notifications!![i].type!!.equals("category", ignoreCase = true)) {
                            notificationImage.layoutParams = FrameLayout.LayoutParams(
                                    webkul.opencart.mobikul.helper.Utils.deviceScreenWidth,
                                    webkul.opencart.mobikul.helper.Utils.deviceScreenWidth / 2)
                            Glide.with(activity)
                                    .load(response.body()!!.notifications!![i].image)
                                    .into(notificationImage)
                            notificationPanel.setOnClickListener { v ->
                                //SharedPreferences categoryViewShared = getSharedPreferences("categoryView", MODE_PRIVATE);
                                val intent = Intent(activity, mMobikulApplication!!.viewCategoryGrid())
                                val tag = v.tag as String
                                val tagArr = tag.split("/".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                                val index = Integer.parseInt(tagArr[0])

                                intent.putExtra("ID", response.body()!!.notifications!![index].id)
                                intent.putExtra("CATEGORY_NAME", response.body()!!.notifications!![index].title)
//                                intent.putExtra("drawerData", drawerDataObject!!.toString() + "")
                                startActivity(intent)
                                Log.d("tag", tag + "")


                                if (tag.contains("containnew")) {

                                    val handler = Handler()
                                    handler.postDelayed({ removeNewPanel(v, tagArr[1]) }, 1000)
                                }
                            }
                        } else if (response.body()!!.notifications!![i].type!!.equals("custom", ignoreCase = true)) {
                            notificationImage.layoutParams = FrameLayout.LayoutParams(
                                    webkul.opencart.mobikul.helper.Utils.deviceScreenWidth,
                                    webkul.opencart.mobikul.helper.Utils.deviceScreenWidth / 2)
                            Glide.with(activity)
                                    .load(response.body()!!.notifications!![i].image)
                                    .into(notificationImage)
                            notificationPanel.setOnClickListener { v ->
                                try {
                                    val intent: Intent
                                    val tag = v.tag as String
                                    val tagArr = tag.split("/".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                                    val index = Integer.parseInt(tagArr[0])
                                    intent = Intent(activity, mMobikulApplication!!.viewCategoryGrid())
                                    intent.putExtra("type", "custom")
                                    intent.putExtra("title", response.body()!!.notifications!![i].title)
                                    intent.putExtra("id", response.body()!!.notifications!![index].id)
                                    startActivity(intent)
                                    if (tag.contains("containnew")) {
                                        val handler = Handler()
                                        handler.postDelayed({ removeNewPanel(v, tagArr[1]) }, 1000)
                                    }
                                } catch (e: Exception) {
                                    Log.d("type3", "3$e")
                                }
                            }
                        } else {
                            notificationImage.layoutParams = FrameLayout.LayoutParams(
                                    webkul.opencart.mobikul.helper.Utils.deviceScreenWidth,
                                    webkul.opencart.mobikul.helper.Utils.deviceScreenWidth / 2)
                            Glide.with(activity)
                                    .load(response.body()!!.notifications!![i].image)
                                    .into(notificationImage)
                            notificationPanel.setOnClickListener { v ->
                                try {
                                    val intent: Intent
                                    val tag = v.tag as String
                                    val tagArr = tag.split("/".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                                    val index = Integer.parseInt(tagArr[0])
                                    intent = Intent(activity, mMobikulApplication!!.viewProductSimple())
                                    intent.putExtra("idOfProduct", response.body()!!.notifications!![index].id)
                                    intent.putExtra("nameOfProduct", response.body()!!.notifications!![index].title)
                                    startActivity(intent)
                                    Log.d("tag", tag + "")

                                    if (tag.contains("containnew")) {
                                        val handler = Handler()
                                        handler.postDelayed({ removeNewPanel(v, tagArr[1]) }, 1000)
                                    }
                                } catch (e: Exception) {
                                    Log.d("type4", "4$e")
                                }
                            }
                        }
                        val notificationTitle = child.notificationTitle
                        val shortDescriptionNotify = child.shortDescriptionNotify
                        notificationTitle.text = response.body()!!.notifications!![i].title
                        shortDescriptionNotify.text = Html.fromHtml(response.body()!!.notifications!![i].subTitle)

                    }
                } else {
                    mBinding.noNotification.visibility = View.VISIBLE
                }

            }

            override fun onFailure(call: Call<ViewNotification>, t: Throwable) {
                if (SweetAlertBox.sweetAlertDialog != null) {
                    SweetAlertBox.sweetAlertDialog!!.dismissWithAnimation()
                }
            }
        }
        if (!checkConn()) {
            (activity as BaseActivity).showDialog(activity!!)
        } else {
            SweetAlertBox().showProgressDialog(activity!!)
            RetrofitCallback.viewNotificationCall(activity!!, RetrofitCustomCallback<ViewNotification>(notificationCallback, activity!!))
        }
    }


    private fun removeNewPanel(v: View, tag: String) {
        v.findViewById<View>(R.id.newNotificationTitle).visibility = View.GONE
        v.setBackgroundColor(Color.parseColor("#A8A5A5"))
        mUnreadNotifications.remove(tag)
        notificationShared.edit().putStringSet("mUnreadNotifications", mUnreadNotifications)
        notificationShared.edit().apply()
    }

}
