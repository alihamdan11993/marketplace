package webkul.opencart.mobikul.marketplace.addProduct.handler

import android.content.Context
import android.content.Intent
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.addProduct.activity.AddDownloads

class AddDownloadsHandler(val context: Context) {

    fun onClickContinue() {
        var intent = Intent().apply {
            putExtra("Downloads", (context as AddDownloads).listLocalFilter)
        }
        (context as BaseActivity).setResult(101, intent)
        (context as BaseActivity).finish()
    }

}