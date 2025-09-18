package com.webkul.mobikul.mobikulsociallogin.linkedin

import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.BASE_PROFILE_URL
import com.webkul.mobikul.mobikulsociallogin.linkedin.LinkedinOAuthLoginConstant.Companion.LINKEDIN_BASE_URL
import okhttp3.*
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.jackson.JacksonConverterFactory
import java.net.CookieManager
import java.net.CookiePolicy
import java.util.concurrent.TimeUnit

class LinkedInApiClient {

    companion object {

        private const val CONNECT_TIMEOUT_MULTIPLIER = 1
        private const val DEFAULT_CONNECT_TIMEOUT_IN_SEC = 60
        private const val DEFAULT_WRITE_TIMEOUT_IN_SEC = 60
        private const val DEFAULT_READ_TIMEOUT_IN_SEC = 60

        private const val NO_OF_LOG_CHAR = 1000

        private var sLinkedInAccessTokenRetrofitClient: Retrofit? = null
        private var sLinkedinUserDataRetrofitClient: Retrofit? = null

        /* Retrofit Client for LinkedIn Social Login */

        fun getClientForLinkedinAccessToken(): Retrofit {
            if (sLinkedInAccessTokenRetrofitClient == null) {

                val cookieManager = CookieManager()
                cookieManager.setCookiePolicy(CookiePolicy.ACCEPT_ALL)

                val oktHttpClient = OkHttpClient.Builder()
                        .connectTimeout(DEFAULT_CONNECT_TIMEOUT_IN_SEC.toLong(), TimeUnit.SECONDS)
                        .writeTimeout(DEFAULT_WRITE_TIMEOUT_IN_SEC.toLong(), TimeUnit.SECONDS)
                        .readTimeout(DEFAULT_READ_TIMEOUT_IN_SEC.toLong(), TimeUnit.SECONDS)
//                        .cookieJar(JavaNetCookieJar(cookieManager))

                sLinkedInAccessTokenRetrofitClient = Retrofit.Builder()
                        .baseUrl(LINKEDIN_BASE_URL)
                        .addConverterFactory(JacksonConverterFactory.create())
                        .client(oktHttpClient.build())
                        .build()
            }
            return sLinkedInAccessTokenRetrofitClient!!
        }

        fun getClientForLinkedinUserData(): Retrofit {
            if (sLinkedinUserDataRetrofitClient == null) {

                val cookieManager = CookieManager()
                cookieManager.setCookiePolicy(CookiePolicy.ACCEPT_ALL)

                val oktHttpClient = OkHttpClient.Builder()
                        .connectTimeout(DEFAULT_CONNECT_TIMEOUT_IN_SEC.toLong(), TimeUnit.SECONDS)
                        .writeTimeout(DEFAULT_WRITE_TIMEOUT_IN_SEC.toLong(), TimeUnit.SECONDS)
                        .readTimeout(DEFAULT_READ_TIMEOUT_IN_SEC.toLong(), TimeUnit.SECONDS)
//                        .cookieJar(JavaNetCookieJar(cookieManager))

                val logging = HttpLoggingInterceptor()
                logging.level = HttpLoggingInterceptor.Level.BODY
                oktHttpClient.addInterceptor(logging)

                sLinkedinUserDataRetrofitClient = Retrofit.Builder()
                        .baseUrl(BASE_PROFILE_URL)
                        .addConverterFactory(GsonConverterFactory.create())
                        .client(oktHttpClient.build())
                        .build()
            }
            return sLinkedinUserDataRetrofitClient!!
        }
    }
}
