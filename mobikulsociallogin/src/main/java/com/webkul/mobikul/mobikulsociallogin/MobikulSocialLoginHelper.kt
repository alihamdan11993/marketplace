/*
 * Webkul Software.
 *
 * Kotlin
 *
 * @author Webkul <support@webkul.com>
 * @category Webkul
 * @package com.webkul.mobikul
 * @copyright 2010-2019 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html ASL Licence
 * @link https://store.webkul.com/license.html
 */

package com.webkul.mobikul.mobikulsociallogin

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.core.content.ContextCompat
import com.facebook.*
import com.facebook.appevents.AppEventsLogger
import com.facebook.login.LoginBehavior
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.android.gms.auth.api.Auth
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.GoogleApiClient
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.TwitterAuthProvider
import com.twitter.sdk.android.core.*
import com.twitter.sdk.android.core.identity.TwitterLoginButton
import com.webkul.mobikul.mobikulsociallogin.instagramlogin.InstagramLoginButton
import com.webkul.mobikul.mobikulsociallogin.instagramlogin.SocialLoginCallback
import com.webkul.mobikul.mobikulsociallogin.linkedin.*
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.AMPERSAND
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.DATA_LIST
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.EMAIL
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.EQUALS
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.OAUTH_ACCESS_TOKEN_PARAM
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.QUESTION_MARK
import com.webkul.mobikul.sociallogin.R
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.security.SecureRandom
import java.util.*
import com.facebook.FacebookException

import com.facebook.GraphRequest

import com.facebook.FacebookCallback
import com.facebook.GraphRequest.GraphJSONObjectCallback


class MobikulSocialLoginHelper : SocialLoginCallback {


    val RC_GOOGLE_SIGN_IN = 102
    val RC_LINKEDIN_SIGN_IN = 103

    private var mAuth: FirebaseAuth? = null
    private var mAccessToken: String? = null
    private var mLinkedinUserData: LinkedinUserData? = null

    lateinit var mGoogleApiClient: GoogleApiClient
    lateinit var mFacebookCallbackManager: CallbackManager

    lateinit var twitterBtn: TwitterLoginButton

    lateinit var mActivity: Activity

    fun addSocialLoginButtons(activity: Activity, /*containerLayoutId: Int, */socialLoginLayout: LinearLayoutCompat) {
        try {
            // FACE BOOK SDK INITIALIZATION
            FacebookSdk.sdkInitialize(activity.applicationContext)

            mActivity = activity

            //val socialLoginLayout = mActivity.findViewById<LinearLayoutCompat>(containerLayoutId)

            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestEmail()
                    .build()
            mGoogleApiClient = GoogleApiClient.Builder(mActivity).addApi(Auth.GOOGLE_SIGN_IN_API, gso).build()

            val layoutParams = LinearLayoutCompat.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            layoutParams.setMargins(10, 10, 10, 10)

            val googleLoginBtn = AppCompatImageView(mActivity)
            googleLoginBtn.layoutParams = layoutParams
            googleLoginBtn.setPadding(20, 20, 20, 20)
            googleLoginBtn.setImageDrawable(ContextCompat.getDrawable(mActivity, R.drawable.ic_google))
            googleLoginBtn.setOnClickListener {
                val googleSignInIntent = Auth.GoogleSignInApi.getSignInIntent(mGoogleApiClient)
                mActivity.startActivityForResult(googleSignInIntent, RC_GOOGLE_SIGN_IN)
            }
            socialLoginLayout.addView(googleLoginBtn)

            AppEventsLogger.activateApp(mActivity.application)
            mFacebookCallbackManager = CallbackManager.Factory.create()



            val facebookLoginBtn = AppCompatImageView(mActivity)
            facebookLoginBtn.layoutParams = layoutParams
            facebookLoginBtn.setPadding(20, 20, 20, 20)
            facebookLoginBtn.setImageDrawable(ContextCompat.getDrawable(mActivity, R.drawable.ic_facebook))
            facebookLoginBtn.setOnClickListener {
                Toast.makeText(mActivity, "Facebook Login", Toast.LENGTH_SHORT).show()
                //  LoginManager.getInstance().logInWithReadPermissions(activityMainContext, Arrays.asList("public_profile"));
                // LoginManager.getInstance() .logInWithReadPermissions(mActivity, listOf("email"))
               // LoginManager.getInstance().loginBehavior = LoginBehavior.KATANA_ONLY
                LoginManager.getInstance().logInWithReadPermissions(mActivity, Arrays.asList("public_profile", "email"))
                LoginManager.getInstance().registerCallback(
                    mFacebookCallbackManager,
                    object : FacebookCallback<LoginResult> {
                        override fun onSuccess(loginResult: LoginResult) {
                            val graphRequest =
                                GraphRequest.newMeRequest(loginResult.accessToken) { facebookResponse, _ ->
                                    try {
                                        LoginManager.getInstance().logOut()
                                        val socialLoginResponseMethod =
                                            mActivity.javaClass.getDeclaredMethod(
                                                "socialLoginResponse",
                                                JSONObject::class.java
                                            )
                                        socialLoginResponseMethod.invoke(
                                            mActivity,
                                            getDataFromFacebookResponse(facebookResponse)
                                        )
                                    } catch (e: Exception) {
                                        LoginManager.getInstance().logOut()
                                        e.printStackTrace()
                            }
                        }
                        val parameters = Bundle()
                        parameters.putString("fields", "id,name,email,first_name,last_name,picture.type(large)")
                        graphRequest.parameters = parameters
                        graphRequest.executeAsync()
                    }

                    override fun onCancel() {
                        Log.d("TAG", "onCancel: ")
                    }

                    override fun onError(error: FacebookException) {
                        Log.d("DEBUG", "Facebook JSON OnError: " + error.message)
                        error.printStackTrace()
                    }
                })
            }
            socialLoginLayout.addView(facebookLoginBtn)

//            initLinkedin(socialLoginLayout)
//            initTwitter(socialLoginLayout)
//            initInstagram(socialLoginLayout)

        } catch (x: ClassNotFoundException) {
            x.printStackTrace()
        } catch (x: InstantiationException) {
            x.printStackTrace()
        } catch (x: IllegalAccessException) {
            x.printStackTrace()
        }
    }


