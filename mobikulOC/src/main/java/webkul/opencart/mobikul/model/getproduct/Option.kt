package webkul.opencart.mobikul.model.getproduct

import android.os.Parcel

import java.util.ArrayList
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Option{

    @SerializedName("product_option_id")
    @Expose
    var productOptionId: String? = null
    @SerializedName("product_option_value")
    @Expose
    var productOptionValue: List<ProductOptionValue>? = null
    @SerializedName("option_id")
    @Expose
    var optionId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("type")
    @Expose
    var type: String? = null
    @SerializedName("value")
    @Expose
    var value: String? = null
    @SerializedName("required")
    @Expose
    var required: String? = null

    protected constructor(`in`: Parcel) {
        productOptionId = `in`.readString()
        if (`in`.readByte().toInt() == 0x01) {
            productOptionValue = ArrayList()
            `in`.readList(productOptionValue!!, ProductOptionValue::class.java.classLoader)
        } else {
            productOptionValue = null
        }
        optionId = `in`.readString()
        name = `in`.readString()
        type = `in`.readString()
        value = `in`.readString()
        required = `in`.readString()
    }

}