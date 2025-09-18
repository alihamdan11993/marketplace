package webkul.opencart.mobikul.contactus.model

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import webkul.opencart.mobikul.BR

class ContactUsForm : BaseObservable() {

    @get:Bindable("name")
    var name : String ?= null
        set(value) {
            field = value
            notifyPropertyChanged(BR.name)
        }

    @get:Bindable("email")
    var email : String ?= null
        set(value) {
            field = value
            notifyPropertyChanged(BR.email)
        }

    @get:Bindable("enquiry")
    var enquiry : String ?= null
        set(value) {
            field = value
            notifyPropertyChanged(BR.enquiry)
        }
}