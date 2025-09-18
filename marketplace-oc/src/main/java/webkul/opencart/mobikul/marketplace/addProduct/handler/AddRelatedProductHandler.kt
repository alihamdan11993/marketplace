package webkul.opencart.mobikul.marketplace.addProduct.handler

import android.content.Context
import android.content.Intent
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.addProduct.activity.AddRelatedProduct

class AddRelatedProductHandler(val context: Context) {

    fun onClickContinue() {
        var intent = Intent().apply {
            putExtra("RelatedProduct", (context as AddRelatedProduct).listLocalFilter)
        }
        (context as BaseActivity).setResult(101, intent)
        (context as BaseActivity).finish()
    }

}