package webkul.opencart.mobikul.model.getproduct

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Review  {

    @SerializedName("author")
    @Expose
    var author: String? = null
    @SerializedName("text")
    @Expose
    var text: String? = null
    @SerializedName("rating")
    @Expose
    var rating: Int? = null
    @SerializedName("date_added")
    @Expose
    var dateAdded: String? = null
}
