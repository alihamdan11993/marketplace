package webkul.opencart.mobikul.model.sellerwritereviewmodel

import webkul.opencart.mobikul.model.basemodel.BaseModel

/**
 * Created by manish.choudhary on 25/9/17.
 */

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class SellerWriteAReview(@field:SerializedName("data")
                         @field:Expose
                         var data: String?) : BaseModel()
