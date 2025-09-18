package webkul.opencart.mobikul.model.productsearch


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Sort {

    @SerializedName("text")
    @Expose
    var text: String? = null
    @SerializedName("value")
    @Expose
    var value: String? = null
    @SerializedName("order")
    @Expose
    var order: String? = null

    /**
     *
     * @param text
     * @param order
     * @param value
     */
    constructor(text: String, value: String, order: String) : super() {
        this.text = text
        this.value = value
        this.order = order
    }


}
