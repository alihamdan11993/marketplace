package webkul.opencart.mobikul.model.viewMoreFeaturedModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.model.gethomepage.Featured
import webkul.opencart.mobikul.model.productcategory.Sort

class ViewMoreFeatured : BaseModel() {
    @SerializedName("sorts")
    @Expose
    var sorts: List<Sort>? = null
    @SerializedName("featured")
    @Expose
    var featured: List<Featured>? = null
    @SerializedName("product_total")
    @Expose
    var productTotal: Int = 0
}
