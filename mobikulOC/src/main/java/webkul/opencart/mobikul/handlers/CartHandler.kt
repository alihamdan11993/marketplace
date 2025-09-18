package webkul.opencart.mobikul.handlers

import android.app.Activity
import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.LayerDrawable
import android.os.Handler
import android.text.Html
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.content.res.AppCompatResources
import androidx.appcompat.widget.LinearLayoutCompat
import com.facebook.CallbackManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.android.synthetic.main.shipping_country_layout.*
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.*
import webkul.opencart.mobikul.Model.CountryData.CountryDataModel
import webkul.opencart.mobikul.Model.CountryData.CountryDatum
import webkul.opencart.mobikul.Model.GetShippingMethod.CartShippingMethod
import webkul.opencart.mobikul.Model.GetShippingMethod.ShippingMethod
import webkul.opencart.mobikul.adapter.CartAdapter
import webkul.opencart.mobikul.adapterModel.CartAdapterModel
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.callback.GetCallBack
import webkul.opencart.mobikul.databinding.CartShippingBinding
import webkul.opencart.mobikul.databinding.ProceedToCheckoutDialogBinding
import webkul.opencart.mobikul.databinding.ShippingCountryLayoutBinding
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.helper.launchActivity
import webkul.opencart.mobikul.model.addtowishlist.AddtoWishlist
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.model.emptycartmodel.EmptyCart
import webkul.opencart.mobikul.model.removefromcart.RemoveFromCart
import webkul.opencart.mobikul.model.viewcartmodel.ViewCart
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.SweetAlertBox


