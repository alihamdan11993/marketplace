package webkul.opencart.mobikul.model.getproduct

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class ReviewData{

    @SerializedName("text_no_reviews")
    @Expose
    var textNoReviews: String? = null
    @SerializedName("reviews")
    @Expose
    var reviews: List<Review>? = null

}


