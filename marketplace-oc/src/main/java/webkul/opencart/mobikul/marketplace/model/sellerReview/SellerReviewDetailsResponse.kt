package webkul.opencart.mobikul.marketplace.model.sellerReview

import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel

class SellerReviewDetailsResponse : BaseModel() {

    @SerializedName("customer_id")
    var customer_id : String = ""

    @SerializedName("customer_name")
    var customer_name : String = ""

    @SerializedName("text")
    var text : String = ""

    @SerializedName("status")
    var status : String = ""

    @SerializedName("fields")
    var listField = ArrayList<ReviewField>()
}