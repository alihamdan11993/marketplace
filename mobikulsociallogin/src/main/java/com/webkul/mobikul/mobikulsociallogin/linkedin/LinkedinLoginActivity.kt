package com.webkul.mobikul.mobikulsociallogin.linkedin

import android.app.ProgressDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.ACCESS_TOKEN
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.AMPERSAND
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.API_KEY
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.AUTHORIZATION
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.CLIENT_ID_PARAM
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.EQUALS
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.GRANT_TYPE
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.GRANT_TYPE_PARAM
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.LINKEDIN_BASE_URL
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.QUESTION_MARK
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.REDIRECT_URI
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.REDIRECT_URI_PARAM
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.RESPONSE_TYPE_PARAM
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.RESPONSE_TYPE_VALUE
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.SCOPES
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.SCOPE_PARAM
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.SECRET_KEY
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.SECRET_KEY_PARAM
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.STATE
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.STATE_PARAM
import com.webkul.mobikul.sociallogin.R
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LinkedinLoginActivity : AppCompatActivity() {

    private var mProgressDialog: ProgressDialog? = null

    private val mLinkedInSignInCallback = object : Callback<LinkedinAccessToken> {
        override fun onResponse(call: Call<LinkedinAccessToken>, response: Response<LinkedinAccessToken>) {
            if (response.isSuccessful) {
                val expiresIn = response.body()!!.expiresIn
                val accessToken = response.body()!!.accessToken

                if (expiresIn > 0 && accessToken != null) {
                    Log.d("DEBUG", "onResponse: Access token recieved : $accessToken")
                    val resultIntent = Intent()
                    resultIntent.putExtra("accessToken", accessToken)
                    setResult(AppCompatActivity.RESULT_OK, resultIntent)
                    finish()
                }
            }
        }

        override fun onFailure(call: Call<LinkedinAccessToken>, t: Throwable) {
            t.printStackTrace()
        }
    }

    private val authorizationUrl: String
        get() = (LINKEDIN_BASE_URL
                + AUTHORIZATION
                + QUESTION_MARK + RESPONSE_TYPE_PARAM + EQUALS + RESPONSE_TYPE_VALUE
                + AMPERSAND + CLIENT_ID_PARAM + EQUALS + API_KEY
                + AMPERSAND + SCOPE_PARAM + EQUALS + SCOPES
                + AMPERSAND + STATE_PARAM + EQUALS + STATE
                + AMPERSAND + REDIRECT_URI_PARAM + EQUALS + REDIRECT_URI)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_linkedin_login)
        init()
    }

    private fun init() {

        val webView = findViewById<WebView>(R.id.webView)
        webView.requestFocus(View.FOCUS_DOWN)
        mProgressDialog = ProgressDialog.show(this, resources.getString(R.string.please_wait), resources.getString(R.string.processing_request_response), true)

        //Set a custom web view client
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {

                //This method will be executed each time a page finished loading.
                //The only we do is dismiss the progressDialog, in case we are showing any.
                if (mProgressDialog != null && mProgressDialog!!.isShowing) {
                    mProgressDialog!!.dismiss()
                }
            }

            override fun shouldOverrideUrlLoading(view: WebView, authorizationUrl: String): Boolean {

                //This method will be called when the Auth proccess redirect to our RedirectUri.
                //We will check the url looking for our RedirectUri.
                if (authorizationUrl.startsWith(REDIRECT_URI)) {
                    Log.i("Authorize", "")
                    val uri = Uri.parse(authorizationUrl)
                    Log.d("DEBUG", "shouldOverrideUrlLoading: Linkedin Uri:$uri")

                    //We take from the url the authorizationToken and the state token. We have to check that the state token returned by the Service is the same we sent.
                    //If not, that means the request may be a result of CSRF and must be rejected.
                    val stateToken = uri.getQueryParameter(STATE_PARAM)
                    if (stateToken == null || stateToken != STATE) {
                        Log.d("DEBUG", "shouldOverrideUrlLoading: " + "State token doesn't match")
                        return true
                    }

                    //If the user doesn't allow authorization to our application, the authorizationToken Will be null.
                    val authorizationToken = uri.getQueryParameter(RESPONSE_TYPE_VALUE)
                    if (authorizationToken == null) {
                        Log.d("DEBUG", "shouldOverrideUrlLoading: " + "The user doesn't allow authorization.")
                        val access_token = Intent()
                        access_token.data = Uri.parse("The user doesn't allow authorization.")
                        setResult(AppCompatActivity.RESULT_CANCELED, access_token)
                        finish()
                    } else
                        Log.d("DEBUG", "shouldOverrideUrlLoading: Auth token received: $authorizationToken")

                    //Generate URL for requesting Access Token
                    getAccessToken(getAccessTokenUrl(authorizationToken))

                } else {
                    //Default behaviour
                    Log.d("DEBUG", "shouldOverrideUrlLoading: Redirecting to: $authorizationUrl")
                    webView.loadUrl(authorizationUrl)
                }
                return true
            }
        }

        //Get the authorization Url
        val authUrl = authorizationUrl
        Log.d("DEBUG", "init: Linkedin Auth Url:$authUrl")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            CookieManager.getInstance().removeAllCookies(null)
        } else {
            CookieManager.getInstance().removeAllCookie()
        }

        //Load the authorization URL into the webView
        webView.loadUrl(authUrl)
    }

    private fun getAccessToken(accessTokenUrl: String?) {
        if (accessTokenUrl != null) {
            val call = LinkedInApiClient.getClientForLinkedinAccessToken().create(LinkedInApiDetails::class.java).getLinkedinAccessTokenReq(accessTokenUrl)
            call.enqueue(mLinkedInSignInCallback)
        } else
            Toast.makeText(applicationContext, getString(R.string.signin_error), Toast.LENGTH_SHORT).show()
    }

    private fun getAccessTokenUrl(authorizationToken: String?): String {
        return (ACCESS_TOKEN
                + QUESTION_MARK
                + GRANT_TYPE_PARAM + EQUALS + GRANT_TYPE
                + AMPERSAND
                + RESPONSE_TYPE_VALUE + EQUALS + authorizationToken
                + AMPERSAND
                + CLIENT_ID_PARAM + EQUALS + API_KEY
                + AMPERSAND
                + REDIRECT_URI_PARAM + EQUALS + REDIRECT_URI
                + AMPERSAND
                + SECRET_KEY_PARAM + EQUALS + SECRET_KEY)
    }
}