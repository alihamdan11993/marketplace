package webkul.opencart.mobikul.model.getproduct

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Image  {

    @SerializedName("popup")
    @Expose
    var popup: String? = null
    @SerializedName("thumb")
    @Expose
    var thumb: String? = null

    @SerializedName("dominant_color")
    @Expose
    var dominantColor: String? = null

}