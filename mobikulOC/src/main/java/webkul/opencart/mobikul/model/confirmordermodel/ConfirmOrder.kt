package webkul.opencart.mobikul.model.confirmordermodel


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

import webkul.opencart.mobikul.model.basemodel.BaseModel

class ConfirmOrder : BaseModel() {

    @SerializedName("success")
    @Expose
    var success: Success? = null
}