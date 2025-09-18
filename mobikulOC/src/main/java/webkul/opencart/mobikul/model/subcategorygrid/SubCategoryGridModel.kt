package webkul.opencart.mobikul.model.subcategorygrid

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class SubCategoryGridModel(@field:SerializedName("name")
                           @field:Expose
                           var name: String?, children: List<webkul.opencart.mobikul.model.gethomepage.Child>, @field:SerializedName("column")
                           @field:Expose
                           var column: String?, @field:SerializedName("path")
                           @field:Expose
                           var path: String?, @field:SerializedName("image")
                           @field:Expose
                           var image: String?, @field:SerializedName("thumb")
                           @field:Expose
                           var thumb: String?, @field:SerializedName("icon")
                           @field:Expose
                           var icon: String?) {
    @SerializedName("children")
    @Expose
    var children: List<webkul.opencart.mobikul.model.gethomepage.Child>? = null

    init {
        this.children = children
    }

}