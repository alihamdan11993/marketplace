package webkul.opencart.mobikul.marketplace.model.transactionInfo

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class TransactionData {

    @SerializedName("id")
    @Expose
    var id: String? = null

    @SerializedName("amount")
    @Expose
    var amount: String? = null

    @SerializedName("details")
    @Expose
    var details: String? = null
    get() {
        if (field == null)
            return ""
        return field
    }
    @SerializedName("date")
    @Expose
    var date: String? = null

    /* ***************************************************
    * ********************* UNUSED ***********************
    * **************************************************/

    @SerializedName("description")
    @Expose
    var description: String? = null

    @SerializedName("date_added")
    @Expose
    var date_added: String? = null

}
