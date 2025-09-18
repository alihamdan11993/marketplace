package com.webkul.mobikul.mobikulsociallogin.instagramlogin

import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Context
import android.os.Handler
import android.os.Handler.Callback
import android.util.AttributeSet
import android.util.Log
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.widget.AppCompatImageButton
import com.webkul.mobikul.sociallogin.R
import org.json.JSONException
import org.json.JSONObject
import java.util.*

/**
 * Created by aastha.gupta on 11/11/17 in prestashop_themes.
 * A custom view to show Instagram Button
 */

class InstagramLoginButton @JvmOverloads constructor(private val mContext: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : AppCompatImageButton(mContext, attrs, defStyleAttr) {
    private var mInstagramApp: InstagramApp? = null
    private var resultCallback: SocialLoginCallback? = null
    private val TAG = "InstagramLoginButton"
    private var isInitialized: Boolean = false
    var messageHandler = Handler (Callback { msg ->
          val mProgressDialog = ProgressDialog.show(context, resources.getString(R.string.please_wait),
                  resources.getString(R.string.processing), true)
          mProgressDialog.setCanceledOnTouchOutside(false)
          if (msg.what == InstagramApp.WHAT_FINALIZE) {
              val mInstagramUserInfoHashMap = mInstagramApp!!.userInfo
              mInstagramApp!!.resetAccessToken()
              getEmail(mInstagramUserInfoHashMap, mProgressDialog)
          } else {
              mProgressDialog.dismiss()
              Toast.makeText(mContext, mContext.getString(R.string.check_internet_connection), Toast.LENGTH_SHORT).show()
          }
        false
    })


    private var debug: Boolean = false

    init {
        init()
    }

    fun initialize(context: Context, clientID: String, clientSecret: String,
                   redirectURL: String, resultCallback: SocialLoginCallback, debug: Boolean) {
        this.debug = debug
        mInstagramApp = InstagramApp(mContext, clientID, clientSecret, redirectURL)
        this.resultCallback = resultCallback
        mInstagramApp!!.setListener(object : InstagramApp.OAuthAuthenticationListener {
            override fun onSuccess() {
                mInstagramApp!!.fetchUserName(messageHandler)
            }

            override fun onFail(error: String) {
                Toast.makeText(context, error, Toast.LENGTH_SHORT)
                        .show()
            }
        })
        isInitialized = true
        if (debug) {
            Log.d(TAG, "Instagram : Initialization done ")
        }
    }

    private fun init() {
        //        setImageResource(R.drawable.ic_vector_instagram);
        //        setBackgroundColor(Color.TRANSPARENT);
        //        setPadding(10, 10, 10, 10);
        setOnClickListener {
            if (isInitialized) {
                if (mInstagramApp!!.hasAccessToken()) {
                    mInstagramApp!!.resetAccessToken()
                } else {
                    mInstagramApp!!.authorize()
                }
            } else {
                if (debug) {
                    Log.e(TAG, "INSTAGRAM NOT INITIALIZED")
                }
            }
        }
    }

    private fun getEmail(parameters: HashMap<String, String>, mProgressDialog: ProgressDialog) {
        mProgressDialog.dismiss()
        val emailAddressView = LayoutInflater.from(mContext).inflate(R.layout.enter_email_address, null)
        val dialog = AlertDialog.Builder(mContext).setTitle(mContext.getString(R.string.email_required_)).setView(emailAddressView)
                .setPositiveButton(mContext.getString(R.string.apply), null
                ).create()
        //        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
        //            @Override
        //            public void onDismiss(DialogInterface dialog) {
        //                mProgressDialog.dismiss();
        //                Toast.makeText(mContext, mContext.getString(R.string.instagram_login_cancelled), Toast.LENGTH_SHORT).show();
        //            }
        //        });

        dialog.setOnShowListener { dialog ->
            val button = (dialog as AlertDialog).getButton(AlertDialog.BUTTON_POSITIVE)
            button.setOnClickListener {
                val email = (emailAddressView.findViewById<View>(R.id.insta_email_id) as EditText).text.toString().trim { it <= ' ' }
                if (email.isEmpty()) {
                    (emailAddressView.findViewById<View>(R.id.insta_email_id) as EditText).error = mContext.getString(R.string.required_field)
                } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    (emailAddressView.findViewById<View>(R.id.insta_email_id) as EditText).error = mContext.getString(R.string.enter_valid_email)
                } else {
                    (emailAddressView.findViewById<View>(R.id.insta_email_id) as EditText).error = null
                    val firstname: String
                    val lastname: String
                    val name = parameters[InstagramApp.TAG_FULL_NAME]?.split(" ".toRegex(), 2)!!.toTypedArray()
                    if (name.size < 2) {
                        firstname = name[0]
                        lastname = name[0]
                    } else {
                        firstname = name[0]
                        lastname = name[1]
                    }
                    var mPictureURL: String? = null
                    if (parameters[InstagramApp.TAG_PROFILE_PICTURE] != null) {
                        mPictureURL = parameters[InstagramApp.TAG_PROFILE_PICTURE]
                    }
                    dialog.dismiss()

                    val responseJson = JSONObject()


                    try {
                        responseJson.put("firstName", firstname)
                        responseJson.put("lastName", lastname)
                        responseJson.put("email", email)
                        responseJson.put("pictureURL", mPictureURL)
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }




                    resultCallback!!.onResult(responseJson)
                }
            }
        }
        dialog.setCanceledOnTouchOutside(false)
        dialog.show()
    }

}
