package webkul.opencart.mobikul.model.manufactureInfomodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Limit {

    @SerializedName("text")
    @Expose
    var text: Int? = null
    @SerializedName("value")
    @Expose
    var value: Int? = null

    /**
     * No args constructor for use in serialization
     *
     */
    constructor() {}

    /**
     *
     * @param text
     * @param value
     */
    constructor(text: Int?, value: Int?) : super() {
        this.text = text
        this.value = value
    }

}
