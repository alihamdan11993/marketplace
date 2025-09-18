package webkul.opencart.mobikul.loginlistener

import android.content.Context
import android.content.SharedPreferences
import androidx.databinding.BaseObservable
import androidx.databinding.Bindable

import webkul.opencart.mobikul.BR
import webkul.opencart.mobikul.helper.Constant


import android.content.Context.MODE_PRIVATE

class LoginChecker(context: Context) : BaseObservable() {
    private var login: Boolean = false
    private var seller: Boolean = false

    var isSeller: Boolean
        @Bindable("seller")
        get() = seller
        set(seller) {
            this.seller = seller
            notifyPropertyChanged(BR.seller)
        }

    var isLogin: Boolean
        @Bindable
        get() = login
        set(login) {
            this.login = login
            notifyPropertyChanged(BR.login)
        }

    val isUserLogin: Boolean
        @Bindable("login")
        get() = isLogin

    init {
        val shared = context.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE)
        login = shared.getBoolean("isLoggedIn", false)
        try {
            seller = Integer.parseInt(shared.getString(Constant.IS_SELLER, "0")!!) == 1
        } catch (ex:Exception) {
            ex.printStackTrace()
        }
        listener = SharedPreferences.OnSharedPreferenceChangeListener { sharedPreferences, key ->
            login = sharedPreferences.getBoolean("isLoggedIn", false)
            notifyPropertyChanged(BR.login)
            try {
                seller = Integer.parseInt(sharedPreferences.getString(Constant.IS_SELLER, "0")!!) == 1
            } catch (ex:Exception) {
                ex.printStackTrace()
            }
            notifyPropertyChanged(BR.seller)
        }
        shared.registerOnSharedPreferenceChangeListener(listener)
    }

    companion object {
        lateinit var listener: SharedPreferences.OnSharedPreferenceChangeListener
    }

}
