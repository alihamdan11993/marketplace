package webkul.opencart.mobikul.downLoadInfo

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class DownloadData {

    @SerializedName("order_id")
    @Expose
    var orderId: String? = null
    @SerializedName("date_added")
    @Expose
    var dateAdded: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("size")
    @Expose
    var size: String? = null
    @SerializedName("download_id")
    @Expose
    var downloadId: String? = null
    @SerializedName("file")
    @Expose
    var file: String? = null
    @SerializedName("extension")
    @Expose
    var extension: String? = null
    @SerializedName("url")
    @Expose
    var url: String? = null

}
