package webkul.opencart.mobikul.activity

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.view.WindowManager
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.databinding.DataBindingUtil
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.databinding.ActivityCmspageBinding
import webkul.opencart.mobikul.model.cmspagemodel.CmsPage
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox

class CMSPage : AppCompatActivity() {

    private lateinit var mBinding: ActivityCmspageBinding
    private var mContext = this


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_cmspage)
        val toolbar = mBinding.toolbar!!.findViewById<View>(R.id.toolbar) as Toolbar
        setSupportActionBar(toolbar)
        val title = mBinding.toolbar?.findViewById<View>(R.id.title) as TextView
        title.text = intent.getStringExtra("title")
        makeApiCall(intent.getStringExtra("id"))
    }

    private fun makeApiCall(information_id: String?) {
        val callback = object : Callback<CmsPage> {
            override fun onFailure(call: Call<CmsPage>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<CmsPage>?, response: Response<CmsPage>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                mBinding.webView.getSettings().setJavaScriptEnabled(true);
                // mBinding.webView.setInitialScale(/*getScale()*/1);
                mBinding.webView.getSettings().setLoadWithOverviewMode(true);
                mBinding.webView.getSettings().setUseWideViewPort(true);
                mBinding.webView.getSettings().setLayoutAlgorithm(WebSettings.LayoutAlgorithm.SINGLE_COLUMN);
                mBinding.webView.getSettings().setUseWideViewPort(true);
                mBinding.webView.getSettings().setBuiltInZoomControls(true);
                mBinding.webView.getSettings().setSupportZoom(true);
                mBinding.webView.webViewClient = WebViewController(this@CMSPage)

                if (response?.body()?.error != 1) {
                    mBinding.webView.loadDataWithBaseURL(null, changedHeaderHtml(response?.body()?.description!!), "text/html", "utf-8", null);

                    /*   if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                           //mBinding.webView.loadData(response?.body()?.description!!, "text/html; charset=UTF-8", null)
                       } else {
                           mBinding.webView.loadData(response?.body()?.description!!, "text/html; charset=UTF-8", null)
                       }*/
                }
            }
        }
        SweetAlertBox.instance.showProgressDialog(this)
        RetrofitCallback.getInfo(
                this,
                information_id!!,
                RetrofitCustomCallback(callback, this))
    }


    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item?.itemId == android.R.id.home) {
            onBackPressed()
        }
        return super.onOptionsItemSelected(item)
    }

    fun changedHeaderHtml(htmlText: String): String {
        var head = "<head><meta name=\"viewport\" content=\"width=device-width, user-scalable=no\" /></head>"
        val style = "<style>\n" +
                "iframe {max-width:100%; }\n" +
                "</style>"

        if (!intent.getStringExtra("id").isNullOrBlank() && intent.getStringExtra("id").equals("7"))
            head = "<head><style e='text/css'>body{margin:auto auto;text-align:center;} img{width:100%25;} </style><meta name=\"viewport\" content=\"width=device-width, user-scalable=no\" /></head>"

        val closedTag = "</body></html>"
        return head + style + htmlText + closedTag
    }

    private fun getScale(): Int {
        val PIC_WIDTH = 360
        val display = (getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay
        val width = display.width
        var value: Double = width / PIC_WIDTH.toDouble()
        value = value * 100.0
        return value.toInt()
    }

    class WebViewController(var context: Context) : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
            if (view != null && !url.isNullOrBlank()) {
                SweetAlertBox().showProgressDialog(context);
                view.loadUrl(url)
            }
            return true
        }

        override fun onPageFinished(view: WebView?, url: String?) {
            SweetAlertBox.dissmissSweetAlertBox()
        }
    }

}