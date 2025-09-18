package webkul.opencart.mobikul.handlers

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Rect
import android.os.Handler
import android.text.*
import android.text.style.ForegroundColorSpan
import android.view.View
import android.widget.EditText
import android.widget.ScrollView
import androidx.databinding.BaseObservable
import com.google.android.material.textfield.TextInputLayout

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.CreateAccountActivity
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.callback.CreateAccount
import webkul.opencart.mobikul.model.addCustomerModel.AddCustomer
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.twoWayBindingModel.RegisterAccountModel
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.utils.Validation
import webkul.opencart.mobikul.databinding.ActivityCreateAccountBinding
import webkul.opencart.mobikul.helper.Utils


/**
 * Webkul Software. *
 *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */


class CreateAccountHandler(private val mcontext: Activity) : CreateAccount, BaseObservable() {
    private var createAccountBinding: ActivityCreateAccountBinding? = null
    private var is_subscribed: Int = 0
    private var canScrollOnValidation: Boolean = false
    private var customerName: String? = null
    private var customerEmail: String? = null
    private var customerLoginCallback: Callback<AddCustomer>? = null
    private var group_id: Int = 0
    private var country_id: String? = null
    private var state_id: String? = null
    private var groupId: Int = 0
    private var radioId: Int = 0

    fun onClickRegisterAccount(view: View, model: RegisterAccountModel) {
        customerLoginCallback = object : Callback<AddCustomer> {
            override fun onResponse(call: Call<AddCustomer>, response: Response<AddCustomer>) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response.body()!!.error == 1) {
                    MakeToast().shortToast(mcontext, response.body()!!.message)
                } else {
                    AppSharedPreference.editBooleanSharedPreference(mcontext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_IS_LOGGED_IN, true)
                    AppSharedPreference.editSharedPreference(mcontext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CUSTOMER_ID, response.body()!!.customerId.toString())
                    AppSharedPreference.editSharedPreference(mcontext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CUSTOMER_EMAIL, customerEmail)
                    AppSharedPreference.editSharedPreference(mcontext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CUSTOMER_NAME, customerName)
                    AppSharedPreference.setPatner(mcontext, response.body()!!.partner)
                    SweetAlertBox().showPopUp(mcontext, mcontext.getString(R.string.continue2),
                            response.body()!!.message, mcontext.resources
                            .getString(R.string.register), CreateAccountActivity.REDIRECT!!)
                }
            }

