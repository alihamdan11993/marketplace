package webkul.opencart.mobikul.marketplace.addProduct.model.discountrequestmodel

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import webkul.opencart.mobikul.BR

/**
 * Webkul Software. *
 *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class DiscountReqModel : BaseObservable() {
    var customerGroupId: String = ""

    @get:Bindable("customerGroup")
    var customerGroup: String = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.customerGroup)
        }
        get() = field

    @get:Bindable("quantity")
    var quantity: String = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.quantity)
        }
        get() = field


    @get:Bindable("priority")
    var priority: String = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.priority)
        }
        get() = field

    @get:Bindable("price")
    var price: String = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.price)
        }
        get() = field

    @get:Bindable("dateStarted")
    var dateStarted: String = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.dateStarted)
        }
        get() = field

    @get:Bindable("dateEnd")
    var dateEnd: String = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.dateEnd)
        }
        get() = field
}
