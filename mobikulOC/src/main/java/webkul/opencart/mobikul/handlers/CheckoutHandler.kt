package webkul.opencart.mobikul.handlers

import android.content.Context
import android.graphics.Color
import androidx.core.content.ContextCompat
import android.view.View
import androidx.appcompat.content.res.AppCompatResources
import webkul.opencart.mobikul.BaseActivity

import webkul.opencart.mobikul.CheckoutActivity
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.fragment.*


/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class CheckoutHandler(private val mcontext: Context) {


    val select = AppCompatResources.getDrawable(mcontext, R.drawable.checkout_selected)
    val unSelect = AppCompatResources.getDrawable(mcontext, R.drawable.checkout_unselected)
    fun onClickedContinue(view: View) {

    }

    fun onClickPaymentAddress(view: View) {
        var count = (mcontext as CheckoutActivity).supportFragmentManager.backStackEntryCount
        var isFragExist = false
        if (count > 1) {
            while (count > 0) {
                val fragName = (mcontext as BaseActivity).supportFragmentManager.getBackStackEntryAt(count - 1).getName()
                if (fragName.equals(PaymentAddress::class.java.simpleName, ignoreCase = true) || fragName.equals(GuestFragment::class.java.simpleName, ignoreCase = true)) {
                    isFragExist = true
                    break
                } else {
                    (mcontext as BaseActivity).supportFragmentManager.popBackStack()
                }
                count--
            }
        }
        if (isFragExist) {
            mcontext.mBinding!!.billingPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
            mcontext.mBinding!!.paymentPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
            mcontext.mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
            mcontext.mBinding!!.billingAddressImage1.background = unSelect
            mcontext.mBinding!!.billingPipeView1.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
            mcontext.mBinding!!.billingAddressImage.background = select
            mcontext.mBinding!!.shippingAddressImage.background = unSelect
            mcontext.mBinding!!.paymentMethodImage.background = unSelect
            mcontext.mBinding!!.confirmOrderImage.background = unSelect
        }
    }

    fun onClickPaymentAddress1(view: View) {
        var count = (mcontext as CheckoutActivity).supportFragmentManager.backStackEntryCount
        var isFragExist = false
        if (count > 1) {
            while (count > 0) {
                val fragName = (mcontext as BaseActivity).supportFragmentManager.getBackStackEntryAt(count - 1).getName()
                if (fragName.equals(GuestShippingAddressFragment::class.java.simpleName, ignoreCase = true) ||
                        fragName.equals(GuestFragment::class.java.simpleName, ignoreCase = true) ||
                        fragName.equals(ShippingAddress::class.java.simpleName, ignoreCase = true) || fragName.equals(PaymentAddress::class.java.simpleName, ignoreCase = true)) {
                    isFragExist = true
                    break
                } else {
                    (mcontext as BaseActivity).supportFragmentManager.popBackStack()
                }
                count--
            }
        }
        if (isFragExist) {
            val fragName = (mcontext as BaseActivity).supportFragmentManager.getBackStackEntryAt(count - 1).getName()
            if (fragName.equals(PaymentAddress::class.java.simpleName, ignoreCase = true) || fragName.equals(GuestFragment::class.java.simpleName, ignoreCase = true)) {
                mcontext.mBinding!!.billingPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.paymentPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.billingAddressImage1.background = unSelect
                mcontext.mBinding!!.billingPipeView1.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.billingAddressImage.background = select
                mcontext.mBinding!!.shippingAddressImage.background = unSelect
                mcontext.mBinding!!.paymentMethodImage.background = unSelect
                mcontext.mBinding!!.confirmOrderImage.background = unSelect
            } else if (fragName.equals(ShippingAddress::class.java.simpleName, ignoreCase = true) || fragName.equals(GuestShippingAddressFragment::class.java.simpleName, ignoreCase = true)) {
                mcontext.mBinding!!.billingPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext. mBinding!!.paymentPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.billingPipeView1.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.billingAddressImage.background = select
                mcontext.mBinding!!.shippingAddressImage.background = unSelect
                mcontext.mBinding!!.paymentMethodImage.background = unSelect
                mcontext.mBinding!!.confirmOrderImage.background = unSelect
            }
        }
        /*
        var count = (mcontext as CheckoutActivity).supportFragmentManager.backStackEntryCount
        Log.d("CheckoutHandler", "onClickPaymentAddress1: ---------->$count")
        if (count == 2) {
            while (count != 1) {
                mcontext.supportFragmentManager.popBackStack()
                count--
            }
            if (count != 0) {
                mcontext.mBinding!!.billingPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.paymentPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.billingPipeView1.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                if (android.os.Build.VERSION.SDK_INT >= 21) {
                    mcontext.mBinding!!.billingAddressImage.background = mcontext.getResources().getDrawable(R.drawable.checkout_selected, mcontext.getTheme())
                    mcontext.mBinding!!.billingAddressImage1.background = mcontext.getResources().getDrawable(R.drawable.checkout_unselected, mcontext.getTheme())
                    mcontext.mBinding!!.shippingAddressImage.background = mcontext.getResources().getDrawable(R.drawable.checkout_unselected, mcontext.getTheme())
                    mcontext.mBinding!!.paymentMethodImage.background = mcontext.getResources().getDrawable(R.drawable.checkout_unselected, mcontext.getTheme())
                    mcontext.mBinding!!.confirmOrderImage.background = mcontext.getResources().getDrawable(R.drawable.checkout_unselected, mcontext.getTheme())
                } else {
                    mcontext.mBinding!!.billingAddressImage.background = mcontext.getResources().getDrawable(R.drawable.checkout_selected)
                    mcontext.mBinding!!.billingAddressImage1.background = mcontext.getResources().getDrawable(R.drawable.checkout_unselected)
                    mcontext.mBinding!!.shippingAddressImage.background = mcontext.getResources().getDrawable(R.drawable.checkout_unselected)
                    mcontext.mBinding!!.paymentMethodImage.background = mcontext.getResources().getDrawable(R.drawable.checkout_unselected)
                    mcontext.mBinding!!.confirmOrderImage.background = mcontext.getResources().getDrawable(R.drawable.checkout_unselected)
                }
            }
        }
        if (count > 1) {
            while (count != 2) {
                mcontext.supportFragmentManager.popBackStack()
                count--
            }
            mcontext.mBinding!!.billingPipeView1.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
            mcontext.mBinding!!.paymentPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
            mcontext.mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
            mcontext.mBinding!!.billingPipeView.setBackgroundColor(Color.parseColor("#1D89E3"))
            if (android.os.Build.VERSION.SDK_INT >= 21) {
                mcontext.mBinding!!.shippingAddressImage.background = mcontext.getResources().getDrawable(R.drawable.checkout_unselected, mcontext.getTheme())
                mcontext.mBinding!!.billingAddressImage.background = mcontext.getResources().getDrawable(R.drawable.checkout_selected, mcontext.getTheme())
                mcontext.mBinding!!.billingAddressImage1.background = mcontext.getResources().getDrawable(R.drawable.ic_checkout_step_befor_5, mcontext.getTheme())
                mcontext.mBinding!!.paymentMethodImage.background = mcontext.getResources().getDrawable(R.drawable.checkout_unselected, mcontext.getTheme())
                mcontext.mBinding!!.confirmOrderImage.background = mcontext.getResources().getDrawable(R.drawable.checkout_unselected, mcontext.getTheme())
            } else {
                mcontext.mBinding!!.shippingAddressImage.background = mcontext.getResources().getDrawable(R.drawable.checkout_unselected)
                mcontext.mBinding!!.billingAddressImage.background = mcontext.getResources().getDrawable(R.drawable.checkout_selected)
                mcontext.mBinding!!.billingAddressImage1.background = mcontext.getResources().getDrawable(R.drawable.ic_checkout_step_befor_5)
                mcontext.mBinding!!.paymentMethodImage.background = mcontext.getResources().getDrawable(R.drawable.checkout_unselected)
                mcontext.mBinding!!.confirmOrderImage.background = mcontext.getResources().getDrawable(R.drawable.checkout_unselected)
            }


        }
*/
    }


    fun onClickShippingMethod(view: View) {
        var count = (mcontext as CheckoutActivity).supportFragmentManager.backStackEntryCount
        var isFragExist = false
        if (count > 1) {
            while (count > 0) {
                val fragName = (mcontext as BaseActivity).supportFragmentManager.getBackStackEntryAt(count - 1).getName()
                if (fragName.equals(ShippingMethod::class.java.simpleName, ignoreCase = true) || fragName.equals(ShippingAddress::class.java.simpleName, ignoreCase = true)
                        || fragName.equals(GuestShippingAddressFragment::class.java.simpleName, ignoreCase = true)
                        || fragName.equals(PaymentAddress::class.java.simpleName, ignoreCase = true)) {
                    isFragExist = true
                    break
                } else {
                    (mcontext as BaseActivity).supportFragmentManager.popBackStack()
                }
                count--
            }
        }
        if (isFragExist) {
            val fragName = (mcontext as BaseActivity).supportFragmentManager.getBackStackEntryAt(count - 1).getName()
            if (fragName.equals(PaymentAddress::class.java.simpleName, ignoreCase = true)) {
                mcontext.mBinding!!.billingPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.paymentPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.billingAddressImage1.background = unSelect
                mcontext.mBinding!!.billingPipeView1.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.billingAddressImage.background = select
                mcontext.mBinding!!.shippingAddressImage.background = unSelect
                mcontext.mBinding!!.paymentMethodImage.background = unSelect
                mcontext.mBinding!!.confirmOrderImage.background = unSelect
            } else if (fragName.equals(ShippingAddress::class.java.simpleName, ignoreCase = true) || fragName.equals(GuestShippingAddressFragment::class.java.simpleName, ignoreCase = true) ) {
                mcontext.mBinding!!.billingPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext. mBinding!!.paymentPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.billingPipeView1.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.billingAddressImage.background = select
                mcontext.mBinding!!.shippingAddressImage.background = unSelect
                mcontext.mBinding!!.paymentMethodImage.background = unSelect
                mcontext.mBinding!!.confirmOrderImage.background = unSelect
            } else if (fragName.equals(ShippingMethod::class.java.simpleName, ignoreCase = true)) {
                mcontext.mBinding!!.billingAddressImage.background = select
                mcontext.mBinding!!.billingPipeView.setBackgroundColor(Color.parseColor("#1D89E3"))
                mcontext.mBinding!!.shippingAddressImage.background = select
                mcontext.mBinding!!.paymentPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.paymentMethodImage.background = unSelect
                mcontext.mBinding!!.confirmOrderImage.background = unSelect
            }
        }
    }

    fun onClickPaymentMethod(view: View) {
        var count = (mcontext as CheckoutActivity).supportFragmentManager.backStackEntryCount
        var isFragExist = false
        if (count > 1) {
            while (count > 0) {
                val fragName = (mcontext as BaseActivity).supportFragmentManager.getBackStackEntryAt(count - 1).getName()
                if (fragName.equals(PaymentMethod::class.java.simpleName, ignoreCase = true)||fragName.equals(ShippingMethod::class.java.simpleName, ignoreCase = true) || fragName.equals(ShippingAddress::class.java.simpleName, ignoreCase = true)
                        || fragName.equals(GuestShippingAddressFragment::class.java.simpleName, ignoreCase = true)
                        || fragName.equals(PaymentAddress::class.java.simpleName, ignoreCase = true)) {
                    isFragExist = true
                    break
                } else {
                    (mcontext as BaseActivity).supportFragmentManager.popBackStack()
                }
                count--
            }
        }
        if (isFragExist) {

            val fragName = (mcontext as BaseActivity).supportFragmentManager.getBackStackEntryAt(count - 1).getName()
            if(fragName.equals(PaymentMethod::class.java.simpleName, ignoreCase = true)){
                mcontext.mBinding!!.billingPipeView.setBackgroundColor(Color.parseColor("#1D89E3"))
                mcontext.mBinding!!.paymentPipeView.setBackgroundColor(Color.parseColor("#1D89E3"))
                mcontext.mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.billingAddressImage.background = select
                mcontext.mBinding!!.shippingAddressImage.background = select
                mcontext.mBinding!!.paymentMethodImage.background = select
                mcontext.mBinding!!.confirmOrderImage.background = unSelect
            }
            else if (fragName.equals(PaymentAddress::class.java.simpleName, ignoreCase = true)) {
                mcontext.mBinding!!.billingPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.paymentPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.billingAddressImage1.background = unSelect
                mcontext.mBinding!!.billingPipeView1.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.billingAddressImage.background = select
                mcontext.mBinding!!.shippingAddressImage.background = unSelect
                mcontext.mBinding!!.paymentMethodImage.background = unSelect
                mcontext.mBinding!!.confirmOrderImage.background = unSelect
            } else if (fragName.equals(ShippingAddress::class.java.simpleName, ignoreCase = true) || fragName.equals(GuestShippingAddressFragment::class.java.simpleName, ignoreCase = true) ) {
                mcontext.mBinding!!.billingPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext. mBinding!!.paymentPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.billingPipeView1.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.billingAddressImage.background = select
                mcontext.mBinding!!.shippingAddressImage.background = unSelect
                mcontext.mBinding!!.paymentMethodImage.background = unSelect
                mcontext.mBinding!!.confirmOrderImage.background = unSelect
            } else if (fragName.equals(ShippingMethod::class.java.simpleName, ignoreCase = true)) {
                mcontext.mBinding!!.billingAddressImage.background = select
                mcontext.mBinding!!.billingPipeView.setBackgroundColor(Color.parseColor("#1D89E3"))
                mcontext.mBinding!!.shippingAddressImage.background = select
                mcontext.mBinding!!.paymentPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.confirmPipeView.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.light_gray_color1))
                mcontext.mBinding!!.paymentMethodImage.background = unSelect
                mcontext.mBinding!!.confirmOrderImage.background = unSelect
            }
        }
    }

    fun onClickConfirmOrderMethod(view: View) {
    }
}
