package webkul.opencart.mobikul.marketplace

import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.View
import android.view.Window
import android.widget.EditText
import android.widget.RatingBar
import android.widget.TextView
import androidx.appcompat.content.res.AppCompatResources
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import androidx.databinding.DataBindingUtil
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.material.tabs.TabLayout
import org.json.JSONException
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.databinding.ReviewLayoutBinding
import webkul.opencart.mobikul.helper.setToolbar
import webkul.opencart.mobikul.marketplace.databinding.AlertShowProductDetailsBinding
import webkul.opencart.mobikul.marketplace.databinding.SellerProfileBinding
import webkul.opencart.mobikul.marketplace.fragment.About
import webkul.opencart.mobikul.marketplace.fragment.LatestProducts
import webkul.opencart.mobikul.marketplace.fragment.Policy
import webkul.opencart.mobikul.marketplace.fragment.SellerProfileReviewFragment
import webkul.opencart.mobikul.marketplace.model.sellerReview.SellerListReq
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.model.getproduct.ProductDetail
import webkul.opencart.mobikul.model.sellerwritereviewmodel.SellerWriteAReview
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.utils.Validation
import java.util.*

class SellerProfile : BaseActivity(), OnMapReadyCallback {

    var sellerListReq = SellerListReq()
    private val mCurrentRating = arrayOf<String>()
    private var mGoogleMap: GoogleMap? = null
    private var mFragmentArrayList: ArrayList<androidx.fragment.app.Fragment>? = null
    private var mBinding: SellerProfileBinding? = null
    private var mSellerProfileModel: webkul.opencart.mobikul.model.sellerprofilemodel.SellerProfile? = null
    private var mTitles: Array<String>? = null
    val id: String? = null

    override fun onBackPressed() {
        overridePendingTransition(webkul.opencart.mobikul.R.anim.nothing, R.anim.fadeout)
        super.onBackPressed()
    }

    private inner class PagerAdapter(fm: androidx.fragment.app.FragmentManager, private val mList: ArrayList<androidx.fragment.app.Fragment>, private val titles: Array<String>) : androidx.fragment.app.FragmentPagerAdapter(fm) {

        override fun getItem(position: Int): androidx.fragment.app.Fragment {
            return mList[position]
        }

        override fun getCount(): Int {
            return mList.size
        }

        override fun getPageTitle(position: Int): CharSequence? {
            return titles[position]
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this, R.layout.seller_profile)
        mFragmentArrayList = ArrayList()
        setToolbar(mBinding!!.toolbar?.findViewById<Toolbar>(R.id.toolbar),resources.getString(R.string.title_activity_seller_profile),true)
        makeApiCall()
        showProductPopup()
    }

    private fun showProductPopup() {
        val productId : String ?= intent?.extras?.getString("productId", "")
        if (!productId.isNullOrBlank()) {
            val productDetailCallback = object : Callback<ProductDetail> {
                override fun onFailure(call: Call<ProductDetail>, t: Throwable) {
                }
                override fun onResponse(call: Call<ProductDetail>, response: Response<ProductDetail>) {
                    if (response.isSuccessful) {
                        if (response.body()!!.error == 0) {
                            val dialogBuilder = AlertDialog.Builder(this@SellerProfile)
                            val layoutBinding = AlertShowProductDetailsBinding.inflate(LayoutInflater.from(this@SellerProfile))
                            layoutBinding.data = response.body()
                            dialogBuilder.setView(layoutBinding.root)
                            val alertDialog = dialogBuilder.create()
                            alertDialog.show()

                            if (Validation.checkSpecialPrice(response.body()!!.special)) {
                                layoutBinding!!.productPrice.textSize = 12f
                                layoutBinding!!.productPrice.paintFlags = layoutBinding!!.productPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                            }

                            layoutBinding.checkProduct.setOnClickListener {
                                val intent = Intent(this@SellerProfile, (application as MobikulApplication).viewProductSimple())
                                intent.putExtra("idOfProduct", response.body()?.productId)
                                intent.putExtra("nameOfProduct", response.body()?.getName())
                                intent.putExtra("IS_REQ_FROM_SELLER_PAGE", true)
                                startActivity(intent)
                                alertDialog.dismiss()
                            }
                        }
                    }
                }
            }
            RetrofitCallback.getProductCall(this, productId, "1",
                    RetrofitCustomCallback(productDetailCallback, this))
        }
    }

