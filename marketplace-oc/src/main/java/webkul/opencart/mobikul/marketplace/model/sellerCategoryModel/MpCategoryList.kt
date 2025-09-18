package webkul.opencart.mobikul.marketplace.model.sellerCategoryModel

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
import webkul.opencart.mobikul.marketplace.model.sellerProductModel.Category
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel

class MpCategoryList:BaseModel() {
    @SerializedName("categories")
    @Expose
    var categories: ArrayList<Category>? = null

}
