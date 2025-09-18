package webkul.opencart.mobikul.marketplace.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import webkul.opencart.mobikul.marketplace.model.mpsellerListModel.Partner
import webkul.opencart.mobikul.marketplace.SellerProfile
import webkul.opencart.mobikul.marketplace.databinding.SellerListLayoutBinding

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */

class SellerListAdapter(val mContext: Context, val partners: ArrayList<Partner>) : androidx.recyclerview.widget.RecyclerView.Adapter<SellerListAdapter.MyHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val binding = SellerListLayoutBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return MyHolder(binding)
    }

    override fun getItemCount(): Int {
        return partners.size
    }

    fun addAll(list: ArrayList<Partner>) {
        partners.addAll(list)
        this.notifyDataSetChanged()

    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        holder.binding.data = partners.get(position)
        holder.binding.container.setOnClickListener {
            val i = Intent(mContext, SellerProfile::class.java)
            i.putExtra("id", partners.get(position).customerId)
            mContext.startActivity(i)
        }
        holder.binding.sellerImg.setOnClickListener {
            val i = Intent(mContext, SellerProfile::class.java)
            i.putExtra("id", partners.get(position).customerId)
            mContext.startActivity(i)
        }
        holder.binding.executePendingBindings()
    }

    class MyHolder(val binding: SellerListLayoutBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root)
}
