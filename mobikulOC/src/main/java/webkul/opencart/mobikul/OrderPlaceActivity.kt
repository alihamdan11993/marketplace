package webkul.opencart.mobikul


import android.content.Intent
import androidx.databinding.DataBindingUtil
import android.os.Bundle
import android.text.Html
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.play.core.review.ReviewInfo
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.android.play.core.review.testing.FakeReviewManager
import webkul.opencart.mobikul.analytics.MobikulApplication

import webkul.opencart.mobikul.databinding.ActivityOrderPlacedBinding
import webkul.opencart.mobikul.helper.*
import webkul.opencart.mobikul.utils.AppSharedPreference

class OrderPlaceActivity : BaseActivity() {
    lateinit var mBinding: ActivityOrderPlacedBinding

    override fun onBackPressed() {
        println(" ************************** ")
        val intent = Intent(this, (application as MobikulApplication).getMainActivity())
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK )
        startActivity(intent)
        this.finish()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        super.onCreateOptionsMenu(menu)
        return true
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseCustomEvents.sendPurchaseEvent(this)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_order_placed)
        showInAppReview()
        mBinding.heading.text = intent.extras!!.getString("heading")
        mBinding.msg.text = Html.fromHtml(intent.extras!!.getString("message"))
        setToolbar(mBinding.toolbar?.findViewById(R.id.toolbar), getString(R.string.order_placed), true)
        putData(Constant.CUSTOMER_SHARED_PREFERENCE_NAME) {
            putString("cartItems", "0")
        }
        mBinding.continue1.setOnClickListener {
            launchActivity((application as MobikulApplication).getMainActivity()!!, {
                putExtra("updateHome", true)
            })
            this@OrderPlaceActivity.finish()
        }
        AppSharedPreference.isOrderPlace(this, true)
    }


    fun showInAppReview() {
        if (AppSharedPreference.getIsOrderPlace(this)) {
            AppSharedPreference.isOrderPlace(this, false)
            val manager = ReviewManagerFactory.create(this)
            val request = manager.requestReviewFlow()
            request.addOnCompleteListener { request ->
                if (request.isSuccessful) {
                    // We got the ReviewInfo object
                    val reviewInfo = request.result
                    val flow = manager.launchReviewFlow(this@OrderPlaceActivity, reviewInfo)
                    flow.addOnCompleteListener { _ ->
                        // The flow has finished. The API does not indicate whether the user
                        // reviewed or not, or even whether the review dialog was shown. Thus, no
                        // matter the result, we continue our app flow.
                    }
                } else {
                    // There was some problem, continue regardless of the result.
                }
            }
        }
    }


}