    //facebook login




    /*-----------------------Twitter Start--------------------------*/
    private fun initTwitter(socialLoginLayout: LinearLayoutCompat) {
        val config = TwitterConfig.Builder(mActivity)
                .logger(DefaultLogger())
                .twitterAuthConfig(TwitterAuthConfig(mActivity.getString(R.string.twitter_api),
                        mActivity.getString(R.string.twitter_api_secret)))
                .debug(true)
                .build()
        Twitter.initialize(config)

        twitterBtn = TwitterLoginButton(mActivity)
        mAuth = FirebaseAuth.getInstance()
        twitterBtn.callback = object : com.twitter.sdk.android.core.Callback<TwitterSession>() {
            override fun success(result: Result<TwitterSession>?) {
                val credential: AuthCredential = TwitterAuthProvider.getCredential(
                        result?.data?.authToken?.token!!,
                        result.data.authToken?.secret!!)
                mAuth?.signInWithCredential(credential)
                        ?.addOnCompleteListener(mActivity) { p0 ->
                            if (p0.isSuccessful) {
                                Log.d("DEBUG", "signInWithCredential:success");
                                val user = mAuth?.currentUser
                                val socialLoginResponseMethod = mActivity.javaClass.getDeclaredMethod("socialLoginResponse", JSONObject::class.java)
                                socialLoginResponseMethod.invoke(mActivity, getDataFromTwitterResponse(user!!))
                            } else {
                                Log.w("DEBUG", "signInWithCredential:failure", p0.exception);
                            }
                        }
            }

            override fun failure(exception: TwitterException?) {
                exception?.printStackTrace()
            }
        }

        val twitterLoginBtn = AppCompatImageView(mActivity)
        val layoutParams = LinearLayoutCompat.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        layoutParams.setMargins(10, 10, 10, 10)
        twitterLoginBtn.layoutParams = layoutParams
        twitterLoginBtn.setPadding(20, 20, 20, 20)
        twitterLoginBtn.setImageDrawable(ContextCompat.getDrawable(mActivity, R.drawable.ic_twitter))
        twitterLoginBtn.setOnClickListener {
            twitterBtn.performClick()
        }
        socialLoginLayout.addView(twitterLoginBtn)
    }

    private fun getDataFromTwitterResponse(twitterUser: FirebaseUser): JSONObject? {
        try {
            val responseJson = JSONObject()
            responseJson.put("firstName", twitterUser.displayName)
            responseJson.put("lastName", twitterUser.displayName)
            responseJson.put("email", if (twitterUser.email != null) twitterUser.email else twitterUser.displayName + "@twitter.com")
            responseJson.put("password", generateRandomPassword())
            responseJson.put("pictureURL", twitterUser.photoUrl)
            return responseJson
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(mActivity, mActivity.getString(R.string.signin_error), Toast.LENGTH_LONG).show()
        }
        return null
    }
    /*-----------------------Twitter Start--------------------------*/


    /*-----------------------Linkedin Start--------------------------*/

