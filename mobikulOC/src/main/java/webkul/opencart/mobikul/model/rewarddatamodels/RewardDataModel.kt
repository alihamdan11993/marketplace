package webkul.opencart.mobikul.model.rewarddatamodels

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class RewardDataModel {
    @SerializedName("order_id")
    @Expose
    var order_id: String? = null

    @SerializedName("points")
    @Expose
    var points: String? = null

    @SerializedName("description")
    @Expose
    var description: String? = null

    @SerializedName("date_added")
    @Expose
    var date_added: String? = null

}
