package webkul.opencart.mobikul.contactus.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel

class GetStoreLocationResponse(
) : BaseModel() {
    @SerializedName("address")
    @Expose
    var address: String = ""
        get() = field
        set(value) {
            field = value
        }
    @SerializedName("comment")
    @Expose
    var comment: String = ""
        get() = field
        set(value) {
            field = value
        }
    @SerializedName("fax")
    @Expose
    var fax: String = ""
        get() = field
        set(value) {
            field = value
        }
    @SerializedName("geolocation")
    @Expose
    var geolocation: String = ""
        get() = field
        set(value) {
            field = value
        }
    @SerializedName("image")
    @Expose
    var image: String = ""
        get() = field
    @SerializedName("image_height")
    @Expose
    var image_height: String = ""
        get() = field
    @SerializedName("image_width")
    @Expose
    var image_width: String = ""
        get() = field
    @SerializedName("open")
    @Expose
    var `open`: String = ""
        get() = field
    @SerializedName("store")
    @Expose
    var store: String = ""
        get() = field
    @SerializedName("telephone")
    @Expose
    var telephone: String = ""
        get() = field

}