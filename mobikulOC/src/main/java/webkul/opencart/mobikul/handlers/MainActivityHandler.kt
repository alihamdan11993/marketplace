package webkul.opencart.mobikul.handlers

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent

import android.graphics.drawable.LayerDrawable
import android.view.View

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.adapterModel.CarousalAdapterModel
import webkul.opencart.mobikul.adapterModel.HomePageAdapteModel
import webkul.opencart.mobikul.callback.HomeBrands
import webkul.opencart.mobikul.model.addtocart.AddToCartModel
import webkul.opencart.mobikul.model.addtowishlist.AddtoWishlist
import webkul.opencart.mobikul.model.customerlogoutmodel.CustomerLogout
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.analytics.MobikulApplication

import android.content.Context.MODE_PRIVATE
import android.content.res.Configuration
import android.net.ConnectivityManager
import android.os.Build
import androidx.appcompat.content.res.AppCompatResources
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import android.widget.ScrollView
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import com.webkul.arcore.helper.CameraPermissionHelper
import org.json.JSONObject
import webkul.opencart.mobikul.*
import webkul.opencart.mobikul.Utils
import webkul.opencart.mobikul.activity.*
import webkul.opencart.mobikul.adapter.MainAcitivityAdapter
import webkul.opencart.mobikul.cartdataBase.AddCartTable
import webkul.opencart.mobikul.contactus.view.ContactUsActivity
import webkul.opencart.mobikul.databinding.BecomeASellerBinding
import webkul.opencart.mobikul.model.gethomepage.HomeDataModel
import webkul.opencart.mobikul.roomdatabase.AppDataBaseController
import webkul.opencart.mobikul.databinding.GdprNotificationInfoLayoutBinding
import webkul.opencart.mobikul.databinding.MainProductSingleViewBinding
import webkul.opencart.mobikul.helper.*
import webkul.opencart.mobikul.model.becomeSellerModel.BecomeSeller
import java.util.*


/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */

class MainActivityHandler(var mContext: Context) : HomeBrands {
    private var carousalAdapterModels: ArrayList<CarousalAdapterModel>? = null
    var mMobikulApplication: MobikulApplication
    var homeDataModel: HomeDataModel? = null
    private var type: Int? = null
    private var mDrawerLayout: androidx.drawerlayout.widget.DrawerLayout? = null
    var mainProductSingleViewBinding: MainProductSingleViewBinding? = null
    private var mainAcitivityAdapter: MainAcitivityAdapter? = null

    init {
        mMobikulApplication = (mContext as MainActivity).application as MobikulApplication
    }

    fun onClickViewAll(view: View) {
        val id = view.id
        if (id == R.id.browseByBrands_view_all) {
            if (carousalAdapterModels != null) {
                (mContext as MainActivity).launchActivity(BrowerByBrands::class.java, { putParcelableArrayListExtra("data", carousalAdapterModels) })
            }
        }
    }

    fun setType(type: Int) {
        this.type = type
    }

    fun viewMore(view: View) {
        if (view.getTag() == -1) {
            val intent = Intent(mContext, ViewMoreActivity::class.java)
            intent.putExtra("type", type)
            if (Type.FEATURED == type)
            else
                intent.putExtra("title", mContext.getString(R.string.latest_product_label))
            mContext.startActivity(intent)
            (mContext as MainActivity).overridePendingTransition(R.anim.fadein, R.anim.fadeout)
        }
    }

    fun onClickViewAll(id: String, title: String) {
        (mContext as MainActivity).launchActivity(ViewMoreActivity::class.java, {
            putExtra("type", id)
            putExtra("title", title)
        })
    }

    fun onClickScrollToTop() {
        (mContext as MainActivity).mBinding?.scrollView?.fullScroll(ScrollView.FOCUS_UP)
    }

    fun onClickAddProduct(view: View) {
        mMobikulApplication.addProduct()?.let { (mContext as MainActivity).launchActivity(it) }
    }

    fun onClickProductList(view: View) {
        mMobikulApplication.productList()?.let { (mContext as MainActivity).launchActivity(it) }
    }

    fun setAdapter(mainAcitivityAdapter: MainAcitivityAdapter) {
        this.mainAcitivityAdapter = mainAcitivityAdapter
    }

