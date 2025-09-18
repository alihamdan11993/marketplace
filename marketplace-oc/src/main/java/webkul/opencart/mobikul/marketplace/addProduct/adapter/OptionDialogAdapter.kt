package webkul.opencart.mobikul.marketplace.addProduct.adapter

import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import webkul.opencart.mobikul.marketplace.addProduct.activity.Option
import webkul.opencart.mobikul.marketplace.addProduct.model.optionfiltermodel.OptionFilter
import webkul.opencart.mobikul.marketplace.databinding.AddProductOptionDialogSingleBinding

/**
 * Webkul Software. *
 *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class OptionDialogAdapter(val mContext: Context, val list: List<OptionFilter>, val dialog: Dialog) : androidx.recyclerview.widget.RecyclerView.Adapter<OptionDialogAdapter.MyHolder>() {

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
            mContext as Option
            mContext.getOption(data.type!!, data.optionId, data.optionValue, data.name!!)
            dialog.dismiss()
        }
        holder.binding.executePendingBindings()
    }

    class MyHolder(val binding: AddProductOptionDialogSingleBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root) {

    }

}
