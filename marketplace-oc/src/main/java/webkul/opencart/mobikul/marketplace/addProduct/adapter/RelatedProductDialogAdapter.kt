package webkul.opencart.mobikul.marketplace.addProduct.adapter

import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import webkul.opencart.mobikul.marketplace.addProduct.activity.AddRelatedProduct
import webkul.opencart.mobikul.marketplace.addProduct.activity.Links
import webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.RelatedProduct
import webkul.opencart.mobikul.marketplace.databinding.AddProductOptionDialogSingleBinding

class RelatedProductDialogAdapter(val mContext: Context, val list: List<RelatedProduct>, val dialog: Dialog)
    : androidx.recyclerview.widget.RecyclerView.Adapter<RelatedProductDialogAdapter.MyHolder>() {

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
            mContext as AddRelatedProduct
//            mContext.getOption(mAdapterList.type!!, mAdapterList.optionId, mAdapterList.optionValue, mAdapterList.name!!)
            if (mContext.getRelatedSet()?.contains(data.productId)!!) {
//                mContext.getFilterSet()?.remove(mAdapterList.filterId)
            } else {
                mContext.getRelatedSet()?.add(data.productId!!)
                mContext.updateData(data)
            }
            dialog.dismiss()
        }
        holder.binding.executePendingBindings()
    }

    class MyHolder(val binding: AddProductOptionDialogSingleBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root) {

    }

}