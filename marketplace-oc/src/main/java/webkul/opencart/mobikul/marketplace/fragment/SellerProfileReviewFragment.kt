package webkul.opencart.mobikul.marketplace.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.adapter.SellerProfileReviewListAdapter
import webkul.opencart.mobikul.marketplace.databinding.FragmentSellerProfileReviewBinding
import webkul.opencart.mobikul.model.sellerprofilemodel.SellerProfileReview

class SellerProfileReviewFragment : Fragment() {

    var reviewBinding: FragmentSellerProfileReviewBinding? = null

    companion object {
        fun getInstance(reviews: ArrayList<SellerProfileReview>?) : SellerProfileReviewFragment{
            var review = SellerProfileReviewFragment()
            var bundle = Bundle()
            bundle.putParcelableArrayList("reviews", reviews)
            review.arguments = bundle
            return review
        }
    }


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        reviewBinding = FragmentSellerProfileReviewBinding.inflate(LayoutInflater.from(activity), container, false)
        return reviewBinding!!.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        var reviews : ArrayList<SellerProfileReview> ?= null
        reviews = arguments?.getParcelableArrayList("reviews")
        reviews?.let {
            if (reviews.size > 0) {
                reviewBinding!!.reviewRecyclerview.visibility = View.VISIBLE
                reviewBinding!!.tvNoReview.visibility = View.GONE
                val adapter = SellerProfileReviewListAdapter(context as BaseActivity, it)
                reviewBinding!!.reviewRecyclerview.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(activity, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
                reviewBinding!!.reviewRecyclerview.adapter = adapter
                return
            }
            reviewBinding!!.reviewRecyclerview.visibility = View.GONE
            reviewBinding!!.tvNoReview.visibility = View.VISIBLE

        }

    }

}