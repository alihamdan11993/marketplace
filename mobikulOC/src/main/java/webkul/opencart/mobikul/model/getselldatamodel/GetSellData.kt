package webkul.opencart.mobikul.model.getselldatamodel



import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

import webkul.opencart.mobikul.model.basemodel.BaseModel

class GetSellData : BaseModel() {

    @SerializedName("data")
    @Expose
    var data: Data? = null

}
