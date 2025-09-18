package webkul.opencart.mobikul

import android.Manifest
import android.annotation.SuppressLint
import android.app.*
import android.app.ActionBar.LayoutParams
import android.content.*
import android.content.pm.PackageManager
import android.database.Cursor
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.LayerDrawable
import android.net.Uri
import android.os.*
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.text.*
import android.util.Log
import android.view.*
import android.view.View.TEXT_ALIGNMENT_CENTER
import android.webkit.MimeTypeMap
import android.webkit.WebView
import android.widget.*
import android.widget.AdapterView.OnItemSelectedListener
import androidx.annotation.RequiresApi
import androidx.appcompat.content.res.AppCompatResources
import androidx.appcompat.widget.Toolbar
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.text.HtmlCompat
import androidx.databinding.DataBindingUtil
import cn.pedant.SweetAlert.SweetAlertDialog
import com.google.android.material.snackbar.Snackbar
import com.google.ar.core.ArCoreApk
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.mobikul.activity_view_simple_product.*
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.adapter.SimilarProductAdapter
import webkul.opencart.mobikul.adapterModel.SimiliarProductsAdapterModel
import webkul.opencart.mobikul.adapterModel.ViewProductSimpleBannerAdapterModel
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.callback.WishListStatus
import webkul.opencart.mobikul.databinding.*
import webkul.opencart.mobikul.handlers.ViewProductSimpleHandler
import webkul.opencart.mobikul.helper.*
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.model.fileupload.FileUpload
import webkul.opencart.mobikul.model.getproduct.Discount
import webkul.opencart.mobikul.model.getproduct.ProductDetail
import webkul.opencart.mobikul.model.getproduct.RelatedProduct
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.offline.database.DataBaseHandler
import webkul.opencart.mobikul.roomdatabase.AppDataBaseController
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.utils.Validation
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
Webkul Software. *
@Mobikul
@OpencartMobikul
@author Webkul
@copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
@license https://store.webkul.com/license.html
 */
open class ViewProductSimple : BaseActivity(), WishListStatus {

    lateinit var customOptnList: ArrayList<CustomoptionData>
    var productDetail: ProductDetail? = null
    var INTENTCHECK = 100
    var productOptionValueId: Int = 0
    var radioProductOptionValueId: Int = 0
    internal var productImageArr: JSONArray? = null
    internal var checkBoxList = ArrayList<MultiOptionData>()
    internal lateinit var fileJSONArr: JSONArray
    internal var productData: ProductData? = null
    internal lateinit var productPrice: TextView
    internal var inputByUser = JSONObject()
    var optionsObj = JSONObject()
    internal var checkedList = HashMap<String, String>()
    internal var minuteCurrent = 0
    internal var hourCurrent = 0
    internal var minuteCurrent2 = 0
    internal var hourCurrent2 = 0
    internal var isOkayClicked: Boolean = false
    internal lateinit var dateAndTime: Array<String>
    internal lateinit var imageUrls: Array<String?> // images contained in banner
    private var spinnerIdList: ArrayList<Int>? = null
    private var extras: Bundle? = null
    private var pager: androidx.viewpager.widget.ViewPager? = null
    private lateinit var dotList: Array<ImageView?>
    private var dotImage: ImageView? = null
    private var layoutContainer: RelativeLayout? = null
    private var currentRating: String? = null
    private var uri: Uri? = null
    private var fileSelectedTV: TextView? = null
    private var fileCode: String? = null
    private var mOfflineDataBaseHandler: DataBaseHandler? = null
    var mBinding: ActivityViewSimpleProductBinding? = null
    private var mHandler: ViewProductSimpleHandler? = null
    private var writeProductReview: Callback<BaseModel>? = null
    private var oldQty:String = "1"
    private var REQUEST_GET_SINGLE_FILE: Int? = 2

    override fun onResume() {
        if (itemCart != null) {
            try {
                val customerDataShared = getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Context.MODE_PRIVATE)
                val icon = itemCart!!.icon as LayerDrawable
                Log.d("UpdateCartICon", "====>" + customerDataShared.getString("cartItems", "0"))
                customerDataShared.getString("cartItems", "0")?.let { Utils.setBadgeCount(this, icon, it) }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        super.onResume()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        super.onOptionsItemSelected(item)
        val id = item.itemId
        if (id == android.R.id.home) {
            val configSharedPref = getSharedPreferences("configureView", Context.MODE_PRIVATE)
            if (!configSharedPref!!.getBoolean("isMainCreated", false)) {
                launchActivity((application as MobikulApplication).getMainActivity(), { addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP) })
            } else {
                onBackPressed()
            }
            return true
        }
        return true
    }

