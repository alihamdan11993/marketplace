package webkul.opencart.mobikul.marketplace.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import webkul.opencart.mobikul.marketplace.databinding.ItemTransactionDataBinding
import webkul.opencart.mobikul.marketplace.model.transactionInfo.TransactionData

class TransactionDataAdapter(var context: Context, var list:List<TransactionData>) : RecyclerView.Adapter<TransactionDataAdapter.Holder>()  {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val carousalLayoutBinding = ItemTransactionDataBinding.inflate(LayoutInflater.from(context), parent, false)
        return Holder(carousalLayoutBinding)
    }

    override fun getItemCount(): Int {
        return list.size
    }


    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.itemTransactionDataBinding.data = list[position]
    }

    /* **********************************************
    * ****************** INNER CLASS ****************
    * ***********************************************/

    inner class Holder(val itemTransactionDataBinding: ItemTransactionDataBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemTransactionDataBinding.root) {

    }

    /* ************************************************
    * ****************** HELPER METHOD *****************
    * ************************************************/

    fun addData(list:List<TransactionData>) {
        this.list = list
        notifyDataSetChanged()
    }

}