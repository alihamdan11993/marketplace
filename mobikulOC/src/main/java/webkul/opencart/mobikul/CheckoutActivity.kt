package webkul.opencart.mobikul

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.databinding.DataBindingUtil
import android.graphics.Color
import android.net.ConnectivityManager
import androidx.core.content.ContextCompat
import android.os.Bundle
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.content.res.AppCompatResources
import androidx.appcompat.widget.Toolbar
import android.view.Menu
import android.widget.LinearLayout
import webkul.opencart.mobikul.handlers.CheckoutHandler
import webkul.opencart.mobikul.databinding.ActivityCheckout2Binding
import webkul.opencart.mobikul.fragment.*
import webkul.opencart.mobikul.helper.FirebaseCustomEvents
import webkul.opencart.mobikul.helper.Utils
import webkul.opencart.mobikul.helper.addFragment
import webkul.opencart.mobikul.helper.setToolbar

/**
Webkul Software. *
@Mobikul
@OpencartMobikul
@author Webkul
@copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
@license https://store.webkul.com/license.html
 */
class CheckoutActivity : BaseActivity() {
    var mBinding: ActivityCheckout2Binding? = null
    private val NEW_ADDRESS = 101
    private val NEW_ADDRESS_RETURN = 201
    private val UPDATE = 200
    override fun onBackPressed() {
        val count = supportFragmentManager.backStackEntryCount

        val select = AppCompatResources.getDrawable(this, R.drawable.checkout_selected)
        val unSelect = AppCompatResources.getDrawable(this, R.drawable.checkout_unselected)
        val step5 = AppCompatResources.getDrawable(this, R.drawable.ic_checkout_step_notselected_5)
        if (count == 1) {
            this.finish()
        } else {
            val tag = supportFragmentManager.getBackStackEntryAt(count - 1).getName()
            println(" ************** tag "+tag)
            println(" ************** tag "+ShippingMethod::class.java.simpleName)
            println(" ************** tag "+ShippingMethod::class.java.name)
            println(" ************** tag "+tag.equals(ShippingMethod::class.java.simpleName, ignoreCase = true))
            println(" ************** tag "+count)
            if (tag.equals(ConfirmOrder::class.java.simpleName, ignoreCase = true)) { // move to payment method
                supportFragmentManager.popBackStack()
                mBinding!!.billingPipeView.setBackgroundColor(Color.parseColor("#1D89E3"))
                mBinding!!.paymentPipeView.setBackgroundColor(Color.parseColor("#1D89E3"))
                mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                mBinding!!.billingAddressImage.background = select
                mBinding!!.shippingAddressImage.background = select
                mBinding!!.paymentMethodImage.background = select
                mBinding!!.confirmOrderImage.background = unSelect
            } else if (tag.equals(PaymentMethod::class.java.simpleName, ignoreCase = true)) { // move to shipping method fragment
                supportFragmentManager.popBackStack()
                mBinding!!.billingAddressImage.background = select
                mBinding!!.billingPipeView.setBackgroundColor(Color.parseColor("#1D89E3"))
                mBinding!!.shippingAddressImage.background = select
                mBinding!!.paymentPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                mBinding!!.paymentMethodImage.background = unSelect
                mBinding!!.confirmOrderImage.background = unSelect
            } else if (tag.equals(ShippingMethod::class.java.simpleName, ignoreCase = true)) {
                if (count == 2) { // user skipped the shipping address option, so move to billing address fragment
                    supportFragmentManager.popBackStack()
                    mBinding!!.billingPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.paymentPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.billingAddressImage1.background = unSelect
                    mBinding!!.billingPipeView1.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.billingAddressImage.background = select
                    mBinding!!.shippingAddressImage.background = unSelect
                    mBinding!!.paymentMethodImage.background = unSelect
                    mBinding!!.confirmOrderImage.background = unSelect
                } else { // move to shipping address fragment
                    supportFragmentManager.popBackStack()
                    mBinding!!.billingPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.paymentPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.billingPipeView1.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.billingAddressImage.background = select
                    mBinding!!.shippingAddressImage.background = unSelect
                    mBinding!!.paymentMethodImage.background = unSelect
                    mBinding!!.confirmOrderImage.background = unSelect
                }
            } else if (tag.equals(ShippingAddress::class.java.simpleName, ignoreCase = true)) { // move to billing address fragment
                supportFragmentManager.popBackStack()
                mBinding!!.billingPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                mBinding!!.paymentPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                mBinding!!.billingAddressImage1.background = unSelect
                mBinding!!.billingPipeView1.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                mBinding!!.billingAddressImage.background = select
                mBinding!!.shippingAddressImage.background = unSelect
                mBinding!!.paymentMethodImage.background = unSelect
                mBinding!!.confirmOrderImage.background = unSelect
            } else {
                super.onBackPressed()
                overridePendingTransition(R.anim.nothing, R.anim.fadeout)
                finish()
            }






            /*when (count) {
                5 -> {
                    supportFragmentManager.popBackStack()
                    mBinding!!.billingPipeView.setBackgroundColor(Color.parseColor("#1D89E3"))
                    mBinding!!.paymentPipeView.setBackgroundColor(Color.parseColor("#1D89E3"))
                    mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.billingAddressImage.background = select
                    mBinding!!.shippingAddressImage.background = select
                    mBinding!!.paymentMethodImage.background = select
                    mBinding!!.confirmOrderImage.background = unSelect
                }
                4 -> {
                    supportFragmentManager.popBackStack()
                    mBinding!!.billingAddressImage.background = select
                    mBinding!!.billingPipeView.setBackgroundColor(Color.parseColor("#1D89E3"))
                    mBinding!!.shippingAddressImage.background = select
                    mBinding!!.paymentPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.paymentMethodImage.background = unSelect
                    mBinding!!.confirmOrderImage.background = unSelect
                }
                3 -> {
                    supportFragmentManager.popBackStack()
                    mBinding!!.billingPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.paymentPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.billingPipeView1.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.billingAddressImage.background = select
                    mBinding!!.shippingAddressImage.background = unSelect
                    mBinding!!.paymentMethodImage.background = unSelect
                    mBinding!!.confirmOrderImage.background = unSelect
                }
                2 -> {
                    supportFragmentManager.popBackStack()
                    mBinding!!.billingPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.paymentPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.billingAddressImage1.background = unSelect
                    mBinding!!.billingPipeView1.setBackgroundColor(ContextCompat.getColor(this, R.color.light_gray_color1))
                    mBinding!!.billingAddressImage.background = select
                    mBinding!!.shippingAddressImage.background = unSelect
                    mBinding!!.paymentMethodImage.background = unSelect
                    mBinding!!.confirmOrderImage.background = unSelect
                }
                else -> {
                    super.onBackPressed()
                    overridePendingTransition(R.anim.nothing, R.anim.fadeout)
                    finish()
                }
            }*/
        }
    }


