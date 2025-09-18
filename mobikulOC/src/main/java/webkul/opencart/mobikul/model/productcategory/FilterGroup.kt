package webkul.opencart.mobikul.model.productcategory

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class FilterGroup {

    @SerializedName("filter_group_id")
    @Expose
    var filterGroupId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("filter")
    @Expose
    var filter: List<Filter>? = null

}