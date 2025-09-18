package webkul.opencart.mobikul.marketplace.model.sellerReview

import com.google.gson.annotations.SerializedName

class ReviewField() {
    @SerializedName("field_id")
    var field_id: String = ""

    @SerializedName("field_name")
    var field_name: String = ""

    @SerializedName("field_status")
    var field_status: String = ""

    @SerializedName("field_value")
    var field_value: String? = null

}