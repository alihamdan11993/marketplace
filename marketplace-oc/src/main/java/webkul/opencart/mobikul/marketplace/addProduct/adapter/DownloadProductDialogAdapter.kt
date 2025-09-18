package webkul.opencart.mobikul.marketplace.addProduct.adapter

import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import webkul.opencart.mobikul.marketplace.addProduct.activity.AddDownloads
import webkul.opencart.mobikul.marketplace.addProduct.activity.Links
import webkul.opencart.mobikul.marketplace.databinding.AddProductOptionDialogSingleBinding
import webkul.opencart.mobikul.model.confirmmodel.Download

class DownloadProductDialogAdapter(val mContext: Context, val list: List<Download>, val dialog: Dialog)
    : androidx.recyclerview.widget.RecyclerView.Adapter<DownloadProductDialogAdapter.MyHolder>() {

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
            mContext as AddDownloads
//            mContext.getOption(mAdapterList.type!!, mAdapterList.optionId, mAdapterList.optionValue, mAdapterList.name!!)
            if (mContext.getDownloadSet()?.contains(data.downloadId)!!) {
//                mContext.getFilterSet()?.remove(mAdapterList.filterId)
            } else {
                mContext.getDownloadSet()?.add(data.downloadId!!)
                mContext.updateData(data)
            }
            dialog.dismiss()
        }
        holder.binding.executePendingBindings()
    }

    class MyHolder(val binding: AddProductOptionDialogSingleBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root) {

    }

}