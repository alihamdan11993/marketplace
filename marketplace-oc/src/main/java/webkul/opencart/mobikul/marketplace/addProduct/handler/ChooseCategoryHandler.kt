package webkul.opencart.mobikul.marketplace.addProduct.handler

import android.content.Context
import webkul.opencart.mobikul.marketplace.addProduct.activity.Links
import webkul.opencart.mobikul.marketplace.addProduct.adapter.CategoryAdapter
import webkul.opencart.mobikul.marketplace.addProduct.model.recurivecategorymodel.RecurisveCategory

class ChooseCategoryHandler(val mContext: Context, val param: CategoryAdapter.GetCategoryId) {

    fun onClickCheckBox(data: RecurisveCategory) {
        mContext as Links
        if (mContext.getCategorySet()?.contains(data.categoryId)!!) {
            mContext.getCategorySet()?.remove(data.categoryId)
        } else {
            mContext.getCategorySet()?.add(data.categoryId!!)
        }
//        if (mContext.supportFragmentManager.backStackEntryCount == 1) {
//            mContext.showHome()
//        } else {
//            mContext.supportFragmentManager.popBackStack()
//        }
    }

    fun onClickCategory(data: RecurisveCategory) {
        param.getId(data.categoryId!!)
    }
}