    private fun initLinkedin(socialLoginLayout: LinearLayoutCompat) {

        val linkedinLoginBtn = AppCompatImageView(mActivity)
        val layoutParams = LinearLayoutCompat.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        layoutParams.setMargins(10, 10, 10, 10)
        linkedinLoginBtn.layoutParams = layoutParams
        linkedinLoginBtn.setPadding(20, 20, 20, 20)
        linkedinLoginBtn.setImageDrawable(ContextCompat.getDrawable(mActivity, R.drawable.ic_linkedin))
        linkedinLoginBtn.setOnClickListener {
            val intent = Intent(mActivity, LinkedinLoginActivity::class.java)
            mActivity.startActivityForResult(intent, RC_LINKEDIN_SIGN_IN)
        }
        socialLoginLayout.addView(linkedinLoginBtn)
    }

    private fun getProfileUrlForLinkedin(accessToken: String): String {
        return (DATA_LIST
                + QUESTION_MARK
                + OAUTH_ACCESS_TOKEN_PARAM + EQUALS + accessToken)
    }

    private fun getEmailUrlForLinkedin(accessToken: String): String {
        return (EMAIL
                + AMPERSAND
                + OAUTH_ACCESS_TOKEN_PARAM + EQUALS + accessToken)
    }

    private val mLinkedInUserDataCallback = object : Callback<LinkedinUserData> {
        override fun onResponse(call: Call<LinkedinUserData>, response: Response<LinkedinUserData>) {
            if (response.body() != null) {
                mLinkedinUserData = response.body()
                LinkedInApiClient.getClientForLinkedinUserData().create(LinkedInApiDetails::class.java)
                        .getLinkedinUserEmail(getEmailUrlForLinkedin(mAccessToken!!)).enqueue(mLinkedInUserEmailCallback)
            } else {
                Toast.makeText(mActivity, mActivity.getString(R.string.signin_error), Toast.LENGTH_SHORT).show()
            }
        }

        override fun onFailure(call: Call<LinkedinUserData>, t: Throwable) {
            t.printStackTrace()
        }
    }

    private val mLinkedInUserEmailCallback = object : Callback<LinkedinUserEmail> {
        override fun onResponse(call: Call<LinkedinUserEmail>, response: Response<LinkedinUserEmail>) {
            if (response.body() != null) {
                mLinkedinUserData!!.emailAddress = response.body()!!.elements[0].handle.emailAddress
                val socialLoginResponseMethod = mActivity.javaClass.getDeclaredMethod("socialLoginResponse", JSONObject::class.java)
                socialLoginResponseMethod.invoke(mActivity, getDataFromLinkedInResponse(mLinkedinUserData!!))
            } else {
                Toast.makeText(mActivity, mActivity.getString(R.string.signin_error), Toast.LENGTH_SHORT).show()
            }
        }

        override fun onFailure(call: Call<LinkedinUserEmail>, t: Throwable) {
            t.printStackTrace()
        }
    }

    private fun getDataFromLinkedInResponse(linkedinUserData: LinkedinUserData): JSONObject? {
        try {
            val responseJson = JSONObject()
            responseJson.put("firstName", linkedinUserData.firstName.localized.enUS)
            responseJson.put("lastName", linkedinUserData.lastName.localized.enUS)
            responseJson.put("email", linkedinUserData.emailAddress)
            responseJson.put("password", generateRandomPassword())
            return responseJson
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(mActivity, mActivity.getString(R.string.signin_error), Toast.LENGTH_LONG).show()
        }
        return null
    }

    /*-----------------------Linkedin Start--------------------------*/


    /*-----------------------Instagram Start--------------------------*/

    private fun initInstagram(socialLoginLayout: LinearLayoutCompat) {
        val instagram = InstagramLoginButton(mActivity)
        instagram.initialize(mActivity, mActivity.getString(R.string.insta_client_id),
                mActivity.getString(R.string.insta_client_secret), mActivity.getString(R.string.insta_redirect_url), this, true)

        val layoutParams = LinearLayoutCompat.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        layoutParams.setMargins(10, 10, 10, 10)
        instagram.layoutParams = layoutParams
        instagram.setPadding(20, 20, 20, 20)
        instagram.setImageDrawable(ContextCompat.getDrawable(mActivity, R.drawable.instagram))
        socialLoginLayout.addView(instagram)
    }


    override fun onResult(instagramUser: JSONObject) {
        instagramUser.put("password", generateRandomPassword())
        val socialLoginResponseMethod = mActivity.javaClass.getDeclaredMethod("socialLoginResponse", JSONObject::class.java)
        socialLoginResponseMethod.invoke(mActivity, getDataFromFacebookResponse(instagramUser))
    }

    override fun onCancel() {

    }

    override fun onError() {
        Toast.makeText(mActivity, mActivity.getString(R.string.signin_error), Toast.LENGTH_LONG).show()
    }
    /*-----------------------Instagram End--------------------------*/


    fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == FacebookSdk.getCallbackRequestCodeOffset()) {
            mFacebookCallbackManager.onActivityResult(requestCode, resultCode, data)
        } else if (requestCode == RC_GOOGLE_SIGN_IN) {
            val result = Auth.GoogleSignInApi.getSignInResultFromIntent(data)
            if (result!=null &&result.isSuccess) {
                val socialLoginResponseMethod = mActivity.javaClass.getDeclaredMethod("socialLoginResponse", JSONObject::class.java)
                socialLoginResponseMethod.invoke(mActivity, getDataFromGoogleResponse(result.signInAccount))
            } else {
                Toast.makeText(mActivity, mActivity.getString(R.string.signin_error), Toast.LENGTH_LONG).show()
            }
            if(mGoogleApiClient.isConnected) {
                Auth.GoogleSignInApi.signOut(mGoogleApiClient)
                mGoogleApiClient.disconnect()
            }
        } else if (requestCode == RC_LINKEDIN_SIGN_IN) {
            if (resultCode == AppCompatActivity.RESULT_OK) {
                Toast.makeText(mActivity, mActivity.getString(R.string.auth_succeeded), Toast.LENGTH_SHORT).show()

                mAccessToken = data!!.getStringExtra("accessToken")
                if (mAccessToken != null) {
                    Log.d("DEBUG", "getUserdata: " + getProfileUrlForLinkedin(mAccessToken!!))
                    LinkedInApiClient.getClientForLinkedinUserData().create(LinkedInApiDetails::class.java)
                            .getLinkedinUserData(getProfileUrlForLinkedin(mAccessToken!!)).enqueue(mLinkedInUserDataCallback)
                }
            } else if (resultCode == AppCompatActivity.RESULT_CANCELED) {
                Toast.makeText(mActivity, mActivity.getString(R.string.auth_Denied), Toast.LENGTH_SHORT).show()
            } else {
                Log.d("DEBUG", "SignInFragment onActivityResult: LINKED-IN RESULT ISSUE")
            }
        } else {
            twitterBtn.onActivityResult(requestCode, resultCode, data)
        }
    }


    private fun getDataFromGoogleResponse(googleUserData: GoogleSignInAccount?): JSONObject? {
        if (googleUserData != null) {
            try {
                val responseJson = JSONObject()
                responseJson.put("firstName", googleUserData.givenName)
                responseJson.put("lastName", googleUserData.familyName)
                responseJson.put("email", googleUserData.email)
                responseJson.put("password", generateRandomPassword())
                responseJson.put("pictureURL", googleUserData.photoUrl)
                responseJson.put("id", googleUserData.id)
                return responseJson
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else {
            Toast.makeText(mActivity, mActivity.getString(R.string.signin_error), Toast.LENGTH_LONG).show()
        }
        return null
    }

    private fun getDataFromFacebookResponse(facebookResponseJson: JSONObject): JSONObject? {
        if (!facebookResponseJson.toString().isNullOrBlank()) {
            try {
                val responseJson = JSONObject()
                responseJson.put("firstName", facebookResponseJson.getString("first_name"))
                responseJson.put("lastName", facebookResponseJson.getString("last_name"))

                if(facebookResponseJson.has("email")){
                    responseJson.put("email", facebookResponseJson.getString("email"))
                }else{
                    responseJson.put("email", facebookResponseJson.getString("id")+"@gmail.com")
                }
                responseJson.put("id", facebookResponseJson.getString("id"))
                responseJson.put("password", generateRandomPassword())
                responseJson.put("pictureURL", facebookResponseJson.getJSONObject("picture")!!.getJSONObject("data").getString("url"))
                return responseJson
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(mActivity, mActivity.getString(R.string.signin_error), Toast.LENGTH_LONG).show()
            }
        } else {
            Toast.makeText(mActivity, mActivity.getString(R.string.signin_error), Toast.LENGTH_LONG).show()
        }
        return null
    }


    private fun generateRandomPassword(): String {
        val random = SecureRandom()
        val letters = "abcdefghjklmnopqrstuvwxyzABCDEFGHJKMNOPQRSTUVWXYZ1234567890"
        val numbers = "1234567890"
        val specialChars = "!@#$%^&*_=+-/"
        var pw = ""
        for (i in 0..7) {
            val index = (random.nextDouble() * letters.length).toInt()
            pw += letters.substring(index, index + 1)
        }
        val indexA = (random.nextDouble() * numbers.length).toInt()
        pw += numbers.substring(indexA, indexA + 1)
        val indexB = (random.nextDouble() * specialChars.length).toInt()
        pw += specialChars.substring(indexB, indexB + 1)
        return pw
    }
}