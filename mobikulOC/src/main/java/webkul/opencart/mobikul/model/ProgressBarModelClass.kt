package webkul.opencart.mobikul.model

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import webkul.opencart.mobikul.BR

class ProgressBarModelClass : BaseObservable(){

    @get:Bindable("loadProgressBarTemp")
    var loadProgressBarTemp = false
        set(loadProgressBar) {
            field = loadProgressBar
            notifyPropertyChanged(BR.loadProgressBarTemp)
        }

}