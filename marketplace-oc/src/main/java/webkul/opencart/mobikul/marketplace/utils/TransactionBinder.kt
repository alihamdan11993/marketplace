package webkul.opencart.mobikul.marketplace.utils

import android.widget.DatePicker
import androidx.databinding.BindingAdapter
import kotlinx.android.synthetic.main.activity_seller_transaction.view.*
import webkul.opencart.mobikul.marketplace.SellerTransactions
import webkul.opencart.mobikul.marketplace.adapter.TransactionDataAdapter
import webkul.opencart.mobikul.helper.setLinearLayoutManager
import webkul.opencart.mobikul.marketplace.model.transactionInfo.TransactionData
import java.lang.Exception

object TransactionBinder {

    /**
     * Method is used to set transaction list data in adapter
     */
    @JvmStatic
    @BindingAdapter("setTransactionData")
    fun bindTransactionList(recyclerview : androidx.recyclerview.widget.RecyclerView, transactionList: List<TransactionData>?) {
        if (transactionList != null) {
            recyclerview.adapter = TransactionDataAdapter(recyclerview.context!!, transactionList)
            recyclerview.rvTransaction.addOnScrollListener(((recyclerview.context) as SellerTransactions).scrollListener)
            recyclerview.setLinearLayoutManager(recyclerview.context, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL)
        } else {
            recyclerview.adapter = TransactionDataAdapter(recyclerview.context!!, emptyList())
            recyclerview.setLinearLayoutManager(recyclerview.context, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL)
        }
    }

    @JvmStatic
    @BindingAdapter(value = ["bind:datPicektYear", "bind:datPicektMonth", "bind:datPicektDate"], requireAll = false)
    fun setDatePicektDate(view:DatePicker, datPicektYear:String, datPicektMonth:String, datPicektDate:String) {
        try {
            if (!datPicektYear.trim().equals("") && datPicektMonth.trim().equals("") && datPicektDate.trim().equals(""))
                view.updateDate(datPicektYear.toInt(), datPicektMonth.toInt()+1, datPicektDate.toInt())
        } catch (ex:Exception) {
            ex.printStackTrace()
        }

    }

}