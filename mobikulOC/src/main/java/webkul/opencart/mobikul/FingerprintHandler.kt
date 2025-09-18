package webkul.opencart.mobikul

import android.Manifest
import android.annotation.TargetApi
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.hardware.fingerprint.FingerprintManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.app.ActivityCompat
import android.widget.Toast

import cn.pedant.SweetAlert.SweetAlertDialog
import webkul.opencart.mobikul.utils.SweetAlertBox

@TargetApi(Build.VERSION_CODES.M)
internal class FingerprintHandler(private val appContext: Context, private val mCallback: Callback) : FingerprintManager.AuthenticationCallback() {

    var cancellationSignal: CancellationSignal? = null

    fun startAuth(manager: FingerprintManager,
                  cryptoObject: FingerprintManager.CryptoObject) {

        cancellationSignal = CancellationSignal()

        if (ActivityCompat.checkSelfPermission(appContext,
                        Manifest.permission.USE_FINGERPRINT) != PackageManager.PERMISSION_GRANTED) {
            return
        }
        manager.authenticate(cryptoObject, cancellationSignal, 0, this, null)
    }

    override fun onAuthenticationError(errMsgId: Int,
                                       errString: CharSequence) {
        Toast.makeText(appContext,
                "Authentication error\n$errString",
                Toast.LENGTH_LONG).show()
        SweetAlertBox.dissmissSweetAlertBox()
    }

    override fun onAuthenticationHelp(helpMsgId: Int,
                                      helpString: CharSequence) {
        Toast.makeText(appContext,
                "Authentication help\n$helpString",
                Toast.LENGTH_LONG).show()
        SweetAlertBox.dissmissSweetAlertBox()
    }

    override fun onAuthenticationFailed() {
        Toast.makeText(appContext,
                "Authentication failed.",
                Toast.LENGTH_LONG).show()
        SweetAlertBox.dissmissSweetAlertBox()
        mCallback.onError()
    }

    override fun onAuthenticationSucceeded(result: FingerprintManager.AuthenticationResult) {
        val appShared = appContext.getSharedPreferences("configureView", Context.MODE_PRIVATE)
        if (!appShared.getBoolean("FingetprintEnabled", false))
            appShared.edit().putBoolean("FingetprintEnabled", true).apply()
        mCallback.onAuthenticated()
    }


    internal interface Callback {

        fun onAuthenticated()

        fun onError()
    }
}