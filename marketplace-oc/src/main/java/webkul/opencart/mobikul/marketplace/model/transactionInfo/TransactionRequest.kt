package webkul.opencart.mobikul.marketplace.model.transactionInfo

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import webkul.opencart.mobikul.BR

class TransactionRequest(var wk_token:String = "", var filter_id:String="", var filter_details:String="",
                         var filterDate:String="", var filter_amount:String="", var sort:String="", var order:String="", var page:Int=1, var limit:String="10") : BaseObservable(){

    var filter_date = this.filterDate
        @Bindable
        get() = field
        set(value) {
            field = value
            notifyPropertyChanged(BR.filter_date)
        }

    var isReqToShowDatePicket  = false
        @Bindable
        get() = field
        set(value) {
            field = value
            notifyPropertyChanged(BR.reqToShowDatePicket)
        }

    var date = ""
        @Bindable
        get() = field
        set(value) {
            field = value
            notifyPropertyChanged(BR.date)
        }
    var month = ""
        @Bindable
        get() = field
        set(value) {
            field = value
            notifyPropertyChanged(BR.month)
        }
    var year = ""
        @Bindable
        get() = field
        set(value) {
            field = value
            notifyPropertyChanged(BR.year)
        }

}
