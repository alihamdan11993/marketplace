package webkul.opencart.mobikul.model.productcategory

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName


class Filter {

    @SerializedName("filter_id")
    @Expose
    var filterId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null

}