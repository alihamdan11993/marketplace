package webkul.opencart.mobikul.marketplace.addProduct.adapter

import android.content.Context
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import com.bumptech.glide.Glide
import webkul.opencart.mobikul.marketplace.addProduct.handler.ProductListHandler
import webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel.Product
import webkul.opencart.mobikul.helper.Utils
import webkul.opencart.mobikul.marketplace.databinding.AddProductProductListBinding

class ProductListAdapter(val mContext: Context, val list: List<Product>) : androidx.recyclerview.widget.RecyclerView.Adapter<ProductListAdapter.MyHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val binding = AddProductProductListBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return MyHolder(binding)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        val product = list.get(position)
        holder.binding.data = product
        holder.binding.handler = ProductListHandler(mContext)
        if (product?.status?.equals("1")!!) {
            holder.binding.llMain.isEnabled = true
        } else {
            holder.binding.llMain.isEnabled = false
        }
        if (TextUtils.isEmpty(product.image)) {
            Glide.with(mContext)
                    .load(product.image)
                    .into(holder.binding.image)
        }
        holder.binding.executePendingBindings()
    }

    class MyHolder(val binding: AddProductProductListBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root) {
        init {
            binding.image.layoutParams = LinearLayout.LayoutParams(
                    Utils.deviceScreenWidth / 2,
                    Utils.deviceScreenWidth / 2)
        }
    }
}