    private fun makeApiCall() {
        val about = AppCompatResources.getDrawable(this, webkul.opencart.mobikul.R.drawable.user_gray)
        val whatNew = AppCompatResources.getDrawable(this, webkul.opencart.mobikul.R.drawable.category)
        val feedBack = AppCompatResources.getDrawable(this, webkul.opencart.mobikul.R.drawable.edit)
        val policies = AppCompatResources.getDrawable(this, webkul.opencart.mobikul.R.drawable.lock)
        val aboutSelected = AppCompatResources.getDrawable(this, webkul.opencart.mobikul.R.drawable.user_gray_selected)
        val whatNewSelected = AppCompatResources.getDrawable(this, webkul.opencart.mobikul.R.drawable.category_selected)
        val feedBackSelected = AppCompatResources.getDrawable(this, webkul.opencart.mobikul.R.drawable.edit_selected)
        val sellerProfileCallback = object : Callback<webkul.opencart.mobikul.model.sellerprofilemodel.SellerProfile> {
            override fun onResponse(call: Call<webkul.opencart.mobikul.model.sellerprofilemodel.SellerProfile>,
                                    response: Response<webkul.opencart.mobikul.model.sellerprofilemodel.SellerProfile>) {
                SweetAlertBox.sweetAlertDialog?.dismissWithAnimation()
                mSellerProfileModel = response.body()
                mBinding!!.data = mSellerProfileModel
                initilizeFragment(mSellerProfileModel)
                mTitles = arrayOf(resources.getString(R.string.about), resources.getString(R.string.whats_new), resources.getString(R.string.reviews))
                mBinding!!.pager!!.adapter = PagerAdapter(supportFragmentManager, mFragmentArrayList!!, mTitles!!)
                mBinding!!.tablayout!!.setupWithViewPager(mBinding!!.pager)
                mBinding!!.tablayout!!.getTabAt(0)!!.icon = aboutSelected
                mBinding!!.tablayout!!.getTabAt(1)!!.icon = whatNew
                mBinding!!.tablayout!!.getTabAt(2)!!.icon = feedBack
                mBinding!!.tablayout!!.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                    override fun onTabSelected(tab: TabLayout.Tab) {
                        when (tab.position) {
                            0 -> {
                                mBinding!!.tablayout!!.getTabAt(0)!!.icon = aboutSelected
                                mBinding!!.tablayout!!.getTabAt(1)!!.icon = whatNew
                                mBinding!!.tablayout!!.getTabAt(2)!!.icon = feedBack
                                //                                tabLayout.getTabAt(3).setIcon(policies);
                            }
                            1 -> {
                                mBinding!!.tablayout!!.getTabAt(0)!!.icon = about
                                mBinding!!.tablayout!!.getTabAt(1)!!.icon = whatNewSelected
                                mBinding!!.tablayout!!.getTabAt(2)!!.icon = feedBack
                                //                                tabLayout.getTabAt(3).setIcon(policies);
                            }
                            2 -> {
                                mBinding!!.tablayout!!.getTabAt(0)!!.icon = about
                                mBinding!!.tablayout!!.getTabAt(1)!!.icon = whatNew
                                mBinding!!.tablayout!!.getTabAt(2)!!.icon = feedBackSelected
                                //                                tabLayout.getTabAt(3).setIcon(policies);
                            }
                        }//                            case 3: {
                        //                                tabLayout.getTabAt(0).setIcon(about);
                        //                                tabLayout.getTabAt(1).setIcon(whatNew);
                        //                                tabLayout.getTabAt(2).setIcon(feedBack);
                        ////                                tabLayout.getTabAt(3).setIcon(policiesSelected);
                        //                            }
                        //                            break;

                    }

                    override fun onTabUnselected(tab: TabLayout.Tab) {

                    }

                    override fun onTabReselected(tab: TabLayout.Tab) {

                    }

                })
            }

