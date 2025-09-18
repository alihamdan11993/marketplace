package webkul.opencart.mobikul

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.databinding.DataBindingUtil
import android.graphics.Color
import android.net.ConnectivityManager
import android.os.Bundle
import androidx.core.content.ContextCompat
import android.text.Html
import android.text.TextUtils
import android.util.Log
import android.view.Menu
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.LinearLayout
import androidx.appcompat.content.res.AppCompatResources

import com.facebook.CallbackManager
import com.google.android.gms.auth.api.Auth
import com.google.android.gms.common.api.GoogleApiClient
import com.google.android.material.bottomsheet.BottomSheetDialog
import org.json.JSONObject

import java.util.ArrayList

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.adapter.CartAdapter
import webkul.opencart.mobikul.adapterModel.CartAdapterModel
import webkul.opencart.mobikul.adapterModel.CartTotalAdapterModel
import webkul.opencart.mobikul.handlers.CartHandler
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.model.socailloginmodel.SocialLogin
import webkul.opencart.mobikul.model.viewcartmodel.ViewCart
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.databinding.ActivityCartBinding
import webkul.opencart.mobikul.databinding.ItemCartBinding
import webkul.opencart.mobikul.databinding.ItemCartTotalBinding
import webkul.opencart.mobikul.helper.*
import webkul.opencart.mobikul.helper.Utils


/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */

class Cart : BaseActivity() {
    var mIsInternetAvailableCart: Boolean = false
    private var mMobikulApplicationCart: MobikulApplication? = null
    lateinit var mBinding: ActivityCartBinding
    internal lateinit var mCartAdapterModel: CartAdapterModel
    internal lateinit var mAdapterList: ArrayList<CartAdapterModel>
    lateinit var mAdapter: CartAdapter
    private var mCartCallback: Callback<ViewCart>? = null
    private val CART_RESULT = 10
    var mSocialLoginClass: Class<*>? = null
    var mSocialLoginClassInstance: Any? = null

