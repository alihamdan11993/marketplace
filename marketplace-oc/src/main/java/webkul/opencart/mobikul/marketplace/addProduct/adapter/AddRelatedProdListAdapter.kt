package webkul.opencart.mobikul.marketplace.addProduct.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import kotlinx.android.synthetic.main.add_product_option_title.view.*
import webkul.opencart.mobikul.marketplace.addProduct.activity.AddFilter
import webkul.opencart.mobikul.marketplace.addProduct.activity.AddRelatedProduct
import webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.FilterData
import webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.RelatedProduct
import webkul.opencart.mobikul.marketplace.databinding.AddProductOptionTitleBinding

class AddRelatedProdListAdapter(val context: Context, var listData: ArrayList<RelatedProduct>) : RecyclerView.Adapter<AddRelatedProdListAdapter.MyHolder>(){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val titleBinding = AddProductOptionTitleBinding.inflate(LayoutInflater.from(context), parent, false)
        return MyHolder(titleBinding)

    }

    override fun getItemCount(): Int {
        return listData.size
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        holder.itemView.title.text = listData[position].name
        holder.itemView.edit.visibility = View.GONE
        holder.itemView.delete.setOnClickListener({
            (context as AddRelatedProduct).deleteData(listData[position])
        })
    }

    class MyHolder(val binding : AddProductOptionTitleBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root)

    fun updateData(listData: ArrayList<RelatedProduct>) {
        this.listData = listData
        notifyDataSetChanged()
    }


}