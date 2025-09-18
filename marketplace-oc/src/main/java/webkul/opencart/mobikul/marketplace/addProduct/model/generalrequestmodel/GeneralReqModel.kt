package webkul.opencart.mobikul.marketplace.addProduct.model.generalrequestmodel

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import webkul.opencart.mobikul.marketplace.BR

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class GeneralReqModel : BaseObservable() {
    @get:Bindable("productName")
    var productName: String = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.productName)
        }
        get() = field

    @get:Bindable("description")
    var description: String = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.description)
        }
        get() = field

    @get:Bindable("metaTagKeyDescription")
    var metaTagKeyDescription: String = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.metaTagKeyDescription)
        }
        get() = field

    @get:Bindable("metaTagKeywords")
    var metaTagKeywords: String = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.metaTagKeywords)
        }
        get() = field


    @get:Bindable("metaTagTitle")
    var metaTagTitle: String = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.metaTagTitle)
        }
        get() = field


    @get:Bindable("productTag")
    var productTag: String = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.productTag)
        }
        get() = field

    var languageId: String? = ""
}