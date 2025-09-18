package webkul.opencart.mobikul.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup

import java.util.ArrayList

import webkul.opencart.mobikul.adapterModel.ProductFeatureAdapterModel
import webkul.opencart.mobikul.databinding.FeatureLayoutBinding
import webkul.opencart.mobikul.databinding.SingleFeatureBinding

class ProductFeatureAdapter(private val mContext: Context, private val list: ArrayList<ProductFeatureAdapterModel>) : androidx.recyclerview.widget.RecyclerView.Adapter<ProductFeatureAdapter.MyHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val featureLayoutBinding = FeatureLayoutBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return MyHolder(featureLayoutBinding)
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        val featureAdapterModel = list[position]
        holder.setIsRecyclable(false)
        try {
            for (i in 0 until featureAdapterModel.featureText!!.size) {
                val layoutBinding = SingleFeatureBinding.inflate(LayoutInflater.from(mContext))
                layoutBinding.name.text = featureAdapterModel.featureName!![i]
                layoutBinding.text.text = featureAdapterModel.featureText!![i]
                holder.featureLayoutBinding.featured.addView(layoutBinding.root)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        holder.featureLayoutBinding.data = featureAdapterModel
        holder.featureLayoutBinding.executePendingBindings()
    }

    override fun getItemCount(): Int {
        return list.size
    }

    inner class MyHolder(internal var featureLayoutBinding: FeatureLayoutBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(featureLayoutBinding.root)
}
