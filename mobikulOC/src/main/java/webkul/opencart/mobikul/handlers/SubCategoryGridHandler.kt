package webkul.opencart.mobikul.handlers

import android.app.Activity
import android.content.Intent
import android.view.View

import webkul.opencart.mobikul.CategoryActivity
import webkul.opencart.mobikul.Subcategory
import webkul.opencart.mobikul.model.subcategoryModel.Category

class SubCategoryGridHandler(internal var activity: Activity) {

    fun onclickCategory(view: View, model: Category) {
        if (model.childStatus!!) {
            val intent = Intent(activity, Subcategory::class.java)
            intent.putExtra("id", model.path)
            intent.putExtra("CATEGORY_NAME", model.name)
            intent.putExtra("image", model.image)
            intent.putExtra("dominant", model.dominantColor)
            activity.startActivity(intent)
        } else {
            val intent = Intent(activity, CategoryActivity::class.java)
            intent.putExtra("ID", model.path)
            intent.putExtra("CATEGORY_NAME", model.name)
            activity.startActivity(intent)
        }

    }
}
