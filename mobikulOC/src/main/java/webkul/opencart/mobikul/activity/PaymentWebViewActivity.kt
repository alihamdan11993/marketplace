package webkul.opencart.mobikul.activity

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.KeyEvent
import android.view.MenuItem
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import kotlinx.android.synthetic.main.activity_payment_web_view.*
import kotlinx.android.synthetic.main.toolbar.view.*

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.CheckoutActivity
import webkul.opencart.mobikul.OrderPlaceActivity
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.model.confirmordermodel.ConfirmOrder
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import java.util.*


class PaymentWebViewActivity : AppCompatActivity() {
    internal var isFirstCall = true
    private var confirmOrderCallback: Callback<ConfirmOrder>? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment_web_view)

        ((toolbar.findViewById(R.id.title)) as TextView).title.setText(getResources().getString(R.string.make_payment));
        setSupportActionBar(toolbar as Toolbar?)

        var actionBar = getSupportActionBar()
        actionBar?.let {
            actionBar.setDisplayHomeAsUpEnabled(true);

        }
        val settings = webView!!.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.builtInZoomControls = true
        webView!!.webViewClient = MyBrowser()
        SweetAlertBox.instance.showProgressDialog(this)
        webView!!.loadUrl(removeAMP(intent!!.extras?.getString("long_url")?.toString() ?:""))
        confirmOrderCallback = object : Callback<ConfirmOrder> {
            override fun onResponse(call: Call<ConfirmOrder>, response: Response<ConfirmOrder>) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response.body()!!.error == 1) {
                    Toast.makeText(this@PaymentWebViewActivity, getString(R.string.order_cancel), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    val i = Intent(this@PaymentWebViewActivity, OrderPlaceActivity::class.java)
                    i.putExtra("heading", response.body()!!.success!!.headingTitle)
                    i.putExtra("message", response.body()!!.success!!.textMessage)
                    startActivity(i)
                }
            }

            override fun onFailure(call: Call<ConfirmOrder>, t: Throwable) {
                SweetAlertBox.dissmissSweetAlertBox()
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        return super.onKeyDown(keyCode, event)
    }

    /**
     * Here, this method overrides default onBackPressed method to show alert dialog to user if he clicks on backbutton.
     * If yes button is clicked by user then finish the activity.
     * @author Mobikul
     */
    override fun onBackPressed() {
        val alert = AlertDialog.Builder(this, R.style.AlertDialogTheme)
        alert.setPositiveButton(resources.getString(android.R.string.yes)) { dialog, which ->
            dialog.dismiss()
            finish()
        }
        alert.setNegativeButton(resources.getString(android.R.string.no)) { dialog, id -> dialog.cancel() }
        alert.setMessage(getString(R.string.are_you_sure_payment_cancel)).show()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val id = item.itemId
        if (id == android.R.id.home) {
            onBackPressed()
            return true
        }else{
            return super.onOptionsItemSelected(item)
        }
    }


    override fun onStop() {
        super.onStop()
        SweetAlertBox.dissmissSweetAlertBox()
    }

    override fun onDestroy() {
        super.onDestroy()
        SweetAlertBox.dissmissSweetAlertBox()
    }

    private fun removeAMP(url: String): String {
        return if (url.contains("amp;")) {
            url.replace("amp;", "")
        } else {
            url
        }
    }

    /* ****************************************************************************
     **************************** INNER CLASS *************************************
     ***************************** WEB VIEW ************************************* */

    private inner class MyBrowser : WebViewClient() {

        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
            view?.let {
                if (view.url!!.contains("http")) {
                    return false
                } else {
                    if (appInstalledOrNot(view.url!!)) {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(view.url))
                        startActivity(intent)
                    } else {
                        Toast.makeText(this@PaymentWebViewActivity, "APP Not install", Toast.LENGTH_SHORT).show()
                    }

                    return true
                }

            }
            return true
        }


        /*override fun onPageStarted(view: WebView, url: String, facIcon: Bitmap?) {
            if (intent.hasExtra("success_url") && url.contains(intent.getStringExtra("success_url"))) {
                SweetAlertBox().showProgressDialog(this@PaymentWebViewActivity)
                RetrofitCallback.confirmOrderCall(this@PaymentWebViewActivity, "1", RetrofitCustomCallback(confirmOrderCallback, this@PaymentWebViewActivity))
            } else if (intent.hasExtra("fail_url") && url.contains(intent.getStringExtra("fail_url"))) {
                SweetAlertBox().showProgressDialog(this@PaymentWebViewActivity)
                RetrofitCallback.confirmOrderCall(this@PaymentWebViewActivity, "0", RetrofitCustomCallback(confirmOrderCallback, this@PaymentWebViewActivity))
            }
        }*/

        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            url?.let {
                if (intent.hasExtra("success") && it.contains(intent.extras?.getString("success", "")?.toString()?:"")) {
                    SweetAlertBox().showProgressDialog(this@PaymentWebViewActivity)
                    RetrofitCallback.confirmOrderCall(this@PaymentWebViewActivity, "1", RetrofitCustomCallback(confirmOrderCallback, this@PaymentWebViewActivity))
                } else if (intent.hasExtra("cancel") && it.contains(intent.extras?.getString("cancel", "")?:"")) {
                    SweetAlertBox().showProgressDialog(this@PaymentWebViewActivity)
                    RetrofitCallback.confirmOrderCall(this@PaymentWebViewActivity, "0", RetrofitCustomCallback(confirmOrderCallback, this@PaymentWebViewActivity))
                }
            }
        }

        override fun onPageFinished(view: WebView, url: String) {
            SweetAlertBox.dissmissSweetAlertBox()
            isFirstCall = false
        }
    }

    /**
     * Pass uri and check related package exists or not in device.
     * If exists then return true else return false,
     * @author Mobikul
     * @return true or false
     */
    private fun appInstalledOrNot(uri: String): Boolean {
        val pm = packageManager
        try {
            pm.getPackageInfo(uri, PackageManager.GET_ACTIVITIES)
            return true
        } catch (e: PackageManager.NameNotFoundException) {
        }

        return false
    }

}
