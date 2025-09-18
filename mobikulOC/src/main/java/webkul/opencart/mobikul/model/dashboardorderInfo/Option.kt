package webkul.opencart.mobikul.model.dashboardorderInfo


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Option {

    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("value")
    @Expose
    var value: String? = null

}
