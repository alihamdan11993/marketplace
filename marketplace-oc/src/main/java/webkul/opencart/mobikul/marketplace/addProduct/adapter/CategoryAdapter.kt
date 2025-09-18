package webkul.opencart.mobikul.marketplace.addProduct.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.marketplace.addProduct.activity.Links
import webkul.opencart.mobikul.marketplace.addProduct.handler.ChooseCategoryHandler
import webkul.opencart.mobikul.marketplace.addProduct.model.recurivecategorymodel.RecurisveCategory
import webkul.opencart.mobikul.marketplace.databinding.AddProductChooseCategoryBinding
import webkul.opencart.mobikul.networkManager.ApiClient

/**
Webkul Software. *
@Mobikul
@OpenCartMobikul
@author Webkul
@copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
@license https://store.webkul.com/license.html
 */

class CategoryAdapter(val mContext: Context, val categories: ArrayList<RecurisveCategory>) : androidx.recyclerview.widget.RecyclerView.Adapter<CategoryAdapter.MyHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val binding = AddProductChooseCategoryBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return MyHolder(binding)
    }

    override fun getItemCount(): Int {
        return categories.size
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        val category = categories.get(position)
        holder.binding.data = category
        mContext as Links
        if (mContext.getCategorySet()?.contains(category.categoryId)!!) {
            holder.binding.checkbox.isChecked = true
        }
        holder.binding.handler = ChooseCategoryHandler(mContext, object : GetCategoryId {
            override fun getId(id: String) {
                makeCategoryApiCall(id)
            }
        })
        holder.binding.executePendingBindings()
    }

    interface GetCategoryId {
        fun getId(id: String)
    }

    private fun makeCategoryApiCall(id: String) {
        ApiClient.getClient(mContext)
                ?.create(webkul.opencart.mobikul.marketplace.networkManager.NetworkInterface::class.java)
                ?.categoryFilter(id)
                ?.enqueue(object : Callback<webkul.opencart.mobikul.marketplace.addProduct.model.choosecategory.Category> {
                    override fun onFailure(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.choosecategory.Category>?, t: Throwable?) {

                    }

                    override fun onResponse(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.choosecategory.Category>?,
                                            response: Response<webkul.opencart.mobikul.marketplace.addProduct.model.choosecategory.Category>?) {
                        if (response?.body()?.categories != null && response?.body()!!.categories!!.size != 0) {
                            val list = ArrayList<RecurisveCategory>()
                            response.body()?.categories?.map {
                                list.add(RecurisveCategory(it.name, it.categoryId, it.count!!))
                            }

                            mContext as Links
                            mContext.chooseCategory1(list)
                        }
                    }
                })
    }

    fun update(item: ArrayList<RecurisveCategory>) {
        notifyItemRangeRemoved(0, categories.size)
        categories.clear()
        categories.addAll(item)
        this.notifyDataSetChanged()
    }

    class MyHolder(val binding: AddProductChooseCategoryBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root)
}