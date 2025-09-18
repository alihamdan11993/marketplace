package webkul.opencart.mobikul.helper

import android.animation.ObjectAnimator
import android.app.Activity
import android.content.Context
import android.content.res.Resources
import android.net.ConnectivityManager
import android.os.Build
import android.text.Html
import android.text.Spanned
import android.view.View
import java.security.NoSuchAlgorithmException
import java.util.LinkedHashSet
import webkul.opencart.mobikul.CategoryActivity
import webkul.opencart.mobikul.utils.AppSharedPreference


object Utils {

    val deviceScreenWidth: Int
        get() = Resources.getSystem().displayMetrics.widthPixels

    val deviceScrenHeight: Int
        get() = Resources.getSystem().displayMetrics.heightPixels

    val screenWidth: String
        get() = deviceScreenWidth.toString()


    fun fromHtml(source: String): Spanned {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Html.fromHtml(source, Html.FROM_HTML_MODE_LEGACY)
        } else {
            Html.fromHtml(source)
        }
    }

    fun isOnline(activity: Activity): Boolean {
        val conMgr = activity.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        return if (netInfo == null || !netInfo.isConnected || !netInfo.isAvailable) false else true
    }

    fun setRecentSearchData(search: String, categoryActivity: CategoryActivity) {
        if (AppSharedPreference.getRecentSearchData(categoryActivity) != null) {
            val recentSearchSet = AppSharedPreference.getRecentSearchData(categoryActivity)
            (recentSearchSet as HashSet)!!.add(search)
            AppSharedPreference.putRecentSearchData(categoryActivity, recentSearchSet)
        } else {
            val recentSearchSet = LinkedHashSet<String>()
            recentSearchSet.add(search)
            AppSharedPreference.putRecentSearchData(categoryActivity, recentSearchSet)
        }
    }

    fun md5(s: String): String {
        val MD5 = "MD5"
        try {
            val digest = java.security.MessageDigest
                    .getInstance(MD5)
            digest.update(s.toByteArray())
            val messageDigest = digest.digest()
            val hexString = StringBuilder()
            for (aMessageDigest in messageDigest) {
                var h = Integer.toHexString(0xFF and aMessageDigest.toInt())
                while (h.length < 2)
                    h = "0$h"
                hexString.append(h)
            }
            return hexString.toString()

        } catch (e: NoSuchAlgorithmException) {
            e.printStackTrace()
        }

        return ""
    }

    fun objectAnimator(view: View) {
        val animator = ObjectAnimator.ofFloat(view, View.TRANSLATION_X, 0f, 25f, -25f, 25f, -25f, 15f, -15f, 6f, -6f, 0f)
        animator.setDuration(1400)
        animator.start()

    }
}