    fun checkConn(): Boolean {
        val conMgr = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        return !(netInfo == null || !netInfo.isConnected || !netInfo.isAvailable)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseCustomEvents.sendStartCheckoutEvent(this)
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_checkout2)
        hideSoftKeyboard(mBinding!!.root)
        var toolbar = findViewById<Toolbar>(R.id.toolbar)
        setToolbar(toolbar, getString(R.string.checkout), true)
        toolbar!!.setNavigationIcon(R.drawable.cross_black);
        toolbar!!.setNavigationOnClickListener({
            finish()
        })

        if (!checkConn()) {
            showDialog(this)
        } else {
            mBinding?.handler = CheckoutHandler(this@CheckoutActivity)
            setParams()
            if (intent.hasExtra("check")) {
                addFragment(R.id.checkout_container, GuestFragment(), GuestFragment::class.java.simpleName)
            } else {
                addFragment(R.id.checkout_container, PaymentAddress(), PaymentAddress::class.java.simpleName)
            }
        }
    }

    private fun setParams() {
        val confirmOrder = mBinding?.confirmOrderImage
        mBinding?.billingAddressImage?.setPadding(10, 10, 10, 10)
        mBinding?.billingAddressImage1?.setPadding(10, 10, 10, 10)
        mBinding?.shippingAddressImage?.setPadding(10, 10, 10, 10)
        mBinding?.paymentMethodImage?.setPadding(10, 10, 10, 10)
        confirmOrder?.setPadding(10, 10, 10, 10)
        val params = LinearLayout.LayoutParams((Utils.deviceScreenWidth / 14.4).toInt(), (Utils.deviceScreenWidth / 14.4).toInt())
        params.setMargins(0, 10, 0, 10)
        mBinding?.billingAddressImage?.layoutParams = params
        mBinding?.billingAddressImage1?.layoutParams = params
        mBinding?.shippingAddressImage?.layoutParams = params
        mBinding?.paymentMethodImage?.layoutParams = params
        confirmOrder?.layoutParams = params
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == NEW_ADDRESS && resultCode == Activity.RESULT_OK) {
            this.finish()
            startActivity(intent)
        }
        if (requestCode == NEW_ADDRESS_RETURN) {
            this.finish()
            startActivity(intent)
        }
        if (resultCode == UPDATE) {
            val intent = intent
            finish()
            startActivity(intent)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        return true
    }
}
