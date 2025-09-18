package webkul.opencart.mobikul

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.Intent
import androidx.databinding.DataBindingUtil
import android.graphics.Bitmap
import android.graphics.drawable.LayerDrawable
import android.net.ConnectivityManager
import android.os.Bundle
import android.provider.MediaStore
import androidx.appcompat.content.res.AppCompatResources
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Log
import android.view.View
import android.view.Window
import android.webkit.WebView
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import org.json.JSONException
import org.json.JSONObject
import java.util.regex.Pattern
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.model.gdprstatus.GdprModel
import webkul.opencart.mobikul.model.myaccountmodel.MyAccount
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.databinding.ActivityAccountinfoBinding
import webkul.opencart.mobikul.helper.putData
import webkul.opencart.mobikul.helper.setToolbar
import webkul.opencart.mobikul.helper.showToast

class AccountinfoActivity : BaseActivity() {
    private var mProgressBar: ProgressBar? = null
    override var isInternetAvailable = false
    private var isPasswordLayout: Int = 0
    private var mEmailAddr: String? = null
    private var mFirstName: String? = null
    private var mLastName: String? = null
    private var mBinding: ActivityAccountinfoBinding? = null
    private var mAccountCallback: Callback<MyAccount>? = null
    private var mBaseModelCallback: Callback<BaseModel>? = null
    private var mEditPasswordCallback: Callback<BaseModel>? = null

    override fun onBackPressed() {
        overridePendingTransition(R.anim.nothing, R.anim.fadeout)
        super.onBackPressed()
    }

    override fun isOnline() {
        val conMgr = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        isInternetAvailable = !(netInfo == null || !netInfo.isConnected || !netInfo.isAvailable)
    }

