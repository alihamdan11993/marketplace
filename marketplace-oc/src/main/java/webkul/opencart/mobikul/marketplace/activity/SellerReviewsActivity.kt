package webkul.opencart.mobikul.marketplace.activity

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.widget.Toolbar
import androidx.databinding.DataBindingUtil
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.helper.setToolbar
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.marketplace.adapter.SellerReviewAdapter
import webkul.opencart.mobikul.marketplace.databinding.ActivitySellerReviewsBinding
import webkul.opencart.mobikul.model.sellerprofilemodel.Feedback

class SellerReviewsActivity : BaseActivity() {

    companion object {
        val FEEDBACK_DATA = "seller_review_data"

        @JvmStatic
        fun openSellerReviewsActivity(context: Context, list: ArrayList<Feedback>) {
            val intent = Intent(Intent(context, SellerReviewsActivity::class.java))
            intent.putExtra(FEEDBACK_DATA, list)
            context.startActivity(intent)
        }
    }

    lateinit var mBinding: ActivitySellerReviewsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_seller_reviews)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_seller_reviews)
        setToolbar(mBinding!!.toolbar?.findViewById<Toolbar>(R.id.toolbar), resources.getString(R.string.seller_reviews), true)
        val list = intent.getSerializableExtra(FEEDBACK_DATA) as ArrayList<Feedback>?
        if (list != null && list.isNotEmpty()) {
            val adapter = SellerReviewAdapter(list, this)
            mBinding.rvSellerReviews.adapter = adapter
            Log.d("hjdbhasas", list?.size.toString())
        } else {
            mBinding.tvNoReviews.visibility = View.VISIBLE
        }
    }
}