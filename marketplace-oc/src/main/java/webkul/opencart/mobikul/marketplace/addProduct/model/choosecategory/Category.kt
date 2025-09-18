package webkul.opencart.mobikul.marketplace.addProduct.model.choosecategory

/**
Webkul Software. *
@Mobikul
@OpenCartMobikul
@author Webkul
@copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
@license https://store.webkul.com/license.html
 */

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Category {

    @SerializedName("categories")
    @Expose
    var categories: List<Category_>? = null
}