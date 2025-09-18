package webkul.opencart.mobikul.marketplace.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import webkul.opencart.mobikul.marketplace.databinding.SellerReviewItemBinding
import webkul.opencart.mobikul.model.sellerprofilemodel.Feedback
import webkul.opencart.mobikul.model.sellerprofilemodel.ReviewAttribute
import java.util.ArrayList

class SellerReviewAdapter(private val feedbackSize: ArrayList<Feedback>, private val mContext: Context) : androidx.recyclerview.widget.RecyclerView.Adapter<SellerReviewAdapter.MyHolder>() {
    override fun getItemCount(): Int {
        return feedbackSize.size
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val sellerReviewBinding = SellerReviewItemBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return MyHolder(sellerReviewBinding)
    }


    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        val model = feedbackSize.get(position)
        holder.rvReviewAttributes.adapter = null
        holder.rvReviewAttributes.adapter = SellerReviewAttributeAdapter(model.reviewAttributes as ArrayList<ReviewAttribute>, mContext)
        holder.sellerReviewBinding.model = model
        holder.sellerReviewBinding.executePendingBindings()
    }

    class MyHolder(val sellerReviewBinding: SellerReviewItemBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(sellerReviewBinding.getRoot()) {
        val rvReviewAttributes = sellerReviewBinding.rvReviewAttributes
    }
}