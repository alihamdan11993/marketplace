package webkul.opencart.mobikul.model.productcategory

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName


class Category {

    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("path")
    @Expose
    var path: String? = null

    /**
     * No args constructor for use in serialization
     *
     */
    constructor() {}

    /**
     *
     * @param name
     * @param path
     */
    constructor(name: String, path: String) : super() {
        this.name = name
        this.path = path
    }


}
