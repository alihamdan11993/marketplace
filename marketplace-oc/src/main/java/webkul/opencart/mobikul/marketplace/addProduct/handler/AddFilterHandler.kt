package webkul.opencart.mobikul.marketplace.addProduct.handler

import android.content.Context
import android.content.Intent
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.addProduct.activity.AddFilter
import webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.FilterData
import java.util.ArrayList

class AddFilterHandler(val context: Context, var listPrevFilter: ArrayList<FilterData>) {

    fun onClickContinue() {
        var intent = Intent().apply {
            putExtra("Filter", (context as AddFilter).listLocalFilter)
        }
        (context as BaseActivity).setResult(101, intent)
        (context as BaseActivity).finish()
    }

}