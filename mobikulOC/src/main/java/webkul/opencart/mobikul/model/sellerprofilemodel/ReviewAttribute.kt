package webkul.opencart.mobikul.model.sellerprofilemodel

/**
 * Created by manish.choudhary on 26/9/17.
 */
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class ReviewAttribute : Serializable {

    @SerializedName("title")
    @Expose
    var title: String? = null

    @SerializedName("rating")
    @Expose
    var rating: String? = null

}
