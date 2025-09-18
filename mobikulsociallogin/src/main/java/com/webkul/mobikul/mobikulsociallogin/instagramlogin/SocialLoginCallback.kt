package com.webkul.mobikul.mobikulsociallogin.instagramlogin

import org.json.JSONObject

/**
 * Created by aastha.gupta on 13/11/17.
 * An interface to send result back to your application.
 */

interface SocialLoginCallback {

    fun onResult(user: JSONObject)

    fun onCancel()

    fun onError()
}

