package webkul.opencart.mobikul.marketplace.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.TextView

import webkul.opencart.mobikul.model.sellerprofilemodel.SellerProfile
import webkul.opencart.mobikul.marketplace.callback.GetSellerProfileData
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.marketplace.databinding.FragmentPolicyBinding

class Policy : androidx.fragment.app.Fragment(), GetSellerProfileData {
    private var policyBinding: FragmentPolicyBinding? = null
    private var sellerProfile: SellerProfile? = null
    private var policy: TextView? = null
    private var mWebView: WebView? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        policyBinding = FragmentPolicyBinding.inflate(LayoutInflater.from(activity), container, false)

        if (sellerProfile != null) {
            policy = policyBinding!!.policy
            if (sellerProfile!!.shortprofile!!.length > 1) {
                policyBinding!!.errorTv.setVisibility(View.GONE)
                policyBinding!!.mwebview.setVisibility(View.VISIBLE)
                policy!!.text = sellerProfile!!.shortprofile
                mWebView = policyBinding!!.mwebview
                try {
                    val html = sellerProfile!!.shortprofile
                    val mime = "text/html"
                    val encoding = "utf-8"
                    mWebView!!.isFocusable = true
                    mWebView!!.loadDataWithBaseURL(null, html?.toString()?:"", mime, encoding, null)
                } catch (e: Exception) {
                    e.printStackTrace()
                }

            } else {
                policyBinding!!.errorTv.setVisibility(View.VISIBLE)
                policyBinding!!.mwebview.setVisibility(View.GONE)
                if (isAdded) {
                    policyBinding!!.errorTv.setText(activity!!.resources.getString(R.string.no_policy_available))
                }
            }
        }
        return policyBinding!!.getRoot()
    }

    override fun getSellerProfileData(sellerProfile: SellerProfile) {
        this.sellerProfile = sellerProfile
    }
}