            override fun onFailure(call: Call<AddCustomer>, t: Throwable) {

            }
        }
        val firstNameField = createAccountBinding!!.firstname
        val firstName = firstNameField.getText().toString().trim({ it <= ' ' })
        val lastNameField = createAccountBinding!!.lastname
        val lastName = lastNameField.getText().toString().trim({ it <= ' ' })
        val emailAddrField = createAccountBinding!!.emailAddress
        val emailAddr = emailAddrField.getText().toString().trim({ it <= ' ' })
        val telephoneField = createAccountBinding!!.telephone
        val telephone = telephoneField.getText().toString().trim({ it <= ' ' })
        val faxField = createAccountBinding!!.fax
        val fax = faxField.getText().toString().trim({ it <= ' ' })
        val companyField = createAccountBinding!!.addBookCompanyValue
        val company = companyField.getText().toString().trim({ it <= ' ' })
        val streetAdd1Field = createAccountBinding!!.addBookStreetAddValue
        val streetAdd1 = streetAdd1Field.getText().toString().trim({ it <= ' ' })
        val streetAdd2Field = createAccountBinding!!.addBookStreetAddSecondValue
        val streetAdd2 = streetAdd2Field.getText().toString().trim({ it <= ' ' })
        val cityField = createAccountBinding!!.addBookCityValue
        val city = cityField.getText().toString().trim({ it <= ' ' })
        val zipField = createAccountBinding!!.addBookZipValue
        val zip = zipField.getText().toString().trim({ it <= ' ' })
        val passwordField = createAccountBinding!!.password
        val password = passwordField.getText().toString().trim({ it <= ' ' })
        val confirmationField = createAccountBinding!!.confirmation
        val confirmation = confirmationField.getText().toString().trim({ it <= ' ' })
        val tAndC = createAccountBinding!!.tAndC
        val isChecked = tAndC.isChecked()
        var isFormValidated: Boolean? = true
        val confirmationPasswordFilled = false
        val passwordFilled = false
        val agreePolicy = 1

        is_subscribed = 0

        if (radioId == createAccountBinding!!.yes.getId()) {
            is_subscribed = 1
        }

        if (groupId == createAccountBinding!!.yes1.getId()) {
            group_id = 1
        }

        if (firstName == "" || Validation.isEmoji(firstName)) {
            createAccountBinding!!.firstname.requestFocus()
            createAccountBinding!!.firstname.setError(mcontext.getString(R.string.fname_is_required))
            scrollToView(createAccountBinding!!.registerScroll, firstNameField)
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.firstname)
        } else if (firstName.length < 1 || firstName.length > 32) {
            createAccountBinding!!.firstname.requestFocus()
            createAccountBinding!!.firstname.setError(mcontext.getString(R.string.first_name_length))
            scrollToView(createAccountBinding!!.registerScroll, firstNameField)
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.firstname)
        } else if (lastName == "" || Validation.isEmoji(lastName)) {
            createAccountBinding!!.lastname.requestFocus()
            createAccountBinding!!.lastname.setError(mcontext.getString(R.string.lname_is_required))
            scrollToView(createAccountBinding!!.registerScroll, lastNameField)
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.lastname)
        } else if (lastName.length < 1 || lastName.length > 32) {
            createAccountBinding!!.lastname.requestFocus()
            createAccountBinding!!.lastname.setError(mcontext.getString(R.string.last_name_length))
            scrollToView(createAccountBinding!!.registerScroll, lastNameField)
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.lastname)
        } else if (emailAddr == "") {
            createAccountBinding!!.emailAddress.requestFocus()
            createAccountBinding!!.emailAddress.setError(mcontext.resources.getString(R.string.email_is_required))
            scrollToView(createAccountBinding!!.registerScroll, emailAddrField)
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.emailAddress)
        } else if (!Validation.isEmailValid(emailAddr)) {
            createAccountBinding!!.emailAddress.requestFocus()
            createAccountBinding!!.emailAddress.setError(mcontext.resources.getString(R.string.enter_valid_email))
            scrollToView(createAccountBinding!!.registerScroll, emailAddrField)
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.emailAddress)
        } else if (createAccountBinding!!.emailAddress.getTag() != null && createAccountBinding!!.emailAddress.getTag().toString() == "1") {
            createAccountBinding!!.emailAddress.requestFocus()
            createAccountBinding!!.emailAddress.setError(mcontext.resources.getString(R.string.email_already_exit))
            scrollToView(createAccountBinding!!.registerScroll, emailAddrField)
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.emailAddress)
        } else if (emailAddr.length > 96) {
            createAccountBinding!!.emailAddress.requestFocus()
            createAccountBinding!!.emailAddress.setError(mcontext.resources.getString(R.string.email_length))
            scrollToView(createAccountBinding!!.registerScroll, emailAddrField)
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.emailAddress)
        } else if (!(telephone.length > 3 && telephone.length < 32)) {
            createAccountBinding!!.telephone.setError(mcontext.resources.getString(R.string.number_error))
            createAccountBinding!!.telephone.requestFocus()
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.telephone)
        } /*else if (streetAdd1.matches("".toRegex()) || Validation.isEmoji(streetAdd1)) {
            createAccountBinding!!.addBookStreetAddValue.requestFocus()
            createAccountBinding!!.addBookStreetAddValue.setError(mcontext.resources.getString(R.string.street_address_is_required))
            scrollToView(createAccountBinding!!.registerScroll, streetAdd1Field)
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.addBookStreetAddValue)
        } else if (streetAdd1.length < 3 || streetAdd1.length > 128) {
            createAccountBinding!!.addBookStreetAddValue.requestFocus()
            createAccountBinding!!.addBookStreetAddValue.setError(mcontext.resources.getString(R.string.address_length))
            scrollToView(createAccountBinding!!.registerScroll, streetAdd1Field)
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.addBookStreetAddValue)
        } else if (city.matches("".toRegex()) || Validation.isEmoji(city)) {
            createAccountBinding!!.addBookCityValue.requestFocus()
            createAccountBinding!!.addBookCityValue.setError(mcontext.resources.getString(R.string.city_address_is_required))
            scrollToView(createAccountBinding!!.registerScroll, cityField)
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.addBookCityValue)
        } else if (city.length < 2 || city.length > 128) {
            createAccountBinding!!.addBookCityValue.requestFocus()
            createAccountBinding!!.addBookCityValue.setError(mcontext.resources.getString(R.string.city_length))
            scrollToView(createAccountBinding!!.registerScroll, cityField)
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.addBookCityValue)
        } else if (zip.matches("".toRegex()) || Validation.isEmoji(zip)) {
            zipField.requestFocus()
            zipField.setError(mcontext.resources.getString(R.string.zip_is_required))
            scrollToView(createAccountBinding!!.registerScroll, zipField)
            isFormValidated = false
        } else if (zip.length < 1 || zip.length > 10) {
            zipField.requestFocus()
            zipField.setError(mcontext.resources.getString(R.string.postcode_length))
            scrollToView(createAccountBinding!!.registerScroll, zipField)
            isFormValidated = false
        } */else if (password.matches("".toRegex())) {
            createAccountBinding!!.password.requestFocus()
            createAccountBinding!!.password.setError(mcontext.resources.getString(R.string.password) + " "
                    + mcontext.resources.getString(R.string.is_require_text))
            scrollToView(createAccountBinding!!.registerScroll, passwordField)
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.password)
        } else if (password.length < 4) {
            createAccountBinding!!.password.requestFocus()
            createAccountBinding!!.password.setError(mcontext.resources.getString(R.string.password_alert_password_length))
            //            mBinding.passwordTV.setPasswordVisibilityToggleEnabled(false);
            //            mBinding.confirmPasswordTv.setPasswordVisibilityToggleEnabled(false);
            scrollToView(createAccountBinding!!.registerScroll, passwordField)
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.password)
        } else if (password.length < 4 || password.length > 32) {
            createAccountBinding!!.password.requestFocus()
            createAccountBinding!!.password.setError(mcontext.resources.getString(R.string.password_length))
            //            mBinding.passwordTV.setPasswordVisibilityToggleEnabled(false);
            //            mBinding.confirmPasswordTv.setPasswordVisibilityToggleEnabled(false);
            scrollToView(createAccountBinding!!.registerScroll, passwordField)
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.password)
        } else if (confirmation.matches("".toRegex()) || Validation.isEmoji(confirmation)) {
            //createAccountBinding!!.passwordTV.setErrorEnabled(false)
            createAccountBinding!!.confirmation.requestFocus()
            createAccountBinding!!.confirmation.setError(mcontext.resources.getString(R.string.confirm_password) + " "
                    + mcontext.resources.getString(R.string.is_require_text))
            //            mBinding.confirmPasswordTv.setPasswordVisibilityToggleEnabled(false);
            scrollToView(createAccountBinding!!.registerScroll, confirmationField)
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.confirmation)
        } else if (password != confirmation) {
            createAccountBinding!!.confirmation.requestFocus()
            createAccountBinding!!.confirmation.setError(mcontext.resources.getString(R.string.password_shud_match))
            scrollToView(createAccountBinding!!.registerScroll, confirmationField)
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.confirmation)
        } else if (!isChecked) {
            //createAccountBinding!!.confirmPasswordTv.setErrorEnabled(false)
            createAccountBinding!!.tAndC.requestFocus()
            isFormValidated = false
            Utils.objectAnimator(createAccountBinding!!.tAndC)
            MakeToast().shortToast(mcontext, mcontext.getString(R.string.select_i_have_read_and_agree_to_the_privacy_policy_))
        }

        if (isFormValidated!!) {
            var check = "0"
            var storeName = createAccountBinding!!.storeName.getText().toString()
            if (createAccountBinding!!.becomeSeller.isChecked() && createAccountBinding!!.storeName.getVisibility() == View.VISIBLE) {
                storeName = createAccountBinding!!.storeName.getText().toString()
            }
            if (createAccountBinding!!.becomeSeller.isChecked()) {
                check = "1"
            }
            SweetAlertBox().showProgressDialog(mcontext)
            customerName = firstName + " " + lastName
            customerEmail = emailAddr
            RetrofitCallback.addCustomerCall(mcontext, group_id.toString(), firstName, lastName, emailAddr, telephone,
                    /*fax, company, streetAdd1, streetAdd2, city, zip, country_id.toString(), state_id.toString(),*/
                    password, is_subscribed.toString(), agreePolicy.toString(), check,
                    storeName, RetrofitCustomCallback(customerLoginCallback, mcontext))
        }
    }

    fun scrollToView(scrollView: View, view: View) {
        if (canScrollOnValidation) {
            view.requestFocus()
            val scrollBounds = Rect()
            scrollView.getHitRect(scrollBounds)
            if (!view.getLocalVisibleRect(scrollBounds)) {
                Handler().post {
                    val toScroll = getRelativeTop(view) - getRelativeTop(scrollView)
                    (scrollView as ScrollView).smoothScrollTo(0, toScroll - 120)
                }
            }
        }
        canScrollOnValidation = false
    }

    fun getRelativeTop(myView: View): Int {
        return if (myView.parent === myView.rootView)
            myView.top
        else
            myView.top + getRelativeTop(myView.parent as View)
    }

    override fun getBinding(createAccountBinding: ActivityCreateAccountBinding) {
        this.createAccountBinding = createAccountBinding
    }

    override fun getSateID(stateId: String) {
        state_id = stateId
    }

    override fun getCountryId(countryId: String) {
        country_id = countryId
    }

    override fun getRadioId(radioId: Int) {
        this.radioId = radioId
    }

    override fun getGroupId(groupId: Int) {
        this.groupId = groupId

    }
}
