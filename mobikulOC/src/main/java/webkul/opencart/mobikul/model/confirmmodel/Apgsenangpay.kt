package webkul.opencart.mobikul.model.confirmmodel

/**
 * Created by manish.choudhary on 17/11/17.
 */

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Apgsenangpay {

    @SerializedName("apgsenangpay_name")
    @Expose
    var apgsenangpayName: String? = null
    @SerializedName("apgsenangpay_email")
    @Expose
    var apgsenangpayEmail: String? = null
    @SerializedName("apgsenangpay_phone")
    @Expose
    var apgsenangpayPhone: String? = null
    @SerializedName("apgsenangpay_url")
    @Expose
    var apgsenangpayUrl: String? = null
    @SerializedName("apgsenangpay_order_id")
    @Expose
    var apgsenangpayOrderId: Int? = null
    @SerializedName("apgsenangpay_detail")
    @Expose
    var apgsenangpayDetail: String? = null
    @SerializedName("apgsenangpay_amount")
    @Expose
    var apgsenangpayAmount: Int? = null
    @SerializedName("apgsenangpay_hash")
    @Expose
    var apgsenangpayHash: String? = null
    @SerializedName("callback_url")
    @Expose
    var callbackUrl: String? = null

    @SerializedName("cancel_url")
    @Expose
    var cancel: String? = null
    @SerializedName("success_url")
    @Expose
    var success: String? = null
    @SerializedName("redirect_url")
    @Expose
    var redirectURL: String? = null

}
