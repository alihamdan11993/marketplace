package webkul.opencart.mobikul.marketplace.model.sellerReview

import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel

class SellerReviewField : BaseModel() {

    @SerializedName("fields")
    var listField = ArrayList<ReviewField>()
}