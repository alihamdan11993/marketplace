package webkul.opencart.mobikul.model.fileupload

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class FileUpload {

    @SerializedName("error")
    @Expose
    var error: Int? = null

    @SerializedName("code")
    @Expose
    var code: String? = null
    @SerializedName("success")
    @Expose
    var success: String? = null
    @SerializedName("message")
    @Expose
    var message: String? = null
}
