package webkul.opencart.mobikul.contactus.viewmodel

import android.content.Context
import android.util.Patterns
import android.webkit.WebView
import android.widget.Toast
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.contactus.model.ContactUsForm
import webkul.opencart.mobikul.contactus.model.GetStoreLocationResponse
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.helper.ResponseCommonMethod
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.SweetAlertBox

class ContactUsViewModel(val mContext: Context) : ViewModel() {

    var getStoreLocationResponse : MutableLiveData<GetStoreLocationResponse>
    var contactUsForm : ContactUsForm

    init {
        getStoreLocationResponse = MutableLiveData()
        contactUsForm = ContactUsForm()
        contactUsForm.name = AppSharedPreference.getCustomerName(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME)
        contactUsForm.email = AppSharedPreference.getcustomerEmail(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME)
        callApiGetStoreLocation()
    }

    /* ***************************************************************
    * ************************** INPUT CALLING ******************************
    * ************************************************************************/

    fun onClickOpenMap() {
        var webview = WebView(mContext)
        webview.loadUrl(getStoreLocationResponse.value?.geolocation?:"");

    }
    
    fun onClickSubmitContactUsForm() {
        if (contactUsForm.name.isNullOrEmpty()) {
            Toast.makeText(mContext, mContext.getString(R.string.valid_contact_us_name), Toast.LENGTH_SHORT).show()
            return
        }
        if (contactUsForm.email.isNullOrEmpty()) {
            Toast.makeText(mContext, mContext.getString(R.string.fill_email_address), Toast.LENGTH_SHORT).show()
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(contactUsForm.email!!).matches()) {
            Toast.makeText(mContext, mContext.getString(R.string.enter_valid_email), Toast.LENGTH_SHORT).show()
            return
        }
        if (contactUsForm.enquiry.isNullOrEmpty()) {
            Toast.makeText(mContext, mContext.getString(R.string.valid_contact_us_enquiry), Toast.LENGTH_SHORT).show()
            return
        }
        callApiContactForm()
    }

    /* ***************************************************************
    * ************************** API CALLING ******************************
    * ************************************************************************/

    private fun callApiGetStoreLocation() {

        SweetAlertBox().showProgressDialog(mContext)
        viewModelScope.launch {
            try {
                val resp = Repository.getStoreLocation(this@ContactUsViewModel)
                if (resp.isSuccessful) {
                    resp.body()?.let {it ->
                        getStoreLocationResponse.value = it
                    }
                } else {
                    ResponseCommonMethod.onSuccessError(resp.body(), mContext as BaseActivity)
                }
            } catch (ex: Exception) {
                println(ex)
                ResponseCommonMethod.onFailure(coroutineScope = this, exception = ex, activity = mContext as BaseActivity)
            } finally {
                SweetAlertBox.dissmissSweetAlertBox()
            }
        }

    }

    private fun callApiContactForm() {

        SweetAlertBox().showProgressDialog(mContext)
        viewModelScope.launch {
            try {
                val resp = Repository.contactus(this@ContactUsViewModel)
                if (resp.isSuccessful) {
                    resp.body()?.let {it ->
                        Toast.makeText(mContext, it.message, Toast.LENGTH_SHORT).show()
                        if (it.error == 0) {
                            contactUsForm.enquiry = ""
                        }
                    }
                } else {
                    ResponseCommonMethod.onSuccessError(resp.body(), mContext as BaseActivity)
                }
            } catch (ex: Exception) {
                println(ex)
                ResponseCommonMethod.onFailure(coroutineScope = this, exception = ex, activity = mContext as BaseActivity)
            } finally {
                SweetAlertBox.dissmissSweetAlertBox()
            }
        }

    }

}