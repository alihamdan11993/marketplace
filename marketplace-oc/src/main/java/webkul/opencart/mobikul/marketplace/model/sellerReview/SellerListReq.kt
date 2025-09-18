package webkul.opencart.mobikul.marketplace.model.sellerReview

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import webkul.opencart.mobikul.marketplace.BR

class SellerListReq(var page: Int = 1, var limit: String = "10", var sort: String = "", var order: String = "",
                    filter_customer: String = "", var filter_status: String = "0", filter_createdate: String = "") : BaseObservable(){

    var filter_customer = filter_customer
        @Bindable
        get() = field
        set(value) {
            field = value
            notifyPropertyChanged(BR.filter_customer)
        }

    var filter_createdate = filter_createdate
        @Bindable
        get() = field
        set(value) {
            field = value
            notifyPropertyChanged(BR.filter_createdate)
        }


}