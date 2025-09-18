package com.webkul.mobikul.mobikulsociallogin.instagramlogin

import android.content.Context

/**
 * Created by aastha.gupta on 30/6/17.
 * A Class to access Instagram Session.
 */

internal class InstagramSession(private val mContext: Context) {

    /**
     * Get user name
     *
     * @return User name
     */
    val username: String?
        get() {
            val sharedPref = mContext.getSharedPreferences(SHARED, Context.MODE_PRIVATE)
            return sharedPref.getString(API_USERNAME, null)
        }

    /**
     * @return api Id
     */
    val id: String?
        get() {
            val sharedPref = mContext.getSharedPreferences(SHARED, Context.MODE_PRIVATE)
            return sharedPref.getString(API_ID, null)
        }

    /**
     * @return api name
     */
    val name: String?
        get() {
            val sharedPref = mContext.getSharedPreferences(SHARED, Context.MODE_PRIVATE)
            return sharedPref.getString(API_NAME, null)
        }

    /**
     * Get access token
     *
     * @return Access token
     */
    val accessToken: String?
        get() {
            val sharedPref = mContext.getSharedPreferences(SHARED, Context.MODE_PRIVATE)
            return sharedPref.getString(API_ACCESS_TOKEN, null)
        }

    fun storeAccessToken(accessToken: String, id: String, username: String, name: String) {
        val sharedPref = mContext.getSharedPreferences(SHARED, Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putString(API_ID, id)
        editor.putString(API_NAME, name)
        editor.putString(API_ACCESS_TOKEN, accessToken)
        editor.putString(API_USERNAME, username)
        editor.apply()
    }

    fun storeAccessToken(accessToken: String) {
        val sharedPref = mContext.getSharedPreferences(SHARED, Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putString(API_ACCESS_TOKEN, accessToken)
        editor.apply()
    }

    /**
     * Reset access token and user name
     */
    fun resetAccessToken() {
        val sharedPref = mContext.getSharedPreferences(SHARED, Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putString(API_ID, null)
        editor.putString(API_NAME, null)
        editor.putString(API_ACCESS_TOKEN, null)
        editor.putString(API_USERNAME, null)
        editor.apply()
    }

    companion object {
        private val SHARED = "Instagram_Preferences"
        private val API_USERNAME = "username"
        private val API_ID = "id"
        private val API_NAME = "name"
        private val API_ACCESS_TOKEN = "access_token"
    }
}
