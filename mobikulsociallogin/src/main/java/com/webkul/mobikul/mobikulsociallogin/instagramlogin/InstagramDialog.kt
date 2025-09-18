package com.webkul.mobikul.mobikulsociallogin.instagramlogin

import android.annotation.SuppressLint
import android.app.Dialog
import android.app.ProgressDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.view.Window
import android.webkit.CookieManager
import android.webkit.CookieSyncManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.webkul.mobikul.sociallogin.R


/**
 * Created by aastha.gupta on 30/6/17.
 * Instagram Dialog for user to login in Instagram.
 */

internal class InstagramDialog(context: Context, private val mUrl: String,
                               private val mListener: OAuthDialogListener) : Dialog(context) {
    private var mSpinner: ProgressDialog? = null
    private var mWebView: WebView? = null
    private var mContent: LinearLayout? = null
    private var mTitle: TextView? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mSpinner = ProgressDialog(context)
        mSpinner!!.requestWindowFeature(Window.FEATURE_NO_TITLE)
        mSpinner!!.setMessage(context.getString(R.string.loading))
        mContent = LinearLayout(context)
        mContent!!.orientation = LinearLayout.VERTICAL
        setUpTitle()
        setUpWebView()
        if (window != null) {
            val display = window!!.windowManager.defaultDisplay
            val scale = context.resources.displayMetrics.density
            val dimensions = if (display.width < display.height)
                DIMENSIONS_PORTRAIT
            else
                DIMENSIONS_LANDSCAPE
            addContentView(mContent!!, FrameLayout.LayoutParams((dimensions[0] * scale + 0.5f).toInt(),
                    (dimensions[1] * scale + 0.5f).toInt()))
        }
        CookieSyncManager.createInstance(context)
        val cookieManager = CookieManager.getInstance()
        cookieManager.removeAllCookie()
    }

    private fun setUpTitle() {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        mTitle = TextView(context)
        mTitle!!.setText(R.string.instagram)
        mTitle!!.setTextColor(Color.WHITE)
        mTitle!!.typeface = Typeface.DEFAULT_BOLD
        mTitle!!.setBackgroundColor(Color.BLACK)
        mTitle!!.setPadding(MARGIN + PADDING, MARGIN, MARGIN, MARGIN)
        mContent!!.addView(mTitle)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setUpWebView() {
        mWebView = WebView(context)
        mWebView!!.isVerticalScrollBarEnabled = false
        mWebView!!.isHorizontalScrollBarEnabled = false
        mWebView!!.webViewClient = OAuthWebViewClient()
        mWebView!!.settings.javaScriptEnabled = true
        mWebView!!.loadUrl(mUrl)
        mWebView!!.layoutParams = FILL
        mContent!!.addView(mWebView)
    }

    interface OAuthDialogListener {
        fun onComplete(accessToken: String)

        fun onError(error: String)
    }

    private inner class OAuthWebViewClient : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
            Log.d(TAG, "Redirecting URL $url")
            if (url.startsWith(InstagramApp.mCallbackUrl)) {
                val urls = url.split("=".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                mListener.onComplete(urls[1])
                this@InstagramDialog.dismiss()
                return true
            }
            return false
        }

        override fun onReceivedError(view: WebView, errorCode: Int, description: String, failingUrl: String) {
            Log.d(TAG, "Page error: $description")
            super.onReceivedError(view, errorCode, description, failingUrl)
            mListener.onError(description)
            this@InstagramDialog.dismiss()
        }

        override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
            Log.d(TAG, "Loading URL: $url")
            super.onPageStarted(view, url, favicon)
            mSpinner!!.show()
        }

        override fun onPageFinished(view: WebView, url: String) {
            super.onPageFinished(view, url)
            val title = mWebView!!.title
            if (title != null && title.length > 0) {
                mTitle!!.text = title
            }
            Log.d(TAG, "onPageFinished URL: $url")
            mSpinner!!.dismiss()
        }
    }

    companion object {
        private val DIMENSIONS_LANDSCAPE = floatArrayOf(460f, 260f)
        private val DIMENSIONS_PORTRAIT = floatArrayOf(320f, 420f)
        private val FILL = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.FILL_PARENT,
                ViewGroup.LayoutParams.FILL_PARENT)
        private val MARGIN = 4
        private val PADDING = 2
        private val TAG = "Instagram-WebView"
    }
}
