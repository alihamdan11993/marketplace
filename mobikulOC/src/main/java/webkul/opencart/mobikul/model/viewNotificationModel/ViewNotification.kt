package webkul.opencart.mobikul.model.viewNotificationModel


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

import webkul.opencart.mobikul.model.basemodel.BaseModel

class ViewNotification : BaseModel() {

    @SerializedName("notifications")
    @Expose
    var notifications: List<Notification>? = null

}
