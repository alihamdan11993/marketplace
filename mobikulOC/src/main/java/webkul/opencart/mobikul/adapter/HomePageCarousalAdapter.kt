package webkul.opencart.mobikul.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import webkul.opencart.mobikul.MainActivity
import webkul.opencart.mobikul.databinding.HomeProductCarousalBinding
import webkul.opencart.mobikul.model.gethomepage.Modules

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class HomePageCarousalAdapter(val mContext: Context, val list: ArrayList<Modules>)
    : androidx.recyclerview.widget.RecyclerView.Adapter<HomePageCarousalAdapter.Myholder>() {

    override fun onCreateViewHolder(p0: ViewGroup, p1: Int): Myholder {
        val binding = HomeProductCarousalBinding.inflate(LayoutInflater.from(mContext), p0, false)
        return Myholder(binding)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: Myholder, p1: Int) {
        holder.binding.viewAll.setOnClickListener {
            (mContext as MainActivity).mBinding?.handlers?.onClickViewAll(list.get(p1).id!!, list.get(p1).name!!)
        }
        holder.binding.llMain.layoutParams = if (list.get(p1).productList?.size == 0) {
            androidx.recyclerview.widget.RecyclerView.LayoutParams(0, 0)
        } else {
            androidx.recyclerview.widget.RecyclerView.LayoutParams(androidx.recyclerview.widget.RecyclerView.LayoutParams.MATCH_PARENT, androidx.recyclerview.widget.RecyclerView.LayoutParams.WRAP_CONTENT)
        }
        holder.binding.data = list.get(p1)
        holder.binding.executePendingBindings()
    }

    class Myholder(val binding: HomeProductCarousalBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root)
}
