package webkul.opencart.mobikul.downLoadInfo

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

import webkul.opencart.mobikul.model.basemodel.BaseModel

class DownLoadInfoFile : BaseModel() {

    @SerializedName("downloadData")
    @Expose
    var downloadData: ArrayList<DownloadData>? = null

    @SerializedName("downloadsTotal")
    @Expose
    var downloadsTotal: String? = null

}