    fun isOnlineCart(): Boolean {
        val conMgr = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        mIsInternetAvailableCart = !(netInfo == null || !netInfo.isConnected || !netInfo.isAvailable)
        return mIsInternetAvailableCart
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        this.finish()
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isOnline()
        if (!isOnlineCart()) {
            showDialog(this)
        } else {
            mBinding = DataBindingUtil.setContentView(this, R.layout.activity_cart)
            hideSoftKeyboard(mBinding.root)
            mMobikulApplicationCart = application as MobikulApplication
            if (intent.extras != null) {
                if (intent.extras!!.containsKey("calledByCart")) {
                    calledByCart = true
                }
            }
            if (currentFocus != null) {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(currentFocus?.windowToken, 0)
            }
            setToolbar(mBinding.toolbar?.findViewById(R.id.toolbar), getString(R.string.cart), true)
            mBinding.scrollViewMainContainer.visibility = View.GONE
            mBinding.estimateShippingTv.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, AppCompatResources.getDrawable(this, R.drawable.right_arrow), null)
        }
    }

    override fun onResume() {
        super.onResume()
        if (isOnlineCart()) {
            makeApiCall()
        }
    }

    private fun makeApiCall() {
        mCartCallback = object : Callback<ViewCart> {
            override fun onResponse(call: Call<ViewCart>, response: Response<ViewCart>) {
                setCartData(response.body())
            }

            override fun onFailure(call: Call<ViewCart>, t: Throwable) {
                t.printStackTrace()
            }
        }
        RetrofitCallback.viewCartCall(this@Cart, Utils.screenWidth, RetrofitCustomCallback(mCartCallback, this@Cart))
    }

    @SuppressLint("SetTextI18n", "WrongConstant")
    private fun setCartData(cartData: ViewCart?) {
        val recyclerview = mBinding.cartRecycler
        recyclerview.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@Cart)
        recyclerview.isNestedScrollingEnabled = false
        mAdapterList = ArrayList()
        val cartbinding = ItemCartBinding.inflate(layoutInflater)
        mBinding.proceedToCheckout2.visibility = View.VISIBLE
        val errorTv = mBinding.errorTv
        val emptyCart = mBinding.emptyCart
        errorTv.textSize = 14f
        GUEST_STATUS = cartData?.cart?.guestStatus
        if (cartData?.cart != null) {
            if (cartData.cart?.totalProducts != null) {
                AppSharedPreference.editSharedPreference(this@Cart, Constant.CUSTOMER_SHARED_PREFERENCE_NAME,
                        Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS,
                        cartData.cart?.totalProducts.toString())
            } else {
                AppSharedPreference.addCartItems(this@Cart, cartData?.cart?.cartCount.toString())
            }
        }
        if (cartData?.cart?.voucherStatus != null && cartData?.cart?.voucherStatus == 1) {
            mBinding.voucherContainer?.visibility = View.VISIBLE
        }

        if (cartData?.cart?.couponStatus != null && cartData?.cart?.couponStatus == 1) {
            mBinding.couponContainer.visibility = View.VISIBLE
        }
        DOWNLOADABLE_PRODUCT_STATUS = cartData?.cart?.downloadProduct

        if (cartData?.reward != null) {
            if (cartData.reward!!.headingTitle != null) {
                if (cartData.reward!!.headingTitle!!.length >= 2) {
                    mBinding.rewardTv.text = cartData.reward!!.headingTitle
                    mBinding.rewardPointsTv.text=cartData.reward?.entryReward
                    mBinding.rewardCard.visibility = View.VISIBLE
                }
            }
        }

           /* if (cartData.cart?.errorWarning?.length!! > 3) {
                mBinding.proceedToCheckout2.isClickable = false
                mBinding.proceedToCheckout2.setBackgroundColor(ContextCompat.getColor(this@Cart, R.color.light_gray))
                mBinding.outOfStockError.visibility = View.VISIBLE
                mBinding.outOfStockError.text = Html.fromHtml(cartData.cart?.errorWarning!!).toString()
            } else {
                mBinding.proceedToCheckout2.isClickable = true
                mBinding.proceedToCheckout2.setBackgroundColor(ContextCompat.getColor(this@Cart, R.color.accent_color))
                mBinding.outOfStockError.visibility = View.GONE
            }*/
        if (cartData?.cart?.checkout_eligible?.toInt()?:0 == 0) {
            mBinding.proceedToCheckout2.isClickable = false
            mBinding.proceedToCheckout2.setBackgroundColor(ContextCompat.getColor(this@Cart, R.color.light_gray))
            mBinding.outOfStockError.visibility = View.VISIBLE
            mBinding.outOfStockError.text = Html.fromHtml(cartData?.cart?.errorWarning?.toString()?:"").toString()
        } else {
            mBinding.proceedToCheckout2.isClickable = true
            mBinding.proceedToCheckout2.setBackgroundColor(ContextCompat.getColor(this@Cart, R.color.accent_color))
            mBinding.outOfStockError.visibility = View.GONE
        }

        if (cartData?.cart?.products != null) {
            if (cartData.cart?.products?.isNotEmpty()!!) {
                mBinding.scrollViewMainContainer.visibility = View.VISIBLE
                for (i in 0 until cartData.cart!!.products!!.size) {
                    mCartAdapterModel = CartAdapterModel(this,
                            cartData.cart?.products!![i].thumb,
                            cartData.cart?.products!![i].name!!,
                            cartData.cart?.products!![i].price,
                            cartData.cart?.products!![i].productId,
                            cartData.cart?.products!![i].model,
                            cartData.cart?.products!![i].key,
                            cartData.cart?.products!![i].total,
                            cartData.cart?.products!![i].total,
                            cartData.cart?.products!![i].quantity,
                            cartData.cart?.products!![i].stock!!,
                            cartData.cart?.products!![i].option,
                            cartData.cart?.products!![i].reward,
                            cartData.cart?.products!![i].dominantColor!!,
                            cartData.cart?.products!![i].wishlistStatus,
                            cartData.cart?.products!![i].isAr)
                    mAdapterList.add(mCartAdapterModel)
                    mAdapter = CartAdapter(this@Cart, mAdapterList, cartData)
                    val layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@Cart)
                    layoutManager.orientation = androidx.recyclerview.widget.LinearLayoutManager.VERTICAL
                    recyclerview.layoutManager = layoutManager
                    mAdapter.notifyDataSetChanged()
                    recyclerview.adapter = mAdapter
                    recyclerview.itemAnimator = androidx.recyclerview.widget.DefaultItemAnimator()
                }
                cartbinding.data = mCartAdapterModel
                val handler = CartHandler(this@Cart, cartData, mAdapter)
                mBinding.handler = handler
                val linearLaoyutCartTotals = mBinding.linearLaoyutCartTotals
                linearLaoyutCartTotals.removeAllViews()
                for (i in 0 until cartData.cart?.totals!!.size) {
                    if (i == cartData.cart?.totals!!.size - 1) {
                        val child1 = ItemCartTotalBinding.inflate(layoutInflater) //child.xml
                        val totalPriceData = CartTotalAdapterModel(
                                cartData.cart?.totals!![i].title,
                                cartData.cart?.totals!![i].text)
                        child1.data = totalPriceData
                        child1.tv1.textSize = 16f
                        child1.tv2.textSize = 16f
                        child1.tv1.setTextColor(ContextCompat.getColor(this@Cart, R.color.black))
                        child1.tv2.setTextColor(ContextCompat.getColor(this@Cart, R.color.black))
                        val view = View(this@Cart)
                        val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 2)
                        view.layoutParams = params
                        view.setBackgroundColor(Color.parseColor("#CCCCCC"))
                        linearLaoyutCartTotals.addView(view)
                        linearLaoyutCartTotals.addView(child1.root)
                    } else {
                        val child1 = ItemCartTotalBinding.inflate(layoutInflater) //child.xml
                        val totalPriceData = CartTotalAdapterModel(
                                cartData.cart?.totals!![i].title,
                                cartData.cart?.totals!![i].text)
                        child1.data = totalPriceData
                        linearLaoyutCartTotals.addView(child1.root)
                    }
                }
                val item_on_top = mBinding.itemsOnTop
                item_on_top.text = cartData.cart?.products?.size!!.toString() + "  " + getString(R.string.items)
                val totalAmountOnTop = mBinding.totalAmountOnTop
                if (cartData.cart?.totals?.size!! != 0) {
                    totalAmountOnTop.text = getString(R.string.total_amount) +
                            "  " + cartData.cart?.totals!![cartData.cart!!.totals!!.size - 1].text
                }
            }
        } else {
            emptyCart.text = resources.getString(R.string.empty_cart)
            mBinding.svHeader.visibility = View.VISIBLE
            mBinding.scrollViewMainContainer.visibility = View.GONE
            mBinding.proceedToCheckout2.visibility = View.GONE
            AppSharedPreference.editSharedPreference(this@Cart, Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS, "0")
            val linearLaoyutDiscount = mBinding.linearLaoyutDiscountTop
            linearLaoyutDiscount.removeAllViews()
            linearLaoyutDiscount.visibility = View.GONE
        }
        mBinding.mainProgressBar.visibility = View.GONE
    }

    fun updateCart() {
        mBinding.mainProgressBar.visibility = View.VISIBLE
        mBinding.scrollViewMainContainer.visibility = View.GONE
        mBinding.linearLaoyutCartTotals.removeAllViews()
        RetrofitCallback.viewCartCall(this@Cart, Utils.screenWidth, RetrofitCustomCallback(mCartCallback, this@Cart))
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CART_RESULT && resultCode == Activity.RESULT_OK) {
            launchActivity(Cart::class.java)
        }else {
            try {
                val socialLoginOnActivityResult = mSocialLoginClass!!.getDeclaredMethod("onActivityResult", Int::class.java, Int::class.java, Intent::class.java)
                socialLoginOnActivityResult.invoke(mSocialLoginClassInstance, requestCode, resultCode, data)
            } catch (x: Exception) {
                x.printStackTrace()
            }
        }
    }

    fun onClickContinueShopBtn(v: View) {
        launchActivity((application as MobikulApplication).getMainActivity()!!, { putExtra(Constant.CART_TO_HOMEPAGE, 1) })
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        super.onCreateOptionsMenu(menu)
        menu.findItem(R.id.action_cart).isVisible = false
        menu.findItem(R.id.action_bell).isVisible = false
        menu.findItem(R.id.search).isVisible = false
        menu.findItem(R.id.action_wishlist).isVisible = false
        return true
    }

    fun openSellerProfile(v: View) {
        if (mMobikulApplicationCart!!.viewSellerProfile() != null) {
            val tag = v.tag.toString().split("/".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
            launchActivity(mMobikulApplicationCart!!.viewSellerProfile()!!, {
                putExtra("profileUrl", tag[0])
                putExtra("shopName", tag[1])
            })
        }
    }

    companion object {
        internal var calledByCart: Boolean = false
        internal var itemId: Int = 0
        private val RC_SIGN_IN = 9001
        var DOWNLOADABLE_PRODUCT_STATUS: Int? = 0
        var GUEST_STATUS: Boolean? = false
    }
    var sheetDialog : BottomSheetDialog ?= null


    fun socialLoginResponse(socialLoginData: JSONObject?) {
        if (socialLoginData != null) {
            /* mSocialLoginData.isSocial = 1
             try {
                 mSocialLoginData.firstName = socialLoginData.getString("firstName")
                 mSocialLoginData.lastName = socialLoginData.getString("lastName")
                 mSocialLoginData.emailAddr = socialLoginData.getString("email")
                 mSocialLoginData.password = socialLoginData.getString("password")
                 mSocialLoginData.pictureURL = socialLoginData.getString("pictureURL")
             } catch (e: Exception) {
                 e.printStackTrace()
             }
             callSignUpApi()*/
            RetrofitCallback.addSocailLogin(this,
                    socialLoginData.getString("firstName"),
                    socialLoginData.getString("lastName"),
                    socialLoginData.getString("email"),
                    socialLoginData.getString("id"))
            println(" >>>>>>>>>>>>>>  "+ socialLoginData.getString("firstName"))
            sheetDialog?.dismiss()
        }
    }
}