package webkul.opencart.mobikul.helper

import android.app.Activity

import retrofit2.Response


object ResponseHelper {

    fun isValidResponse(activity: Activity?, responseObj: Response<*>?, showError: Boolean): Boolean {
        if (activity == null || activity.isFinishing)
            return false

        return if (responseObj == null || responseObj.body() == null || responseObj.body()!!.toString().isEmpty()) {
            false
        } else true
    }

}


