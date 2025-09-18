package webkul.opencart.mobikul.networkManager

import android.app.Activity
import android.content.Context
import android.util.Log
import android.view.View
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.helper.showSnackBar
import java.io.IOException

object NetworkErrorHandler {

    fun showErrorDialog(context: Context, err: Throwable? = null, statusCode: Int = 404) {
        Log.d("api_err", "=======>" + err)
        if (context is Activity) {
            var msg = context.getString(R.string.something_went_wrog)
//            if (err is IOException) {
//                msg = context.getString(R.string.intenet_unavailable)
//            }
            context.showSnackBar(msg, Snackbar.LENGTH_INDEFINITE) {
                setAction(context.getString(R.string.retry), object : View.OnClickListener {
                    override fun onClick(v: View?) {
                        val intent = context.intent
                        context.finish()
                        context.startActivity(intent)
                    }
                }).setActionTextColor(ContextCompat.getColor(context, R.color.white))
            }
        }
    }
}