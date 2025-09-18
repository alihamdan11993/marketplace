package webkul.opencart.mobikul.fragment

import android.app.Activity
import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.appcompat.content.res.AppCompatResources
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.LinearLayoutCompat
import webkul.opencart.mobikul.BuildConfig

import webkul.opencart.mobikul.MainActivity
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.databinding.FragmentProfileBinding


open class ProfileFragment : androidx.fragment.app.Fragment() {

    var mProfileBinding: FragmentProfileBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mProfileBinding = FragmentProfileBinding.inflate(inflater, container, false)
        setAppCompatDrawable()
        if (isAdded) {
            mProfileBinding?.handlers = (activity as MainActivity).mBinding?.handlers
            mProfileBinding?.data = (activity as MainActivity).mBinding?.data
        }
        return mProfileBinding?.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        (activity as MainActivity)
        checkForSocialLogin()
    }

    private fun setAppCompatDrawable() {
        mProfileBinding?.profileImage?.background = AppCompatResources.getDrawable(activity!!, R.drawable.profile_background)
        mProfileBinding?.orderReturn?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.order_return), null, null, null)
        mProfileBinding?.wishlistDashboard?.setCompoundDrawablesWithIntrinsicBounds(null, AppCompatResources.getDrawable(activity!!, R.drawable.wishlist_dashboard), null, null)
        mProfileBinding?.addressbookDashboard?.setCompoundDrawablesWithIntrinsicBounds(null, AppCompatResources.getDrawable(activity!!, R.drawable.addressbook_dashboard), null, null)
        mProfileBinding?.orderDashboard?.setCompoundDrawablesWithIntrinsicBounds(null, AppCompatResources.getDrawable(activity!!, R.drawable.order_dashboard), null, null)
        mProfileBinding?.notification?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.ic_notifications_black_24dp), null, null, null)
        mProfileBinding?.dashboard?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.ic_acc_info_account), null, null, null)
        mProfileBinding?.editAccout?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.edit_dashboard), null, null, null)
        mProfileBinding?.changePassword?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.ic_password), null, null, null)
        mProfileBinding?.downloadProduct?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.ic_download_account), null, null, null)
        mProfileBinding?.rewardPoints?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.ic_reward_point), null, null, null)
        mProfileBinding?.transaction?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.ic_transaction), null, null, null)
        mProfileBinding?.logout?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.logout), null, null, null)
        mProfileBinding?.sellerDashboard?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.seller_dashboard), null, null, null)
        mProfileBinding?.sellerTransaction?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.seller_transaction_24dp), null, null, null)
        mProfileBinding?.sellerReview?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.seller_review_24dp), null, null, null)
        mProfileBinding?.sellerOrder?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.seller_order), null, null, null)
        mProfileBinding?.facebookBtn?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.facebook), null, null, null)
        mProfileBinding?.googleBtn?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.googleplus), null, null, null)
        mProfileBinding?.addProduct?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.add_product), null, null, null)
        mProfileBinding?.productList?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.product_list), null, null, null)
        mProfileBinding?.newsletter?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.news_letter), null, null, null)
        mProfileBinding?.qrCode?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(activity!!, R.drawable.barcode_scanner), null, null, null)
    }


    fun checkForSocialLogin() {
        try {
            (activity as MainActivity).mSocialLoginClass = Class.forName("com.webkul.mobikul.mobikulsociallogin.MobikulSocialLoginHelper")
            (activity as MainActivity).mSocialLoginClassInstance = (activity as MainActivity).mSocialLoginClass!!.newInstance()
            val addSocialLoginButtonsMethod = (activity as MainActivity).mSocialLoginClass!!.getDeclaredMethod("addSocialLoginButtons", Activity::class.java, LinearLayoutCompat::class.java)
            addSocialLoginButtonsMethod.invoke((activity as MainActivity).mSocialLoginClassInstance, (activity as MainActivity), mProfileBinding?.socialLoginContainer)
        } catch (x: Exception) {
            x.printStackTrace()
        }
    }
}
