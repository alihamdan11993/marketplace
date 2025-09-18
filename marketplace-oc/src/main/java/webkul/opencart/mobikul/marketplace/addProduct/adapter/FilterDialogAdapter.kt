package webkul.opencart.mobikul.marketplace.addProduct.adapter

import android.app.Dialog
import android.content.Context
import android.graphics.Canvas
import android.graphics.PorterDuff
import android.view.LayoutInflater
import android.view.ViewGroup
import webkul.opencart.mobikul.marketplace.addProduct.activity.AddFilter
import webkul.opencart.mobikul.marketplace.addProduct.activity.Links
import webkul.opencart.mobikul.marketplace.addProduct.handler.LinkHandler
import webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.FilterData
import webkul.opencart.mobikul.marketplace.databinding.AddProductOptionDialogSingleBinding

class FilterDialogAdapter(val mContext: Context, val list: List<FilterData>, val dialog: Dialog) : androidx.recyclerview.widget.RecyclerView.Adapter<FilterDialogAdapter.MyHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val binding = AddProductOptionDialogSingleBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return MyHolder(binding)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        val data = list.get(position)
        holder.binding.title.text = data.name
        holder.binding.add.setOnClickListener {
            mContext as AddFilter
//            mContext.getOption(mAdapterList.type!!, mAdapterList.optionId, mAdapterList.optionValue, mAdapterList.name!!)
            if (mContext.getFilterSet()?.contains(data.filterId)!!) {
//                mContext.getFilterSet()?.remove(mAdapterList.filterId)
            } else {
                mContext.getFilterSet()?.add(data.filterId!!)
                mContext.updateData(data)
            }
           // mContext.showHome()
            dialog.dismiss()
        }
        holder.binding.executePendingBindings()
    }

    class MyHolder(val binding: AddProductOptionDialogSingleBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root) {
    }

}