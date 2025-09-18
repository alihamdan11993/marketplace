package webkul.opencart.mobikul.model.becomeSellerApiModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel

class BecomeSellerModel : BaseModel() {
    @SerializedName("partner")
    @Expose
    var partner: Int? = 0

    @SerializedName("partner_approve_required")
    @Expose
    var partner_approve_required: Boolean? = null
}
