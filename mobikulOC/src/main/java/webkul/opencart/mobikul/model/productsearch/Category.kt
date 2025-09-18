package webkul.opencart.mobikul.model.productsearch


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Category {

    @SerializedName("category_id")
    @Expose
    var categoryId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("children")
    @Expose
    var children: List<Child>? = null

    /**
     * No args constructor for use in serialization
     *
     */
    constructor() {}

    /**
     *
     * @param name
     * @param categoryId
     * @param children
     */
    constructor(categoryId: String, name: String, children: List<Child>) : super() {
        this.categoryId = categoryId
        this.name = name
        this.children = children
    }

}
