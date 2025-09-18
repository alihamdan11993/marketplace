package webkul.opencart.mobikul.adapter

import android.app.Activity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView

import java.util.ArrayList

import webkul.opencart.mobikul.adapterModel.RightNavAdapterModel
import webkul.opencart.mobikul.handlers.LeftNavHandlers
import webkul.opencart.mobikul.databinding.SearchCategoryItemBinding


/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class CategorySearchAdapter(internal var activity: Activity, internal var list: ArrayList<RightNavAdapterModel>) : androidx.recyclerview.widget.RecyclerView.Adapter<CategorySearchAdapter.MyViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val searchCategoryItemBinding = SearchCategoryItemBinding.inflate(LayoutInflater.from(activity), parent, false)
        return MyViewHolder(searchCategoryItemBinding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.searchCategoryItemBinding.data = list[position]
        holder.searchCategoryItemBinding.handler = LeftNavHandlers(activity)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    inner class MyViewHolder(internal var searchCategoryItemBinding: SearchCategoryItemBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(searchCategoryItemBinding.root) {
        internal var textLabel: TextView
        init {
            textLabel = searchCategoryItemBinding.textLabel
        }
    }
}
