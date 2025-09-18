package webkul.opencart.mobikul.marketplace

import android.os.Bundle
import androidx.appcompat.widget.Toolbar
import kotlinx.android.synthetic.main.activity_seller_review_list.*
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.helper.Constant.REVIEW_LIST_REQ_FROM_USER_PROFILE
import webkul.opencart.mobikul.helper.addFragment
import webkul.opencart.mobikul.helper.setToolbar
import webkul.opencart.mobikul.marketplace.fragment.Review
import webkul.opencart.mobikul.marketplace.fragment.ReviewFilterFragment

class ReviewListActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_seller_review_list)
        setToolbar(toolbar?.findViewById<Toolbar>(R.id.toolbar),resources.getString(R.string.title_seller_review),true)
        var reviews = Review.getInstance(REVIEW_LIST_REQ_FROM_USER_PROFILE)
        addFragment(R.id.container, reviews, Review::class.java.simpleName)
    }

    override fun onBackPressed() {
        if (supportFragmentManager.getBackStackEntryCount() > 0) {
            val tag = supportFragmentManager.getBackStackEntryAt(supportFragmentManager.getBackStackEntryCount() - 1).getName()
            if (tag.equals(ReviewFilterFragment::class.java.simpleName)) {
                supportFragmentManager.popBackStackImmediate()
                return
            }
        }
        finish()
       // super.onBackPressed()
    }
}