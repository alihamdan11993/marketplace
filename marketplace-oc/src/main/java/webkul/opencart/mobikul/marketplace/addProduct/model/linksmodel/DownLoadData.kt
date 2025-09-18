package webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class DownLoadData {
    @SerializedName("download_id")
    @Expose
    var downloadId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
}