            override fun onFailure(call: Call<webkul.opencart.mobikul.model.sellerprofilemodel.SellerProfile>, t: Throwable) {
                t.printStackTrace()
            }
        }

        if (intent.hasExtra("id")) {
            SweetAlertBox().showProgressDialog(this@SellerProfile)
            RetrofitCallback.getSellerProfileCall(this@SellerProfile, intent.getStringExtra("id")?.toString()?:"",
                    RetrofitCustomCallback(sellerProfileCallback, this@SellerProfile))
        }
    }

    private fun initilizeFragment(sellerProfile: webkul.opencart.mobikul.model.sellerprofilemodel.SellerProfile?) {
        val about = About()
        val latestProducts = LatestProducts()
        val review = SellerProfileReviewFragment.getInstance(sellerProfile?.reviews)
        val policy = Policy()
        sellerProfile?.let { about.getSellerProfileData(it) }
        sellerProfile?.let { latestProducts.getSellerProfileData(it) }
        //sellerProfile?.let { review.getSellerProfileData(it) }
        if (intent.hasExtra("id")) {
            about.getSellerId(intent.getStringExtra("id")?.toString()?:"")
        }
        mFragmentArrayList!!.add(about)
        mFragmentArrayList!!.add(latestProducts)
        mFragmentArrayList!!.add(review)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        super.onCreateOptionsMenu(menu)
        super.menu = menu
        menu.findItem(R.id.action_bell).isVisible = false
        menu.findItem(R.id.search).isVisible = false
        menu.findItem(R.id.action_wishlist).isVisible = false
        menu.findItem(R.id.action_cart).isVisible = true
        return true
    }

    fun contactSeller(v: View) {
        if (shared.getBoolean("isLoggedIn", false)) {
            val dialog = Dialog(this@SellerProfile)
            dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog?.setContentView(R.layout.contact_seller)
            dialog?.show()
            val text1 = "<B>" + (dialog?.findViewById<View>(R.id.subject_heading) as TextView).text.toString() + "<B>" + "<font color=#FF2107>*</font>"
            (dialog?.findViewById<View>(R.id.subject_heading) as TextView).text = webkul.opencart.mobikul.helper.Utils.fromHtml(text1)
            val text2 = "<B>" + (dialog?.findViewById<View>(R.id.ask_heading) as TextView).text.toString() + "<B>" + "<font color=#FF2107>*</font>"
            (dialog?.findViewById<View>(R.id.ask_heading) as TextView).text = webkul.opencart.mobikul.helper.Utils.fromHtml(text2)
            val cancel = dialog?.findViewById<View>(R.id.btn_cancel) as TextView
            dialog?.setTitle(null)
            cancel.setOnClickListener { dialog?.dismiss() }
            val apply = dialog?.findViewById<View>(R.id.btn_apply) as TextView
            apply.setOnClickListener { onContactSeller(dialog!!) }
        } else {
            val alert = AlertDialog.Builder(this@SellerProfile)
            alert.setNegativeButton(resources.getString(android.R.string.ok)) { dialog, which -> dialog.dismiss() }
            try {
                alert.setMessage(responseObject.getString("text_login")).show()
            } catch (e: JSONException) {
                e.printStackTrace()
            }

        }
    }

    fun onContactSeller(dialog: Dialog) {

        val subjectET = dialog.findViewById<EditText>(R.id.subject)
        val subject = subjectET.text.toString().trim { it <= ' ' }

        val askET = dialog.findViewById<EditText>(R.id.ask)
        val ask = askET.text.toString().trim { it <= ' ' }

        var isFormValidated = true

        if (subject.matches("".toRegex())) {
            subjectET.error = getString(R.string.your_subject) + " " + resources.getString(R.string.is_require_text)
            isFormValidated = false
        }

        if (ask.matches("".toRegex())) {
            askET.error = getString(R.string.this_field) + " " + resources.getString(R.string.is_require_text)
            isFormValidated = false
        }

        if (isFormValidated) {
            submitYourQuestion(dialog, subject, ask)
        }
    }

    private fun submitYourQuestion(dialog: Dialog, subject: String, ask: String) {
        val contactSeller = object : Callback<BaseModel> {
            override fun onResponse(call: Call<BaseModel>, response: Response<BaseModel>) {

            }

            override fun onFailure(call: Call<BaseModel>, t: Throwable) {

            }
        }

        RetrofitCallback.contactSeller(this, id!! + "", subject + "", ask + "",
                RetrofitCustomCallback(contactSeller, this))
    }

    override fun onMapReady(map: GoogleMap) {
        map.mapType = GoogleMap.MAP_TYPE_HYBRID
        if (ActivityCompat.checkSelfPermission(this,
                        android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return
        }
        map.isMyLocationEnabled = true
        map.isTrafficEnabled = true
        map.isIndoorEnabled = true
        map.isBuildingsEnabled = true
        map.uiSettings.isZoomControlsEnabled = true
        mGoogleMap = map
    }

    /* ********************************************************************
    * **************************** UNUSED METHOD ***********************
    * *******************************************************************/

    fun writeReview(v: View) {
        if (shared.getBoolean("isLoggedIn", false)) {
            val dialog = Dialog(this@SellerProfile)
            dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog?.setContentView(R.layout.custom_review_dialog_mp)
            dialog?.show()

            val text1 = "<B>" + (dialog?.findViewById<View>(R.id.nameHeading) as TextView).text.toString() + "<B>" + "<font color=#FF2107>*</font>"
            (dialog?.findViewById<View>(R.id.nameHeading) as TextView).text = webkul.opencart.mobikul.helper.Utils.fromHtml(text1)

            val text2 = "<B>" + (dialog?.findViewById<View>(R.id.cmtHeading) as TextView).text.toString() + "<B>" + "<font color=#FF2107>*</font>"
            (dialog?.findViewById<View>(R.id.cmtHeading) as TextView).text = webkul.opencart.mobikul.helper.Utils.fromHtml(text2)

            val ratePoints = dialog?.findViewById<View>(R.id.feedprice) as RatingBar
            ratePoints.stepSize = 1f

            ratePoints.onRatingBarChangeListener = RatingBar.OnRatingBarChangeListener { ratingBar, rating, fromUser -> mCurrentRating[0] = rating.toString() + "" }

            val feedvalue = dialog?.findViewById<View>(R.id.feedvalue) as RatingBar
            feedvalue.stepSize = 1f

            feedvalue.onRatingBarChangeListener = RatingBar.OnRatingBarChangeListener { ratingBar, rating, fromUser -> mCurrentRating[1] = rating.toString() + "" }

            val feedquality = dialog?.findViewById<View>(R.id.feedquantity) as RatingBar
            feedquality.stepSize = 1f

            feedquality.onRatingBarChangeListener = RatingBar.OnRatingBarChangeListener { ratingBar, rating, fromUser -> mCurrentRating[2] = rating.toString() + "" }
            val cancel = dialog?.findViewById<TextView>(R.id.btn_cancel)
            dialog?.setTitle(null)
            cancel?.setOnClickListener { dialog?.dismiss() }
            val apply = dialog?.findViewById<TextView>(R.id.btn_apply)
            apply?.setOnClickListener { onReviewSubmit(dialog!!) }
        } else {
            val alert = AlertDialog.Builder(this@SellerProfile)
            alert.setNegativeButton(resources.getString(android.R.string.ok)) { dialog, which -> dialog.dismiss() }
            try {
                alert.setMessage(responseObject.getString("text_login")).show()
            } catch (e: JSONException) {
                e.printStackTrace()
            }

        }
    }

    fun onReviewSubmit(dialog: Dialog) {
        val userNameET = dialog.findViewById<EditText>(R.id.user_name)
        val userName = userNameET.text.toString().trim { it <= ' ' }
        val cmtET = dialog.findViewById<EditText>(R.id.cmt)
        val cmt = cmtET.text.toString().trim { it <= ' ' }
        var isFormValidated = true

        if (userName.matches("".toRegex())) {
            userNameET.error = this.getString(R.string.name) + " " + resources.getString(R.string.is_require_text)
            isFormValidated = false
        }

        if (cmt.matches("".toRegex())) {
            cmtET.error = this.getString(R.string.comment) + " " + resources.getString(R.string.is_require_text)
            isFormValidated = false
        }

        if (isFormValidated) {
            //submitYourReview(dialog, userName, cmt, mCurrentRating)
        }
    }
    private fun submitYourReview(dialog: Dialog, username: String, cmt: String, rating: Array<String>) {
        val writeAReviewCallback = object : Callback<SellerWriteAReview> {
            override fun onResponse(call: Call<SellerWriteAReview>, response: Response<SellerWriteAReview>) {
                SweetAlertBox.sweetAlertDialog!!.dismissWithAnimation()
                if (response.body()!!.data != null) {
                    MakeToast().shortToast(this@SellerProfile, response.body()!!.data)
                }
            }

            override fun onFailure(call: Call<SellerWriteAReview>, t: Throwable) {
                SweetAlertBox.sweetAlertDialog!!.dismissWithAnimation()
            }
        }
        if (id != null) {
            SweetAlertBox().showProgressDialog(this@SellerProfile)
            RetrofitCallback.getSellerWriteAReviewCall(this@SellerProfile, id + "",
                    username, cmt, rating[0], rating[1], rating[2],
                    RetrofitCustomCallback(writeAReviewCallback, this@SellerProfile))
            dialog.dismiss()
        }
    }



}

