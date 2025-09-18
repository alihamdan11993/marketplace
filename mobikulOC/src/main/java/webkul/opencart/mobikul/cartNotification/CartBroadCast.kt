package webkul.opencart.mobikul.cartNotification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.ContextCompat
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.utils.AppSharedPreference
import androidx.core.content.ContextCompat.startForegroundService


/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */

class CartBroadCast : BroadcastReceiver() {
    override fun onReceive(context: Context?, p1: Intent?) {
        if (AppSharedPreference.isLogin(context!!)) {
            context.startService(Intent(context, CartService::class.java))
        }
    }
}
