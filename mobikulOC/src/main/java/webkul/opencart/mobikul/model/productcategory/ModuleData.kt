package webkul.opencart.mobikul.model.productcategory

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class ModuleData {
    @SerializedName("path")
    @Expose
    var path: String? = null
    @SerializedName("filter_category")
    @Expose
    var filterCategory: List<String>? = null
    @SerializedName("filter_groups")
    @Expose
    var filterGroups: List<FilterGroup>? = null
}