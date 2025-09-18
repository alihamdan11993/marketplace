package webkul.opencart.mobikul.handlers

import android.Manifest
import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.LayerDrawable
import android.os.Build
import android.text.Html
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.facebook.login.widget.ProfilePictureView.TAG
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.*
import webkul.opencart.mobikul.activity.ReviewList
import webkul.opencart.mobikul.adapterModel.ViewProductSimpleBannerAdapterModel
import webkul.opencart.mobikul.arcore.activities.ArActivity
import webkul.opencart.mobikul.callback.OnCustomPasser
import webkul.opencart.mobikul.callback.WishListStatus
import webkul.opencart.mobikul.cartdataBase.AddCartTable
import webkul.opencart.mobikul.fragment.ProductDetailBottomSheet
import webkul.opencart.mobikul.fragment.ProductDetailFeature
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.helper.FirebaseCustomEvents
import webkul.opencart.mobikul.helper.launchActivity
import webkul.opencart.mobikul.model.addtocart.AddToCartModel
import webkul.opencart.mobikul.model.addtowishlist.AddtoWishlist
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.model.getproduct.ProductDetail
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.offline.database.DataBaseHandler
import webkul.opencart.mobikul.roomdatabase.AppDataBaseController
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.SweetAlertBox
import java.util.*

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class ViewProductSimpleHandler(private val mContext: Context, private val wishListStatus: WishListStatus) : BaseActivity(), OnCustomPasser {
    private var writeProductReview: Callback<BaseModel>? = null
    private var customList: ArrayList<CustomoptionData>? = null
    private var checklist: HashMap<*, *>? = null
    private var fileCode: String? = null
    private var radioProductOptionValueId: Int = 0
    private var productOptionValueId: Int = 0
    private var optionsObj: JSONObject? = null
    private val mOfflineDataBaseHandler: DataBaseHandler
    lateinit var dialog: Dialog
    var INTENT_CHECK = 100

    init {
        radioSelectOption = ArrayList()
        radioSelectionMap = HashMap()
        selectCustomMap = HashMap()
        mOfflineDataBaseHandler = DataBaseHandler(mContext)
    }

    fun onClickPrevious(view: View, detail: ProductDetail) {
        val intent = (mContext as ViewProductSimple).intent
        intent.putExtra("idOfProduct", detail.productPrev!![0].productId)
        intent.putExtra("nameOfProduct", detail.productPrev!![0].name)
        mContext.startActivity(intent)
        mContext.overridePendingTransition(R.anim.fadein, R.anim.fadeout)
        mContext.finish()
    }

    fun onClickshareProduct(view: View, detail: ProductDetail) {
        if (FIRSTCLICK == 1) {
            FirebaseCustomEvents.sendShareEvent(mContext)
            val sendIntent = Intent()
            sendIntent.action = Intent.ACTION_SEND
            // sendIntent.putExtra(Intent.EXTRA_TEXT, (Constant.getBaseUrl() + "?name=" + detail.getName() + "&product_id=" + detail.productId).replace("@amp;", "").replace(" ".toRegex(), "%20"))
            sendIntent.putExtra(Intent.EXTRA_TEXT, detail.href
                    ?: (Constant.getBaseUrl() + "?name=" + detail.getName() + "&product_id=" + detail.productId).replace("@amp;", "").replace(" ".toRegex(), "%20"))
            sendIntent.type = "text/plain"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                FIRSTCLICK = 0
                (mContext as ViewProductSimple).startActivityForResult(Intent.createChooser(sendIntent, "Choose an Action:", null), INTENT_CHECK)
            } else {
                FIRSTCLICK = 0
                (mContext as ViewProductSimple).startActivityForResult(sendIntent, INTENT_CHECK)
            }
        }
    }

    fun onClickAddToWishlist(view: View, detail: ProductDetail) {
        mContext as ViewProductSimple
        if (!mContext.isInternetAvailable) {
            mContext.showDialog(mContext)
        } else {
            val shared = mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Context.MODE_PRIVATE)
            val isLoggedIn = shared.getBoolean("isLoggedIn", false)
            if (isLoggedIn) {
                val wishlistCallback = object : Callback<AddtoWishlist> {
                    override fun onResponse(call: Call<AddtoWishlist>, response: Response<AddtoWishlist>) {
                        SweetAlertBox.dissmissSweetAlertBox()
                        if (response.body()!!.status != null && response?.body()!!.status == true) {
                            wishListStatus.getStatus(response.body()?.status!!)
                        } else {
                            wishListStatus.getStatus(false)
                        }
                        MakeToast().shortToast(mContext, response.body()!!.message)
                    }

                    override fun onFailure(call: Call<AddtoWishlist>, t: Throwable) {

                    }
                }
                SweetAlertBox().showProgressDialog(mContext)
                RetrofitCallback.addToWishlistCall(mContext, detail.productId.toString(), RetrofitCustomCallback(wishlistCallback, mContext))
            } else {
                SweetAlertBox().showWarningPopUp(mContext, "", mContext.resources.getString(R.string.wishlist_msg), detail.productId.toString())
            }
        }
    }

    fun onClickNext(view: View, detail: ProductDetail) {
        val intent = (mContext as ViewProductSimple).intent
        intent.putExtra("idOfProduct", detail.productNext!![0].productId)
        intent.putExtra("nameOfProduct", detail.productNext!![0].name)
        mContext.startActivity(intent)
        mContext.overridePendingTransition(R.anim.reverse_fadein, R.anim.nothing)
        mContext.finish()
    }

    fun onClickBuyNow(view: View, data: ProductDetail) {
        mContext as ViewProductSimple
        if (!mContext.isInternetAvailable) {
            mContext.showDialog(mContext)
        } else {
            val product_qty = mContext.getbinding()!!.optionLayout!!.qty
            val quantity = Integer.parseInt(product_qty.text.toString())
            val qty = product_qty.text.toString()
            val chk = data.options!!.size
            optionsObj = JSONObject()
            val cartModelCallback = object : Callback<AddToCartModel> {
                override fun onResponse(call: Call<AddToCartModel>, response: Response<AddToCartModel>) {
                    if (response.body()?.error != 1) {
                        val total = response.body()!!.total!!
                        Log.d(TAG, "TotalITems-------> $total")
                        AppSharedPreference.editSharedPreference(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS, total)
                        val icon = mContext.itemCart!!.icon as LayerDrawable
                        Log.d(TAG, "CartCount-----> " + AppSharedPreference.getCartItems(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS))
                        Utils.setBadgeCount(mContext, icon, AppSharedPreference.getCartItems(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS))
                        mContext.startActivity(Intent(mContext, Cart::class.java))
                    } else {
                        MakeToast.instance.shortToast(mContext, response.body()?.message)
                    }
                    SweetAlertBox.dissmissSweetAlertBox()


                }

                override fun onFailure(call: Call<AddToCartModel>, t: Throwable) {
                    SweetAlertBox.dissmissSweetAlertBox()
                }
            }

            Log.d(TAG, "onClickBuyNow: option chk------>" + chk.toString())
            var selectedday : String ?= null
            val llDeliverySlot = (mContext as ViewProductSimple).getbinding()!!.llDeliverySlot
            val rgDeliverySlot = (mContext as ViewProductSimple).getbinding()!!.rgDeliverySlot
            if (llDeliverySlot.visibility == View.VISIBLE) {
                when (rgDeliverySlot.checkedRadioButtonId) {
                    R.string.id_delivery_time_sunday -> {
                        selectedday = "Sunday"
                    }
                    R.string.id_delivery_time_monday -> {
                        selectedday = "Monday"
                    }
                    R.string.id_delivery_time_tuesday -> {
                        selectedday = "Tuesday"
                    }
                    R.string.id_delivery_time_wednesday -> {
                        selectedday = "Wednesday"
                    }
                    R.string.id_delivery_time_thursday -> {
                        selectedday = "Thursday"
                    }
                    R.string.id_delivery_time_friday-> {
                        selectedday = "Friday"
                    }
                    R.string.id_delivery_time_saturday -> {
                        selectedday = "Saturday"
                    }
                }
                if (selectedday.isNullOrBlank()) {
                    Toast.makeText(mContext, mContext.getString(R.string.valid_delivery), Toast.LENGTH_SHORT).show()
                    return
                }
            }
            if (customList != null && customList!!.size != 0) {
//            && quantity <= Integer.parseInt(mAdapterList.quantity) && Integer.parseInt(mAdapterList.quantity) >= 1
                if (quantity >= 1) {
                    var canShowReqDialog = true
                    var isAllReqOptnFilled = true
                    try {
                        for (noOfViews in customList!!.indices) {
                            Log.d(TAG, "onClickBuyNow: --------->" + customList!![noOfViews].type!!)
                            if (customList!![noOfViews].type == "time" || customList!![noOfViews].type == "date") {
                                val et = mContext.findViewById<View>(customList!![noOfViews].id) as EditText
                                if (!et.text.toString().isEmpty() && et.text.toString() != "Select Date" && et.text.toString() != "Select Time") {
                                    if (customList!![noOfViews].type == "date") {
                                        optionsObj!!.put("" + customList!![noOfViews].productOptionId!!, et.text.toString())
                                    } else {
                                        optionsObj!!.put("" + customList!![noOfViews].productOptionId!!, et.text.toString())
                                    }
                                } else {
                                    if (Integer.parseInt(customList!![noOfViews].isRequired.toString()) == 1) {
                                        isAllReqOptnFilled = false
                                        if (canShowReqDialog) {
                                            val dlgAlert = AlertDialog.Builder(mContext, R.style.AlertDialogTheme)
                                            dlgAlert.setMessage(Html.fromHtml(mContext.getResources().getString(R.string.field_) + "<b>" + customList!![noOfViews].title + "</b>" + mContext.getResources().getString(R.string._is_not_complete_)))
                                            dlgAlert.setPositiveButton(mContext.getResources().getString(android.R.string.ok), null)
                                            dlgAlert.setCancelable(true)
                                            dlgAlert.create().show()
                                            canShowReqDialog = false
                                        }
                                    }
                                }
                            } else if (customList!![noOfViews].type == "datetime") {
                                val etDate = mContext.findViewById<View>(customList!![noOfViews].id) as EditText
                                val etTime = mContext.findViewById<View>(customList!![noOfViews].associatedId) as EditText
                                val temp = JSONObject()
                                if (!etDate.text.toString().isEmpty() && !etTime.text.toString().isEmpty() && etDate.text.toString() != "Select Date" && etTime.text.toString() != "Select Time") {
                                    optionsObj!!.put("" + customList!![noOfViews].productOptionId!!, etDate.text.toString() + " " + etTime.text.toString())
                                } else {
                                    if (Integer.parseInt(customList!![noOfViews].isRequired.toString()) == 1) {
                                        isAllReqOptnFilled = false
                                        if (canShowReqDialog) {
                                            val dlgAlert = AlertDialog.Builder(mContext, R.style.AlertDialogTheme)
                                            dlgAlert.setMessage(Html.fromHtml(mContext.getResources().getString(R.string.field_) + "<b>" + customList!![noOfViews].title + "</b>" + mContext.getResources().getString(R.string._is_not_complete_)))
                                            dlgAlert.setPositiveButton(mContext.getResources().getString(android.R.string.ok), null)
                                            dlgAlert.setCancelable(true)
                                            dlgAlert.create().show()
                                            canShowReqDialog = false
                                        }
                                    } else {
                                        if (!etDate.text.toString().isEmpty() && etTime.text.toString().isEmpty() || etDate.text.toString().isEmpty() && !etTime.text.toString().isEmpty()) {
                                            isAllReqOptnFilled = false
                                            if (canShowReqDialog) {
                                                val dlgAlert = AlertDialog.Builder(mContext, R.style.AlertDialogTheme)
                                                dlgAlert.setMessage(Html.fromHtml(mContext.getResources().getString(R.string.field_) + "<b>" + customList!![noOfViews].title + "</b>" + R.string._is_not_complete_, Html.FROM_HTML_MODE_LEGACY))
                                                dlgAlert.setPositiveButton(mContext.getResources().getString(android.R.string.ok), null)
                                                dlgAlert.setCancelable(true)
                                                dlgAlert.create().show()
                                                canShowReqDialog = false
                                            }
                                        }
                                    }
                                }
                            } else if (customList!![noOfViews].type == "textarea" || customList!![noOfViews].type == "text") {
                                val et = mContext.findViewById<View>(customList!![noOfViews].id) as EditText
                                optionsObj!!.put("" + customList!![noOfViews].productOptionId!!, et.text.toString())
                                if (Integer.parseInt(customList!![noOfViews].isRequired.toString()) == 1 && et.text.toString().isEmpty()) {
                                    isAllReqOptnFilled = false
                                    if (canShowReqDialog) {
                                        val dlgAlert = AlertDialog.Builder(mContext, R.style.AlertDialogTheme)
                                        dlgAlert.setMessage(Html.fromHtml(mContext.getResources().getString(R.string.field_) + "<b>" + customList!![noOfViews].title + "</b>" + mContext.getResources().getString(R.string._is_not_complete_)))
                                        dlgAlert.setPositiveButton(mContext.getResources().getString(android.R.string.ok), null)
                                        dlgAlert.setCancelable(true)
                                        dlgAlert.create().show()
                                        canShowReqDialog = false
                                    }
                                }
                            } else if (customList!![noOfViews].type == "select") {
                                val spinner = mContext.findViewById<View>(customList!![noOfViews].id) as Spinner
                                if (selectCustomMap.size != 0) {
                                    optionsObj!!.put("" + customList!![noOfViews].productOptionId!!,
                                            "" + selectCustomMap[noOfViews])
                                } else {
                                    if (Integer.parseInt(customList!![noOfViews].isRequired.toString()) == 1) {
                                        isAllReqOptnFilled = false
                                        if (canShowReqDialog) {
                                            val dlgAlert = AlertDialog.Builder(mContext, R.style.AlertDialogTheme)
                                            dlgAlert.setMessage(Html.fromHtml(mContext.getResources().getString(R.string.field_) + "<b>" + customList!![noOfViews].title + "</b>" + mContext.getResources().getString(R.string._is_not_complete_)))
                                            dlgAlert.setPositiveButton(mContext.getResources().getString(android.R.string.ok), null)
                                            dlgAlert.setCancelable(true)
                                            dlgAlert.create().show()
                                            canShowReqDialog = false
                                        }
                                    }
                                }
                            } else if (customList!![noOfViews].type == "image") {
                                val spinner = mContext.findViewById<View>(customList!![noOfViews].id) as Spinner
                                if (spinner.selectedItemPosition != 0) {
                                    optionsObj!!.put("" + customList!![noOfViews].productOptionId!!,
                                            "" + productOptionValueId)
                                } else {
                                    if (Integer.parseInt(customList!![noOfViews].isRequired.toString()) == 1) {
                                        isAllReqOptnFilled = false
                                        if (canShowReqDialog) {
                                            val dlgAlert = AlertDialog.Builder(mContext, R.style.AlertDialogTheme)
                                            dlgAlert.setMessage(Html.fromHtml(mContext.getResources().getString(R.string.field_) + "<b>" + customList!![noOfViews].title + "</b>" + mContext.getResources().getString(R.string._is_not_complete_)))
                                            dlgAlert.setPositiveButton(mContext.getResources().getString(android.R.string.ok), null)
                                            dlgAlert.setCancelable(true)
                                            dlgAlert.create().show()
                                            canShowReqDialog = false
                                        }
                                    }
                                }
                            } else if (customList!![noOfViews].type == "file") {
                                if (fileCode != null) {
                                    if (!fileCode!!.isEmpty()) {
                                        optionsObj!!.put("" + customList!![noOfViews].productOptionId!!,
                                                "" + fileCode!!)
                                    }
                                }

                            } else if (customList!![noOfViews].type == "radio") {
                                if (radioSelectionMap.size != 0) {
                                    optionsObj!!.put("" + customList!![noOfViews].productOptionId!!,
                                            "" + radioSelectionMap[noOfViews])
                                } else {
                                    if (Integer.parseInt(customList!![noOfViews].isRequired.toString()) == 1) {
                                        isAllReqOptnFilled = false
                                        if (canShowReqDialog) {
                                            val dlgAlert = AlertDialog.Builder(mContext, R.style.AlertDialogTheme)
                                            dlgAlert.setMessage(Html.fromHtml(mContext.getResources().getString(R.string.field_) + "<b>" + customList!![noOfViews].title + "</b>" + mContext.getResources().getString(R.string._is_not_complete_)))
                                            dlgAlert.setPositiveButton(mContext.getResources().getString(android.R.string.ok), null)
                                            dlgAlert.setCancelable(true)
                                            dlgAlert.create().show()
                                            canShowReqDialog = false
                                        }
                                    }
                                }
                            } else if (customList!![noOfViews].type == "checkbox" || customList!![noOfViews].type == "multiple") {
                                if (Integer.parseInt(customList!![noOfViews].isRequired.toString()) == 1 && checklist != null && checklist!!.size != 0) {
                                    val optionIdArray = JSONArray()
                                    if (checklist != null) {
                                        if (checklist!!.size != 0) {
                                            val keys = checklist!!.keys.toTypedArray()
                                            for (i in keys.indices) {
                                                optionIdArray.put(checklist!![keys[i]])
                                            }
                                        }
                                    }
                                    optionsObj!!.put("" + customList!![noOfViews].productOptionId!!, optionIdArray)
                                } else {
                                    if (Integer.parseInt(customList!![noOfViews].isRequired.toString()) == 1) {
                                        isAllReqOptnFilled = false
                                        if (canShowReqDialog) {
                                            val dlgAlert = AlertDialog.Builder(mContext, R.style.AlertDialogTheme)
                                            dlgAlert.setMessage(Html.fromHtml(mContext.getResources().getString(R.string.field_) + "<b>" + customList!![noOfViews].title + "</b>" + mContext.getResources().getString(R.string._is_not_complete_)))
                                            dlgAlert.setPositiveButton(mContext.getResources().getString(android.R.string.ok), null)
                                            dlgAlert.setCancelable(true)
                                            dlgAlert.create().show()
                                            canShowReqDialog = false
                                        }
                                    }  else {
                                        if (checklist!!.size != 0) {
                                            val optionIdArray = JSONArray()
                                            if (checklist != null) {
                                                if (checklist!!.size != 0) {
                                                    val keys = checklist!!.keys.toTypedArray()
                                                    for (i in keys.indices) {
                                                        optionIdArray.put(checklist!![keys[i]])
                                                    }
                                                }
                                            }
                                            optionsObj!!.put("" + customList!![noOfViews].productOptionId!!, optionIdArray)
                                        }
                                    }
                                }
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    if (isAllReqOptnFilled) {
                        Log.d(TAG, "onClickBuyNow: -------->" + optionsObj.toString())
                        SweetAlertBox().showProgressDialog(mContext)
                        RetrofitCallback.addToCartCall(mContext, data.productId.toString(), qty, optionsObj!!, selectedday, RetrofitCustomCallback(cartModelCallback, mContext))
                    }
                } else {
                    MakeToast().shortToast(mContext, mContext.getResources().getString(R.string.enter_valid_quantity))
                }
            } else if (quantity >= 1) {
                SweetAlertBox().showProgressDialog(mContext)
                RetrofitCallback.addToCartWithoutOptionCall(mContext, data.productId.toString(), qty, selectedday,  RetrofitCustomCallback(cartModelCallback, mContext))
            } else {
                MakeToast().shortToast(mContext, mContext.getResources().getString(R.string.enter_valid_quantity))
            }
        }
    }

    fun onClickAdd(view: View, data: ProductDetail) {
        val prodout_qty = (mContext as ViewProductSimple).getbinding()!!.optionLayout!!.qty
        var qty = Integer.parseInt(prodout_qty.text.toString())
        if (qty >= 1) {
            qty++
            prodout_qty.text = qty.toString()
        }
    }

    fun onClickSub(view: View, data: ProductDetail) {
        val prodout_qty = (mContext as ViewProductSimple).getbinding()!!.optionLayout!!.qty
        var qty = Integer.parseInt(prodout_qty.text.toString())
        if (qty > 1) {
            qty--
            prodout_qty.text = qty.toString()
        }
    }

    fun onClickImage(data: ViewProductSimpleBannerAdapterModel) {
        val intent = Intent(mContext, ViewPagerExampleActivity::class.java)
        intent.putExtra("dominant", data.dominantColor)
        intent.putExtra("imageUrl", data.popup)
        intent.putExtra("productName", data.productTitle)
        intent.putStringArrayListExtra("productImageArr", data.imageList as ArrayList<String>?)
        intent.putStringArrayListExtra("childList", data.childList as ArrayList<String>?)
        mContext.startActivity(intent)
    }


    fun onClickAddToCart(view: View, data: ProductDetail) {
        val product_qty = (mContext as ViewProductSimple).getbinding()!!.optionLayout!!.qty
        val quantity = Integer.parseInt(product_qty.text.toString())
        val qty = product_qty.text.toString()
        optionsObj = JSONObject()
        val cartModelCallback = object : Callback<AddToCartModel> {
            override fun onResponse(call: Call<AddToCartModel>, response: Response<AddToCartModel>) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response.body()?.error != 1) {
                    MakeToast().shortToast(mContext, response.body()!!.message)
                    val total = response.body()!!.total!!
                    AppSharedPreference.editSharedPreference(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS, total)
                    val icon = mContext.itemCart!!.icon as LayerDrawable
                    Utils.setBadgeCount(mContext, icon, AppSharedPreference.getCartItems(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS))
                } else {
                    MakeToast.instance.shortToast(mContext, response.body()?.message)
                }
            }

            override fun onFailure(call: Call<AddToCartModel>, t: Throwable) {
                SweetAlertBox.dissmissSweetAlertBox()
                Log.d("Addtocart", "onFailure:-------> " + t.toString())
            }
        }

        var selectedday : String ?= null
        val llDeliverySlot = (mContext as ViewProductSimple).getbinding()!!.llDeliverySlot
        val rgDeliverySlot = (mContext as ViewProductSimple).getbinding()!!.rgDeliverySlot
        if (llDeliverySlot.visibility == View.VISIBLE) {
            when (rgDeliverySlot.checkedRadioButtonId) {
                R.string.id_delivery_time_sunday -> {
                    selectedday = "Sunday"
                }
                R.string.id_delivery_time_monday -> {
                    selectedday = "Monday"
                }
                R.string.id_delivery_time_tuesday -> {
                    selectedday = "Tuesday"
                }
                R.string.id_delivery_time_wednesday -> {
                    selectedday = "Wednesday"
                }
                R.string.id_delivery_time_thursday -> {
                    selectedday = "Thursday"
                }
                R.string.id_delivery_time_friday-> {
                    selectedday = "Friday"
                }
                R.string.id_delivery_time_saturday -> {
                    selectedday = "Saturday"
                }
            }
            if (selectedday.isNullOrBlank()) {
                Toast.makeText(mContext, "Please select Delivery Slot", Toast.LENGTH_SHORT).show()
                return
            }
        }
        if (customList != null && customList!!.size != 0) {
            if (quantity >= 1) {
                var canShowReqDialog = true
                var isAllReqOptnFilled = true
                try {
                    for (noOfViews in customList!!.indices) {
                        if (customList!![noOfViews].type == "checkbox" || customList!![noOfViews].type == "multiple") {
                            if (Integer.parseInt(customList!![noOfViews].isRequired.toString()) == 1 && checklist != null && checklist!!.size != 0) {
                                val optionIdArray = JSONArray()
                                if (checklist != null) {
                                    if (checklist!!.size != 0) {
                                        val keys = checklist!!.keys.toTypedArray()
                                        for (i in keys.indices) {
                                            optionIdArray.put(checklist!![keys[i]])
                                        }
                                    }
                                }
                                optionsObj!!.put("" + customList!![noOfViews].productOptionId!!, optionIdArray)
                            } else {
                                if (Integer.parseInt(customList!![noOfViews].isRequired.toString()) == 1) {
                                    isAllReqOptnFilled = false
                                    if (canShowReqDialog) {
                                        val dlgAlert = AlertDialog.Builder(mContext, R.style.AlertDialogTheme)
                                        dlgAlert.setMessage(Html.fromHtml(mContext.getResources().getString(R.string.field_) + "<b>" + customList!![noOfViews].title + "</b>" + mContext.getResources().getString(R.string._is_not_complete_)))
                                        dlgAlert.setPositiveButton(mContext.getResources().getString(android.R.string.ok), null)
                                        dlgAlert.setCancelable(true)
                                        dlgAlert.create().show()
                                        canShowReqDialog = false
                                    }
                                }  else {
                                    if (checklist!!.size != 0) {
                                        val optionIdArray = JSONArray()
                                        if (checklist != null) {
                                            if (checklist!!.size != 0) {
                                                val keys = checklist!!.keys.toTypedArray()
                                                for (i in keys.indices) {
                                                    optionIdArray.put(checklist!![keys[i]])
                                                }
                                            }
                                        }
                                        optionsObj!!.put("" + customList!![noOfViews].productOptionId!!, optionIdArray)
                                    }
                                }
                            }
                        } else if (customList!![noOfViews].type == "time" || customList!![noOfViews].type == "date") {
                            val et = mContext.findViewById<View>(customList!![noOfViews].id) as EditText
                            if (!et.text.toString().isEmpty() && et.text.toString() != "Select Date" && et.text.toString() != "Select Time") {
                                if (customList!![noOfViews].type == "date") {
                                    optionsObj!!.put("" + customList!![noOfViews].productOptionId!!, et.text.toString())
                                } else {
                                    optionsObj!!.put("" + customList!![noOfViews].productOptionId!!, et.text.toString())
                                }
                            } else {
                                if (Integer.parseInt(customList!![noOfViews].isRequired.toString()) == 1) {
                                    isAllReqOptnFilled = false
                                    if (canShowReqDialog) {
                                        val dlgAlert = AlertDialog.Builder(mContext, R.style.AlertDialogTheme)
                                        dlgAlert.setMessage(Html.fromHtml(mContext.getResources().getString(R.string.field_) + "<b>" + customList!![noOfViews].title + "</b>" + mContext.getResources().getString(R.string._is_not_complete_)))
                                        dlgAlert.setPositiveButton(mContext.getResources().getString(android.R.string.ok), null)
                                        dlgAlert.setCancelable(true)
                                        dlgAlert.create().show()
                                        canShowReqDialog = false
                                    }
                                }
                            }
                        } else if (customList!![noOfViews].type == "datetime") {
                            val etDate = mContext.findViewById<View>(customList!![noOfViews].id) as EditText
                            val etTime = mContext.findViewById<View>(customList!![noOfViews].associatedId) as EditText
                            val temp = JSONObject()
                            if (!etDate.text.toString().isEmpty() && !etTime.text.toString().isEmpty() && etDate.text.toString() != "Select Date" && etTime.text.toString() != "Select Time") {
                                optionsObj!!.put("" + customList!![noOfViews].productOptionId!!, etDate.text.toString() + " " + etTime.text.toString())
                            } else {
                                if (Integer.parseInt(customList!![noOfViews].isRequired.toString()) == 1) {
                                    isAllReqOptnFilled = false
                                    if (canShowReqDialog) {
                                        val dlgAlert = AlertDialog.Builder(mContext, R.style.AlertDialogTheme)
                                        dlgAlert.setMessage(Html.fromHtml(mContext.getResources().getString(R.string.field_) + "<b>" + customList!![noOfViews].title + "</b>" + mContext.getResources().getString(R.string._is_not_complete_)))
                                        dlgAlert.setPositiveButton(mContext.getResources().getString(android.R.string.ok), null)
                                        dlgAlert.setCancelable(true)
                                        dlgAlert.create().show()
                                        canShowReqDialog = false
                                    }
                                } else {
                                    if (!etDate.text.toString().isEmpty() && etTime.text.toString().isEmpty() || etDate.text.toString().isEmpty() && !etTime.text.toString().isEmpty()) {
                                        isAllReqOptnFilled = false
                                        if (canShowReqDialog) {
                                            val dlgAlert = AlertDialog.Builder(mContext, R.style.AlertDialogTheme)
                                            dlgAlert.setMessage(Html.fromHtml(mContext.getResources().getString(R.string.field_) + "<b>" + customList!![noOfViews].title + "</b>" + R.string._is_not_complete_))
                                            dlgAlert.setPositiveButton(mContext.getResources().getString(android.R.string.ok), null)
                                            dlgAlert.setCancelable(true)
                                            dlgAlert.create().show()
                                            canShowReqDialog = false
                                        }
                                    }
                                }
                            }
                        } else if (customList!![noOfViews].type == "textarea" || customList!![noOfViews].type == "text") {
                            val et = mContext.findViewById<View>(customList!![noOfViews].id) as EditText
                            optionsObj!!.put("" + customList!![noOfViews].productOptionId!!, et.text.toString())
                            if (Integer.parseInt(customList!![noOfViews].isRequired.toString()) == 1 && et.text.toString().isEmpty()) {
                                isAllReqOptnFilled = false
                                if (canShowReqDialog) {
                                    val dlgAlert = AlertDialog.Builder(mContext, R.style.AlertDialogTheme)
                                    dlgAlert.setMessage(Html.fromHtml(mContext.getResources().getString(R.string.field_) + "<b>" + customList!![noOfViews].title + "</b>" + mContext.getResources().getString(R.string._is_not_complete_)))
                                    dlgAlert.setPositiveButton(mContext.getResources().getString(android.R.string.ok), null)
                                    dlgAlert.setCancelable(true)
                                    dlgAlert.create().show()
                                    canShowReqDialog = false
                                }
                            }
                        } else if (customList!![noOfViews].type == "select") {
                            val spinner = mContext.findViewById<View>(customList!![noOfViews].id) as Spinner
                            if (selectCustomMap.size != 0) {
                                optionsObj!!.put("" + customList!![noOfViews].productOptionId!!,
                                        "" + selectCustomMap[noOfViews])
                            } else {
                                if (Integer.parseInt(customList!![noOfViews].isRequired.toString()) == 1) {
                                    isAllReqOptnFilled = false
                                    if (canShowReqDialog) {
                                        val dlgAlert = AlertDialog.Builder(mContext, R.style.AlertDialogTheme)
                                        dlgAlert.setMessage(Html.fromHtml(mContext.getResources().getString(R.string.field_) + "<b>" + customList!![noOfViews].title + "</b>" + mContext.getResources().getString(R.string._is_not_complete_)))
                                        dlgAlert.setPositiveButton(mContext.getResources().getString(android.R.string.ok), null)
                                        dlgAlert.setCancelable(true)
                                        dlgAlert.create().show()
                                        canShowReqDialog = false
                                    }
                                }
                            }
                        } else if (customList!![noOfViews].type == "image") {
                            val spinner = mContext.findViewById<View>(customList!![noOfViews].id) as Spinner
                            if (spinner.selectedItemPosition != 0) {
                                optionsObj!!.put("" + customList!![noOfViews].productOptionId!!,
                                        "" + productOptionValueId)
                            } else {
                                if (Integer.parseInt(customList!![noOfViews].isRequired.toString()) == 1) {
                                    isAllReqOptnFilled = false
                                    if (canShowReqDialog) {
                                        val dlgAlert = AlertDialog.Builder(mContext, R.style.AlertDialogTheme)
                                        dlgAlert.setMessage(Html.fromHtml(mContext.getResources().getString(R.string.field_) + "<b>" + customList!![noOfViews].title + "</b>" + mContext.getResources().getString(R.string._is_not_complete_)))
                                        dlgAlert.setPositiveButton(mContext.getResources().getString(android.R.string.ok), null)
                                        dlgAlert.setCancelable(true)
                                        dlgAlert.create().show()
                                        canShowReqDialog = false
                                    }
                                }
                            }
                        } else if (customList!![noOfViews].type == "file") {
                            if (fileCode != null) {
                                if (!fileCode!!.isEmpty()) {
                                    optionsObj!!.put("" + customList!![noOfViews].productOptionId!!,
                                            "" + fileCode!!)
                                }
                            }
                        } else if (customList!![noOfViews].type == "radio") {
                            //                            RadioButton selectedRadioBtn = (RadioButton) ((ViewProductSimple) mContext).findViewById(radioGroup.getCheckedRadioButtonId());
                            //                            int idx = radioGroup.indexOfChild(selectedRadioBtn);
                            //                            //return negative if nothing is selected
                            if (radioSelectionMap.size != 0) {
                                optionsObj!!.put("" + customList!![noOfViews].productOptionId!!,
                                        "" + radioSelectionMap[noOfViews])
                            } else {
                                if (Integer.parseInt(customList!![noOfViews].isRequired.toString()) == 1) {
                                    isAllReqOptnFilled = false
                                    if (canShowReqDialog) {
                                        val dlgAlert = AlertDialog.Builder(mContext, R.style.AlertDialogTheme)
                                        dlgAlert.setMessage(Html.fromHtml(mContext.getResources().getString(R.string.field_) + "<b>" + customList!![noOfViews].title + "</b>" + mContext.getResources().getString(R.string._is_not_complete_)))
                                        dlgAlert.setPositiveButton(mContext.getResources().getString(android.R.string.ok), null)
                                        dlgAlert.setCancelable(true)
                                        dlgAlert.create().show()
                                        canShowReqDialog = false
                                    }
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                if (isAllReqOptnFilled) {
                    val mcontext: BaseActivity = mContext
                    if (mcontext.isInternetAvailable) {
                        SweetAlertBox().showProgressDialog(mcontext)
                        RetrofitCallback.addToCartCall(mcontext as ViewProductSimple, data.productId.toString(),
                                qty, optionsObj!!, selectedday,
                                RetrofitCustomCallback(cartModelCallback, mcontext))
                    } else {
                        AppDataBaseController.setAddCartData(mcontext as ViewProductSimple,
                                AddCartTable(0, data.productId.toString(), qty, optionsObj!!.toString()))
                        MakeToast.instance.shortToast(mcontext, mcontext.getString(R.string.add_item_offline))
                    }
                }
            } else {
                MakeToast().shortToast(mContext, mContext.getResources().getString(R.string.enter_valid_quantity))
            }
        } else {
            val mcontext: BaseActivity = mContext
            if (mcontext.isInternetAvailable) {
                SweetAlertBox().showProgressDialog(mcontext)
                RetrofitCallback.addToCartWithoutOptionCall(
                        mcontext as ViewProductSimple,
                        data.productId.toString(),
                        qty, selectedday,
                        RetrofitCustomCallback(cartModelCallback, mcontext))
            } else {
                val jsonObject: JSONObject = JSONObject()
                try {
                    jsonObject.put("product_id", data.productId.toString())
                    jsonObject.put("quantity", qty)
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
                AppDataBaseController.setAddCartData(mcontext as ViewProductSimple, AddCartTable(0, data.productId.toString(), qty, jsonObject.toString()))
                MakeToast.instance.shortToast(mcontext, mcontext.getString(R.string.add_item_offline))
                mOfflineDataBaseHandler.updateIntoOfflineDB("addtocart", jsonObject.toString(), "cartItem")
            }
        }
    }

    fun onClickFeature(view: View, data: ProductDetail) {
        mContext as ViewProductSimple
        val bottomDialog = ProductDetailFeature()
        bottomDialog.getData(data)
        bottomDialog.show(mContext.supportFragmentManager, ProductDetailFeature::class.java.simpleName)
    }


    fun onClickReview(data: ProductDetail) {
        val intent = Intent(mContext, ReviewList::class.java)
        intent.putExtra("id", data.productId.toString())
        intent.putExtra("title", mContext.getString(R.string.review) + " (" + data.getName() + ")")
        mContext.startActivity(intent)
    }

    @SuppressLint("SetTextI18n")
    fun onClickDetail(view: View, data: ProductDetail) {
        mContext as ViewProductSimple
        val bottomDialog = ProductDetailBottomSheet()
        bottomDialog.getData(data)
        bottomDialog.show(mContext.supportFragmentManager, ProductDetailBottomSheet::class.java.simpleName)
    }

    override fun customData(list: ArrayList<CustomoptionData>) {
        customList = list
    }

    override fun getFileCode(fileCode: String) {
        this.fileCode = fileCode
    }

    override fun getChecklist(map: HashMap<*, *>) {
        checklist = map
    }

    override fun clearCheckList(id: String) {
        checklist!!.remove(id)
    }

    override fun getRadioProductId(key: Int, id: Int) {
        radioProductOptionValueId = id
        radioSelectOption.add(radioProductOptionValueId)
        radioSelectionMap[key] = id
    }

    override fun getSpinnerProductId(key: Int, id: Int) {
        if (id == -1) {
            productOptionValueId = 0
            selectCustomMap.remove(key)
        } else {
            productOptionValueId = id
            selectCustomMap[key] = id
        }
        println(" >>>>>>>>>>>>>>>>>>  "+selectCustomMap)
    }


    fun onClickArBtn(data: ProductDetail) {
        println((" >>>>>>>>>>>> "+data.arUrl))
        mContext as ViewProductSimple
        if (ContextCompat.checkSelfPermission(mContext, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(mContext, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(mContext, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
            startArActivity(data.arUrl, data.getName())
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val permissions = arrayOf(Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE)
                mContext.requestPermissions(permissions, 102)
            }
        }
    }

    private fun startArActivity(url: String?, name: String?) {
//        val intent: Intent = if (mContext.mContentViewBinding.mAdapterList!!.arType == "3D") {
//            Intent(mContext, ArActivity::class.java)
//        } else {
//            Intent(mContext, CameraWithImageActivity::class.java)
//        }
//        intent.putExtra(BundleKeysHelper.BUNDLE_KEY_PRODUCT_NAME, mContext.mContentViewBinding.mAdapterList!!.name)
//        intent.putExtra(BundleKeysHelper.BUNDLE_KEY_AR_MODEL_URL, mContext.mContentViewBinding.mAdapterList!!.arModelUrl)
        Log.d("Ar_Img_Url", "=======>" + url)
        (mContext as ViewProductSimple).launchActivity(ArActivity::class.java, {
            putExtra("name", name)
            putExtra("link", url)
        })
    }

    companion object {
        var FIRSTCLICK = 1
        lateinit var radioSelectOption: ArrayList<Int>
        lateinit var radioSelectionMap: HashMap<Int, Int>
        lateinit var selectCustomMap: HashMap<Int, Int>
    }
}