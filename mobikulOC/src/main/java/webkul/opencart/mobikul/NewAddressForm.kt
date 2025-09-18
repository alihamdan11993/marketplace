package webkul.opencart.mobikul

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.LayerDrawable
import android.location.*
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.provider.Settings
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Log
import android.view.View
import android.view.Window
import android.webkit.WebView
import android.widget.*
import android.widget.AdapterView.OnItemSelectedListener
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import androidx.databinding.DataBindingUtil
import com.google.android.material.snackbar.Snackbar
import kotlinx.android.synthetic.main.activity_new_address.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.databinding.ActivityNewAddressBinding
import webkul.opencart.mobikul.fragment.MapBottomSheetFragment
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.helper.log
import webkul.opencart.mobikul.helper.setToolbar
import webkul.opencart.mobikul.helper.showSnackBar
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.model.editaddressbookmodel.Data
import webkul.opencart.mobikul.model.editaddressbookmodel.EditAddressbook
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.utils.Validation
import java.io.IOException
import java.util.*

class NewAddressForm : BaseActivity(), LocationListener, MapBottomSheetFragment.MapLoactionListener {

    lateinit var mStateDropdown: Spinner
    internal var mCountryId: String? = null
    internal var mStateId: String? = null
    internal var mIsFormValidated = true
    internal var mAddressId: String? = null
    internal var radioId: Int = 0
    internal var isNewAddress = false
    internal var countryPosition = 0
    internal var statePosition = 0
    private var country: String? = null
    private var state: String? = null
    private var mCountryDropdown: Spinner? = null
    private var mLocationManager: LocationManager? = null
    private var mBinding: ActivityNewAddressBinding? = null
    private var mAddressBookRes: EditAddressbook? = null
    private val ADDRESS_RETURN = 201
    private var countryId: String? = null
    private val MAP_PIN_LOCATION_REQUEST_CODE = 103

    override fun onBackPressed() {
        hideKeyword(this)
        setResult(ADDRESS_RETURN)
        super.onBackPressed()
    }

    fun isInternetConn(): Boolean {
        val conMgr = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        return !(netInfo == null || !netInfo.isConnected || !netInfo.isAvailable)
    }

