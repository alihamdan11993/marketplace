package webkul.opencart.mobikul.handlers

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import android.view.View
import webkul.opencart.mobikul.BaseActivity

import webkul.opencart.mobikul.adapterModel.RightNavAdapterModel
import webkul.opencart.mobikul.CategoryActivity
import webkul.opencart.mobikul.Subcategory
import webkul.opencart.mobikul.activity.SearchDialogActivity
import webkul.opencart.mobikul.databinding.LeftNavLayoutBinding
import webkul.opencart.mobikul.helper.launchActivity

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */

class LeftNavHandlers {
    private var mContext: Context? = null
    private var mLeftNavLayoutBinding: LeftNavLayoutBinding? = null

    constructor(mcontext: Context) {
        this.mContext = mcontext
    }

    constructor(context: Context, leftNavLayoutBinding: LeftNavLayoutBinding) {
        this.mContext = context
        this.mLeftNavLayoutBinding = leftNavLayoutBinding
    }

    fun onClickCategory(view: View, dataholder: RightNavAdapterModel) {
        if (dataholder.childStatus!!) {
            (mContext as AppCompatActivity).launchActivity(Subcategory::class.java, {
                putExtra("id", dataholder.path)
                putExtra("CATEGORY_NAME", dataholder.categoryName)
                putExtra("image", dataholder.imageUrl)
                putExtra("dominant", dataholder.dominantColor)
            })
        } else {
            (mContext as AppCompatActivity).launchActivity(CategoryActivity::class.java, {
                putExtra("ID", dataholder.path)
                putExtra("CATEGORY_NAME", dataholder.categoryName)
            })
        }
    }
}
