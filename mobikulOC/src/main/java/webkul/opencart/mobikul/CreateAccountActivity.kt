package webkul.opencart.mobikul

import android.app.Dialog
import android.content.Context
import android.content.Intent
import androidx.databinding.DataBindingUtil
import android.net.ConnectivityManager
import android.os.Bundle
import androidx.appcompat.content.res.AppCompatResources
import androidx.appcompat.widget.Toolbar
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.Window
import android.webkit.WebView
import android.widget.AdapterView
import android.widget.AdapterView.OnItemSelectedListener
import android.widget.ArrayAdapter
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.Spinner
import android.widget.TextView

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.activity.DashBoard
import webkul.opencart.mobikul.handlers.CreateAccountHandler
import webkul.opencart.mobikul.model.registermodel.RagisterData
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.twoWayBindingModel.RegisterAccountModel
import webkul.opencart.mobikul.databinding.ActivityCreateAccountBinding
import webkul.opencart.mobikul.helper.setToolbar
import webkul.opencart.mobikul.utils.AppSharedPreference


class CreateAccountActivity : BaseActivity() {
    internal var mStateSpinner: Spinner? = null
    private var mSelectCountryId: String? = null
    private var mStateId: String? = null
    private var mRadioId: Int = 0
    protected var mGroupId: Int = 0
    private var mCountryPosition = 0
    private var statePosition = 0
    lateinit var mBinding: ActivityCreateAccountBinding
    private var mHandler: CreateAccountHandler? = null
    private var mAccountModel: RegisterAccountModel? = null
    private var mRegisterDataCallback: Callback<RagisterData>? = null
    private var mCountryId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isOnline()
        if (!isInternetAvailable) {
            showDialog(this)
        } else {
            mBinding = DataBindingUtil.setContentView(this, R.layout.activity_create_account)
            if (intent.hasExtra("redirect")) {
                REDIRECT = true
            }
            mHandler = CreateAccountHandler(this@CreateAccountActivity)
            mAccountModel = RegisterAccountModel(this@CreateAccountActivity, mBinding!!)
            setToolbar(mBinding.toolbar?.findViewById<Toolbar>(R.id.toolbar), getString(R.string.register), true)
            mStateSpinner = mBinding.statesSpinner
            mBinding.data = mAccountModel
            mBinding.handler = mHandler
            mHandler!!.getBinding(mBinding)
            mBinding.profileImage.background = AppCompatResources.getDrawable(this@CreateAccountActivity, R.drawable.profile_background)
            val subscribeGroup = mBinding!!.isSubscribed
            subscribeGroup.setOnCheckedChangeListener { group, checkedId ->
                mRadioId = checkedId
                mHandler!!.getRadioId(mRadioId)
            }
            val groupIdRadio = mBinding!!.groupId
            groupIdRadio.setOnCheckedChangeListener { group, checkedId ->
                mGroupId = checkedId
                mHandler!!.getGroupId(mGroupId)
            }
            if (AppSharedPreference.isLogin(this)) {
                val intent = Intent(this, DashBoard::class.java)
                this.startActivity(intent)
            }
            makeApiCall()
        }
    }

    private fun makeApiCall() {
        mRegisterDataCallback = object : Callback<RagisterData> {
            override fun onResponse(call: Call<RagisterData>, response: Response<RagisterData>) {
                registerAccountResponse(response.body())
            }

            override fun onFailure(call: Call<RagisterData>, t: Throwable) {
                t.printStackTrace()
            }
        }
        RetrofitCallback.registerCalling(this, RetrofitCustomCallback(mRegisterDataCallback, this))
    }

    override fun isOnline() {
        val conMgr = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        isInternetAvailable = !(netInfo == null || !netInfo.isConnected || !netInfo.isAvailable)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val id = item.itemId
        if (id == android.R.id.home) {
            finish()
        }
        return true
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        return true
    }

    fun registerAccountResponse(backresult: RagisterData?) {
        try {
            if (backresult!!.becomeSeller!!) {
                if (!BuildConfig.isMobikul) {
                    mBinding!!.becomeSeller.visibility = View.VISIBLE
                }
                mBinding!!.becomeSeller.text = getString(R.string.become_a_seller)
                mBinding!!.becomeSeller.visibility = View.VISIBLE
            }
            mBinding!!.becomeSeller.setOnCheckedChangeListener { compoundButton, b ->
                if (mBinding!!.becomeSeller.isChecked) {
                    mBinding!!.storeName.visibility = View.VISIBLE
                } else {
                    mBinding!!.storeName.visibility = View.GONE
                }
            }
            if (backresult.storeCountryId != null) {
                mCountryId = backresult.storeCountryId
            }
            val privatePolicy = resources.getString(R.string.i_have_read_and_agree_to_the_privacy_policy_)
            val ss = SpannableString(privatePolicy)
            val clickableSpan = object : ClickableSpan() {
                override fun onClick(textView: View) {
                    val mDialog = Dialog(this@CreateAccountActivity)
                    mDialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
                    mDialog.setContentView(R.layout.terms_and_conditions_text)
                    mDialog.findViewById<TextView>(R.id.title).setText(R.string.privacy_policy)
                    val webView = mDialog.findViewById<View>(R.id.webView) as WebView
                    webView.settings.displayZoomControls = true
                    mDialog.findViewById<View>(R.id.container).layoutParams = RelativeLayout.LayoutParams(
                            webkul.opencart.mobikul.helper.Utils.deviceScreenWidth,
                            webkul.opencart.mobikul.helper.Utils.deviceScrenHeight)
                    mDialog.findViewById<View>(R.id.close).setOnClickListener { mDialog.dismiss() }
                    try {
                        webView.loadData(backresult.agreeInfo!!.data!!.description?.toString()?:"", "text/html; charset=UTF-8", null)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    mDialog.findViewById<View>(R.id.button3).setOnClickListener { mDialog.dismiss() }
                    mDialog.show()
                }

                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    ds.isUnderlineText = true
                }
            }
            ss.setSpan(clickableSpan, 29, privatePolicy.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            val tAndC = mBinding!!.tAndC
            tAndC.text = ss
            tAndC.movementMethod = LinkMovementMethod.getInstance()
            try {
                val countries = arrayOfNulls<String>(backresult.countryData!!.size)
                for (i in 0 until backresult.countryData!!.size) {
                    countries[i] = backresult.countryData!![i].name
                    val code = backresult.countryData!![i].countryId
                    if (mCountryId != null) {
                        if (mCountryId == code) {
                            mCountryPosition = i
                        }
                    }
                }

                val dropdown = mBinding!!.countrySpinner
                val adapter = ArrayAdapter<String>(this@CreateAccountActivity, android.R.layout.simple_spinner_dropdown_item, countries)
                dropdown.adapter = adapter
                dropdown.setSelection(mCountryPosition)
                dropdown.onItemSelectedListener = object : OnItemSelectedListener {

                    override fun onItemSelected(parent: AdapterView<*>, v: View, position: Int, id: Long) {
                        try {
                            mSelectCountryId = backresult.countryData!![position].countryId
                            mSelectCountryId?.let { mHandler!!.getCountryId(it) }
                            if (backresult.countryData!![position].zone!!.size != 0) {
                                val states = arrayOfNulls<String>(backresult.countryData!![position].zone!!.size)
                                for (i in 0 until backresult.countryData!![position].zone!!.size) {
                                    states[i] = backresult.countryData!![position].zone!![i].name
                                    val stateCode = backresult.countryData!![position].zone!![i].zoneId
                                }

                                val temp = position
                                mStateSpinner?.onItemSelectedListener = object : OnItemSelectedListener {
                                    override fun onItemSelected(parent: AdapterView<*>, v: View, position: Int, id: Long) {
                                        try {
                                            mStateId = backresult.countryData!![temp].zone!![position].zoneId
                                            mStateId?.let { mHandler!!.getSateID(it) }
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }

                                    }

                                    override fun onNothingSelected(
                                            parent: AdapterView<*>) {
                                        Log.d("jsonErrorStates", "Inside state dropDown")
                                    }
                                }
                                val adapter = ArrayAdapter<String>(this@CreateAccountActivity, android.R.layout.simple_spinner_dropdown_item, states)
                                mStateSpinner?.adapter = adapter
                                mStateSpinner?.setSelection(statePosition)
                                statePosition = 0
                            } else {
                                val states = arrayOf("None")
                                val adapter = ArrayAdapter(this@CreateAccountActivity, android.R.layout.simple_spinner_dropdown_item, states)
                                mStateSpinner?.adapter = adapter
                                mStateId = "0"
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            Log.d("jsonErrorCountry", "Inside dropDown$e")
                        }

                    }

                    override fun onNothingSelected(parent: AdapterView<*>) {
                        // TODO Auto-generated method stub
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }

            mBinding.progress!!.visibility = View.GONE
            mBinding.mainContainer.visibility = View.VISIBLE
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    override fun onBackPressed() {
        hideKeyword(this)
        super.onBackPressed()
    }

    companion object {

        private val TAG = CreateAccountActivity::class.java.simpleName
        var REDIRECT: Boolean? = false
    }

}
