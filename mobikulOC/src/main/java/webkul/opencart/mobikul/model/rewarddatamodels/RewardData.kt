package webkul.opencart.mobikul.model.rewarddatamodels

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

import webkul.opencart.mobikul.model.basemodel.BaseModel

class RewardData : BaseModel() {

    @SerializedName("rewardData")
    @Expose
    var rewardData: List<RewardDataModel>? = null

    @SerializedName("rewardsTotal")
    @Expose
    var rewardsTotal: String? = null

    @SerializedName("rewardText")
    @Expose
    var rewardText: String? = null

    @SerializedName("totalPoints")
    @Expose
    var totalPoints: String? = null
}

