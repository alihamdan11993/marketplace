package webkul.opencart.mobikul.model.productsearch


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Limit {

    @SerializedName("text")
    @Expose
    var text: Int? = null
    @SerializedName("value")
    @Expose
    var value: Int? = null
    @SerializedName("limit")
    @Expose
    var limit: Int? = null

    /**
     * No args constructor for use in serialization
     *
     */
    constructor() {}

    /**
     *
     * @param limit
     * @param text
     * @param value
     */
    constructor(text: Int?, value: Int?, limit: Int?) : super() {
        this.text = text
        this.value = value
        this.limit = limit
    }


}