    override fun onBackPressed() {
        super.onBackPressed()
        if (intent.hasExtra("isNotification")) {
            launchActivity((application as MobikulApplication).getMainActivity(), { addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP) })
        } else {
            overridePendingTransition(R.anim.nothing, R.anim.fadeout)
            this.finish()
        }
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.action_bell).isVisible = false
        return super.onPrepareOptionsMenu(menu)
    }

    @SuppressLint("SimpleDateFormat")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setLocale()
        AR_SUPPORT = false
        extras = intent.extras
        if (extras != null) {
            try {
                productId = Integer.parseInt(extras!!.getString("idOfProduct").toString())
                FirebaseCustomEvents.sendViewItemEvent(this, productId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        isOnline()
        mOfflineDataBaseHandler = DataBaseHandler(this)
        if (!isInternetAvailable) {
            mHandler = ViewProductSimpleHandler(this@ViewProductSimple, this@ViewProductSimple)
            val databaseCursor = mOfflineDataBaseHandler!!.selectFromOfflineDB("getProduct", productId.toString() + "")
            if (databaseCursor != null && databaseCursor.count != 0) {
                databaseCursor.moveToFirst()
                val responseData = databaseCursor.getString(0)
                databaseCursor.close()
                mBinding = DataBindingUtil.setContentView(this, R.layout.activity_view_simple_product)
                setToolbar(mBinding?.toolbar?.findViewById(R.id.toolbar), extras?.getString("nameOfProduct", "NULL"), true)
                productPrice = mBinding!!.productPrice
                @SuppressLint("SimpleDateFormat")
                val df = SimpleDateFormat("yyyy-MM-dd HH:mm")
                val c = Calendar.getInstance()
                dateAndTime = df.format(c.time).split(" ".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                try {
                    inputByUser.put("options", optionsObj)
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
                fileJSONArr = JSONArray()
                layoutContainer = mBinding!!.layoutContainer
                mBinding!!.handler = mHandler
                productDetail = Gson().fromJson(responseData, ProductDetail::class.java)
                setProductData(mBinding!!.rgDeliverySlot, productDetail)
            } else
                showDialog(this)
        } else {
            mBinding = DataBindingUtil.setContentView(this, R.layout.activity_view_simple_product)
            hideSoftKeyboard(mBinding!!.root)
            mHandler = ViewProductSimpleHandler(this@ViewProductSimple, this@ViewProductSimple)
            mBinding?.handler = mHandler
            setToolbar(mBinding!!.toolbar!!.findViewById<View>(R.id.toolbar) as Toolbar, Html.fromHtml(extras!!.getString("nameOfProduct")).toString(), true)
            val drop = AppCompatResources.getDrawable(this, R.drawable.right_arrow)
            val description = mBinding!!.descriptionTv
            val feature = mBinding!!.featureTv
            description!!.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, drop, null)
            feature!!.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, drop, null)
            productPrice = mBinding!!.productPrice
            val df = SimpleDateFormat("yyyy-MM-dd HH:mm")
            val c = Calendar.getInstance()
            dateAndTime = df.format(c.time).split(" ".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
            try {
                inputByUser.put("options", optionsObj)
            } catch (e: JSONException) {
                e.printStackTrace()
            }
            fileJSONArr = JSONArray()
            layoutContainer = mBinding?.layoutContainer!!
            getbinding()?.addYourReviewTxt?.paintFlags = getbinding()?.addYourReviewTxt?.paintFlags!! or Paint.UNDERLINE_TEXT_FLAG
            layoutContainer?.visibility = View.GONE
            makeApiCall()
        }
        writeProductReview = object : Callback<BaseModel> {
            override fun onResponse(call: Call<BaseModel>, response: Response<BaseModel>) {
                SweetAlertBox.dissmissSweetAlertBox()
                try {
                    if (response.body()!!.error == 0) {
                        dialog?.dismiss()
                        MakeToast().shortToast(this@ViewProductSimple, response.body()!!.message)
                    } else {
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            override fun onFailure(call: Call<BaseModel>, t: Throwable) {
                SweetAlertBox.dissmissSweetAlertBox()
            }
        }
        /*mBinding?.let {
            it.optionLayout.qty.addTextChangedListener(object : TextWatcher{
                override fun afterTextChanged(s: Editable?) {
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    try {
                        if (it.optionLayout.qty.text.trim().toString().equals("")) {
                            it.optionLayout.qty.setText(oldQty)
                            it.optionLayout.data?.minimum = oldQty
                        } else if (Integer.parseInt(it.optionLayout.qty.text.trim().toString()) >= 1) {
                            it.optionLayout.qty.setText(it.optionLayout.qty.text.trim().toString())
                            it.optionLayout.data?.minimum = it.optionLayout.qty.text.trim().toString()
                        }
                    } catch (ex: java.lang.Exception) {
                        ex.printStackTrace()
                        it.optionLayout.qty.setText(oldQty)
                        it.optionLayout.data?.minimum = oldQty
                    }

                }

            })
        }*/
        mayBeAREnable()
    }

    private fun makeApiCall() {
        var isComeFromSellerProfile = false
        if (AppSharedPreference.isHyperlocalEnable(this)) {
            isComeFromSellerProfile = intent.extras?.getBoolean("IS_REQ_FROM_SELLER_PAGE", false)?:false
        }
        val productDetailCallback = object : Callback<ProductDetail> {
            override fun onResponse(call: Call<ProductDetail>, response: Response<ProductDetail>) {
                if (response.body()?.error!! != 1) {
                    productDetail = response.body()
                    if (AppSharedPreference.isHyperlocalEnable(this@ViewProductSimple)) {
                        if (isComeFromSellerProfile) {
                            setProductData(mBinding!!.rgDeliverySlot, productDetail)
                        } else {
                            if (productDetail?.sellerId.equals("0")) {
                                val i = Intent(this@ViewProductSimple, (application as MobikulApplication).getMainActivity())
                                startActivity(i)
                                this@ViewProductSimple.finish()
                            } else {
                                val i = Intent(this@ViewProductSimple, (application as MobikulApplication).viewSellerProfile())
                                i.putExtra("productId", productId.toString())
                                i.putExtra("id", productDetail?.sellerId?.toString() ?: "")
                                startActivity(i)
                                this@ViewProductSimple.finish()
                            }
                        }
                    } else {
                        setProductData(mBinding!!.rgDeliverySlot, productDetail)
                    }
                } else {
                    val sweetAlertDialog = SweetAlertDialog(this@ViewProductSimple, SweetAlertDialog.WARNING_TYPE)
                    if (response.body()?.error == 1 && response.body()?.message != null) {
                        sweetAlertDialog.setTitleText(resources.getString(R.string.warning))
                                .setTitleText(resources.getString(R.string.warning))
                                .setContentText(response.body()?.message)
                                .setConfirmText(resources.getString(R.string.ok))
                                .setConfirmClickListener { sDialog ->
                                    sDialog.dismissWithAnimation()
                                    finish()
                                    launchActivity((application as MobikulApplication).getMainActivity()!!)
                                }
                                .show()
                    } else {
                        sweetAlertDialog.setTitleText(resources.getString(R.string.warning))
                                .setTitleText(resources.getString(R.string.warning))
                                .setContentText(resources.getString(R.string.something_went_wrong))
                                .setConfirmText(resources.getString(R.string.ok))
                                .setConfirmClickListener { sDialog ->
                                    sDialog.dismissWithAnimation()
                                    finish()
                                    launchActivity((application as MobikulApplication).getMainActivity()!!)
                                }
                                .show()
                    }
                    val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, webkul.opencart.mobikul.helper.Utils.deviceScreenWidth / 7)
                    params.setMargins(8, 8, 8, 8)
                    val confirmButton = sweetAlertDialog.findViewById<Button>(R.id.confirm_button)
                    val cancelButton = sweetAlertDialog.findViewById<Button>(R.id.cancel_button)
                    confirmButton.layoutParams = params
                    cancelButton.layoutParams = params
                    sweetAlertDialog.setCancelable(false)
                }
            }

            override fun onFailure(call: Call<ProductDetail>, t: Throwable) {
                t.printStackTrace()
            }
        }
        RetrofitCallback.getProductCall(this@ViewProductSimple, productId.toString(), if(isComeFromSellerProfile) "1" else null,
                RetrofitCustomCallback(productDetailCallback, this@ViewProductSimple))
    }

    private fun mayBeAREnable() {
        val availability = ArCoreApk.getInstance().checkAvailability(this)
        if (availability.isTransient) {
            Handler().postDelayed(object : Runnable {
                override fun run() {
                    mayBeAREnable()
                }

            }, 200)
        }
        if (availability.isSupported) {
            AR_SUPPORT = true
            mBinding?.arbtn?.visibility = View.VISIBLE
        }
        if (availability.isUnsupported) {
            AR_SUPPORT = false
            mBinding?.arbtn?.visibility = View.GONE
        }
    }

    fun showReview(view: View) {
        mBinding?.reviewLayout?.parent?.requestChildFocus(getbinding()?.reviewLayout, getbinding()?.reviewLayout)
        webkul.opencart.mobikul.helper.Utils.objectAnimator(getbinding()!!.reviewLayout)
    }

    private fun unSupportedDialog() {
        showSnackBar(resources.getString(R.string.ar_not_supported), Snackbar.LENGTH_INDEFINITE) {
            setActionTextColor(ContextCompat.getColor(this@ViewProductSimple, R.color.white))
            setAction(resources.getString(R.string.ok), object : View.OnClickListener {
                override fun onClick(v: View) {
                    dismiss()
                }
            })
        }
    }


    open fun setProductData(radioGroup: RadioGroup, productDetail: ProductDetail?) {
        if (productDetail?.isAr != null && productDetail.isAr!! && !AR_SUPPORT!!) {
            unSupportedDialog()
        }
        if (productDetail?.discounts!!.size > 0)
            setDiscount(productDetail.discounts!!)

        AppDataBaseController.setRecentViewedProduct(this, productDetail)

        getbinding()?.viewProductScrollView?.visibility = View.VISIBLE
        getbinding()?.viewProductProgressBar?.visibility = View.GONE
        getbinding()?.layoutContainer?.visibility = View.VISIBLE
        if (productDetail?.sellerName != null && productDetail.sellerName?.length ?: 0 > 1) {
            mBinding?.sellerDetails?.visibility = View.VISIBLE
            mBinding?.sellerName?.setText(productDetail?.sellerName)
            mBinding?.sellerName?.setOnClickListener {
                mMobikulApplication.viewSellerProfile()?.let { it1 -> launchActivity(it1, { putExtra("id", productDetail.sellerId) }) }
            }
        }
        mBinding!!.data = productDetail
        if (Validation.checkSpecialPrice(productDetail!!.special)) {
            mBinding!!.productPrice.textSize = 12f
            mBinding!!.productPrice.paintFlags = mBinding!!.productPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        }
        if (AppSharedPreference.isLogin(this)) {
            if (productDetail.reviewStatus?.equals("1")?:false) {
                mBinding?.reviewGuest?.visibility = View.VISIBLE
                mBinding?.reviewLayout?.visibility = View.VISIBLE
            } else {
                mBinding?.reviewGuest?.visibility = View.GONE
                mBinding?.reviewLayout?.visibility = View.GONE
                mBinding?.reviewContainer?.visibility = View.GONE
            }

        } else {
            if (productDetail.reviewGuest!!) {
                mBinding?.reviewGuest?.visibility = View.VISIBLE
                mBinding?.reviewLayout?.visibility = View.VISIBLE
            } else {
                mBinding?.reviewGuest?.visibility = View.GONE
                mBinding?.reviewLayout?.visibility = View.GONE
                mBinding?.reviewContainer?.visibility = View.GONE
            }
        }
        if (productDetail.minimum?.toInt()?:0 > 1) {
            mBinding?.minimumContainer?.visibility = View.VISIBLE
            mBinding?.minimumText?.text = getString(R.string.product_minimum) + " " + productDetail?.minimum
            oldQty = productDetail?.minimum!!
        }
        val wishlist = AppCompatResources.getDrawable(this, R.drawable.wishlishv3_product_page)
        mBinding?.wishlistTv?.setCompoundDrawablesRelativeWithIntrinsicBounds(wishlist, null, null, null)
        productDetail.let {
            if (it.wishlistStatus != null) {
                if (productDetail.wishlistStatus!!) {
                    mBinding?.wishlistTv?.text = getText(R.string.remove_from_wishlist)
                    mBinding?.wishlistTv?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(this,
                            R.drawable.wishlishv3_selected),
                            null, null, null)
                } else {
                    mBinding?.wishlistTv?.text = getText(R.string.add_to_wishlist)
                    mBinding?.wishlistTv?.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(this,
                            R.drawable.wishlishv3_product_page),
                            null, null, null)
                }
            }
        }
        val productOffline = GsonBuilder().create().toJson(productDetail)
        mOfflineDataBaseHandler?.updateIntoOfflineDB("getProduct", productOffline, productId.toString() + "")
        mBinding?.viewProductSimpleDetailLayout?.visibility = View.VISIBLE
        layoutContainer?.visibility = View.VISIBLE
        pager = mBinding?.bannerPager
        pager?.adapter = ImagePagerAdapterSimple()
        var layoutParams = LinearLayout.LayoutParams(
                webkul.opencart.mobikul.helper.Utils.deviceScreenWidth,
                webkul.opencart.mobikul.helper.Utils.deviceScreenWidth / 1)
        pager?.layoutParams = layoutParams
        loadBannerImages(productDetail.images!!.size, productDetail)
        if (productDetail.relatedProducts?.size!! != 0) {
            try {
                setSimilarProducts(productDetail.relatedProducts,
                        findViewById<View>(R.id.related_Product_ll) as LinearLayout)
            } catch (e: JSONException) {
                e.printStackTrace()
            }
        } else {
            mBinding?.relatedProductTv?.visibility = View.GONE
        }

        if (productDetail.reviewData?.reviews!!.size != 0) {
            var layoutBinding: ReviewLayoutBinding
            for (i in 0 until productDetail.reviewData!!.reviews!!.size) {
                layoutBinding = ReviewLayoutBinding.inflate(LayoutInflater.from(this@ViewProductSimple))
                layoutBinding.reviewMsg.text = productDetail.reviewData!!.reviews!![i].text
                layoutBinding.auther.text = productDetail.reviewData!!.reviews!![i].author
                layoutBinding.date.text = productDetail.reviewData!!.reviews!![i].dateAdded
                layoutBinding.ratingBar.rating = productDetail.reviewData!!.reviews!![i].rating!!.toFloat()
                getbinding()!!.reviewLayout.addView(layoutBinding.root)
            }
        } else {
            mBinding?.reviewContainer?.visibility = View.GONE
        }

        if (productDetail.options!!.size == 0) {
          //  mBinding?.requiredFieldTV?.visibility = View.GONE
            mBinding?.customOptionLLOuter?.visibility = View.GONE
        } else if (productDetail.options!!.size != 0) {
            customOptnList = ArrayList()
            spinnerIdList = ArrayList()
            val viewProductLayout = mBinding?.customOptionLL!!
            for (noOfCustomOpt in 0 until productDetail.options?.size!!) {
                customOptnList.add(CustomoptionData(productDetail.options!![noOfCustomOpt].name,
                        productDetail.options!![noOfCustomOpt].type,
                        productDetail.options!![noOfCustomOpt].required,
                        0.0, "", "",
                        productDetail.options!![noOfCustomOpt].optionId,
                        productId,
                        0.0,
                        productDetail.options!![noOfCustomOpt].productOptionId, productDetail.options!![noOfCustomOpt].value
                ))
                var newCustomOptionLabel = customOptnList[noOfCustomOpt].title
                val customOptionsName = TextView(this@ViewProductSimple)
                customOptionsName.textSize = 18f
                customOptionsName.setTextColor(Color.parseColor("#727272"))
                customOptionsName.setPadding(0, 15, 0, 15)
                //is affecting price if any custom option affect the price
                var isAffectingPrice: Boolean? = false
                if (customOptnList[noOfCustomOpt].isRequired?.let { Integer.parseInt(it) } == 1) {
                    newCustomOptionLabel += "<font color=\"#FF2107\">" + "*" + "</font></small></i>"
                }

                if (customOptnList[noOfCustomOpt].unformatedDefaultPrice != 0.0) {
                    isAffectingPrice = true
                }
                if (isAffectingPrice!!) {
                    var formattedDefaultPrice = customOptnList[noOfCustomOpt].formatedDefaultPrice
                    if (customOptnList[noOfCustomOpt].priceType != "fixed") {
                        var price = productData!!.price
                        val unformatedDefaultPrice = customOptnList[noOfCustomOpt].unformatedDefaultPrice
                        val pattern = productData!!.priceFormat.pattern
                        val precision = productData!!.priceFormat.precision
                        price = price!! * unformatedDefaultPrice!! / 100
                        val precisionFormat = "%." + precision + "f"
                        val formatedPrice = String.format(precisionFormat, price)
                        val newPattern = pattern.replace("%s".toRegex(), formatedPrice)
                        formattedDefaultPrice = newPattern
                        newCustomOptionLabel += " +$formattedDefaultPrice"
                    } else {
                        newCustomOptionLabel += "  +$formattedDefaultPrice"
                    }
                }
                customOptnList[noOfCustomOpt].isRequired?.let {
                    if (it.equals("1"))
                        newCustomOptionLabel += "<font color='#FF2107'>*</font>"
                }
                customOptionsName.setText(HtmlCompat.fromHtml(newCustomOptionLabel?.toString()?:"", HtmlCompat.FROM_HTML_MODE_LEGACY))
                customOptionsName.setPadding(0, 10, 0, 10)
                viewProductLayout.addView(customOptionsName)
                /*************************************** field ******** AREA ******* text  */
                if (customOptnList[noOfCustomOpt].type == "text" || customOptnList[noOfCustomOpt].type == "textarea") {
                    val editTextView = EditText(this@ViewProductSimple)
                    editTextView.setPadding(15, 15, 15, 15)
                    if (android.os.Build.VERSION.SDK_INT >= 21) {
                        editTextView.setBackgroundDrawable(resources.getDrawable(R.drawable.border, theme))
                    } else {
                        val drawable = AppCompatResources.getDrawable(this, R.drawable.border)
                        editTextView.setBackgroundDrawable(drawable)

                    }
                    if (customOptnList[noOfCustomOpt].type == "text")
                        editTextView.setSingleLine()
                    val id = View.generateViewId()
                    editTextView.id = id
                    customOptnList[noOfCustomOpt].id = id
                    viewProductLayout.addView(editTextView)
                }

                /* ************************************* FILE *************************************** */

                if (customOptnList[noOfCustomOpt].type == "file") {
                    val child = CustomOptionFileViewBinding.inflate(layoutInflater)
                    val idOfFileNameTV = View.generateViewId()
                    fileSelectedTV = child.fileSelectedTV
                    fileSelectedTV!!.id = idOfFileNameTV
                    val browseButton = child.browseButton
                    browseButton.tag = customOptnList[noOfCustomOpt].productOptionId + "/" + idOfFileNameTV
                    Log.d("id used", "" + idOfFileNameTV)
                    customOptnList[noOfCustomOpt].associatedId = idOfFileNameTV
                    browseButton.setOnClickListener {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            if (ContextCompat.checkSelfPermission(this@ViewProductSimple,
                                            Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                                ActivityCompat.requestPermissions(this@ViewProductSimple, arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 1)
                            } else {
                                intentToFileExplorer()
                            }
                        } else {
                            intentToFileExplorer()
                        }
                    }
                    viewProductLayout.addView(child.root)
                }

                /************************************************  DROPDOWN   */
                if (customOptnList[noOfCustomOpt].type == "select") {
                    val SpinnerOptions = ArrayList<String>()
                    SpinnerOptions.add(resources.getString(R.string._please_select_))
                    val spinnerList = ArrayList<MultiOptionData>()
                    spinnerList.add(MultiOptionData(-1, 0.0, "fixed"))
                    for (i in 0 until productDetail.options!![noOfCustomOpt].productOptionValue!!.size) {
                        var optionString: String? = null
                        if (!productDetail.options!![noOfCustomOpt].productOptionValue!![i].price!!.equals("false", ignoreCase = true)
                                && productDetail.options!![noOfCustomOpt].productOptionValue!![i].price?.length?:0 > 1) {
                            optionString = productDetail.options!![noOfCustomOpt].productOptionValue!![i].name + "("+
                                    productDetail.options!![noOfCustomOpt].productOptionValue!![i].pricePrefix + productDetail.options!![noOfCustomOpt].productOptionValue!![i].price + ")"
                        } else {
                            optionString = productDetail.options!![noOfCustomOpt].productOptionValue!![i].name
                        }

                        spinnerList.add(MultiOptionData(Integer.parseInt(productDetail.options!![noOfCustomOpt].productOptionValue!![i].productOptionValueId!!),
                                0.0, ""))
                        SpinnerOptions.add(optionString!!)
                    }

                    var spinnerArrayAdapter: ArrayAdapter<String>? = null
                    spinnerArrayAdapter = ArrayAdapter(this@ViewProductSimple, android.R.layout.simple_spinner_dropdown_item, SpinnerOptions)
                    val spinner = Spinner(this@ViewProductSimple)
                    val view = View(this@ViewProductSimple)
                    layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                    val params = LinearLayout.LayoutParams(6, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                    if (android.os.Build.VERSION.SDK_INT >= 21) {
                        spinner.setBackgroundDrawable(resources.getDrawable(R.drawable.border))
                        view.setBackgroundDrawable(resources.getDrawable(R.drawable.red_button_background, theme))
                    } else {
                        val drawable = AppCompatResources.getDrawable(this, R.drawable.border)
                        val drawable1 = AppCompatResources.getDrawable(this, R.drawable.border)

                        view.setBackgroundDrawable(drawable)
                        spinner.setBackgroundDrawable(drawable1)

                    }
                    view.layoutParams = params
                    val spinnerParms = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 9f)
                    spinner.layoutParams = spinnerParms
                    val layout = LinearLayout(this@ViewProductSimple)
                    layout.orientation = LinearLayout.HORIZONTAL
                    layout.layoutParams = layoutParams
                    //                    layout.addView(view);
                    layout.addView(spinner)
                    val id = View.generateViewId()
                    spinner.id = id
                    customOptnList[noOfCustomOpt].id = id
                    customOptnList[noOfCustomOpt].multiOptionListList = spinnerList
                    spinnerIdList!!.add(id)
                    spinner.adapter = spinnerArrayAdapter
                    spinner.setSelection(0, false)
                    spinner.onItemSelectedListener = object : OnItemSelectedListener {
                        override fun onItemSelected(parentView: AdapterView<*>, selectedItemView: View, position: Int, id: Long) {
                            productOptionValueId = spinnerList[position].optionTypeId
                            println(" >>>>>>>>>>>>>>>>>>  "+noOfCustomOpt+" >>>>>>>>>>>>>>>  "+productOptionValueId)
                            mHandler!!.getSpinnerProductId(noOfCustomOpt, productOptionValueId)
                        }

                        override fun onNothingSelected(parentView: AdapterView<*>) {
                            productOptionValueId = spinnerList[0].optionTypeId
                            mHandler!!.getSpinnerProductId(noOfCustomOpt, productOptionValueId)
                        }
                    }
                    viewProductLayout.addView(layout)
                }

                /************************************************ Radio-COLOR  */
//                if (customOptnList[noOfCustomOpt].type == "radio" && productDetail.options!![noOfCustomOpt].name == "Color") {
//                    val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.FILL_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
//                    params.topMargin = 3
//                    params.bottomMargin = 3
//                    val linearLayout = LinearLayout(this@ViewProductSimple)
//                    linearLayout.orientation = LinearLayout.HORIZONTAL
//                    linearLayout.layoutParams = params
//                    val rg = RadioGroup(this@ViewProductSimple)//create the RadioGroup
//                    val id = View.generateViewId()
//                    rg.id = id
//                    customOptnList[noOfCustomOpt].id = id
//                    linearLayout.id = id
//                    val radioList = ArrayList<MultiOptionData>()
//                    radioList.add(MultiOptionData(-1, 0.0, "fixed"))
//                    customOptnList[noOfCustomOpt].multiOptionListList = radioList
//                    val circleImageViewHashMap = HashMap<Int, ImageView>()
//                    val profileBackground = AppCompatResources.getDrawable(this, R.drawable.custom_option_rectangle)
//                    val profileBackgroundSelect = AppCompatResources.getDrawable(this, R.drawable.select_image_option_color)
//                    for (i in 0 until productDetail.options!![noOfCustomOpt].productOptionValue!!.size) {
//                        val circleImageView = ImageView(this@ViewProductSimple)
//                        circleImageView.id = View.generateViewId()
//                        circleImageView.background = profileBackground
//                        val imageParams = LinearLayout.LayoutParams(webkul.opencart.mobikul.helper.Utils.deviceScreenWidth / 8,
//                                webkul.opencart.mobikul.helper.Utils.deviceScreenWidth / 8)
//                        imageParams.setMargins(10, 0, 10, 0)
//                        circleImageView.setPadding(10, 10, 10, 10)
//                        circleImageView.layoutParams = imageParams
//                        val params2 = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
//                        params2.setMargins(10, 10, 10, 0)
//                        if (productDetail.options!![noOfCustomOpt].productOptionValue!![i].image!!.length > 1) {
//                            Glide.with(applicationContext)
//                                    .load(productDetail.options!![noOfCustomOpt].productOptionValue!![i].image)
//                                    .override(70, 70)
//                                    .into(circleImageView)
//                        }
//                        circleImageView.tag = productDetail.options!![noOfCustomOpt].productOptionValue!![i].productOptionValueId
//                        linearLayout.addView(circleImageView, i)
//                        circleImageViewHashMap[i] = circleImageView
//                        circleImageView.setOnClickListener { view ->
//                            for (i in 0 until circleImageViewHashMap.size) {
//                                circleImageViewHashMap[i]!!.setBackground(profileBackground)
//                            }
//                            val circleImageView1 = view as ImageView
//                            circleImageView1.background = profileBackgroundSelect
//                            mHandler!!.getRadioProductId(noOfCustomOpt, Integer.parseInt(view.getTag().toString()))
//                        }
//                    }
//                    viewProductLayout.addView(linearLayout, params)
//                }
                ////////////////////////////////////-----------------RADIO----------////////////////////////////////////
                //                &&!productDetail.getOptions().get(noOfCustomOpt).getName().equals("Color")

                if (customOptnList[noOfCustomOpt].type == "radio") {
                    val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.FILL_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                    params.topMargin = 3
                    params.bottomMargin = 3
                    val linearLayout = LinearLayout(this@ViewProductSimple)
                    linearLayout.orientation = LinearLayout.HORIZONTAL
                    linearLayout.layoutParams = params
                    val rg = RadioGroup(this@ViewProductSimple)//create the RadioGroup
                    val id = View.generateViewId()
                    rg.id = id
                    customOptnList[noOfCustomOpt].id = id
                    linearLayout.id = id
                    val radioList = ArrayList<MultiOptionData>()
                    radioList.add(MultiOptionData(-1, 0.0, "fixed"))
                    customOptnList[noOfCustomOpt].multiOptionListList = radioList
                    for (i in 0 until productDetail.options!![noOfCustomOpt].productOptionValue!!.size) {
                        val rb = RadioButton(this@ViewProductSimple)
                        rg.addView(rb, params)
                        rb.id = View.generateViewId()
                        rb.setTextColor(Color.parseColor("#626262"))
                        rb.layoutParams = params
                        rb.tag = productDetail.options!![noOfCustomOpt].productOptionValue!![i].productOptionValueId
                        radioList.add(MultiOptionData(Integer.parseInt(productDetail.options!![noOfCustomOpt].productOptionValue!![i].productOptionValueId!!), 0.0, ""))
                        if (!productDetail.options!![noOfCustomOpt].productOptionValue!![i].price!!.equals("false", ignoreCase = true) &&
                                productDetail.options!![noOfCustomOpt].productOptionValue!![i].price?.length?:0 > 1) {
                            val optionString = (productDetail.options!![noOfCustomOpt].productOptionValue!![i].name
                                    + "("+productDetail.options!![noOfCustomOpt].productOptionValue!![i].pricePrefix  + productDetail.options!![noOfCustomOpt].productOptionValue!![i].price + ")")
                            rb.text = optionString
                        } else {
                            val optionString = productDetail.options!![noOfCustomOpt].productOptionValue!![i].name
                            rb.text = optionString
                        }
                    }

                    rg.setOnCheckedChangeListener { group, checkedId ->
                        val id = findViewById<View>(checkedId).tag as String
                        radioProductOptionValueId = Integer.parseInt(id)
                        mHandler!!.getRadioProductId(noOfCustomOpt, radioProductOptionValueId)
                        //
                    }
                    viewProductLayout.addView(rg, params)
                }
                /***********************************CheckBox  */

                if (customOptnList[noOfCustomOpt].type == "checkbox" || customOptnList[noOfCustomOpt].type == "multiple") {
                    for (i in 0 until productDetail.options!![noOfCustomOpt].productOptionValue!!.size) {
                        val chk = CheckBox(this@ViewProductSimple)
                        val id = View.generateViewId()
                        chk.id = id
                        chk.setTextColor(Color.parseColor("#626262"))
                        val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.FILL_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                        params.topMargin = 3
                        params.bottomMargin = 3
                        chk.tag = productDetail.options!![noOfCustomOpt].productOptionValue!![i].productOptionValueId
                        checkBoxList.add(MultiOptionData(id, Integer.parseInt(productDetail.options!![noOfCustomOpt].productOptionValue!![i].productOptionValueId!!),
                                Integer.parseInt(productDetail.options!![noOfCustomOpt].productOptionValue!![i].productOptionValueId!!),
                                0.0, productDetail.options!![noOfCustomOpt].productOptionValue!![i].price))

                        chk.setOnCheckedChangeListener { buttonView, isChecked ->
                            val id = buttonView.tag as String

                            if (isChecked) {
                                checkedList[id] = id
                                mHandler!!.getChecklist(checkedList)
                            } else {
                                checkedList.remove(id)
                                mHandler!!.clearCheckList(id)
                            }
                            Log.d("checked", checkedList.toString() + "")
                        }

                        if (!productDetail.options!![noOfCustomOpt].productOptionValue!![i].price!!.equals("false", ignoreCase = true)
                                && productDetail.options!![noOfCustomOpt].productOptionValue!![i].price?.length?:0 > 1) {
                            val optionString = productDetail.options!![noOfCustomOpt].productOptionValue!![i].name +
                                    "("+ productDetail.options!![noOfCustomOpt].productOptionValue!![i].pricePrefix+ productDetail.options!![noOfCustomOpt].productOptionValue!![i].price + ")"
                            chk.text = optionString
                        } else {
                            val optionString = productDetail.options!![noOfCustomOpt].productOptionValue!![i].name
                            chk.text = optionString
                        }

                        viewProductLayout.addView(chk, params)
                    }
                }

                /******************************************date */
                if (customOptnList[noOfCustomOpt].type == "date") {
                    val myCalendar = Calendar.getInstance()
                    val child = CustomOptionDateViewBinding.inflate(layoutInflater)
                    val dateEditText1 = child.dateET
                    val id = View.generateViewId()
                    dateEditText1.id = id
                    dateEditText1.setText("  " + customOptnList[noOfCustomOpt].value?.toString()?:"")
                    customOptnList[noOfCustomOpt].id = id
                    val addDate = child.addDateImg
                    val drawable1 = AppCompatResources.getDrawable(this, R.drawable.ic_plus)
                    addDate.setImageDrawable(drawable1)
                    dateEditText1.tag = customOptnList[noOfCustomOpt]
                    val resetBtn = child.resetBtn
                    resetBtn.id = View.generateViewId()
                    resetBtn.tag = id
                    resetBtn.setOnClickListener { v ->
                        val resetDate = findViewById<View>(v.tag as Int) as EditText
                        resetDate.setText("Select Date")
                    }

                    val date1 = DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                        myCalendar.set(Calendar.YEAR, year)
                        myCalendar.set(Calendar.MONTH, monthOfYear)
                        myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                        val myFormat = "yyyy-MM-dd"
                        val sdf = SimpleDateFormat(myFormat, Locale.US)
                        if (isOkayClicked) {
                            dateEditText1.setText(sdf.format(myCalendar.time))
                        }
                        isOkayClicked = false
                    }

                    addDate.setOnClickListener {
                        val mDate = DatePickerDialog(this@ViewProductSimple,
                                /*R.style.AlertDialogTheme,*/
                                null, myCalendar.get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
                                myCalendar.get(Calendar.DAY_OF_MONTH))
                        mDate.setCancelable(true)
                        mDate.setCanceledOnTouchOutside(true)
                        mDate.setButton(DialogInterface.BUTTON_POSITIVE, "OK") { dialog, which ->
                            if (which == DialogInterface.BUTTON_POSITIVE) {
                                isOkayClicked = true
                                val datePicker = mDate
                                        .datePicker
                                date1.onDateSet(datePicker,
                                        datePicker.year,
                                        datePicker.month,
                                        datePicker.dayOfMonth)
                            }
                        }

                        mDate.setButton(DialogInterface.BUTTON_NEGATIVE, "Cancel") { dialog, which ->
                            if (which == DialogInterface.BUTTON_NEGATIVE) {
                                dialog.cancel()
                                isOkayClicked = false
                            }
                        }
                        mDate.show()
                    }
                    viewProductLayout.addView(child.root)
                }

//						/***********************************dateTime**************************************************/

                if (customOptnList[noOfCustomOpt].type == "datetime") {
                    var dateTime = arrayOf("", "")
                    customOptnList[noOfCustomOpt].value?.let {
                        if (it.contains(" "))
                            dateTime[0] = it.split(" ")[0]
                            dateTime[1] = it.split(" ")[1]
                    }
                    val density = resources.displayMetrics.density
                    val px = 120 * density
                    val dateLayput = LinearLayout(this@ViewProductSimple)
                    dateLayput.orientation = LinearLayout.HORIZONTAL
                    val LLParams = LayoutParams(
                            LayoutParams.MATCH_PARENT,
                            LayoutParams.MATCH_PARENT)
                    dateLayput.layoutParams = LLParams
                    val myCalendar = Calendar.getInstance()
                    val dateEditText1 = EditText(this@ViewProductSimple)
                    dateEditText1.setSingleLine()
                    val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                    params.setMargins(0, 0, 0, 16)
                    dateEditText1.layoutParams = params
                    dateEditText1.inputType = InputType.TYPE_NULL
                    dateEditText1.isFocusable = false
                    dateEditText1.textAlignment = TEXT_ALIGNMENT_CENTER
                    dateEditText1.setPadding(12, 12, 12, 12)
                    dateEditText1.setText(dateTime[0])
                    dateLayput.addView(dateEditText1)
                    val id = View.generateViewId()
                    val id2 = View.generateViewId()
                    dateEditText1.id = id
                    customOptnList[noOfCustomOpt].id = id
                    customOptnList[noOfCustomOpt].associatedId = id2
                    viewProductLayout.addView(dateLayput)
                    val child = CustomOptionTimeViewBinding.inflate(layoutInflater)
                    val timeLayput = LinearLayout(this@ViewProductSimple)
                    timeLayput.orientation = LinearLayout.HORIZONTAL
                    child.addDateImg.visibility = View.GONE
                    timeLayput.layoutParams = LLParams
                    val timeEditText1 = child.timeET
                    timeEditText1.id = id2
//                    timeEditText1.background = ContextCompat.getDrawable(this, R.drawable.border)
                    dateEditText1.background = ContextCompat.getDrawable(this, R.drawable.border)
                    timeEditText1.setText(dateTime[1])
                    val resetDateTimeBtn = child.resetBtn
                    resetDateTimeBtn.id = View.generateViewId()
                    resetDateTimeBtn.setText(R.string.reset)
                    val dateAndTimeIds = id.toString() + "/" + id2
                    resetDateTimeBtn.tag = dateAndTimeIds
                    val mcurrentTime = Calendar.getInstance()
                    hourCurrent2 = mcurrentTime.get(Calendar.HOUR_OF_DAY)
                    minuteCurrent2 = mcurrentTime.get(Calendar.MINUTE)
                    val date1 = DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                        myCalendar.set(Calendar.YEAR, year)
                        myCalendar.set(Calendar.MONTH, monthOfYear)
                        myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                        val myFormat = "yyyy-MM-dd"
                        val sdf = SimpleDateFormat(myFormat, Locale.US)
                        //if (isOkayClicked) {
                            dateEditText1.setText(sdf.format(myCalendar.time))
                        //}
                        isOkayClicked = false
                        if (timeEditText1.text.toString() == "") {
                            val hour = hourCurrent2
                            val minute = minuteCurrent2
                            val mTimePicker: TimePickerDialog
                            val timeListener = TimePickerDialog.OnTimeSetListener { timePicker, selectedHour, selectedMinute ->
                                //if (isOkayClicked)
                                    timeEditText1.setText(selectedHour.toString() + ":" + selectedMinute)
                                isOkayClicked = false
                                hourCurrent2 = selectedHour
                                minuteCurrent2 = selectedMinute
                            }
                            mTimePicker = TimePickerDialog(this@ViewProductSimple,
                                    /*R.style.AlertDialogTheme,*/
                                    timeListener, hour, minute, false)
                            mTimePicker.setTitle(R.string.select_time)
                            mTimePicker.setButton(DialogInterface.BUTTON_POSITIVE, "OK") { dialog, which ->
                                if (which == DialogInterface.BUTTON_POSITIVE) {
                                    isOkayClicked = true
                                    mTimePicker.onClick(dialog, which)
                                }
                            }

                            mTimePicker.setButton(DialogInterface.BUTTON_NEGATIVE, "Cancel") { dialog, which ->
                                if (which == DialogInterface.BUTTON_NEGATIVE) {
                                    isOkayClicked = false
                                    dialog.cancel()
                                }
                            }
                            mTimePicker.show()
                        }
                    }
                    dateEditText1.setOnClickListener {
                        val mDate = DatePickerDialog(this@ViewProductSimple,
                                /*R.style.AlertDialogTheme,*/
                                null,
                                myCalendar.get(Calendar.YEAR), myCalendar.get(Calendar.MONTH), myCalendar.get(Calendar.DAY_OF_MONTH))
                        mDate.setCanceledOnTouchOutside(true)
                        mDate.setButton(DialogInterface.BUTTON_POSITIVE, "OK") { dialog, which ->
                            if (which == DialogInterface.BUTTON_POSITIVE) {
                                isOkayClicked = true
                                val datePicker = mDate
                                        .datePicker
                                date1.onDateSet(datePicker,
                                        datePicker.year,
                                        datePicker.month,
                                        datePicker.dayOfMonth)
                            }
                        }

                        mDate.setButton(DialogInterface.BUTTON_NEGATIVE, "Cancel") { dialog, which ->
                            if (which == DialogInterface.BUTTON_NEGATIVE) {
                                dialog.cancel()
                                isOkayClicked = false
                            }
                        }
                        mDate.show()
                    }

                    resetDateTimeBtn.setOnClickListener { v ->
                        val ids = (v.tag as String).split("/".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                        val resetDate = findViewById<View>(Integer.parseInt(ids[0])) as EditText
                        resetDate.setPadding(12, 12, 12, 12)
                        resetDate.setText("Select Date")
                        resetDate.error = null
                        val resetTime = findViewById<View>(Integer.parseInt(ids[1])) as EditText
                        resetTime.setText("Select Time")
                        resetTime.error = null
                        val mcurrentTime = Calendar.getInstance()
                        hourCurrent2 = mcurrentTime.get(Calendar.HOUR_OF_DAY)
                        minuteCurrent2 = mcurrentTime.get(Calendar.MINUTE)
                        //										updatePrice();
                    }

                    timeEditText1.setOnClickListener {
                        val mTimePicker: TimePickerDialog
                        val hour = hourCurrent2
                        val minute = minuteCurrent2

                        val timeListener = TimePickerDialog.OnTimeSetListener { timePicker, selectedHour, selectedMinute ->
                            //if (isOkayClicked) {
                                timeEditText1.setText(selectedHour.toString() + ":" + selectedMinute)
                                isOkayClicked = false
                                hourCurrent2 = selectedHour
                                minuteCurrent2 = selectedMinute

                                if (dateEditText1.text.toString() == "") {
                                    val mDate = DatePickerDialog(this@ViewProductSimple, R.style.AlertDialogTheme, null, myCalendar.get(Calendar.YEAR),
                                            myCalendar.get(Calendar.MONTH), myCalendar.get(Calendar.DAY_OF_MONTH))
                                    mDate.setCanceledOnTouchOutside(true)
                                    mDate.setButton(DialogInterface.BUTTON_POSITIVE, "OK") { dialog, which ->
                                        if (which == DialogInterface.BUTTON_POSITIVE) {
                                            isOkayClicked = true
                                            val datePicker = mDate
                                                    .datePicker
                                            date1.onDateSet(datePicker,
                                                    datePicker.year,
                                                    datePicker.month,
                                                    datePicker.dayOfMonth)
                                        }
                                    }

                                    mDate.setButton(DialogInterface.BUTTON_NEGATIVE, "Cancel") { dialog, which ->
                                        if (which == DialogInterface.BUTTON_NEGATIVE) {
                                            dialog.cancel()
                                            isOkayClicked = false
                                        }
                                    }
                                    mDate.show()
                                }
                           // }
                        }

                        mTimePicker = TimePickerDialog(this@ViewProductSimple, R.style.AlertDialogTheme, timeListener, hour, minute, false) //true: 24 hour time
                        mTimePicker.setTitle(R.string.select_time)
                        mTimePicker.setButton(DialogInterface.BUTTON_POSITIVE, "OK") { dialog, which ->
                            if (which == DialogInterface.BUTTON_POSITIVE) {
                                isOkayClicked = true
                                //							            			if (Build.VERSION.SDK_INT < Build.VERSION_CODES.ICE_CREAM_SANDWICH)
                                mTimePicker.onClick(dialog, which)
                            }
                        }
                        mTimePicker.setButton(DialogInterface.BUTTON_NEGATIVE, "Cancel") { dialog, which ->
                            if (which == DialogInterface.BUTTON_NEGATIVE) {
                                isOkayClicked = false
                                dialog.cancel()
                            }
                        }
                        mTimePicker.show()
                    }

                    viewProductLayout.addView(timeLayput)
                    viewProductLayout.addView(child.root)
                }

                //						/**********************************time***************************************************/

                if (customOptnList[noOfCustomOpt].type == "time") {
                    val child = CustomOptionTimeViewBinding.inflate(layoutInflater)
                    val timeEditText1 = child.timeET
                    timeEditText1.setText("  " + customOptnList[noOfCustomOpt].value?.toString()?:"")
                    val id = View.generateViewId()
                    timeEditText1.id = id
                    customOptnList[noOfCustomOpt].id = id
                    val time = child.addDateImg
                    val drawable1 = AppCompatResources.getDrawable(this, R.drawable.ic_plus)
                    time.setImageDrawable(drawable1)
                    val resetBtn = child.resetBtn
                    resetBtn.tag = id
                    resetBtn.setOnClickListener { v ->
                        val resetDate = findViewById<View>(v.tag as Int) as EditText
                        resetDate.setText("Select Time")
                        val mcurrentTime = Calendar.getInstance()
                        hourCurrent = mcurrentTime.get(Calendar.HOUR_OF_DAY)
                        minuteCurrent = mcurrentTime.get(Calendar.MINUTE)
                    }
                    val mcurrentTime = Calendar.getInstance()
                    hourCurrent = mcurrentTime.get(Calendar.HOUR_OF_DAY)
                    minuteCurrent = mcurrentTime.get(Calendar.MINUTE)
                    time.setOnClickListener {
                        val mTimePicker: TimePickerDialog

                        val hour = hourCurrent
                        val minute = minuteCurrent

                        val timeListener = TimePickerDialog.OnTimeSetListener { timePicker, selectedHour, selectedMinute ->
                            hourCurrent = selectedHour
                            minuteCurrent = selectedMinute
                            //if (isOkayClicked)
                                timeEditText1.setText(selectedHour.toString() + ":" + selectedMinute)
                            isOkayClicked = false
                        }


                        mTimePicker = TimePickerDialog(this@ViewProductSimple,
                                /*R.style.AlertDialogTheme,*/
                                timeListener, hour, minute, false)//true: 24 hour time
                        mTimePicker.setButton(DialogInterface.BUTTON_POSITIVE, "OK") { dialog, which ->
                            if (which == DialogInterface.BUTTON_POSITIVE) {
                                isOkayClicked = true
                                mTimePicker.onClick(dialog, which)
                            }
                        }
                        mTimePicker.setButton(DialogInterface.BUTTON_NEGATIVE, "Cancel") { dialog, which ->
                            if (which == DialogInterface.BUTTON_NEGATIVE) {
                                isOkayClicked = false
                                dialog.cancel()
                            }
                        }
                        mTimePicker.show()
                    }
                    viewProductLayout.addView(child.root)
                }

            }
            mHandler!!.customData(customOptnList)
        }
    }

    fun changeProductsLargeImage(v: View) {
        val largeImageURL: String
        val view = v.parent.parent as View
        try {
            largeImageURL = productImageArr!!.getJSONObject(view.tag as Int).getString("popup")
            val productImageView = mBinding!!.productImageView
            Picasso.with(this@ViewProductSimple).load(largeImageURL).into(productImageView)
            productImageView.setOnClickListener {
                try {
                    launchActivity(ViewPagerExampleActivity::class.java, {
                        putExtra("imageUrl", productImageArr!!.getJSONObject(view.tag as Int).getString("popup"))
                        putExtra("productName", mainObject!!.getString("name"))
                        putExtra("productImageArr", productImageArr!!.toString())
                        putExtra("imageSelection", view.tag as Int)
                    })
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            }

        } catch (e: JSONException) {
            Log.d("on click image button", e.message!!)
            e.printStackTrace()
        }
    }

    fun getbinding(): ActivityViewSimpleProductBinding? {
        return mBinding
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            1 -> if (grantResults.size > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                intentToFileExplorer()
            }
            else -> {
            }
        }
    }

    fun intentToFileExplorer() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        intent.type = "file/*"
        try {
            val uri = Uri.parse(Environment.getExternalStorageDirectory().path)
            intent.setDataAndType(uri, "*/*")
            startActivityForResult(Intent.createChooser(intent, "Select File"), 2)
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun setSimilarProducts(list: List<RelatedProduct>?, parentView: LinearLayout) {
        if (list?.size!! != 0) {
            val recyclerView = androidx.recyclerview.widget.RecyclerView(this@ViewProductSimple)
            var productAdapter: SimilarProductAdapter
            val dataHolders = ArrayList<SimiliarProductsAdapterModel>()
            for (i in list.indices) {
                dataHolders.add(SimiliarProductsAdapterModel(
                        Html.fromHtml(list[i].name).toString(),
                        list[i].productId,
                        list[i].price!!,
                        list[i].thumb,
                        list[i].stock,
                        list[i].special,
                        list[i].formattedSpecial,
                        list[i].hasOption!!,
                        list[i].wishlistStatus!!,
                        list[i].dominantColor,
                        list[i].isAr))
                productAdapter = SimilarProductAdapter(this@ViewProductSimple, dataHolders)
                val manager = androidx.recyclerview.widget.LinearLayoutManager(this@ViewProductSimple)
                manager.orientation = androidx.recyclerview.widget.LinearLayoutManager.HORIZONTAL
                recyclerView.layoutManager = manager
                recyclerView.adapter = productAdapter
                recyclerView.hasFixedSize()
                if (parentView.parent != null) {
                    parentView.removeAllViews()
                    parentView.addView(recyclerView)
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.KITKAT)
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_GET_SINGLE_FILE -> {
                if (resultCode == Activity.RESULT_OK) {
                    val uri_data = data!!.data
                    val path = getPath(this, uri_data)
                    if (path != null) {
                        val f = File(path)
                        uri = Uri.fromFile(f)
                        fileSelectedTV!!.text = f.name
                        SweetAlertBox().showProgressDialog(this@ViewProductSimple)
                        val reqfile = RequestBody.create(MediaType.parse(getMimeType(uri!!.toString())), f)
                        val body = MultipartBody.Part.createFormData("file", f.name, reqfile)
                        val name = RequestBody.create(MediaType.parse(getMimeType(uri!!.toString())), "Upload File Description")
                        RetrofitCallback.getMultipartFile(this@ViewProductSimple, name, body, object : Callback<FileUpload> {
                            override fun onResponse(call: Call<FileUpload>, response: Response<FileUpload>) {
                                SweetAlertBox.dissmissSweetAlertBox()
                                if (response.body()!!.error == null) {
                                    Log.d("FileUpload", "onResponse: :---->" + response.body()!!.code!!)
                                    fileCode = response.body()!!.code
                                    mHandler!!.getFileCode(fileCode!!)
                                }
                            }

                            override fun onFailure(call: Call<FileUpload>, t: Throwable) {
                                SweetAlertBox.dissmissSweetAlertBox()
                            }
                        })

                    }
                }
            }
            else -> {
            }
        }
        if (requestCode == 102 && resultCode == Activity.RESULT_OK) {

        }
        if (requestCode == INTENTCHECK) {
            ViewProductSimpleHandler.FIRSTCLICK = 1
        }
    }

    public override fun onStop() {
        AR_SUPPORT = false
        super.onStop()
        if (SweetAlertBox.sweetAlertDialog != null) {
            SweetAlertBox.dissmissSweetAlertBox()
        }
    }


    private fun loadBannerImages(size: Int, productDetail: ProductDetail) {
        try {
            if (size != 0) {
                imageUrls = arrayOfNulls(size)
                for (noOfBannerUrls in 0 until size) {
                    imageUrls[noOfBannerUrls] = productDetail.images!![noOfBannerUrls].popup
                }
                /* lOading images from url to bannner and set image Width and Height by LayoutParam*/
                pager = mBinding!!.bannerPager
                pager?.setPageTransformer(true, DepthPageTransformer())
                pager?.adapter = ImagePagerAdapterSimple()
                val layoutParams = LinearLayout.LayoutParams(
                        webkul.opencart.mobikul.helper.Utils.deviceScreenWidth,
                        webkul.opencart.mobikul.helper.Utils.deviceScreenWidth / 1)
                pager?.layoutParams = layoutParams
                val listener = DetailOnPageChangeListener()
                pager?.setOnPageChangeListener(listener)
                val group = mBinding?.dotGroup
                dotList = arrayOfNulls(imageUrls.size)
                if (imageUrls.size > 1) {
                    for (i in imageUrls.indices) {
                        dotImage = ImageView(this@ViewProductSimple)
                        dotList[i] = dotImage
                        if (i == 0)
                            dotList[i]!!.setBackgroundResource(R.drawable.selected_dot_icon)
                        else
                            dotList[i]!!.setBackgroundResource(R.drawable.unselected_dot_icon)
                        val params = LinearLayout.LayoutParams(webkul.opencart.mobikul.helper.Utils.deviceScreenWidth / 50,
                                webkul.opencart.mobikul.helper.Utils.deviceScreenWidth / 50)
                        params.setMargins(10, 0, 10, 0)
                        group?.addView(dotImage, params)
                    }
                }

            } else
                mBinding?.pagerLayout?.visibility = View.GONE
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    fun openReview(v: View) {
        currentRating = null
        dialog = Dialog(this@ViewProductSimple)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.custom_review_dialog)
        dialog?.show()

        var nameEditText = dialog?.findViewById<View>(R.id.user_name) as EditText
        nameEditText.addTextChangedListener(object:TextWatcher{
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (nameEditText.text.toString().trim().length == 25) {
                    nameEditText.error = getString(R.string.review_name_check)
                    nameEditText.requestFocus()
                }
                   // Toast.makeText(this@ViewProductSimple, getString(R.string.review_name_check), Toast.LENGTH_SHORT).show()
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })

        try {
            val ratePoints = dialog?.findViewById<View>(R.id.review_rating_bar) as RatingBar
            ratePoints.stepSize = 1f
            ratePoints.onRatingBarChangeListener = RatingBar.OnRatingBarChangeListener { ratingBar, rating, fromUser -> currentRating = rating.toString() + "" }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        if (AppSharedPreference.isLogin(this)) {
            (dialog?.findViewById<View>(R.id.user_name) as EditText)?.setText(AppSharedPreference.getCustomerName(this, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        } else {
            (dialog?.findViewById<View>(R.id.user_name) as EditText)?.setText("")
        }
        val rateGdpr = dialog?.findViewById<View>(R.id.checkbox_gdpr) as CheckBox
        val shared = getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Context.MODE_PRIVATE)
        if (AppSharedPreference.getGdprStatus(this).equals("1") && productDetail?.gdprStatus == 1) {
            val gdprValue = resources.getString(R.string.gdpr_check_value)
            (dialog?.findViewById<View>(R.id.read_condition) as TextView)?.setOnClickListener {
                val mDialog = Dialog(this@ViewProductSimple)
                mDialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
                mDialog.setContentView(R.layout.terms_and_conditions_text)
                val webView = mDialog.findViewById<View>(R.id.webView) as WebView
                webView.settings.displayZoomControls = true
                mDialog.findViewById<View>(R.id.container).layoutParams = RelativeLayout.LayoutParams(
                        webkul.opencart.mobikul.helper.Utils.deviceScreenWidth,
                        webkul.opencart.mobikul.helper.Utils.deviceScrenHeight)
                mDialog.findViewById<View>(R.id.close).setOnClickListener { mDialog.dismiss() }
                try {
                    webView.loadData(productDetail!!.gdprContent?.toString()?:"", "text/html; charset=UTF-8", null)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                mDialog.findViewById<View>(R.id.button3).setOnClickListener { mDialog.dismiss() }
                mDialog.show()
            }
            rateGdpr.visibility = View.VISIBLE
        } else {
            rateGdpr.visibility = View.GONE
        }
        val cancel = dialog?.findViewById<View>(R.id.btn_cancel) as Button
        dialog?.setTitle(null)
        cancel.setOnClickListener { dialog?.dismiss() }
        val apply = dialog?.findViewById<View>(R.id.btn_apply) as Button
        apply.setOnClickListener { onReviewSubmit(dialog!!) }
    }

    fun onReviewSubmit(dialog: Dialog) {
        val userNameET = dialog.findViewById<View>(R.id.user_name) as EditText
        val userName = userNameET.text.toString().trim { it <= ' ' }
        val cmtET = dialog.findViewById<View>(R.id.cmt) as EditText
        val checkbox = dialog.findViewById<View>(R.id.checkbox_gdpr) as CheckBox
        val cmt = cmtET.text.toString().trim { it <= ' ' }
        var isFormValidated = true
        if (userName.matches("".toRegex())) {
            userNameET.error = getString(R.string.name) + " " + resources.getString(R.string.is_require_text)
            userNameET.requestFocus()
            isFormValidated = false
        } else  if (userName.length < 3) {
            userNameET.error = getString(R.string.review_name_check)
            userNameET.requestFocus()
            isFormValidated = false

        } else if (cmt.matches("".toRegex())) {
            cmtET.error = getString(R.string.comment) + " " + resources.getString(R.string.is_require_text)
            cmtET.requestFocus()
            isFormValidated = false
        } else if (cmt.length < 25) {
            cmtET.error = resources.getString(R.string.warning_enter_review_text)
            cmtET.requestFocus()
            isFormValidated = false
        } else if (currentRating?.toString() == null) {
            MakeToast.instance.shortToast(this, resources.getString(R.string.please_select_one_of_each_of_the_ratings))
            webkul.opencart.mobikul.helper.Utils.objectAnimator((dialog.findViewById<View>(R.id.review_rating_bar)))
            isFormValidated = false
        } else if (checkbox.visibility == View.VISIBLE && !checkbox.isChecked) {
            webkul.opencart.mobikul.helper.Utils.objectAnimator((dialog.findViewById<View>(R.id.checkbox_gdpr) as CheckBox))
            isFormValidated = false
        }

        if (isFormValidated) {
            SweetAlertBox().showProgressDialog(this@ViewProductSimple)
            RetrofitCallback.writeReviewCall(this@ViewProductSimple, userName, cmt, currentRating.toString(),
                    productId.toString(), RetrofitCustomCallback(writeProductReview, this@ViewProductSimple))
        }
    }

    private inner class ImagePagerAdapterSimple internal constructor() : androidx.viewpager.widget.PagerAdapter() {

        private val inflater: LayoutInflater

        init {
            inflater = layoutInflater
        }

        override fun destroyItem(container: View, position: Int, `object`: Any) {
            (container as androidx.viewpager.widget.ViewPager).removeView(`object` as View)
        }

        override fun finishUpdate(container: View) {}

        override fun getCount(): Int {
            return if (productDetail!!.images != null) productDetail!!.images!!.size else 0
        }

        override fun instantiateItem(view: View, position: Int): Any {
            val imageLayout = DataBindingUtil.inflate<ViewProductSimpleBannerBinding>(inflater, R.layout.view_product_simple_banner, view as ViewGroup, false)
            val imageView = imageLayout.image
            val params = ConstraintLayout.LayoutParams(
                    webkul.opencart.mobikul.helper.Utils.deviceScreenWidth / 1,
                    webkul.opencart.mobikul.helper.Utils.deviceScreenWidth / 1)
            imageView.layoutParams = params
            imageLayout.handler = ViewProductSimpleHandler(
                    this@ViewProductSimple,
                    this@ViewProductSimple)
            val list = ArrayList<String>()
            val childlist = ArrayList<String>()
            for (i in 0 until productDetail!!.images!!.size) {
                list.add(productDetail!!.images!![i].popup!!)
                childlist.add(productDetail!!.images!![i].thumb!!)
            }
            imageLayout.data = ViewProductSimpleBannerAdapterModel(
                    productDetail?.images!![position].popup,
                    productDetail?.images!![position].thumb,
                    productDetail?.getName(), list, childlist,
                    productDetail?.dominantColor)
            (view as androidx.viewpager.widget.ViewPager).addView(imageLayout.root, 0)
            return imageLayout.root
        }

        override fun isViewFromObject(view: View, `object`: Any): Boolean {
            return view == `object`
        }

        override fun restoreState(state: Parcelable?, loader: ClassLoader?) {}

        override fun saveState(): Parcelable? {
            return null
        }

        override fun startUpdate(container: View) {}
    }

    inner class DetailOnPageChangeListener : androidx.viewpager.widget.ViewPager.OnPageChangeListener {
        var currentPage: Int = 0
            private set

        override fun onPageSelected(position: Int) {
            currentPage = position
            for (i in imageUrls.indices) {
                if (i == position)
                    dotList!![i]!!.setBackgroundResource(R.drawable.selected_dot_icon)
                else
                    dotList!![i]!!.setBackgroundResource(R.drawable.unselected_dot_icon)
            }
        }

        override fun onPageScrollStateChanged(arg0: Int) {}

        override fun onPageScrolled(arg0: Int, Offset: Float, positionOffsetPixels: Int) {
            if (Offset > 0.5f) {
            }
        }
    }

    override fun onDestroy() {
        AR_SUPPORT = null
        REQUEST_GET_SINGLE_FILE = null
        dialog = null
        mainObject = null
        super.onDestroy()
    }

    companion object {
        var AR_SUPPORT: Boolean? = false
        var productId: Int = 0
        var dialog: Dialog? = null
        var mainObject: JSONObject? = null

        @RequiresApi(Build.VERSION_CODES.KITKAT)
        fun getPath(context: Context, uri: Uri?): String? {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT && DocumentsContract.isDocumentUri(context, uri)) {
                // ExternalStorageProvider
                if (isExternalStorageDocument(uri)) {
                    val docId = DocumentsContract.getDocumentId(uri)
                    val split = docId.split(":".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                    val type = split[0]
                    return Environment.getExternalStorageDirectory().toString() + "/" + split[1]
                } else if (isDownloadsDocument(uri)) {
                    val id = DocumentsContract.getDocumentId(uri)
                    val contentUri = ContentUris.withAppendedId(Uri.parse("content://downloads/public_downloads"), java.lang.Long.valueOf(id)!!)
                    return getDataColumn(context, contentUri, null, null)
                } else if (isMediaDocument(uri)) {
                    val docId = DocumentsContract.getDocumentId(uri)
                    val split = docId.split(":".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                    val type = split[0]
                    var contentUri: Uri? = null
                    if ("image" == type) {
                        contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                    } else if ("video" == type) {
                        contentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    } else if ("audio" == type) {
                        contentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                    }
                    val selection = "_id=?"
                    val selectionArgs = arrayOf(split[1])
                    return getDataColumn(context, contentUri, selection, selectionArgs)
                }// MediaProvider
                // DownloadsProvider
            } else if ("content".equals(uri!!.scheme, ignoreCase = true)) {
                // Return the remote address
                return if (isGooglePhotosUri(uri)) uri.lastPathSegment else getDataColumn(context, uri, null, null)
            } else if ("file".equals(uri.scheme, ignoreCase = true)) {
                return uri.path
            }// File
            // MediaStore (and general)
            return null
        }

        fun getDataColumn(context: Context, uri: Uri?, selection: String?, selectionArgs: Array<String>?): String? {
            var cursor: Cursor? = null
            val column = "_data"
            val projection = arrayOf(column)
            try {
                cursor = context.contentResolver.query(uri!!, projection, selection, selectionArgs, null)
                if (cursor != null && cursor.moveToFirst()) {
                    val index = cursor.getColumnIndexOrThrow(column)
                    return cursor.getString(index)
                }
            } finally {
                if (cursor != null)
                    cursor.close()
            }
            return null
        }

        fun isExternalStorageDocument(uri: Uri?): Boolean {
            return "com.android.externalstorage.documents" == uri!!.authority
        }

        fun isDownloadsDocument(uri: Uri?): Boolean {
            return "com.android.providers.downloads.documents" == uri!!.authority
        }


        fun isMediaDocument(uri: Uri?): Boolean {
            return "com.android.providers.media.documents" == uri!!.authority
        }

        fun isGooglePhotosUri(uri: Uri): Boolean {
            return "com.google.android.apps.photos.content" == uri.authority
        }

        fun getMimeType(url: String): String? {
            var type: String? = null
            val extension = MimeTypeMap.getFileExtensionFromUrl(url)
            if (extension != null) {
                type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
            }
            return type
        }
    }

    override fun getStatus(status: Boolean) {
        if (status) {
            val wishlist = AppCompatResources.getDrawable(this, R.drawable.wishlishv3_selected)
            mBinding?.wishlistTv?.text = getText(R.string.remove_from_wishlist)
            mBinding!!.wishlistTv.setCompoundDrawablesRelativeWithIntrinsicBounds(wishlist, null, null, null)

        } else {
            val wishlist = AppCompatResources.getDrawable(this, R.drawable.wishlishv3_product_page)
            mBinding?.wishlistTv?.text = getText(R.string.add_to_wishlist)
            mBinding!!.wishlistTv.setCompoundDrawablesRelativeWithIntrinsicBounds(wishlist, null, null, null)
        }
    }

    /*Function to show discount details on product details page*/
    private fun setDiscount(discount: List<Discount>) {
        var text: TextView = TextView(this)
        var params: LinearLayout.LayoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        text.layoutParams = params
        text.setText("Discount :")

        mBinding!!.discountLayout.addView(text)
        for (i in 0 until discount.size) {
            val view = View.inflate(this, R.layout.product_discount_layout, null) as LinearLayout
            val title = view.findViewById<View>(R.id.title) as TextView
            val cost = view.findViewById<View>(R.id.cost) as TextView
            title.text = discount[i].quantity
            cost.text = discount[i].price
            mBinding!!.discountLayout.addView(view)
        }
    }
}
