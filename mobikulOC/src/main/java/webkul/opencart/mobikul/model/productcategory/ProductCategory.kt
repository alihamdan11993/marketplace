package webkul.opencart.mobikul.model.productcategory



import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

import webkul.opencart.mobikul.model.basemodel.BaseModel

class ProductCategory : BaseModel {

    @SerializedName("categoryData")
    @Expose
    var categoryData: CategoryData? = null
    @SerializedName("moduleData")
    @Expose
    var moduleData: ModuleData? = null

    /**
     * @param categoryData
     * @param moduleData
     */

    constructor(categoryData: CategoryData, moduleData: ModuleData) : super() {
        this.categoryData = categoryData
        this.moduleData = moduleData
    }

}