/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class CartHandler(private val mContext: Context, private val viewCart: ViewCart, private val cartAdapter: CartAdapter) : GetCallBack {
    private var zoneId: String? = null
    private var countryId: String? = null
    private var mCallbackManager: CallbackManager? = null

    fun onClickEstimateShipping() {
        val callback: Callback<CountryDataModel> = object : Callback<CountryDataModel> {
            override fun onFailure(call: Call<CountryDataModel>, t: Throwable) {
                SweetAlertBox.dissmissSweetAlertBox()
                t.printStackTrace()
            }

            override fun onResponse(call: Call<CountryDataModel>, response: Response<CountryDataModel>) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response.body()?.error != 1) {
                    setCountryData(response.body()?.countryData)
                }
            }
        }
        SweetAlertBox.instance.showProgressDialog(mContext)
        RetrofitCallback.getCountryData(mContext, callback)
    }

    private fun setCountryData(countryData: ArrayList<CountryDatum>?) {
        val dialog = BottomSheetDialog(mContext)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val binding = ShippingCountryLayoutBinding.inflate(LayoutInflater.from(mContext))
        setSpinnerData(countryData, binding)
        dialog.setContentView(binding.root)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog.submit.setOnClickListener {
            makeApiCall(countryId, zoneId, binding.zip.text.toString())
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun setSpinnerData(countryData: ArrayList<CountryDatum>?, binding: ShippingCountryLayoutBinding) {
        val country = ArrayList<String>()
        Log.d("Cart_Frag", "====0==>" + countryData?.size)
        countryData?.map {
            country.add(it.name!!)
            Log.d("Cart_Frag", "======>" + it.name)
        }
        binding.countrySpinner.adapter = ArrayAdapter(mContext!!, android.R.layout.simple_dropdown_item_1line, country)
        binding.countrySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                Log.d("Cart_Frag", "======>" + countryData?.get(p2)?.countryId)
                val zone = ArrayList<String>()
                countryId = countryData?.get(p2)?.countryId
                countryData?.get(p2)?.zone?.map {
                    zone.add(it.name!!)
                }
                binding.stateSpinner.adapter = ArrayAdapter(mContext!!, android.R.layout.simple_dropdown_item_1line, zone)
                binding.stateSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onNothingSelected(p0: AdapterView<*>?) {

                    }

                    override fun onItemSelected(p0: AdapterView<*>?, p1: View?, pos: Int, p3: Long) {
                        Log.d("Cart_Frag", "======>" + countryData?.get(p2)?.zone?.get(pos)?.zoneId)
                        zoneId = countryData?.get(p2)?.zone?.get(pos)?.zoneId
                    }
                }
            }
        }
    }

    private fun makeApiCall(countryId: String?, zoneId: String?, zip: String) {
        val callback = object : Callback<CartShippingMethod> {
            override fun onFailure(call: Call<CartShippingMethod>, t: Throwable) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<CartShippingMethod>, response: Response<CartShippingMethod>) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response.body()?.error != 1) {
                    if (response.body()?.shippingMethod?.isNotEmpty()!!)
                        showShippingMethod(response.body()?.shippingMethod!!)
                } else {
                    Toast.makeText(mContext, response.body()?.message, Toast.LENGTH_LONG).show()
                }
            }
        }
        SweetAlertBox.instance.showProgressDialog(mContext)
        RetrofitCallback.getShipping(mContext, zoneId, countryId, zip, RetrofitCustomCallback(callback, mContext))
    }

    private fun showShippingMethod(shippingMethod: ArrayList<ShippingMethod>) {
        val dialog = BottomSheetDialog(mContext)
        val linearLayout = LinearLayout(mContext!!)
        linearLayout.setPadding(12, 12, 12, 12)
        linearLayout.orientation = LinearLayout.VERTICAL
        val title = TextView(mContext)
        title.setText(mContext.getString(R.string.shipping_method))
        title.setTextSize(18f)
        title.typeface = Typeface.DEFAULT_BOLD
        linearLayout.addView(title)
        title.setPadding(8, 8, 8, 8)
        shippingMethod.map {
            val textView = TextView(mContext)
            textView.text = it.title
            textView.textSize = 16f
            linearLayout.addView(textView)
            it.quote?.map {
                val binding = CartShippingBinding.inflate(LayoutInflater.from(mContext))
                binding.title.text = it.title + " ( " + it.text + " )"
                binding.shipping.setOnCheckedChangeListener { compoundButton, b ->
                    if (compoundButton?.isChecked!!) {
                        dialog.dismiss()
                        applyShipping(it.code)
                    }
                }
                linearLayout.addView(binding.root)
            }
        }
        dialog.setContentView(linearLayout)
        dialog.window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog.show()
    }

    private fun applyShipping(code: String?) {
        val callback = object : Callback<BaseModel> {
            override fun onFailure(call: Call<BaseModel>, t: Throwable) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<BaseModel>, response: Response<BaseModel>) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response.body()?.error != 1) {
                    (mContext as Cart).updateCart()
                }
                Toast.makeText(mContext, response.body()?.message, Toast.LENGTH_LONG).show()
            }
        }
        SweetAlertBox.instance.showProgressDialog(mContext)
        RetrofitCallback.applyShippingCart(mContext, code, RetrofitCustomCallback(callback, mContext))
    }

    fun onClickEmptyCart(view: View) {
        val emptyCartCallback = object : Callback<EmptyCart> {
            override fun onResponse(call: Call<EmptyCart>, response: Response<EmptyCart>) {
                if (SweetAlertBox.sweetAlertDialog != null) {
                    SweetAlertBox.dissmissSweetAlertBox()
                }
                MakeToast().shortToast(mContext, response.body()!!.message)
                val intent = (mContext as Cart).intent
                mContext.finish()
                mContext.startActivity(intent)
            }

            override fun onFailure(call: Call<EmptyCart>, t: Throwable) {
            }
        }
        SweetAlertBox().showAreYouSurePopUp(mContext, mContext.getString(R.string.delete), mContext.getString(R.string.are_you_sure))
        SweetAlertBox.sweetAlertDialog!!.setConfirmClickListener {
            if (SweetAlertBox.sweetAlertDialog != null) {
                SweetAlertBox.dissmissSweetAlertBox()
            }
            SweetAlertBox().showProgressDialog(mContext)
            RetrofitCallback.getEmptyCartCall(mContext, RetrofitCustomCallback(emptyCartCallback, mContext))
        }
    }

    fun onClickAddToWishlist(view: View, detail: CartAdapterModel) {
        val shared = mContext.getSharedPreferences("customerData", Context.MODE_PRIVATE)
        val isLoggedIn = shared.getBoolean("isLoggedIn", false)
        if (isLoggedIn) {
            val addtoWishlistCallback = object : Callback<AddtoWishlist> {
                override fun onResponse(call: Call<AddtoWishlist>, response: Response<AddtoWishlist>) {
                    SweetAlertBox.dissmissSweetAlertBox()
                    view as TextView
                    MakeToast().shortToast(mContext, response.body()!!.message)
                    if (response.body()!!.status != null && response.body()!!.status == true) {
                        view.text = mContext.getText(R.string.remove_from_wishlist)
                        view.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(mContext, R.drawable.wishlist_selected),
                                null, null, null)
                        detail.wishListStatus = true
                    } else {
                        view.text = mContext.getText(R.string.add_to_wishlist)
                        detail.wishListStatus = false
                        view.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(mContext, R.drawable.wishlishv3_product_page),
                                null, null, null)
                    }
                }

                override fun onFailure(call: Call<AddtoWishlist>, t: Throwable) {

                }
            }
            SweetAlertBox().showProgressDialog(mContext)
            RetrofitCallback.addToWishlistCall(mContext, detail.productId.toString(), RetrofitCustomCallback(addtoWishlistCallback, mContext))
        } else {
            val alert = AlertDialog.Builder(mContext)
            alert.setNegativeButton(mContext.resources.getString(android.R.string.ok)) { dialog, which ->
                dialog.dismiss()
                mContext.startActivity(Intent(mContext, LoginActivity::class.java))
            }
            alert.setMessage(Html.fromHtml(mContext.resources.getString(R.string.wishlist_msg))).show()
        }
    }

    fun onClickProduct(view: View, data: CartAdapterModel) {
        (mContext as Cart).launchActivity(((mContext as BaseActivity).application as MobikulApplication).viewProductSimple(), {
            putExtra("idOfProduct", data.productId)
            putExtra("nameOfProduct", data.productTitle)
        })
    }

    fun onClickRemoveItem(v: View, data: CartAdapterModel) {
        if (!data.productKey!!.equals("", ignoreCase = true)) {
            SweetAlertBox().showAreYouSurePopUp(mContext, mContext.getString(R.string.delete), mContext.getString(R.string.are_you_sure))
            SweetAlertBox.sweetAlertDialog!!.setConfirmClickListener { sweetAlertDialog ->
                sweetAlertDialog.dismissWithAnimation()
                val removeFromCartCallback = object : Callback<RemoveFromCart> {
                    override fun onResponse(call: Call<RemoveFromCart>, response: Response<RemoveFromCart>) {
                        SweetAlertBox.dissmissSweetAlertBox()
                        MakeToast().shortToast(mContext, response.body()!!.message)
                        val total = response.body()!!.total!!
                        AppSharedPreference.editSharedPreference(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS, total)
                        val icon = (mContext as Cart).itemCart!!.icon as LayerDrawable
                        Utils.setBadgeCount(mContext, icon, AppSharedPreference.getCartItems(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS))
                        mContext.updateCart()
                    }

                    override fun onFailure(call: Call<RemoveFromCart>, t: Throwable) {
                        t?.printStackTrace()
                    }
                }
                Handler().postDelayed({
                    SweetAlertBox().showProgressDialog(mContext)
                    RetrofitCallback.removeFromCartCall(mContext, data.productKey!!, RetrofitCustomCallback(removeFromCartCallback, mContext))
                }, 200)
            }
        }
    }

    fun onClickSubtractQty(view: View, data: CartAdapterModel) {
        val current = view.tag as Int
        val current_qty = cartAdapter.getData(current).quantity
        var qty = Integer.parseInt(current_qty.toString())
        qty--
        cartAdapter.getData(current).quantity = qty.toString()
        cartAdapter.notifyDataSetChanged()
    }

    fun onClickAddQty(view: View, data: CartAdapterModel) {
        val current = view.tag as Int
        val current_qty = cartAdapter.getData(current).quantity
        var qty = Integer.parseInt(current_qty.toString())
        qty++
        cartAdapter.getData(current).quantity = qty.toString()
        cartAdapter.notifyDataSetChanged()
    }

    fun onClickCouponCode(v: View) {
        val couponCode = (mContext as Cart).mBinding.couponEdittxt.text.toString()
        val applyCoupan = object : Callback<BaseModel> {
            override fun onResponse(call: Call<BaseModel>, response: Response<BaseModel>) {
                MakeToast().shortToast(mContext, response.body()!!.message)
                SweetAlertBox.dissmissSweetAlertBox()
                val intent = mContext.intent
                mContext.finish()
                mContext.startActivity(intent)
                (mContext as Activity).overridePendingTransition(0, 0)
            }

            override fun onFailure(call: Call<BaseModel>, t: Throwable) {
                t.printStackTrace()
            }
        }
        mContext.mBinding.couponEdittxt.setText("")
        if (couponCode != "") {
            SweetAlertBox().showProgressDialog(mContext)
            RetrofitCallback.applyCoupanCode(mContext, couponCode, RetrofitCustomCallback(applyCoupan, mContext))
        } else {
            MakeToast.instance.shortToast(mContext, mContext.getString(R.string.enter_your_coupon_code))
            webkul.opencart.mobikul.helper.Utils.objectAnimator(mContext.mBinding.couponEdittxt)
        }
    }

    fun onClickReward(view:View){
        mContext as Cart
        val mRewardCallback = object : Callback<BaseModel> {
            override fun onResponse(call: Call<BaseModel>, response: Response<BaseModel>) {
                mContext.mBinding.rewardEdittxt.setText("")
                MakeToast().shortToast(mContext, response.body()!!.message)
                SweetAlertBox.dissmissSweetAlertBox()
                if (response.body()!!.error == 0) {
                    val intent = mContext.intent
                    mContext.finish()
                    mContext.overridePendingTransition(0, 0)
                    mContext.startActivity(intent)
                }
            }

            override fun onFailure(call: Call<BaseModel>, t: Throwable) {
                mContext.mBinding.rewardEdittxt.setText("")
            }
        }
        val reward = mContext.mBinding.rewardEdittxt.text.toString()
        if (!TextUtils.isEmpty(reward)) {
            SweetAlertBox().showProgressDialog(mContext)
            RetrofitCallback.getRewardPointCall(mContext, reward, RetrofitCustomCallback(mRewardCallback, mContext))
        } else {
            MakeToast.instance.shortToast(mContext,mContext.getString(R.string.enter_your_reward_code))
            webkul.opencart.mobikul.helper.Utils.objectAnimator(mContext.mBinding.rewardEdittxt)
        }
    }

    fun onClickVoucherCode(v: View) {
        val voucherCode = (mContext as Cart).mBinding.voucherEdittxt.text.toString()
        mContext.mBinding.voucherEdittxt.setText("")
        if (voucherCode != "") {
            val applyVoucher = object : Callback<BaseModel> {
                override fun onResponse(call: Call<BaseModel>, response: Response<BaseModel>) {
                    MakeToast().shortToast(mContext, response.body()!!.message)
                    SweetAlertBox.dissmissSweetAlertBox()
                    val intent = (mContext as Cart).intent
                    mContext.finish()
                    mContext.startActivity(intent)
                    (mContext as Activity).overridePendingTransition(0, 0)
                }

                override fun onFailure(call: Call<BaseModel>, t: Throwable) {
                    t.printStackTrace()
                }
            }
            SweetAlertBox().showProgressDialog(mContext)
            RetrofitCallback.applyVoucherCode(mContext, voucherCode, RetrofitCustomCallback(applyVoucher, mContext))
        } else {
            MakeToast.instance.shortToast(mContext, mContext.getString(R.string.enter_your_voucher_code))
            webkul.opencart.mobikul.helper.Utils.objectAnimator(mContext.mBinding.voucherEdittxt)
        }
    }

    fun onClickUpdateCart() {
        val updateCallback = object : Callback<BaseModel> {
            override fun onResponse(call: Call<BaseModel>, response: Response<BaseModel>) {
                SweetAlertBox.dissmissSweetAlertBox()
                (mContext as Cart).updateCart()
                MakeToast().shortToast(mContext, response.body()!!.message)
            }

            override fun onFailure(call: Call<BaseModel>, t: Throwable) {
            }
        }
        val qtyObj = JSONObject()
        for (i in 0 until viewCart.cart?.products?.size!!) {
            try {
                qtyObj.put(cartAdapter.list[i].productKey, cartAdapter.list[i].quantity)
            } catch (e: JSONException) {
                e.printStackTrace()
            }
        }
        mContext as Cart
        if (!mContext.isOnlineCart()) {
            mContext.showDialog(mContext)
        } else {
            RetrofitCallback.updateCartCall(mContext, qtyObj, RetrofitCustomCallback(updateCallback, mContext))
            SweetAlertBox().showProgressDialog(mContext)
        }
    }

    fun onClickContinueShop(view: View) {
        val intent = Intent(mContext, ((mContext as BaseActivity).application as MobikulApplication).getMainActivity())
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        (mContext as Cart).finish()
        intent.putExtra("updateHome", true)
        mContext.startActivity(intent)
    }

    fun checkForSocialLogin(id: LinearLayoutCompat, sheetDialog: BottomSheetDialog) {
        try {
            (mContext as Cart).mSocialLoginClass = Class.forName("com.webkul.mobikul.mobikulsociallogin.MobikulSocialLoginHelper")
            (mContext as Cart).mSocialLoginClassInstance = (mContext as Cart).mSocialLoginClass!!.newInstance()
            val addSocialLoginButtonsMethod = (mContext as Cart).mSocialLoginClass!!.getDeclaredMethod("addSocialLoginButtons", Activity::class.java, LinearLayoutCompat::class.java)
            addSocialLoginButtonsMethod.invoke((mContext as Cart).mSocialLoginClassInstance, (mContext as Cart), id)
        } catch (x: Exception) {
            x.printStackTrace()
        }
    }

    fun onClickProceedToCheckout(view: View) {
        val shared = mContext.getSharedPreferences("customerData", MODE_PRIVATE)
        if (!shared.getBoolean("isLoggedIn", false)) {
            val dialogBinding = ProceedToCheckoutDialogBinding.inflate(LayoutInflater.from(mContext))
            (mContext as Cart).sheetDialog = BottomSheetDialog(mContext)
            (mContext as Cart).sheetDialog?.setContentView(dialogBinding.root)
            //dialogBinding.facebook.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(mContext, R.drawable.facebook), null, null, null)
           // dialogBinding.google.setCompoundDrawablesRelativeWithIntrinsicBounds(AppCompatResources.getDrawable(mContext, R.drawable.googleplus), null, null, null)
            if (Cart.GUEST_STATUS!! && Cart.DOWNLOADABLE_PRODUCT_STATUS == 0) {
                dialogBinding.guestBtn.visibility = View.VISIBLE
            } else {
                dialogBinding.guestBtn.visibility = View.GONE
            }
            (mContext as Cart).sheetDialog?.show()
            val handler = CheckoutBottomSheetHandler(mContext, (mContext as Cart).sheetDialog!!)
            dialogBinding.handler = handler
            checkForSocialLogin(dialogBinding.socialLoginContainer, (mContext as Cart).sheetDialog!!)
        } else {
            mContext as Cart
            if (!mContext.isOnlineCart()) {
                mContext.showDialog(mContext)
            } else {
                mContext.startActivity(Intent(mContext, CheckoutActivity::class.java))
            }
        }
    }

    override fun getCallback(mCallbackManager: CallbackManager) {
        this.mCallbackManager = mCallbackManager
    }
}


