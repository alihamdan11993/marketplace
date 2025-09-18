package webkul.opencart.mobikul.marketplace.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import webkul.opencart.mobikul.marketplace.databinding.ReviewRatingLayoutBinding
import webkul.opencart.mobikul.model.sellerprofilemodel.ReviewAttribute
import java.lang.Exception
import java.util.ArrayList

class SellerReviewAttributeAdapter(private val attributeSize: ArrayList<ReviewAttribute>, private val mContext: Context) : androidx.recyclerview.widget.RecyclerView.Adapter<SellerReviewAttributeAdapter.MyHolder>() {
    override fun getItemCount(): Int {
        return attributeSize.size
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val sellerReviewAttributeBinding = ReviewRatingLayoutBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return MyHolder(sellerReviewAttributeBinding)
    }


    override fun onBindViewHolder(holder: MyHolder, position: Int) {

        val model = attributeSize.get(position)
        try {
            holder.tvRating.text = "(${model.rating?.toFloat()})"
            holder.ratingBar.rating = model.rating!!.toFloat()
            holder.titleRating.text = model.title
        } catch (e: Exception) {
            e.printStackTrace()
            Log.d("Rating Crash", e.toString())
        }
    }

    class MyHolder(val sellerReviewAttributeBinding: ReviewRatingLayoutBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(sellerReviewAttributeBinding.getRoot()) {
        val ratingBar = sellerReviewAttributeBinding.productRating
        val tvRating = sellerReviewAttributeBinding.ratingText
        val titleRating = sellerReviewAttributeBinding.title
    }
}