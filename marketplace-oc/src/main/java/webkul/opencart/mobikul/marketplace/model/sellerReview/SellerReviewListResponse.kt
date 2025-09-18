package webkul.opencart.mobikul.marketplace.model.sellerReview

import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.SortListData
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.model.sellerprofilemodel.SellerReviewList

class SellerReviewListResponse : BaseModel() {

    @SerializedName("reviews")
    var reviewList = ArrayList<SellerReviewList>()

    @SerializedName("sorts")
    var sortsList = ArrayList<SortListData>()

    @SerializedName("review_edit_delete_status")
    var review_edit_delete_status : String = ""

    @SerializedName("total")
    var total : Int = 0


}