    override fun onResume() {
        if (itemCart != null) {
            val customerDataShared = getSharedPreferences("customerData", Context.MODE_PRIVATE)
            val icon = itemCart!!.icon as LayerDrawable
            Utils.setBadgeCount(this, icon, customerDataShared.getString("cartItems", "0").toString())
        }
        super.onResume()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isOnline()
        if (!isInternetAvailable) {
            showDialog(this)
        } else {
            mBinding = DataBindingUtil.setContentView(this, R.layout.activity_accountinfo)
            mBinding!!.profileImage.background = AppCompatResources.getDrawable(this, R.drawable.profile_background)
            setToolbar(mBinding?.toolbar?.findViewById(R.id.toolbar), getString(R.string.accountinfo_action_title), true)
            if (!AppSharedPreference.isLogin(this)) {
                val intent = Intent(this, LoginActivity::class.java)
                this.startActivity(intent)
            }
            mAccountCallback = object : Callback<MyAccount> {
                override fun onResponse(call: Call<MyAccount>, response: Response<MyAccount>) {
                    SweetAlertBox.dissmissSweetAlertBox()
                    if (response.body()?.error != 1) {
                        setData(response.body())
                    }
                }

                override fun onFailure(call: Call<MyAccount>, t: Throwable) {
                    t.printStackTrace()
                }
            }
            val mGdprStatusCallback = object : Callback<GdprModel> {
                override fun onResponse(call: Call<GdprModel>, response: Response<GdprModel>) {
                    SweetAlertBox.dissmissSweetAlertBox()
                    if (AppSharedPreference.getGdprStatus(this@AccountinfoActivity) == "1" && response.body()!!.getMobikulGdprStatus() == 1) {
                        mBinding!!.checkboxGdpr.visibility = View.VISIBLE
                        setSpannable(response.body()!!.getMobikulGdprPasswordDescription())
                    } else {
                        mBinding!!.checkboxGdpr.visibility = View.GONE
                    }
                    val accinfoContainer = mBinding!!.accinfoContainer
                    accinfoContainer.visibility = View.VISIBLE
                }

                override fun onFailure(call: Call<GdprModel>, t: Throwable) {
                    t.printStackTrace()
                }
            }
            mBaseModelCallback = object : Callback<BaseModel> {
                override fun onResponse(call: Call<BaseModel>, response: Response<BaseModel>) {
                    if (SweetAlertBox.sweetAlertDialog != null) {
                        SweetAlertBox.sweetAlertDialog!!.dismissWithAnimation()
                    }
                    try {
                        if (response.body()!!.error == 0) {
                            showToast(response.body()!!.message)
                            putData("customerData") {
                                putString("customerEmail", mEmailAddr)
                                putString("customerName", "$mFirstName $mLastName")
                            }
                            finish()
                        } else {
                            val alert = AlertDialog.Builder(this@AccountinfoActivity, R.style.AlertDialogTheme)
                                    .setTitle(resources.getString(R.string.Error)).setPositiveButton(resources.getString(R.string.ok)
                                    ) { dialog, which -> dialog.dismiss() }
                            alert.setMessage(response.body()!!.message).show()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                }

                override fun onFailure(call: Call<BaseModel>, t: Throwable) {
                    t.printStackTrace()
                }
            }
            if (intent.extras!!.containsKey("changeAccountInfo")) {
                mBinding!!.passwrodLayout.visibility = View.GONE
                mBinding!!.accinfoContainer1.visibility = View.VISIBLE
                isPasswordLayout = 0
                SweetAlertBox().showProgressDialog(this@AccountinfoActivity)
                RetrofitCallback.myAccountCall(this@AccountinfoActivity,
                        RetrofitCustomCallback(mAccountCallback, this@AccountinfoActivity))
            } else {
                mBinding?.toolbar?.findViewById<TextView>(R.id.title)?.text = getString(R.string.change_password)
                mBinding?.email?.visibility = View.GONE
                mBinding?.tvEmailLable?.visibility = View.GONE
                mBinding?.passwrodLayout?.visibility = View.VISIBLE
                mBinding?.accinfoContainer1?.visibility = View.GONE
                mBinding?.accountinfoprogress?.visibility = View.GONE
                isPasswordLayout = 1
                if (AppSharedPreference.getGDPRStatus(this@AccountinfoActivity)) {
                    mBinding!!.checkboxGdpr.visibility = View.VISIBLE
                    SweetAlertBox().showProgressDialog(this@AccountinfoActivity)
                    RetrofitCallback.getGdprStatusCalling(this@AccountinfoActivity, RetrofitCustomCallback(mGdprStatusCallback, this@AccountinfoActivity))
                } else {
                    mBinding!!.checkboxGdpr.visibility = View.GONE
                }
            }
        }
        mEditPasswordCallback = object : Callback<BaseModel> {
            override fun onResponse(call: Call<BaseModel>, response: Response<BaseModel>) {
                if (SweetAlertBox.sweetAlertDialog != null) {
                    SweetAlertBox.sweetAlertDialog!!.dismissWithAnimation()
                }
                try {
                    if (response.body()!!.error == 0) {
                        Toast.makeText(applicationContext, response.body()!!.message,
                                Toast.LENGTH_LONG).show()
                        finish()
                    } else {
                        val alert = AlertDialog.Builder(this@AccountinfoActivity, R.style.AlertDialogTheme).setTitle(resources.getString(R.string.Error))
                                .setPositiveButton(resources.getString(R.string.ok)
                                ) { dialog, which -> dialog.dismiss() }
                        alert.setMessage(response.body()!!.message).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }

            }

            override fun onFailure(call: Call<BaseModel>, t: Throwable) {
                t.printStackTrace()
            }
        }
    }

    private fun setData(data: MyAccount?) {
        mBinding!!.accinfofirstnameValue.setText(data!!.firstname)
        mBinding!!.accinfolastnameValue.setText(data!!.lastname)
        mBinding!!.accinfoemailValue.setText(data!!.email)
        mBinding!!.accinfoPhoneValue.setText(data!!.telephone)
        mBinding!!.accinfoFaxValue.setText(data!!.fax)
        mProgressBar = mBinding!!.accountinfoprogress
        mProgressBar!!.visibility = View.GONE
        if (AppSharedPreference.getGdprStatus(this@AccountinfoActivity) == "1" && data!!.gdprStatus == 1) {
            mBinding!!.checkboxGdpr.visibility = View.VISIBLE
            setSpannable(data!!.gdprContent)
            mBinding!!.changePasswordInfo.visibility = View.GONE
        } else {
            mBinding!!.changePasswordInfo.visibility = View.GONE
            mBinding!!.checkboxGdpr.visibility = View.GONE
        }
        val accinfoContainer = mBinding!!.accinfoContainer
        accinfoContainer.visibility = View.VISIBLE
    }

    private fun setSpannable(msg: String?) {
        val gdprValue = resources.getString(R.string.gdpr_check_value)
        val ss = SpannableString(gdprValue)
        val clickableSpan = object : ClickableSpan() {
            override fun onClick(widget: View) {
                val mDialog = Dialog(this@AccountinfoActivity)
                mDialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
                mDialog.setContentView(R.layout.terms_and_conditions_text)
                val webView = mDialog.findViewById<WebView>(R.id.webView)
                webView.settings.displayZoomControls = true
                var layoutParams = mDialog.findViewById<View>(R.id.container).layoutParams as RelativeLayout.LayoutParams
                layoutParams = RelativeLayout.LayoutParams(webkul.opencart.mobikul.helper.Utils.deviceScreenWidth,
                        webkul.opencart.mobikul.helper.Utils.deviceScrenHeight)
                mDialog.findViewById<View>(R.id.container).layoutParams = layoutParams
                mDialog.findViewById<View>(R.id.close).setOnClickListener { mDialog.dismiss() }
                mDialog.findViewById<View>(R.id.button3).setOnClickListener { mDialog.dismiss() }
                try {
                    webView.loadData(msg?.toString()?:"", "text/html; charset=UTF-8", null)
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                mDialog.show()
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.isUnderlineText = true
            }
        }
        ss.setSpan(clickableSpan, 32, gdprValue.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        mBinding!!.checkboxGdpr.text = ss
        mBinding!!.checkboxGdpr.movementMethod = LinkMovementMethod.getInstance()
    }

    fun finish(v: View) {
        finish()
    }

    fun clickCamera(view: View) {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI)
        intent.type = "image/*"
        intent.putExtra("crop", "true")
        intent.putExtra("scale", true)
        intent.putExtra("outputX", 256)
        intent.putExtra("outputY", 256)
        intent.putExtra("aspectX", 1)
        intent.putExtra("aspectY", 1)
        intent.putExtra("return-data", true)
        startActivityForResult(intent, 1)
    }

    fun takePhoto(view: View) {
        val cameraIntent = Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(cameraIntent, CAMERA_REQUEST)
    }

    fun validate(v: View) {
        //getting field values
        val firstNameField = mBinding!!.accinfofirstnameValue
        mFirstName = firstNameField.text.toString().trim { it <= ' ' }
        val lastNameField = mBinding!!.accinfolastnameValue
        mLastName = lastNameField.text.toString().trim { it <= ' ' }
        val emailAddrField = mBinding!!.accinfoemailValue
        mEmailAddr = emailAddrField.text.toString().trim { it <= ' ' }
        val accinfoPhone = mBinding!!.accinfoPhoneValue
        val accinfoPhoneValue = accinfoPhone.text.toString().trim { it <= ' ' }
        val accinfoFax = mBinding!!.accinfoFaxValue
        val accinfoFaxValue = accinfoFax.text.toString().trim { it <= ' ' }
        val telephone = mBinding!!.accinfoPhoneValue.text.toString()
        val newPasswordField = mBinding!!.accinfonewpasswordValue
        val confirmationField = mBinding!!.accinfonewconfirmpasswordValue
        var newPassword: String? = null
        var confirmation: String? = null
        var isFormValidated: Boolean = true
        var confirmationPasswordFilled: Boolean? = false
        var passwordFilled: Boolean? = false
        if (isPasswordLayout == 0) {
            if (mFirstName!!.matches("".toRegex())) {
                mBinding!!.accinfofirstnameValue.error = mBinding!!.accinfofirstnameValue.hint.toString() + " " + resources.getString(R.string.is_require_text)
                isFormValidated = false
            } else
                mBinding!!.accinfofirstnameValue.error = null
            if (mLastName!!.matches("".toRegex())) {
                mBinding!!.accinfolastnameValue.error = mBinding!!.accinfolastnameValue.hint.toString() + " " + resources.getString(R.string.is_require_text)
                isFormValidated = false
            } else
                mBinding!!.accinfolastnameValue.error = null
            if (mEmailAddr!!.matches("".toRegex())) {
                mBinding!!.accinfoemailValue.error = mBinding!!.accinfoemailValue.hint.toString() + " " + resources.getString(R.string.is_require_text)
                isFormValidated = false
            } else if (!EMAIL_PATTERN.matcher(mEmailAddr).matches()) {
                mBinding!!.accinfoemailValue.error = resources.getString(R.string.enter_valid_email)
                isFormValidated = false
            } else
                mBinding!!.accinfoemailValue.error = null
            if (telephone.matches("".toRegex())) {
                mBinding!!.accinfoPhoneValue.error = getString(R.string.telephone_is_required)
                mBinding!!.accinfoPhoneValue.requestFocus()
                isFormValidated = false
            }
            if (isFormValidated && mBinding!!.checkboxGdpr.visibility == View.VISIBLE && !mBinding!!.checkboxGdpr.isChecked) {
                MakeToast.instance.longToast(this, "please select GDPR options.")
                SweetAlertBox().showErrorPopUp(this, "Error", "please select GDPR options.")
                isFormValidated = false
            }
        } else {
            newPassword = newPasswordField.text.toString().trim { it <= ' ' }
            confirmation = confirmationField.text.toString().trim { it <= ' ' }

            if (newPassword.matches("".toRegex())) {
                mBinding!!.accinfonewpasswordValue.error = resources.getString(R.string.new_password) + " " +
                        resources.getString(R.string.is_require_text)
                isFormValidated = false
            } else if (newPassword.length < 4) {
                mBinding!!.accinfonewpasswordValue.error = resources.getString(R.string.new_password_length_check)
                isFormValidated = false
            } else {
                passwordFilled = true
                mBinding!!.accinfonewpasswordValue.error = null
            }

            if (confirmation.matches("".toRegex())) {
                mBinding!!.accinfonewconfirmpasswordValue.error = resources.getString(R.string.confirm_password) + " " + resources.getString(R.string.is_require_text)
                isFormValidated = false
            } else {
                confirmationPasswordFilled = true
                mBinding!!.accinfonewconfirmpasswordValue.error = null
            }
            if (passwordFilled!! && confirmationPasswordFilled!!) {
                if (newPassword != confirmation) {
                    mBinding!!.accinfonewconfirmpasswordValue.error = resources.getString(R.string.password_shud_match)
                    isFormValidated = false
                } else
                    mBinding!!.accinfonewconfirmpasswordValue.error = null
            }

            if (isFormValidated && mBinding!!.checkboxGdpr.visibility == View.VISIBLE && !mBinding!!.checkboxGdpr.isChecked) {
                MakeToast.instance.longToast(this, "please select GDPR options.")
                SweetAlertBox().showErrorPopUp(this, "Error", "please select GDPR options.")
                isFormValidated = false
            }

            Log.d(TAG, "validate: GDPR Status " + mBinding!!.checkboxGdpr.isChecked)
            //		}
        }
        if (isFormValidated!!) {
            try {
                SweetAlertBox().showProgressDialog(this@AccountinfoActivity)
                if (isPasswordLayout == 0) {
                    val jo = JSONObject()
                    jo.put("firstname", mFirstName)
                    jo.put("lastname", mLastName)
                    jo.put("email", mEmailAddr)
                    jo.put("telephone", accinfoPhoneValue)
                    jo.put("fax", accinfoFaxValue)
                    RetrofitCallback.accountInfo(this@AccountinfoActivity, mFirstName!!, mLastName!!, mEmailAddr!!, accinfoPhoneValue, accinfoFaxValue, RetrofitCustomCallback(mBaseModelCallback, this@AccountinfoActivity))
                } else {
                    val jo = JSONObject()
                    Log.d(TAG, "validate: " + newPassword!!)
                    jo.put("password", newPassword)
                    RetrofitCallback.editPassword(this@AccountinfoActivity, newPassword, RetrofitCustomCallback(mEditPasswordCallback, this@AccountinfoActivity))
                }
            } catch (e: JSONException) {
                e.printStackTrace()
            }

        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CAMERA_REQUEST && resultCode == Activity.RESULT_OK) {
            val photo = data!!.extras!!.get("data") as Bitmap
            mBinding!!.profileImage.setImageBitmap(photo)
        }
    }

    fun editCustomerResponse(backresult: String) {
        try {
            Log.d(TAG, "editCustomerResponse: $backresult")
            responseObject = JSONObject(backresult)
            if (responseObject.getString("error").equals("0", ignoreCase = true)) {
                Toast.makeText(applicationContext, responseObject.getString("message"),
                        Toast.LENGTH_LONG).show()
                val pref = applicationContext.getSharedPreferences("customerData", Context.MODE_PRIVATE)
                val editor = pref.edit()
                editor.putString("customerEmail", mEmailAddr)
                editor.putString("customerName", "$mFirstName $mLastName")
                editor.apply()
                val intent_name = Intent(this@AccountinfoActivity, (application as MobikulApplication).getMainActivity())
                intent_name.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
                intent_name.putExtra("pos", 3)
                finish()
                startActivity(intent_name)
            } else {
                val alert = AlertDialog.Builder(this@AccountinfoActivity, R.style.AlertDialogTheme).setTitle(resources.getString(R.string.Error))
                        .setPositiveButton(resources.getString(R.string.ok)
                        ) { dialog, which -> dialog.dismiss() }
                alert.setMessage(responseObject.getJSONObject("message").getString("warning")).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    fun editPasswordResponse(backresult: String) {
        try {
            responseObject = JSONObject(backresult)
            if (responseObject.getString("error").equals("0", ignoreCase = true)) {
                Toast.makeText(applicationContext, responseObject.getString("message"),
                        Toast.LENGTH_LONG).show()
                val intent_name = Intent()
                intent_name.setClass(applicationContext, (application as MobikulApplication).getMainActivity()!!)
                finish()
                startActivity(intent_name)
            } else {
                val alert = AlertDialog.Builder(this@AccountinfoActivity, R.style.AlertDialogTheme).setTitle(resources.getString(R.string.Error))
                        .setPositiveButton(resources.getString(R.string.ok)
                        ) { dialog, which -> dialog.dismiss() }
                if (responseObject.has("message"))
                    alert.setMessage(responseObject.getString("message")).show()
                else
                    alert.setMessage(responseObject.getString("warning")).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    companion object {

        private val TAG = AccountinfoActivity::class.java.simpleName
        private val EMAIL_PATTERN = Pattern.compile("^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*@" + "[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$")
        private val CAMERA_REQUEST = 1888
    }

}
