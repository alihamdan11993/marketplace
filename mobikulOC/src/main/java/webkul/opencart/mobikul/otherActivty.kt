package webkul.opencart.mobikul

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.databinding.DataBindingUtil
import android.graphics.drawable.LayerDrawable
import android.os.Bundle
import androidx.appcompat.app.ActionBar
import androidx.appcompat.widget.Toolbar
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.webkit.WebView
import android.widget.LinearLayout
import android.widget.TextView
import webkul.opencart.mobikul.analytics.MobikulApplication

import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.databinding.ActivityOtherBinding

class otherActivty : BaseActivity() {
    internal var title: String? = null
    internal var shortDiscription: String? = null
    private var extras: Bundle? = null
    lateinit var otherBinding: ActivityOtherBinding

    override fun onBackPressed() {
        super.onBackPressed()
        if (extras!!.containsKey("isNotification")) {
            val i = Intent(this@otherActivty, (application as MobikulApplication).getMainActivity())
            i.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(i)
        }
    }

    override fun onResume() {
        if (itemCart != null) {
            val customerDataShared = getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Context.MODE_PRIVATE)
            val icon = itemCart!!.icon as LayerDrawable
            Utils.setBadgeCount(this, icon, customerDataShared.getString("cartItems", "0").toString())
        }
        super.onResume()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        super.onOptionsItemSelected(item)
        val id = item.itemId
        if (id == android.R.id.home) {
            configShared = getSharedPreferences("configureView", Context.MODE_PRIVATE)
            if (!configShared.getBoolean("isMainCreated", false)) {
                val i = Intent(this@otherActivty, (application as MobikulApplication).getMainActivity())
                i.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                startActivity(i)
            } else {
                onBackPressed()
            }
            return true
        }
        return true
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        otherBinding = DataBindingUtil.setContentView(this, R.layout.activity_other)
        toolbarLoginActivity = otherBinding.toolbar?.findViewById<View>(R.id.toolbar) as Toolbar
        setSupportActionBar(toolbarLoginActivity)
        val actionBar = supportActionBar
        actionBar!!.setDisplayHomeAsUpEnabled(true)
        extras = intent.extras
        title = extras!!.getString("title")
        shortDiscription = extras!!.getString("shortDiscription")
        val myWebView = WebView(this)
        otherBinding.shortDescriptionNotifyOthers.visibility = View.GONE

        println("shortDiscription : "+shortDiscription)
        try {
            val mime = "text/html"
            val encoding = "utf-8"
            myWebView.isFocusable = true
            myWebView.loadDataWithBaseURL(null, webkul.opencart.mobikul.helper.Utils.fromHtml(shortDiscription!!.toString()).toString(), mime, encoding, null)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        otherBinding.layout.addView(myWebView)
        otherBinding.notificationOthersTitle.text = title
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)
    }

}