    override fun onResume() {
        if (itemCart != null) {
            val customerDataShared = getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Context.MODE_PRIVATE)
            val icon = itemCart!!.icon as LayerDrawable
            customerDataShared.getString("cartItems", "0")?.let { Utils.setBadgeCount(this, icon, it) }
        }
        super.onResume()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isOnline()
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_new_address)
        if (!isInternetConn()) {
            showDialog(this)
        } else {
            checkIntentData()
            mLocationManager = this.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            if (!mLocationManager!!.allProviders.contains(LocationManager.GPS_PROVIDER)) {
                mBinding!!.fetchAddressButton.visibility = View.GONE
            }
            supportActionBar!!.setDisplayHomeAsUpEnabled(true)
            val margin = (10 * resources.displayMetrics.density).toInt()
            val newAddrdataContainer = mBinding!!.addrDataContainer
            val layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            layoutParams.setMargins(margin, margin, margin, margin)
            newAddrdataContainer.layoutParams = layoutParams
            val newAddrContainer = mBinding!!.newAddrContainer
            newAddrContainer.visibility = View.VISIBLE
            makeApiCall()
        }
        map_marker.setOnClickListener {
            Handler().postDelayed(
                    Runnable {
                        map_marker.isClickable=true
                    },2000
            )
            map_marker.isClickable=false
            showMapFragment()
        }
    }

    private fun makeApiCall() {
        val mEditAddressBookCallback = object : Callback<EditAddressbook> {
            override fun onResponse(call: Call<EditAddressbook>, response: Response<EditAddressbook>) {
                mAddressBookRes = response.body()
                SweetAlertBox.dissmissSweetAlertBox()
                if (response.body()?.error != 1)
                    setData(mAddressBookRes)
            }

            override fun onFailure(call: Call<EditAddressbook>, t: Throwable) {
                t.printStackTrace()
                SweetAlertBox.dissmissSweetAlertBox()
            }

        }
        SweetAlertBox().showProgressDialog(this@NewAddressForm)
        RetrofitCallback.addAddressBook(this@NewAddressForm, mAddressId, RetrofitCustomCallback(mEditAddressBookCallback, this))
    }

    private fun checkIntentData() {
        if (intent.hasExtra("mAddressId")) {
            mAddressId = intent.getStringExtra("mAddressId")
            setToolbar(mBinding!!.toolbar?.findViewById<Toolbar>(R.id.toolbar), getString(R.string.edit_address), true)
        } else {
            isNewAddress = true
            setToolbar(mBinding!!.toolbar?.findViewById<Toolbar>(R.id.toolbar), getString(R.string.add_new_address), true)
        }
        if (getIntent().extras != null) {
            if (getIntent().extras!!.containsKey("activity_title")) {
                supportActionBar!!.setTitle(resources.getString(R.string.add_new_address))
            }
        }
    }

    private fun setData(mAddressBookRes: EditAddressbook?) {
        mCountryDropdown = mBinding!!.countrySpinner
        mStateDropdown = mBinding!!.statesSpinner
        if (mAddressBookRes!!.countryId != null) {
            countryId = mAddressBookRes!!.countryId
        }

        if (AppSharedPreference.getGdprStatus(this@NewAddressForm) == "1" && mAddressBookRes!!.gdprStatus == 1) {
            mBinding!!.checkboxGdpr.visibility = View.VISIBLE
            setSpannable(mAddressBookRes!!.gdprContent)
            mBinding!!.changePasswordInfo.visibility = View.GONE
        } else {
            mBinding!!.changePasswordInfo.visibility = View.GONE
            mBinding!!.checkboxGdpr.visibility = View.GONE
        }

        if (mAddressBookRes!!.data != null) {
            mBinding!!.addBookfirstnameValue.setText(mAddressBookRes!!.data!!.firstname)
            mBinding!!.addBooklastnameValue.setText(mAddressBookRes!!.data!!.lastname)
            mBinding!!.addBookCompanyValue.setText(mAddressBookRes!!.data!!.company)
            mBinding!!.addBookStreetAddValue.setText(mAddressBookRes!!.data!!.address1)
            mBinding!!.addBookStreetAddSecondValue.setText(mAddressBookRes!!.data!!.address2)
            mBinding!!.addBookCityValue.setText(mAddressBookRes!!.data!!.city)
            mBinding!!.addBookZipValue.setText(mAddressBookRes!!.data!!.postcode)
        } else {
            var name: List<String>? = null
            if (AppSharedPreference.getCustomerName(this, Constant.CUSTOMER_SHARED_PREFERENCE_NAME).contains(" ")) {
                name = AppSharedPreference.getCustomerName(this, Constant.CUSTOMER_SHARED_PREFERENCE_NAME).split(" ")
            }
            mBinding!!.addBookfirstnameValue.setText(name?.get(0)?.toString() ?: "")
            mBinding!!.addBooklastnameValue.setText(name?.get(1)?.toString() ?: "")

        }
        if (mAddressBookRes!!.default != null) {
            if (mAddressBookRes!!.default == 1) {
                mBinding!!.yes.isChecked = true
            }
        }

        val countries = arrayOfNulls<String>(mAddressBookRes!!.countryData!!.size)
        for (i in 0 until mAddressBookRes!!.countryData!!.size) {
            countries[i] = mAddressBookRes!!.countryData!![i].name
            val code = mAddressBookRes!!.countryData!![i].countryId
            if (mAddressBookRes!!.data != null) {
                if (mAddressBookRes!!.data!!.countryId == code) {
                    countryPosition = i
                    countryId = mAddressBookRes!!.data!!.countryId
                }
            }
            if (countryId != null) {
                if (countryId == code) {
                    countryPosition = i
                }
            }
        }

        val adapter = ArrayAdapter<String>(this@NewAddressForm, android.R.layout.simple_spinner_dropdown_item, countries)
        mCountryDropdown!!.adapter = adapter
        mCountryDropdown!!.setSelection(countryPosition)
        countryPosition = 0
        mCountryDropdown?.onItemSelectedListener = object : OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, v: View, position: Int, id: Long) {
                try {
                    mCountryId = mAddressBookRes!!.countryData!![position].countryId
                    if (mAddressBookRes!!.countryData!![position].zone!!.size != 0) {
                        val states = arrayOfNulls<String>(mAddressBookRes!!.countryData!![position].zone!!.size)
                        for (i in 0 until mAddressBookRes!!.countryData!![position].zone!!.size) {
                            states[i] = mAddressBookRes!!.countryData!![position].zone!![i].name
                            val stateCode = mAddressBookRes!!.countryData!![position].zone!![i].zoneId
                            if (states[i] == state)
                                statePosition = i
                            if (mAddressBookRes!!.data != null) {
                                if (stateCode == mAddressBookRes!!.data!!.zoneId) {
                                    statePosition = i
                                }
                            }
                        }

                        val temp = position
                        mStateDropdown.onItemSelectedListener = object : OnItemSelectedListener {
                            override fun onItemSelected(parent: AdapterView<*>, v: View, position: Int, id: Long) {
                                mStateId = mAddressBookRes!!.countryData!![temp].zone!![position].zoneId
                            }

                            override fun onNothingSelected(
                                    parent: AdapterView<*>) {
                                log("Inside state dropDown")
                            }
                        }

                        val adapter = ArrayAdapter<String>(this@NewAddressForm, android.R.layout.simple_spinner_dropdown_item, states)
                        mStateDropdown.adapter = adapter
                        mStateDropdown.setSelection(statePosition)
                        statePosition = 0
                    } else {
                        val states = arrayOf("None")
                        val adapter = ArrayAdapter(this@NewAddressForm, android.R.layout.simple_spinner_dropdown_item, states)
                        mStateDropdown.adapter = adapter
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Log.d("Error", "Inside dropDown$e")
                }

            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // TODO Auto-generated method stub
            }
        }
    }

    private fun setSpannable(msg: String?) {
        val gdprValue = resources.getString(R.string.gdpr_check_value)
        val ss = SpannableString(gdprValue)
        val clickableSpan = object : ClickableSpan() {
            override fun onClick(widget: View) {
                val mDialog = Dialog(this@NewAddressForm)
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

    fun getYourLocation(v: View) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 1)
        } else {
            mLocationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val networkProvider = mLocationManager!!.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            val gpsProvider = mLocationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER)

            if (!networkProvider && !gpsProvider) {
                buildAlertMessageNoGps()
                return
            }

            SweetAlertBox().showProgressDialog(this)
            if (networkProvider) {
                mLocationManager!!.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0f, this)
                return
            }
            if (gpsProvider) {
                mLocationManager!!.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0f, this)
                return
            }
        }
    }

    private fun buildAlertMessageNoGps() {
        val builder = androidx.appcompat.app.AlertDialog.Builder(this, R.style.AlertDialogTheme)
        builder.setMessage(getString(R.string.gps_permission))
                .setCancelable(false)
                .setPositiveButton(getString(R.string.yes)) { dialog, id -> startActivity(Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }
                .setNegativeButton(getString(R.string.no)) { dialog, id -> dialog.cancel() }
        val alert = builder.create()
        alert.show()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            MAP_PIN_LOCATION_REQUEST_CODE -> {
                if (grantResults.size > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    showMapFragment()
                } else {
                    showSnackBar(resources.getString(R.string.allow_permission_setting), Snackbar.LENGTH_LONG) {
                        setAction(resources.getString(R.string.settings), object : View.OnClickListener {
                            override fun onClick(v: View) {
                                val intent = Intent()
                                intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                                val uri = Uri.fromParts("package", packageName, null)
                                intent.data = uri
                                startActivity(intent)
                            }
                        })
                    }
                }
            }
            1 -> if (grantResults.size > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                mLocationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
                val networkProvider = mLocationManager!!.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
                val gpsProvider = mLocationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER)

                if (!networkProvider && !gpsProvider) {
                    buildAlertMessageNoGps()
                    return
                }
                if (ActivityCompat.checkSelfPermission(this,
                                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    return
                }
                SweetAlertBox().showProgressDialog(this)
                if (networkProvider) {
                    mLocationManager!!.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0f, this)
                    return
                }
                if (gpsProvider) {
                    mLocationManager!!.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0f, this)
                    return
                }
                /* mLocationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
                 if (!mLocationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                     Log.d("TAG", "onCreate: No GPS")
                     buildAlertMessageNoGps()
                 }
                 if (ActivityCompat.checkSelfPermission(this,
                                 Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                     // TODO: Consider calling
                     return
                 }
                 SweetAlertBox().showProgressDialog(this)
                 mLocationManager!!.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0f, this)*/
            } else {
                if (!ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.ACCESS_COARSE_LOCATION)) {
                    showSnackBar(resources.getString(R.string.allow_permission_setting), Snackbar.LENGTH_LONG) {
                        setAction(resources.getString(R.string.settings), object : View.OnClickListener {
                            override fun onClick(v: View) {
                                val intent = Intent()
                                intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                                val uri = Uri.fromParts("package", packageName, null)
                                intent.data = uri
                                startActivity(intent)
                            }
                        })
                    }
                }
            }
        }
    }

    fun saveData(v: View) {
        val firstNameField = mBinding!!.addBookfirstnameValue
        val firstName = firstNameField.text.toString().trim { it <= ' ' }
        val lastNameField = mBinding!!.addBooklastnameValue
        val lastName = lastNameField.text.toString().trim { it <= ' ' }
        val companyField = mBinding!!.addBookCompanyValue
        val company = companyField.text.toString().trim { it <= ' ' }
        val streetAdd1Field = mBinding!!.addBookStreetAddValue
        val streetAdd1 = streetAdd1Field.text.toString().trim { it <= ' ' }
        val streetAdd2Field = mBinding!!.addBookStreetAddSecondValue
        val streetAdd2 = streetAdd2Field.text.toString().trim { it <= ' ' }
        val cityField = mBinding!!.addBookCityValue
        val city = cityField.text.toString().trim { it <= ' ' }
        val zipField = mBinding!!.addBookZipValue
        val zip = zipField.text.toString().trim { it <= ' ' }
        val state: String?
        var defaultAddress = 0
        mIsFormValidated = true
        state = mStateId

        if (radioId == R.id.yes) {
            defaultAddress = 1
        }
        if (mBinding!!.yes.isChecked) {
            defaultAddress = 1
        }
        if (firstName.matches("".toRegex()) || Validation.isEmoji(firstName)) {
            firstNameField.requestFocus()
            firstNameField.error = resources.getString(R.string.fname_is_required)
            mIsFormValidated = false
        } else if (firstName.length < 1 || firstName.length > 32) {
            firstNameField.requestFocus()
            firstNameField.error = resources.getString(R.string.first_name_length)
            mIsFormValidated = false
        } else if (lastName.matches("".toRegex()) || Validation.isEmoji(lastName)) {
            lastNameField.requestFocus()
            lastNameField.error = resources.getString(R.string.lname_is_required)
            mIsFormValidated = false
        } else if (lastName.length < 1 || lastName.length > 32) {
            lastNameField.requestFocus()
            lastNameField.error = resources.getString(R.string.last_name_length)
            mIsFormValidated = false
        } else if (streetAdd1.matches("".toRegex()) || Validation.isEmoji(streetAdd1)) {
            streetAdd1Field.requestFocus()
            streetAdd1Field.error = resources.getString(R.string.street_address_is_required)
            mIsFormValidated = false
        } else if (streetAdd1.length < 3 || streetAdd1.length > 128) {
            streetAdd1Field.requestFocus()
            streetAdd1Field.error = resources.getString(R.string.address_length)
            mIsFormValidated = false
        } else if (city.matches("".toRegex()) || Validation.isEmoji(city)) {
            cityField.requestFocus()
            cityField.error = resources.getString(R.string.city_address_is_required)
            mIsFormValidated = false
        } else if (city.length < 2 && city.length > 128) {
            cityField.requestFocus()
            cityField.error = resources.getString(R.string.city_length)
            mIsFormValidated = false
        } else if (zip.matches("".toRegex()) || Validation.isEmoji(zip)) {
            zipField.requestFocus()
            zipField.error = resources.getString(R.string.zip_is_required)
            mIsFormValidated = false
        } else if (zip.length < 2 || zip.length > 10) {
            zipField.requestFocus()
            zipField.error = resources.getString(R.string.postcode_length)
            mIsFormValidated = false
        } else if (mBinding!!.checkboxGdpr.visibility == View.VISIBLE && !mBinding!!.checkboxGdpr.isChecked) {
            SweetAlertBox.instance.showErrorPopUp(this, "Error", "Please select GDPR option.")
            mIsFormValidated = false
        }

        if (mIsFormValidated) {
            val mAddAddressCallback = object : Callback<BaseModel> {
                override fun onResponse(call: Call<BaseModel>, response: Response<BaseModel>) {
                    SweetAlertBox.dissmissSweetAlertBox()
                    addAddressResponse(response.body())
                }

                override fun onFailure(call: Call<BaseModel>, t: Throwable) {
                    t.stackTrace
                }

            }
            SweetAlertBox().showProgressDialog(this@NewAddressForm)
            if (!isNewAddress) {
                RetrofitCallback.addAddress(this, AppSharedPreference.getCustomerId(this, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CUSTOMER_ID),
                        mAddressId, firstName, lastName, company, streetAdd1, streetAdd2, city, state!!, zip, mCountryId!!, defaultAddress,
                        RetrofitCustomCallback(mAddAddressCallback, this))
            } else {
                RetrofitCallback.addAddress(this, AppSharedPreference.getCustomerId(this, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CUSTOMER_ID),
                        mAddressId, firstName, lastName, company, streetAdd1, streetAdd2, city, state!!, zip, mCountryId!!, defaultAddress,
                        RetrofitCustomCallback(mAddAddressCallback, this))
            }
        }
    }

    override fun onLocationChanged(location: Location) {
        SweetAlertBox.dissmissSweetAlertBox()
        val latitude = location.latitude
        val longitude = location.longitude
        try {
            Log.d("location", latitude.toString() + "-------" +
                    longitude)
            val geocoder = Geocoder(applicationContext, Locale.getDefault())
            val addresses = geocoder.getFromLocation(latitude, longitude, 1) // Here 1 represent max location result to returned, by documents it recommended 1 to 5
            val address =
                addresses?.get(0)?.getAddressLine(0) // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
            val city = addresses?.get(0)?.locality
            state = addresses?.get(0)?.adminArea
            country = addresses?.get(0)?.countryName
            val postalCode = addresses?.get(0)?.postalCode
            mBinding?.addBookZipValue?.setText(postalCode)
            mBinding?.addBookStreetAddValue?.setText(address)
            mBinding?.addBookCityValue?.setText(city)
        } catch (e: IOException) {
            e.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        country?.let {
            for (i in 0 until mCountryDropdown!!.adapter.count) {
                if (mCountryDropdown!!.adapter.getItem(i).toString().equals(country!!, ignoreCase = true))
                    mCountryDropdown!!.setSelection(i)
            }
        }
        mBinding!!.fetchAddressButton.isEnabled = false
        mBinding!!.fetchAddressButton.setTextColor(resources.getColor(android.R.color.darker_gray))
        mBinding!!.fetchAddressButton.setBackgroundResource(R.color.light_gray_color1)
    }

    override fun onStatusChanged(s: String, i: Int, bundle: Bundle) {

    }

    override fun onProviderEnabled(s: String) {

    }

    override fun onProviderDisabled(s: String) {

    }

    fun addAddressResponse(backresult: BaseModel?) {
        try {
            Log.d(TAG, "addAddressResponse: " + backresult!!)

            val alert = AlertDialog.Builder(this@NewAddressForm, R.style.AlertDialogTheme).setTitle(resources.getString(R.string.message))
                    .setPositiveButton(resources.getString(R.string.ok)
                    ) { dialog, which ->
                        dialog.dismiss()
                        try {
                            if (backresult.error == 0) {
                                setResult(Activity.RESULT_OK)
                            } else {
                                setResult(Activity.RESULT_CANCELED)
                            }
                            this@NewAddressForm.finish()
                        } catch (e: Exception) {
                            Log.d("Erroe", "")
                            this@NewAddressForm.finish()
                        }
                    }
            alert.setMessage(backresult.message).show()
        } catch (e: Exception) {
            Log.d("Exception on post", e.toString())
            e.printStackTrace()
        }

    }

    companion object {
        private val TAG = NewAddressForm::class.java.simpleName
    }

    private fun showMapFragment() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) !== PackageManager.PERMISSION_GRANTED && checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) !== PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), MAP_PIN_LOCATION_REQUEST_CODE)
                return
            }
        }

        /*  val fragmentDialog = MapBottomSheetFragment.Companion.newInstance(mBinding!!.addBookStreetAddValue.text.toString())
          fragmentDialog.setMapListener(this)
          fragmentDialog.setCancelable(false)
          fragmentDialog.show(Objects.requireNonNull(this).getSupportFragmentManager(), "Custom Bottom Sheet")*/
        var loctionServiceEnable = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        if (loctionServiceEnable.isProviderEnabled(LocationManager.GPS_PROVIDER) || loctionServiceEnable.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {

            val fragmentDialog = MapBottomSheetFragment.Companion.newInstance(mBinding!!.addBookStreetAddValue.text.toString())
            fragmentDialog.setMapListener(this)
            fragmentDialog.setCancelable(false)
            fragmentDialog.show(Objects.requireNonNull(this).getSupportFragmentManager(), "Custom Bottom Sheet")
        } else {
            Toast.makeText(this, this.resources.getString(R.string.enable_device_location), Toast.LENGTH_LONG).show()
        }

    }

    override fun onSave(address: Address?) {
        if (address != null && mAddressBookRes != null) {
            if (mAddressBookRes!!.data == null)
                mAddressBookRes!!.data = Data()
            mAddressBookRes!!.data!!.address1 = address.getAddressLine(0)
            mAddressBookRes!!.data!!.city = address.locality
            mAddressBookRes!!.data!!.postcode = address.postalCode

            var intCountryId: String? = null
            for (countryData in mAddressBookRes!!.countryData!!) {
                if (countryData.name!!.toLowerCase().equals(address.countryName.toLowerCase())) {
                    intCountryId = countryData.countryId
                    countryData.zone?.let {
                        for (zone in countryData.zone!!) {
                            if (zone.name!!.toLowerCase().equals(address.adminArea.toLowerCase())) {
                                state = zone.zoneId
                                mAddressBookRes!!.data!!.zoneId = zone.zoneId
                            }
                        }
                    }
                }
            }
            mAddressBookRes!!.data!!.countryId = intCountryId
            mAddressBookRes!!.data!!.firstname = mBinding!!.addBookfirstnameValue!!.text.toString().trim()
            mAddressBookRes!!.data!!.lastname = mBinding!!.addBooklastnameValue!!.text.toString().trim()
            setData(mAddressBookRes)
        }else {
            Toast.makeText(this, this.getString(R.string.location_not_found), Toast.LENGTH_SHORT).show()
        }
    }

}