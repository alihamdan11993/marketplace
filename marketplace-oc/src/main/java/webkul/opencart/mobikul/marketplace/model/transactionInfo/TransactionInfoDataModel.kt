package webkul.opencart.mobikul.marketplace.model.transactionInfo

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.SortListData

import webkul.opencart.mobikul.model.basemodel.BaseModel

class TransactionInfoDataModel : BaseModel() {
    @SerializedName("transaction")
    @Expose
    var transactionData: List<TransactionData>? = null
        get() {
            if (field == null)
                return emptyList()
            return field
        }

    @SerializedName("sorts")
    @Expose
    var sorts: List<SortListData>? = null
        get() {
            if (field == null)
                return emptyList()
            return field
        }

    @SerializedName("total")
    @Expose
    var total: Int = 0


    @SerializedName("transactionsTotal")
    @Expose
    var transactionsTotal: String? = null

    @SerializedName("transactionText")
    @Expose
    var transactionText: String? = null

    @SerializedName("totalBalance")
    @Expose
    var totalBalance: String? = null
}
