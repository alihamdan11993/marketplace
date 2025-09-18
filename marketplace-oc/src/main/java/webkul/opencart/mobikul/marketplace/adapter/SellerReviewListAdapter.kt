package webkul.opencart.mobikul.marketplace.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import webkul.opencart.mobikul.marketplace.databinding.ItemSellerReviewListBinding
import webkul.opencart.mobikul.marketplace.fragment.Review
import webkul.opencart.mobikul.marketplace.handlers.SellerReviewListHandler
import webkul.opencart.mobikul.model.sellerprofilemodel.SellerReviewList

class SellerReviewListAdapter(var context: Context, var listReview: ArrayList<SellerReviewList>, var editDeleteStatus : String,
                              var reviewFragmentReference: Review, var isUserCanEditOption: Boolean) : RecyclerView.Adapter<SellerReviewListAdapter.MyHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val reviewLayoutBinding = ItemSellerReviewListBinding.inflate(LayoutInflater.from(context), parent, false)
        return MyHolder(reviewLayoutBinding)
    }

    override fun getItemCount(): Int {
        return listReview.size
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        holder.reviewLayoutBinding.data = listReview[position]
        holder.reviewLayoutBinding.isUserCanEditOption = isUserCanEditOption
        holder.reviewLayoutBinding.editDeleteStatus = editDeleteStatus
        holder.reviewLayoutBinding.handler = SellerReviewListHandler(context, listReview[position], this, reviewFragmentReference)
    }

    class MyHolder(internal var reviewLayoutBinding: ItemSellerReviewListBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(reviewLayoutBinding.getRoot()) {

        init {
        }
    }

    fun addItem(listReview: ArrayList<SellerReviewList>) {
        this.listReview.addAll(listReview)
        notifyDataSetChanged()
    }
}