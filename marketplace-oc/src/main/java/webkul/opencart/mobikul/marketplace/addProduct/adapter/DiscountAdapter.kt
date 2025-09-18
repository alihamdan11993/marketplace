package webkul.opencart.mobikul.marketplace.addProduct.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import webkul.opencart.mobikul.marketplace.addProduct.activity.Discount
import webkul.opencart.mobikul.marketplace.addProduct.model.discountrequestmodel.DiscountReqModel
import webkul.opencart.mobikul.marketplace.databinding.AddProductDiscountSingleItemBinding

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class DiscountAdapter(val mContext: Context, val list: ArrayList<DiscountReqModel>?, val discount: Boolean) : androidx.recyclerview.widget.RecyclerView.Adapter<DiscountAdapter.MyHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val binding = AddProductDiscountSingleItemBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return MyHolder(binding)
    }

    override fun getItemCount(): Int {
        return list?.size!!
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        val model = list?.get(position)
        holder.binding.data = model
        if (Discount.IS_SPECIAL) {
            holder.binding.discountLayout.visibility = View.GONE
        } else {
            holder.binding.discountLayout.visibility = View.VISIBLE
        }
        holder.binding.singleItem.setOnClickListener {
            if (mContext is Discount) {
                mContext.showLayout(model!!)
            }
        }
        holder.binding.edit.setOnClickListener {
            if (mContext is Discount) {
                mContext.showLayout(model!!)
            }
        }

        holder.binding.delete.setOnClickListener {
            if (mContext is Discount) {
                mContext.removeLayout(model!!)
            }
        }
        holder.binding.executePendingBindings()
    }

    class MyHolder(val binding: AddProductDiscountSingleItemBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root)
}
