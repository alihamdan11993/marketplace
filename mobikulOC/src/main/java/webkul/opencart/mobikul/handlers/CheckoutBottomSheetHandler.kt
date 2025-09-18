package webkul.opencart.mobikul.handlers

import android.content.Context
import android.content.Intent
import com.google.android.material.bottomsheet.BottomSheetDialog
import android.util.Log
import android.view.View
import android.widget.Toast

import com.facebook.AccessToken
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.facebook.login.widget.LoginButton
import com.google.android.gms.auth.api.Auth
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient
import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

import retrofit2.Call
import retrofit2.Response
import webkul.opencart.mobikul.*
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.callback.GetCallBack
import webkul.opencart.mobikul.model.socailloginmodel.SocialLogin
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.SweetAlertBox


/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class CheckoutBottomSheetHandler(private val mcontext: Context, private val sheetDialog: BottomSheetDialog){

    fun onClickLogin(v: View) {
        sheetDialog.dismiss()
        val intent = Intent(mcontext, LoginActivity::class.java)
        intent.putExtra("redirect", "cart")
        (mcontext as Cart).startActivity(intent)
    }

    fun onClickRegister(v: View) {
        sheetDialog.dismiss()
        val intent = Intent(mcontext, CreateAccountActivity::class.java)
        intent.putExtra("redirect", "cart")
        mcontext.startActivity(intent)
    }

    fun onClickGuest(v: View) {
        val intent = Intent(mcontext, CheckoutActivity::class.java)
        intent.putExtra("check", "guest")
        mcontext.startActivity(intent)
        sheetDialog.dismiss()
    }

    fun onClickGoogle() {
        sheetDialog.dismiss()
        //(mcontext as BaseActivity).openGoogleLogin()
    }

    fun onClickFaceBook() {
        sheetDialog.dismiss()
        //(mcontext as BaseActivity).openFaceBookLogin()
    }

}