    fun onClickImage(view: View, data: HomePageAdapteModel) {
        (mContext as BaseActivity).launchActivity(((mContext as BaseActivity).application as MobikulApplication).viewProductSimple(), {
            putExtra("nameOfProduct", data.product!!.toString())
            putExtra("idOfProduct", data.productId)
        })
    }

    fun setDataBinding(mainProductSingleViewBinding: MainProductSingleViewBinding) {
        this.mainProductSingleViewBinding = mainProductSingleViewBinding
    }

    fun onClickAddToWishlist(view: View, adapteModel: HomePageAdapteModel) {
        val shared = mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Context.MODE_PRIVATE)
        val isLoggedIn = shared.getBoolean("isLoggedIn", false)
        if (isLoggedIn) {
            val wishlistCallback = object : Callback<AddtoWishlist> {
                override fun onResponse(call: Call<AddtoWishlist>, response: Response<AddtoWishlist>) {
                    SweetAlertBox.dissmissSweetAlertBox()
                    if (response.body()!!.error == 0) {
                        view as ImageView
                        MakeToast().shortToast(mContext, response.body()!!.message)
                        if (response.body()!!.status != null && response.body()!!.status == true) {
                            adapteModel.wishlist_status = true
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                                view.background = mContext.getDrawable(R.drawable.wishlist_selected)
                            } else {
                                view.setBackground(ContextCompat.getDrawable(mContext, R.drawable.wishlist_selected));
                            }
                        } else {
                            adapteModel.wishlist_status = false
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                                view.background = mContext.getDrawable(R.drawable.wishlist_v3_unselected)
                            } else {
                                view.setBackground(ContextCompat.getDrawable(mContext, R.drawable.wishlist_v3_unselected));
                            }
                        }
                    }
                }

