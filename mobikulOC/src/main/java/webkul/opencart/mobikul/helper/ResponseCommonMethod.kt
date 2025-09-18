package webkul.opencart.mobikul.helper

import android.app.Activity
import android.view.View
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.cancel
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.activity.DashBoard
import webkul.opencart.mobikul.model.basemodel.BaseModel
import java.io.IOException
import java.lang.Exception
import java.net.SocketTimeoutException

object ResponseCommonMethod{

    fun onFailure(coroutineScope: CoroutineScope, throwable: Deferred<Any>? = null, activity: BaseActivity, exception: Exception? = null) {
        activity.hideKeyword(activity)
        coroutineScope?.let {
            coroutineScope.coroutineContext.cancel()
        }
        /*throwable?.getCompletionExceptionOrNull()?.let {
            println(" ====>  "+it.message)
        }*/
        if (throwable == null && exception == null) {
            (activity as Activity).showSnackBar(activity.getString(R.string.something_went_wrog), Snackbar.LENGTH_LONG)
            return
        }
        if ((if (throwable != null)throwable else exception) is SocketTimeoutException) {
            (activity).showSnackBar(activity.getString(R.string.something_went_wrog), Snackbar.LENGTH_LONG)
        } else if (throwable is IOException) {
            if (!activity.isCheckOnline()) {
                (activity).showSnackBar(activity.getString(R.string.intenet_unavailable), Snackbar.LENGTH_INDEFINITE) {
                    setAction(context.getString(R.string.retry), object : View.OnClickListener {
                        override fun onClick(v: View?) {
                            val intent = activity.intent
                            activity.finish()
                            context.startActivity(intent)
                        }
                    }).setActionTextColor(ContextCompat.getColor(context, android.R.color.white))
                }
            } else {
                (activity as Activity).showSnackBar(activity.getString(R.string.something_went_wrog), Snackbar.LENGTH_LONG)
            }
        } else {
            (activity as Activity).showSnackBar(activity.getString(R.string.something_went_wrog), Snackbar.LENGTH_LONG)
        }
    }

    fun onSuccess() {
    }

    fun onSuccessError(baseModel: BaseModel?, activity: Activity) {
        var errorMsg = activity.getString(R.string.something_went_wrog)
        baseModel?.let {
            if (!it.message.trim().equals(""))
                errorMsg = it.message
        }
        (activity as Activity).showSnackBar(errorMsg, Snackbar.LENGTH_LONG)

    }


    fun showErrorMsg(activity: BaseActivity, msg: String?) {
        var errorMsg = activity.getString(R.string.something_went_wrog)
        (activity as Activity).showSnackBar(if (msg == null) errorMsg else msg, Snackbar.LENGTH_LONG)
    }


    fun onSuccessFault(activity: Activity) {
        var errorMsg = activity.getString(R.string.something_went_wrog_fault)
        (activity as Activity).showSnackBar(errorMsg, Snackbar.LENGTH_LONG)
    }

}