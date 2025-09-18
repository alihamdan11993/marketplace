package webkul.opencart.mobikul.marketplace.addProduct.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import webkul.opencart.mobikul.marketplace.addProduct.activity.Option
import webkul.opencart.mobikul.marketplace.databinding.AddProductOptionTitleBinding

/**
 * Webkul Software. *
 *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class OptionTitleAdapter(val mContext: Context, val list: ArrayList<Option.Title>) : androidx.recyclerview.widget.RecyclerView.Adapter<OptionTitleAdapter.MyHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val titleBinding = AddProductOptionTitleBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return MyHolder(titleBinding)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        val model = list.get(position)
        holder.binding.title.text = model.title
        holder.binding.edit.setOnClickListener {
            mContext as Option
            mContext.showOption(model,position)
        }
        holder.binding.delete.setOnClickListener {
            mContext as Option
            mContext.removeItem(model, position)
            notifyDataSetChanged()
        }
        holder.binding.executePendingBindings()
    }

    class MyHolder(val binding: AddProductOptionTitleBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root)
}
