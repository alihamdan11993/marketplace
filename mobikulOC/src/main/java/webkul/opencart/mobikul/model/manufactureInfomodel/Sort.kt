package webkul.opencart.mobikul.model.manufactureInfomodel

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
     * No args constructor for use in serialization
     *
     */
    constructor() {}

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