                override fun onFailure(call: Call<AddtoWishlist>, t: Throwable) {
                    SweetAlertBox.dissmissSweetAlertBox()
                }
            }
            SweetAlertBox().showProgressDialog(mContext)
            RetrofitCallback.addToWishlistCall(mContext, adapteModel.productId.toString(), RetrofitCustomCallback(wishlistCallback, mContext))
        } else {
            SweetAlertBox().showWarningPopUp(mContext, "", mContext.resources.getString(R.string.wishlist_msg),
                    adapteModel.productId.toString())
        }
    }

    fun onClickAddToCart(view: View, model: HomePageAdapteModel) {
        if (model.isHasOption) {
            (mContext as MainActivity).launchActivity(((mContext as BaseActivity).application as MobikulApplication).viewProductSimple(), {
                putExtra("idOfProduct", model.productId)
                putExtra("nameOfProduct", model.product)
            })
        } else {
            val mcontext: BaseActivity = mContext as BaseActivity
            if (mcontext.isInternetAvailable) {
                val addToCartModelCallback = object : Callback<AddToCartModel> {
                    override fun onResponse(call: Call<AddToCartModel>, response: Response<AddToCartModel>) {
                        SweetAlertBox.dissmissSweetAlertBox()
                        val total = response.body()!!.total!!
                        AppSharedPreference.editSharedPreference(mcontext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS, total)
                        val icon = (mcontext as MainActivity).mCartIcon!!.icon as LayerDrawable
                        Utils.setBadgeCount(mcontext, icon, AppSharedPreference.getCartItems(mcontext, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS))
                        MakeToast().shortToast(mcontext, response.body()!!.message)
                    }

                    override fun onFailure(call: Call<AddToCartModel>, t: Throwable) {
                        t.printStackTrace()
                    }
                }
                SweetAlertBox().showProgressDialog(mcontext)
                RetrofitCallback.addToCartWithoutOptionCall(mcontext, model.productId!!,
                        "1", null, RetrofitCustomCallback(addToCartModelCallback, mcontext))
            } else {
                var jsonObject = JSONObject()
                AppDataBaseController.setAddCartData(mcontext, AddCartTable(0, model.productId!!, "1", jsonObject.toString()))
                MakeToast.instance.shortToast(mcontext, "You are offline.Your Product will add into cart when inernet is available.")
            }
        }
    }

    fun onClickOrderReturn(view: View) {
        (mContext as MainActivity).launchActivity(OrderReturnView::class.java)
    }

    fun onClickTransaction(view: View) {
        (mContext as MainActivity).launchActivity(PointsAndTransactions::class.java, {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra("Transactions", "1")
        })
    }

    fun onClickSellerProfile(view: View) {
        (mContext as MainActivity).launchActivity(mMobikulApplication.viewMarketPlaceHome()!!)
    }

    fun onClickContactUs() {
        (mContext as MainActivity).launchActivity(ContactUsActivity::class.java)

    }

    fun onClickBecomeSeller() {
        mDrawerLayout!!.closeDrawers()
        if (AppSharedPreference.isLogin(mContext)) {
            val dialog = Dialog(mContext)
            val binding = BecomeASellerBinding.inflate(LayoutInflater.from(mContext))
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog.setContentView(binding.root)
            dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            binding.handler = BecomeSellerHandler(mContext, dialog)
            binding.data = BecomeSeller()
            dialog.show()
        } else {
            (mContext as MainActivity).mBottomNavigationHandler!!.onClickAccount()
        }
    }

    fun onClickNotificationInfo(view: View, homeDataModel: HomeDataModel) {
        mDrawerLayout!!.closeDrawers()
        val dialog = Dialog(mContext)
        val layoutBinding = GdprNotificationInfoLayoutBinding.inflate(LayoutInflater.from(mContext))
        dialog.setContentView(layoutBinding.root)
        layoutBinding.content.setText(homeDataModel.gdprDescription)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        layoutBinding.close.setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()
    }

    fun onClickSellerDashboard(view: View) {
        (mContext as MainActivity).launchActivity(mMobikulApplication.viewSellerDashBoard()!!)
    }

    fun onClickSellerReview(view: View) {
        (mContext as MainActivity).launchActivity(mMobikulApplication.sellerReview()!!)
    }

    fun onClickSellerTransaction(view: View) {
        (mContext as MainActivity).launchActivity(mMobikulApplication.sellerTransaction() !!)
    }

    fun onClickSellerOrder(view: View) {
        mMobikulApplication.viewSellerOrderHistory()?.let { (mContext as MainActivity).launchActivity(it) }
    }

    fun onClickReward(view: View) {
        (mContext as MainActivity).launchActivity(PointsAndTransactions::class.java, {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra("Points", "1")
        })
    }

    fun onClickDashBoard(view: View) {
        (mContext as MainActivity).launchActivity(DashBoard::class.java)
    }

    fun onClickEditAccountInformation(view: View) {
        (mContext as MainActivity).launchActivity(AccountinfoActivity::class.java, {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra("changeAccountInfo", "1")
        })
    }

    fun onClickQRReader() {
        if (CameraPermissionHelper.hasCameraPermission(mContext as Activity)) {
            //mContext.startActivity(Intent(mContext, Scanner::class.java))
            var mClass = Class.forName("com.mvvm.qrcodescannerlibrary.AppReflection")
            var mClassInstance = mClass!!.newInstance()
            val mMethod = mClass!!.getDeclaredMethod("startScanner", Context::class.java, String::class.java)
            mMethod.invoke(mClassInstance, mContext, Constant.getBaseUrl())

        } else
            CameraPermissionHelper.requestCameraPermission(mContext as Activity)
    }

    fun onClickNewsLetter() {
        if (AppSharedPreference.isLogin(mContext))
            (mContext as MainActivity).launchActivity(NewsLetter::class.java)
        else
            SweetAlertBox().showWarningWishlistPopUp(mContext, "", mContext.getString(R.string.please_login_first))
    }

    fun onClickChangePassword(view: View) {
        (mContext as MainActivity).launchActivity(AccountinfoActivity::class.java, {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra("changePassword", "1")
        })
    }

    fun onClickDownloadProducts(view: View) {
        (mContext as MainActivity).launchActivity(MyDownloadsActivity::class.java)
    }

    fun onClickWishlist(view: View) {
        (mContext as MainActivity).launchActivity(MyWishlistActivity::class.java)
    }

    fun onClickAddressBook(view: View) {
        (mContext as MainActivity).launchActivity(AddrBookActivity::class.java)
    }

    fun onClickMyOrders(view: View) {
        (mContext as MainActivity).launchActivity(MyOrders::class.java)
    }

    fun onClickLogout(view: View) {
        val logoutCallback = object : Callback<CustomerLogout> {
            override fun onResponse(call: Call<CustomerLogout>, response: Response<CustomerLogout>) {
                AppDataBaseController.deleteAllRecentViewed(mContext)
                AppDataBaseController.deleteAllHomeData(mContext)
                AppDataBaseController.deleteAllResentSearchData(mContext)
                SweetAlertBox.dissmissSweetAlertBox()
                val shared = mContext.getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, MODE_PRIVATE)
                shared.edit().clear().apply()
                MakeToast().shortToast(mContext, mContext.getString(R.string.logout_msg))
                addToken()
            }

            override fun onFailure(call: Call<CustomerLogout>, t: Throwable) {
                t.printStackTrace()
            }
        }
        if (!checkConn(mContext)){
            (mContext as Activity).showSnackBar(mContext.getString(R.string.intenet_unavailable), Snackbar.LENGTH_LONG)
            return
        }
        SweetAlertBox().showProgressDialog(mContext)
        RetrofitCallback.customerLogoutCall(mContext, RetrofitCustomCallback(logoutCallback,mContext))
    }

    fun checkConn(context: Context): Boolean {
        val conMgr = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        return !(netInfo == null || !netInfo.isConnected || !netInfo.isAvailable)
    }

    private fun addToken() {
        SweetAlertBox.instance.showProgressDialog(mContext)
        RetrofitCallback.apiLoginCall(mContext, object : Callback<ApiLoginModel> {

            override fun onFailure(call: Call<ApiLoginModel>?, t: Throwable?) {
                t?.printStackTrace()
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<ApiLoginModel>?, response: Response<ApiLoginModel>?) {
                if (!(response?.body().isFault(response?.body())!! && response?.body().isError(response?.body())!!)) {
                    SweetAlertBox.dissmissSweetAlertBox()
                    AppSharedPreference.editSharedPreference(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_WK_TOKEN, response?.body()?.wkToken.toString())
                    AppSharedPreference.setLocale(mContext, response?.body()?.language!!)
                    setLocale(response.body()?.language!!)
                    val intent = (mContext as MainActivity).intent
                    (mContext as MainActivity)
                    intent.putExtra("updateHome", true)
                    mContext.startActivity(intent)
                    (mContext as MainActivity).finish()
                }
            }
        })
    }

    private fun setLocale(code: String?) {
        if (code != null) {
            val locale = Locale(code)
            Locale.setDefault(locale)
            val config = Configuration()
            config.locale = locale
            mContext.resources.updateConfiguration(config, mContext.resources.displayMetrics)
            if (Build.VERSION.SDK_INT >= 25) {
                val configuration = mContext.resources.configuration
                mContext.getApplicationContext().createConfigurationContext(configuration);
                mContext.createConfigurationContext(configuration);
            }
        }
    }

    fun onClickNotification(view: View) {
        (mContext as MainActivity).launchActivity(NotificationActivity::class.java)
    }

    fun onClickLogin(view: View) {
        (mContext as MainActivity).launchActivity(code = 1010, cls = LoginActivity::class.java, action = { putExtra("fromHome", "") })
    }

    fun onClickSignUp(view: View) {
        (mContext as MainActivity).launchActivity(CreateAccountActivity::class.java)
    }

    fun onClickFacebook(v: View) {
        if (!(mContext as MainActivity).isInternetConnAvailable()) {
            (mContext as MainActivity).showDialog(mContext)
        } else {
            (mContext as BaseActivity).openFaceBookLogin()
        }
    }

    fun onClickGmail(v: View) {
        if (!(mContext as MainActivity).isInternetConnAvailable()) {
            (mContext as MainActivity).showDialog(mContext)
        } else {
            (mContext as BaseActivity).openGoogleLogin()
        }
    }

    override fun getBrands(carousalAdapterModels: ArrayList<CarousalAdapterModel>) {
        this.carousalAdapterModels = carousalAdapterModels
    }

    fun setHomeModelData(homeDataModel: HomeDataModel) {
        this.homeDataModel = homeDataModel
    }

    fun setDrawerLayout(mDrawerLayout: androidx.drawerlayout.widget.DrawerLayout) {
        this.mDrawerLayout = mDrawerLayout
    }


}
