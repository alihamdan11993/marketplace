package webkul.opencart.mobikul.marketplace.activity

import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import kotlinx.android.synthetic.main.activity_seller_invoice.*
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.helper.setToolbar
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.utils.AppSharedPreference
import java.net.URLEncoder


class ActivitySellerInvoice : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_seller_invoice)
        setToolbar(toolbar?.findViewById(webkul.opencart.mobikul.R.id.toolbar), getString(webkul.opencart.mobikul.R.string.header_invoice), true)
        var sellerLink = intent?.extras?.getString("invocie_link", "")?:""
        val settings = webview!!.settings
        settings.javaScriptEnabled = true
        webview.setWebViewClient(object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    println(" ********** "+request.url.toString())
                    view.loadUrl(request.url.toString())
                }
                return false
            }
        })
        val postData = "wk_token=" + URLEncoder.encode(AppSharedPreference.getWkToken(this, Constant.CUSTOMER_SHARED_PREFERENCE_NAME), "UTF-8").toString()
        webview.postUrl(sellerLink, postData.toByteArray())
    }



    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        super.onCreateOptionsMenu(menu)
        return true
    }

}

