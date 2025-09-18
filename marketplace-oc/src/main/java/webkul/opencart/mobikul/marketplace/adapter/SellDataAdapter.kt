package webkul.opencart.mobikul.marketplace.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup

import java.util.ArrayList

import webkul.opencart.mobikul.marketplace.adapterModel.SellDataAdapterModel
import webkul.opencart.mobikul.marketplace.handlers.SellDataHandler
import webkul.opencart.mobikul.marketplace.databinding.LongTimeSellersBinding


class SellDataAdapter(private val mContext: Context, private val dataAdapterModels: ArrayList<SellDataAdapterModel>) : androidx.recyclerview.widget.RecyclerView.Adapter<SellDataAdapter.MyHolder>() {

    override fun getItemCount(): Int {
        return dataAdapterModels.size
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val sellersBinding = LongTimeSellersBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return MyHolder(sellersBinding)
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        val model = dataAdapterModels.get(position)
        holder.sellersBinding.setData(model)
        holder.sellersBinding.setHandler(SellDataHandler(mContext))
        holder.sellersBinding.executePendingBindings()
    }

    class MyHolder(internal var sellersBinding: LongTimeSellersBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(sellersBinding.getRoot())
}
