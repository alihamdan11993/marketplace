package webkul.opencart.mobikul.marketplace.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import webkul.opencart.mobikul.marketplace.databinding.ItemSellerProfileReviewListBinding
import webkul.opencart.mobikul.model.sellerprofilemodel.SellerProfileReview

class SellerProfileReviewListAdapter(val context: Context, val list: ArrayList<SellerProfileReview>) : RecyclerView.Adapter<SellerProfileReviewListAdapter.MyHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val reviewLayoutBinding = ItemSellerProfileReviewListBinding.inflate(LayoutInflater.from(context), parent, false)
        return MyHolder(reviewLayoutBinding)

    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        holder.reviewLayoutBinding.data = list[position]
    }


    class MyHolder(internal var reviewLayoutBinding: ItemSellerProfileReviewListBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(reviewLayoutBinding.getRoot()) {

        init {
        }
    }
}