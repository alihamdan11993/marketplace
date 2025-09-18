package webkul.opencart.mobikul.utils

import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.util.Log
import java.util.regex.Matcher
import java.util.regex.Pattern

import webkul.opencart.mobikul.handlers.MainActivityHandler


object Validation {

    var valid = 0
    @JvmStatic
    fun checkDescription(desc: String?): Boolean {
        return desc != null && desc.length > 2
    }

    @JvmStatic
    fun validate(data: Any?): Boolean {
        return data != null
    }


    @JvmStatic
    fun isAppIsInBackground(context: Context): Boolean {
        var isInBackground = true
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.KITKAT_WATCH) {
            val runningProcesses = am.runningAppProcesses
            for (processInfo in runningProcesses) {
                if (processInfo.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND) {
                    for (activeProcess in processInfo.pkgList) {
                        if (activeProcess == context.packageName) {
                            isInBackground = false
                        }
                    }
                }
            }
        } else {
            val taskInfo = am.getRunningTasks(1)
            val componentInfo = taskInfo[0].topActivity
            if (componentInfo?.packageName == context.packageName) {
                isInBackground = false
            }
        }
        return isInBackground
    }


    @JvmStatic
    fun isEmoji(message: String): Boolean {
        return message.matches(("(?:[\uD83C\uDF00-\uD83D\uDDFF]|[\uD83E\uDD00-\uD83E\uDDFF]|" +
                "[\uD83D\uDE00-\uD83D\uDE4F]|[\uD83D\uDE80-\uD83D\uDEFF]|" +
                "[\u2600-\u26FF]\uFE0F?|[\u2700-\u27BF]\uFE0F?|\u24C2\uFE0F?|" +
                "[\uD83C\uDDE6-\uD83C\uDDFF]{1,2}|" +
                "[\uD83C\uDD70\uD83C\uDD71\uD83C\uDD7E\uD83C\uDD7F\uD83C\uDD8E\uD83C\uDD91-\uD83C\uDD9A]\uFE0F?|" +
                "[\u0023\u002A\u0030-\u0039]\uFE0F?\u20E3|[\u2194-\u2199\u21A9-\u21AA]\uFE0F?|[\u2B05-\u2B07\u2B1B\u2B1C\u2B50\u2B55]\uFE0F?|" +
                "[\u2934\u2935]\uFE0F?|[\u3030\u303D]\uFE0F?|[\u3297\u3299]\uFE0F?|" +
                "[\uD83C\uDE01\uD83C\uDE02\uD83C\uDE1A\uD83C\uDE2F\uD83C\uDE32-\uD83C\uDE3A\uD83C\uDE50\uD83C\uDE51]\uFE0F?|" +
                "[\u203C\u2049]\uFE0F?|[\u25AA\u25AB\u25B6\u25C0\u25FB-\u25FE]\uFE0F?|" +
                "[\u00A9\u00AE]\uFE0F?|[\u2122\u2139]\uFE0F?|\uD83C\uDC04\uFE0F?|\uD83C\uDCCF\uFE0F?|" +
                "[\u231A\u231B\u2328\u23CF\u23E9-\u23F3\u23F8-\u23FA]\uFE0F?)+").toRegex())
    }

    @JvmStatic
    fun checkCode(code: String?, data: String?): Boolean {
        return code == data
    }

    @JvmStatic
    fun checkForLength(string: String?): Boolean {
        return string?.length!! > 2
    }

    @JvmStatic
    fun checkForNull(data: String?): Boolean {
        return data != null
    }

    @JvmStatic
    fun checkSpecialPrice(check: String?): Boolean {
        return if (check == null) {
            false
        } else {
            if (check.contains(".")) if (java.lang.Float.parseFloat(check) > 0) true else false else if (Integer.parseInt(check) > 0) true else false
        }
    }

    @JvmStatic
    fun checkPrevNext(list: List<*>?): Boolean {
        return if (list != null) {
            if (list.size != 0) {
                true
            } else {
                false
            }
        } else {
            false
        }
    }

    @JvmStatic
    fun checkSpecial(check: String?): Boolean {
        return if (check != null) {
            check != "false"
        } else {
            check != null
        }
    }

    @JvmStatic
    fun checkSpecialAtHome(special: String?, formated: String?, price: String?): String? {
        return if (special == null && formated == null) {
            price
        } else {
            if (special!!.contains(".")) if (java.lang.Float.parseFloat(special) > 0) formated else price else if (Integer.parseInt(special) > 0) formated else price
        }
    }


    @JvmStatic
    fun checkInt(check: Int?): Boolean {
        return check != 0
    }

    @JvmStatic
    fun isEmailValid(email: String): Boolean {
        var isValid = false
        val expression = "^[\\w\\.-]+@([\\w\\-]+\\.)+[A-Z]{2,4}$"
        val pattern = Pattern.compile(expression, Pattern.CASE_INSENSITIVE)
        val matcher = pattern.matcher(email)
        if (matcher.matches()) {
            isValid = true
        }
        return isValid
    }
}
