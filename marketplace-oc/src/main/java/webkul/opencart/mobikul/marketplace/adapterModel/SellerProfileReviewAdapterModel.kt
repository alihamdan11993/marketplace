package webkul.opencart.mobikul.marketplace.adapterModel

import webkul.opencart.mobikul.model.sellerprofilemodel.ReviewAttribute

class SellerProfileReviewAdapterModel(var name: String?, var summary: String?, var reviewText: String?, var dataAdded: String?, var list: List<ReviewAttribute>?) {

    val reviewData: String
        get() = "By $name, $dataAdded"

}
