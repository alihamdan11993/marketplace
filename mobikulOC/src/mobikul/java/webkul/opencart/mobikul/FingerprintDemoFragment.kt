package webkul.opencart.mobikul

import android.annotation.SuppressLint
import android.annotation.TargetApi
import android.app.Dialog
import android.app.KeyguardManager
import android.content.pm.PackageManager
import android.hardware.fingerprint.FingerprintManager
import android.os.Build
import android.os.Bundle
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.app.ActivityCompat
import android.view.View
import android.widget.Toast
import java.io.IOException
import java.security.InvalidAlgorithmParameterException
import java.security.InvalidKeyException
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import java.security.NoSuchProviderException
import java.security.UnrecoverableKeyException
import java.security.cert.CertificateException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.NoSuchPaddingException
import javax.crypto.SecretKey
import android.content.Context.FINGERPRINT_SERVICE
import android.content.Context.KEYGUARD_SERVICE

class FingerprintDemoFragment : BottomSheetDialogFragment(), FingerprintHandler.Callback {
    var fingerprintManager: FingerprintManager? = null
    var keyguardManager: KeyguardManager? = null
    var keyGenerator: KeyGenerator? = null
    var cryptoObject: FingerprintManager.CryptoObject? = null
    private var keyStore: KeyStore? = null
    private var cipher: Cipher? = null
    private val mBottomSheetBehaviorCallback = object : BottomSheetBehavior.BottomSheetCallback() {
        override fun onStateChanged(bottomSheet: View, newState: Int) {
            if (newState == BottomSheetBehavior.STATE_HIDDEN) {
                dismiss()
            }
        }

        override fun onSlide(bottomSheet: View, slideOffset: Float) {}
    }
    private var ctx: LoginActivity? = null

    @SuppressLint("RestrictedApi")
    override fun setupDialog(dialog: Dialog, style: Int) {
        super.setupDialog(dialog, style)
        ctx = activity as LoginActivity?
        val contentView: View
        if (arguments !=
                null && arguments!!.getInt("tag") == 1) {
            contentView = View.inflate(context, R.layout.signin_using_fingerprint, null)
        } else
            contentView = View.inflate(context, R.layout.add_fingerprint_login, null)
        dialog.setContentView(contentView)
        val layoutParams = (contentView.parent as View).layoutParams as androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams
        val behavior = layoutParams.behavior
        if (behavior != null && behavior is BottomSheetBehavior<*>) {
            behavior.setBottomSheetCallback(mBottomSheetBehaviorCallback)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val mcontext = activity
            //initializing keyguard and fingerprint manager
            keyguardManager = mcontext!!.getSystemService(KEYGUARD_SERVICE) as KeyguardManager
            fingerprintManager = mcontext.getSystemService(FINGERPRINT_SERVICE) as FingerprintManager
            //check whether keyguard is enabled or not
            if (!keyguardManager!!.isKeyguardSecure) {
                Toast.makeText(mcontext, "Not Enabled ", Toast.LENGTH_LONG).show()
                return
            }

            //check whether fingerprint lock is enabled or not
            if (ActivityCompat.checkSelfPermission(mcontext,
                            android.Manifest.permission.USE_FINGERPRINT) != PackageManager.PERMISSION_GRANTED) {
                return
            }

            //check whether fingerprint is registered or not
            if (!fingerprintManager!!.hasEnrolledFingerprints()) {
                // This happens when no fingerprints are registered.
                Toast.makeText(mcontext, "Registered First", Toast.LENGTH_LONG).show()
                return
            }
            generateKey()
            if (cipherInit()) {
                cryptoObject = FingerprintManager.CryptoObject(cipher!!)
                val helper = FingerprintHandler(mcontext, this)
                helper.startAuth(fingerprintManager!!, cryptoObject!!)
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

    }

    protected fun generateKey() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            //keystore instance needed for getting key access
            try {
                keyStore = KeyStore.getInstance("AndroidKeyStore")
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // key generater for generating new key
            try {
                keyGenerator = KeyGenerator.getInstance(
                        KeyProperties.KEY_ALGORITHM_AES,
                        "AndroidKeyStore")
            } catch (e: NoSuchAlgorithmException) {
                throw RuntimeException("Failed", e)
            } catch (e: NoSuchProviderException) {
                throw RuntimeException("Failed", e)
            }

            // generating key
            try {
                keyStore!!.load(null)
                keyGenerator?.init(KeyGenParameterSpec.Builder(KEY_NAME,
                        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                        .setBlockModes(KeyProperties.BLOCK_MODE_CBC)
                        .setUserAuthenticationRequired(true)
                        .setEncryptionPaddings(
                                KeyProperties.ENCRYPTION_PADDING_PKCS7)
                        .build())
                keyGenerator?.generateKey()
            } catch (e: NoSuchAlgorithmException) {
                throw RuntimeException(e)
            } catch (e: InvalidAlgorithmParameterException) {
                throw RuntimeException(e)
            } catch (e: CertificateException) {
                throw RuntimeException(e)
            } catch (e: IOException) {
                throw RuntimeException(e)
            }

        }
    }

    @TargetApi(23)
    fun cipherInit(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                cipher = Cipher.getInstance(
                        KeyProperties.KEY_ALGORITHM_AES + "/"
                                + KeyProperties.BLOCK_MODE_CBC + "/"
                                + KeyProperties.ENCRYPTION_PADDING_PKCS7)
            } catch (e: NoSuchAlgorithmException) {
                throw RuntimeException("Failed to get Cipher", e)
            } catch (e: NoSuchPaddingException) {
                throw RuntimeException("Failed to get Cipher", e)
            }

            try {
                keyStore!!.load(null)
                val key = keyStore!!.getKey(KEY_NAME, null) as SecretKey
                cipher!!.init(Cipher.ENCRYPT_MODE, key)
                return true
            } catch (e: KeyPermanentlyInvalidatedException) {
                return false
            } catch (e: KeyStoreException) {
                throw RuntimeException("Failed to init Cipher", e)
            } catch (e: CertificateException) {
                throw RuntimeException("Failed to init Cipher", e)
            } catch (e: UnrecoverableKeyException) {
                throw RuntimeException("Failed to init Cipher", e)
            } catch (e: IOException) {
                throw RuntimeException("Failed to init Cipher", e)
            } catch (e: NoSuchAlgorithmException) {
                throw RuntimeException("Failed to init Cipher", e)
            } catch (e: InvalidKeyException) {
                throw RuntimeException("Failed to init Cipher", e)
            }

        }
        return false
    }

    override fun onAuthenticated() {
        ctx!!.FingerPrintResult(true, requestCode)
        dismiss()
    }

    override fun onError() {
        Toast.makeText(ctx, "Authentication Failed", Toast.LENGTH_LONG).show()
        ctx!!.FingerPrintResult(false, requestCode)
        dismiss()
    }

    companion object {

        private val KEY_NAME = "iVsciurrdN"
        internal var requestCode: Int = 0

        fun newInstance(tag: Int, req: Int): FingerprintDemoFragment {
            val frag = FingerprintDemoFragment()
            requestCode = req
            val argsBundle = Bundle()
            argsBundle.putInt("tag", tag)
            frag.arguments = argsBundle
            return frag
        }
    }
}