package webkul.opencart.mobikul.networkManager

import android.content.Context
import com.google.android.gms.auth.api.Auth
import com.google.android.gms.common.api.GoogleApiClient
import org.json.JSONObject
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.helper.Utils
import webkul.opencart.mobikul.model.addCustomerModel.AddCustomer
import webkul.opencart.mobikul.model.confirmmodel.ConfirmOrder
import webkul.opencart.mobikul.model.customerlogoutmodel.CustomerLogout
import webkul.opencart.mobikul.model.editaddressbookmodel.EditAddressbook
import webkul.opencart.mobikul.model.emptycartmodel.EmptyCart
import webkul.opencart.mobikul.model.fileupload.FileUpload
import webkul.opencart.mobikul.model.getaddressmodel.GetAddress
import webkul.opencart.mobikul.model.getselldatamodel.GetSellData
import webkul.opencart.mobikul.model.guestcheckoutmodel.GuestCheckout
import webkul.opencart.mobikul.model.guestshippingaddressmodel.GuestShippingAddress
import webkul.opencart.mobikul.model.manufactureInfomodel.Manufacture
import webkul.opencart.mobikul.model.myaccountmodel.MyAccount
import webkul.opencart.mobikul.model.orderreturnInfomodel.ReturnInfo
import webkul.opencart.mobikul.model.orderreturnmodel.OrderReturn
import webkul.opencart.mobikul.model.searchproductmodel.SearchProduct
import webkul.opencart.mobikul.model.sellerdashboardmodel.SellerDashboard
import webkul.opencart.mobikul.model.sellerordermodel.SellerOrder
import webkul.opencart.mobikul.model.sellerprofilemodel.SellerProfile
import webkul.opencart.mobikul.model.sellerwritereviewmodel.SellerWriteAReview
import webkul.opencart.mobikul.model.shippingaddressmodel.ShippingAddress
import webkul.opencart.mobikul.model.shippingmethodmodel.ShippingMethod
import webkul.opencart.mobikul.model.socailloginmodel.SocialLogin
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.ApiLoginModel
import webkul.opencart.mobikul.Model.CountryData.CountryDataModel
import webkul.opencart.mobikul.Model.GetShippingMethod.CartShippingMethod
import webkul.opencart.mobikul.helper.Utils.md5
import webkul.opencart.mobikul.model.addtocart.AddToCartModel
import webkul.opencart.mobikul.model.addtowishlist.AddtoWishlist
import webkul.opencart.mobikul.model.basemodel.AddHistory
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.model.dashboardmyorder.DashboardMyOrder
import webkul.opencart.mobikul.model.dashboardorderInfo.OrderInfo
import webkul.opencart.mobikul.model.gdprstatus.GdprModel
import webkul.opencart.mobikul.model.gethomepage.HomeDataModel
import webkul.opencart.mobikul.model.getproduct.ProductDetail
import webkul.opencart.mobikul.model.getwishlist.GetWishlist
import webkul.opencart.mobikul.model.loginmodel.LoginModel
import webkul.opencart.mobikul.model.paymentaddressmodel.PaymentAddress
import webkul.opencart.mobikul.model.paymentmethodmodel.PaymentMethod
import webkul.opencart.mobikul.model.productcategory.ProductCategory
import webkul.opencart.mobikul.model.productsearch.ProductSearch
import webkul.opencart.mobikul.model.registermodel.RagisterData
import webkul.opencart.mobikul.model.removefromcart.RemoveFromCart
import webkul.opencart.mobikul.model.returnorderrequestmodel.ReturnOrderRequest
import webkul.opencart.mobikul.model.rewarddatamodels.RewardData
import webkul.opencart.mobikul.model.sellerordermodel.SellerOrderHistory
import webkul.opencart.mobikul.model.transactionInfo.TransactionInfoDataModel
import webkul.opencart.mobikul.model.viewcartmodel.ViewCart
import webkul.opencart.mobikul.model.viewNotificationModel.ViewNotification
import webkul.opencart.mobikul.ViewMoreDataForLatest
import webkul.opencart.mobikul.helper.FirebaseCustomEvents
import webkul.opencart.mobikul.model.cmspagemodel.CmsPage
import webkul.opencart.mobikul.model.reviewlistmodel.ReviewList
import webkul.opencart.mobikul.model.subcategoryModel.SubCategoryModel
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.SweetAlertBox

object RetrofitCallback {

    fun registerDeviceToken(context: Context) {
        ApiClient.getClient(context)!!
                .create(ApiInteface::class.java)
                .registerCustomerDeviceToken(AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME), AppSharedPreference.getCustomerFirebaseToken(context))
                .execute()
    }


    fun getCountryData(mContext: Context, callback: Callback<CountryDataModel>) {
        ApiClient.getClient(mContext)!!.create(ApiInteface::class.java)
                .getCountryData()
                .enqueue(callback)
    }

    fun applyShippingCart(mContext: Context, code: String?, callback: Callback<BaseModel>) {
        ApiClient.getClient(mContext)!!.create(ApiInteface::class.java)
                .applyShippingCart(
                        AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        code)
                .enqueue(callback)
    }

    fun getShipping(mContext: Context, zoneId: String?, countryId: String?, postCode: String?, callback: Callback<CartShippingMethod>) {
        ApiClient.getClient(mContext)!!.create(ApiInteface::class.java)
                .getShipping(AppSharedPreference.getWkToken(mContext),
                        zoneId, countryId, postCode).enqueue(callback)
    }

    fun getInfo(mContext: Context, infoId: String, callback: Callback<CmsPage>) {
        ApiClient.getClient(mContext)
                ?.create(ApiInteface::class.java)
                ?.getInfo(
                        AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        infoId)
                ?.enqueue(callback)
    }

    fun getReviewList(mContext: Context, productId: String, page: String,
                      limit: String, callback: Callback<ReviewList>) {

        ApiClient.getClient(mContext)
                ?.create(ApiInteface::class.java)
                ?.getReviewList(
                        AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        productId,
                        page,
                        limit)
                ?.enqueue(callback)
    }

    fun getProductCarousal(mContext: Context, path: String, page: String, limit: String, order: String?,
                           sort: String?, callback: Callback<ViewMoreDataForLatest>) {
        ApiClient.getClient(mContext)
                ?.create(ApiInteface::class.java)
                ?.getHomepageCarousal("?route=api/wkrestapi/common/" + path,
                        AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        page,
                        limit,
                        Utils.screenWidth,
                        order,
                        sort)
                ?.enqueue(callback)
    }


    fun reOrderProduct(mContext: Context, orderId: String, orderProductId: String, callback: Callback<AddToCartModel>) {
        ApiClient.getClient(mContext)
                ?.create(ApiInteface::class.java)
                ?.reorderProduct(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        orderId,
                        orderProductId)
                ?.enqueue(callback)
    }

    fun addReturnDataRequest(mContext: Context, product_id: String, firstName: String, lastName: String,
                             email: String, telephone: String, orderId: String,
                             dateOrder: String, productName: String, model: String, quantity:
                             String, returnResonId: String, opend: String, comment: String, callback: Callback<BaseModel>) {

        val call = ApiClient.getClient(mContext)!!.create(ApiInteface::class.java)
                .addReturnDataRequest(product_id, firstName, lastName, email, telephone, orderId, dateOrder,
                        productName, model, quantity, returnResonId, opend, comment,
                        AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(callback)
    }

    fun returnDataRequest(mContext: Context, orderId: String, productId: String, callback: Callback<ReturnOrderRequest>) {
        val call = ApiClient.getClient(mContext)!!.create(ApiInteface::class.java)
                .retrunDataRequest(orderId = orderId,
                        productId = productId,
                        wk_token = AppSharedPreference.getWkToken(mContext,
                                Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(callback)
    }

    fun returnInfoCall(mContext: Context, returnId: String, callback: Callback<ReturnInfo>) {
        val call = ApiClient.getClient(mContext)!!.create(ApiInteface::class.java)
                .returnInfo(returnId, AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(callback)
    }

    fun orderReturnViewCall(mContext: Context, callback: Callback<OrderReturn>) {
        val call = ApiClient.getClient(mContext)!!.create(ApiInteface::class.java)
                .orderReturnView(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(callback)
    }

    fun shippingAddressForPaymentMethodCheckout(mContext: Context, function: String, addressId: String, paymentAddress: String,
                                                callback: Callback<PaymentMethod>) {
        val call = ApiClient.getClient(mContext)!!.create(ApiInteface::class.java).shippingAddressForPaymentMethodCheckout(function, addressId,
                paymentAddress, AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(callback)
    }

    fun searchProduct(mContext: Context, search: String, baseModelCallback: Callback<SearchProduct>) {
        FirebaseCustomEvents.sendSearchEvent(mContext)
        val call = ApiClient.getClient(mContext)!!.create(ApiInteface::class.java).searchProduct(search,
                AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(baseModelCallback)
    }


    fun checkEmail(mContext: Context, email: String, callback: Callback<BaseModel>) {
        val call = ApiClient.getClient(mContext)!!.create(ApiInteface::class.java).checkEmail(
                AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME), email)
        call.enqueue(callback)
    }

    fun getMultipartFile(mContext: Context, requestBody: RequestBody, part: MultipartBody.Part, callback: Callback<FileUpload>) {
        val call = ApiClient.getClient(mContext)!!.create(ApiInteface::class.java).fileUploadCall(requestBody, part)
        call.enqueue(callback)
    }

    fun getRewardPointCall(context: Context, reward: String, callback: Callback<BaseModel>) {
        val call = ApiClient.getClient(context)!!.create(ApiInteface::class.java).getRewardPoint(reward,
                AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(callback)
    }

    fun qrCodeLogin(context: Context, key:String ,baseModel: Callback<BaseModel>) {
        val call = ApiClient.getClient(context)!!.create(ApiInteface::class.java).qrCodeLogin(key, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(baseModel)
    }

    fun getHomePageCall(context: Context, homeDataModelCallback: Callback<HomeDataModel>) {
        val call = ApiClient.getClient(context)!!.create(ApiInteface::class.java).gethomedata(Utils.screenWidth,
                "5", "1", AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(homeDataModelCallback)
    }

    fun apiLoginCall(context: Context, callback: Callback<ApiLoginModel>) {
        FirebaseCustomEvents.sendLoginEvent(context)
        val call = ApiClient.getClient(context)!!.create(ApiInteface::class.java).apiLogin(
                Constant.API_USERNAME,
                md5(Constant.API_PASSWORD),
                AppSharedPreference.getCustomerId(context, Constant.CONFIGUREVIEW_SHARED_PREFERENCE_NAME),
                AppSharedPreference.getStoreCode(context, Constant.CONFIGUREVIEW_SHARED_PREFERENCE_NAME),
                AppSharedPreference.getCurrencyCode(context, Constant.CONFIGUREVIEW_SHARED_PREFERENCE_NAME))
        call.enqueue(callback)
    }

    fun getProductCall(context: Context, productId: String, profile_page:String?, callback: Callback<ProductDetail>) {
        val call = ApiClient.getClient(context)?.create(ApiInteface::class.java)?.getProduct(
                Utils.screenWidth,
                productId,
                profile_page,
                AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call?.enqueue(callback)
    }

    fun addToCartCall(context: Context, productId: String, quantity: String, option: JSONObject, selectedday:String? = null, cartCallback: Callback<AddToCartModel>) {
        FirebaseCustomEvents.sendAddToCartEvent(context)
        val cartCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).addToCart(productId, quantity, option, selectedday,
                AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        cartCall.enqueue(cartCallback)
    }

    fun addToCartWithoutOptionCall(context: Context, productId: String, quantity: String,selectedday : String?, cartCallback: Callback<AddToCartModel>) {
        FirebaseCustomEvents.sendAddToCartEvent(context)
        val cartCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).addToCartWithoutOption(productId, quantity, selectedday,
                AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        cartCall.enqueue(cartCallback)
    }


    fun userLoginCall(context: Context, username: String, password: String, cartCallback: Callback<LoginModel>) {
        val cartCall = ApiClient.getClient(context)?.create(ApiInteface::class.java)?.userLogin(username, password,
                AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                AppSharedPreference.getCustomerFirebaseToken(context))
        cartCall?.enqueue(cartCallback)
    }


    fun forgotPasswordCall(context: Context, username: String, cartCallback: Callback<BaseModel>) {
        val cartCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).forgotPassword(username,
                AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        cartCall.enqueue(cartCallback)
    }

    fun viewCartCall(context: Context, width: String, cartCallback: Callback<ViewCart>) {
        val cartCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).viewCart(width, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        cartCall.enqueue(cartCallback)
    }

    fun removeFromCartCall(context: Context, key: String, cartCallback: Callback<RemoveFromCart>) {
        val cartCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).removeFromCart(key, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        cartCall.enqueue(cartCallback)
    }

    fun updateCartCall(context: Context, `object`: JSONObject, cartCallback: Callback<BaseModel>) {
        val cartCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).updateCart(`object`, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        cartCall.enqueue(cartCallback)
    }

    fun productCategoryCall(context: Context, path: String, pageNumber: String, screen_width: String, limit: String, sort: String,
                            order: String, filter: String?, cartCallback: Callback<ProductCategory>) {
        val cartCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).productCategory(pageNumber, limit,
                Utils.screenWidth, path, sort, order, filter, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        cartCall.enqueue(cartCallback)
    }

    fun productSearchCall(context: Context, search: String, pageNumber: String, screen_width: String, limit: String, sort: String, order: String, cartCallback: Callback<ProductSearch>) {
        val cartCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).productSearch(pageNumber, limit, Utils.screenWidth, search, sort, order, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        cartCall.enqueue(cartCallback)
    }

    fun dashboardMyOrderCall(context: Context, page: String, cartCallback: Callback<DashboardMyOrder>) {
        val cartCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).dashboardMyorder(page, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        cartCall.enqueue(cartCallback)
    }

    fun languageCall(context: Context, code: String, baseModelCallback: Callback<BaseModel>) {
        val call = ApiClient.getClient(context)!!.create(ApiInteface::class.java).homePageLanguage(code, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(baseModelCallback)
    }

    fun currencyCall(context: Context, code: String, baseModelCallback: Callback<BaseModel>) {
        val call = ApiClient.getClient(context)!!.create(ApiInteface::class.java).homePageCurrency(code, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(baseModelCallback)
    }

    fun dashboardOrderInfoCall(context: Context, orderID: String, orderInfoCallback: Callback<OrderInfo>) {
        val call = ApiClient.getClient(context)!!.create(ApiInteface::class.java).dashboarOrderInfo(orderID, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(orderInfoCallback)
    }

    fun addToWishlistCall(context: Context, productId: String, wishlistCallback: Callback<AddtoWishlist>) {
        FirebaseCustomEvents.sendWishListEvent(context)
        val call = ApiClient.getClient(context)!!.create(ApiInteface::class.java).addToWishlist(productId, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(wishlistCallback)
    }

    fun getWishlistCall(context: Context, callback: Callback<GetWishlist>) {
        val call = ApiClient.getClient(context)!!.create(ApiInteface::class.java).getWishlist(Utils.screenWidth, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(callback)
    }

    fun viewNotificationCall(context: Context, callback: Callback<ViewNotification>) {
        val call = ApiClient.getClient(context)!!.create(ApiInteface::class.java).viewNotification(Utils.screenWidth, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(callback)
    }

    fun paymentAddressCheckoutCall(context: Context, function: String, paymentAddressCallback: Callback<PaymentAddress>) {
        val call = ApiClient.getClient(context)!!.create(ApiInteface::class.java).paymentAddressCheckout(function, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(paymentAddressCallback)
    }

    fun shippingAddressCheckoutCall(context: Context, function: String, addressId: String, shippingAddressCallback: Callback<ShippingAddress>) {
        val shippingAddressCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).shippingAddressCheckout(function, addressId,
                "existing", AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        shippingAddressCall.enqueue(shippingAddressCallback)

    }

    fun shippingMethodCheckoutCall(context: Context, function: String, addressId: String, paymentAddressCallback: Callback<webkul.opencart.mobikul.model.shippingmethodmodel.ShippingMethod>) {
        val call = ApiClient.getClient(context)!!.create(ApiInteface::class.java).shippingMethodCheckout(function, addressId, "existing", AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(paymentAddressCallback)
    }

    fun paymentMethodCheckoutCall(context: Context, function: String, comment: String, shippingMethod: String, paymentMethodCallback: Callback<PaymentMethod>) {
        val paymentMethodCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).paymentMethodCheckout(function, shippingMethod, comment, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        paymentMethodCall.enqueue(paymentMethodCallback)
    }

    fun removeFromWishlist(context: Context, productId: String, baseModelCallback: Callback<BaseModel>) {
        val call = ApiClient.getClient(context)!!.create(ApiInteface::class.java).removeFromWishlist(productId, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(baseModelCallback)
    }

    fun addCustomerCall(context: Context, customer_group_id: String, firstName: String, lastName: String, email: String,
                        telephone: String, /*fax: String, company: String, address_1: String, address_2: String, city: String,
                        postCode: String, country_Id: String, zoneID: String, */password: String, isSubscribe: String, agree: String,
                        check: String, storeName: String, customerLoginCallback: Callback<AddCustomer>) {
        FirebaseCustomEvents.sendSignupEvent(context)
        val call = ApiClient.getClient(context)!!.create(ApiInteface::class.java).addCustomer(customer_group_id, firstName, lastName,
                email, telephone/*, fax, company, address_1, address_2,
                city, postCode, country_Id, zoneID*/, password, isSubscribe, agree, check, storeName,
                AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                AppSharedPreference.getCustomerFirebaseToken(context))
        call.enqueue(customerLoginCallback)
    }

    fun confirmCheckoutCall(context: Context, function: String, width: String, paymentMethod: String, comment: String, agree: String, confirmOrderCallback: Callback<ConfirmOrder>) {
        val confirmOrderCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).confirmOrderCheckout(width, function,
                paymentMethod, comment, agree, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        confirmOrderCall.enqueue(confirmOrderCallback)
    }

    fun confirmOrderCall(context: Context, state: String?, confirmOrderCallback: Callback<webkul.opencart.mobikul.model.confirmordermodel.ConfirmOrder>) {
        val confirmOrderCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java)
                .confirmOrder(AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME), state)
        confirmOrderCall.enqueue(confirmOrderCallback)
    }

    fun manufactureInfoCall(context: Context, page: String, limit: String, width: String, manufacture: String, sort: String, order: String, manufactureCallback: Callback<Manufacture>) {
        val manufactureCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).manufactureInfo(page, limit, width, manufacture, sort, order, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        manufactureCall.enqueue(manufactureCallback)
    }

    fun guestCheckoutCall(context: Context, function: String, checkoutCallback: Callback<GuestCheckout>) {
        val guestCheckoutCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).guestCheckout(function, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        guestCheckoutCall.enqueue(checkoutCallback)
    }

    fun guestCheckoutForShippingMethod(context: Context, shipping: String, function: String, email: String, telephone: String, fax: String, firstName: String, lastName: String,
                                       company: String, address1: String, address2: String, city: String, postcode: String, country_id: String, zoneId: String, shippingMethodCallback: Callback<ShippingMethod>) {
        val shippingMethodCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).guestWithoutShipping(shipping, function, email, telephone,
                fax, firstName, lastName, company, address1, address2, city, postcode, country_id, zoneId, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        shippingMethodCall.enqueue(shippingMethodCallback)
    }

    fun guestCheckoutForShippingAddress(context: Context, shipping: String, function: String, email: String, telephone: String, fax: String, firstName: String, lastName: String,
                                        company: String, address1: String, address2: String, city: String, postcode: String, country_id: String, zoneId: String, shippingMethodCallback: Callback<GuestShippingAddress>) {
        val shippingMethodCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).guestWithShipping(shipping, function, email, telephone,
                fax, firstName, lastName, company, address1, address2, city, postcode, country_id, zoneId, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        shippingMethodCall.enqueue(shippingMethodCallback)
    }

    fun addAddressBook(context: Context, addressId: String?, addressBookCallback: Callback<EditAddressbook>) {
        val call = ApiClient.getClient(context)!!.create(ApiInteface::class.java).addAddressBook(addressId, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        call.enqueue(addressBookCallback)
    }

    fun getSubCategory(mContext: Context, id: String, callback: Callback<SubCategoryModel>) {
        ApiClient.getClient(mContext)
                ?.create(ApiInteface::class.java)
                ?.getSubCategoryApi(Utils.screenWidth,
                        AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        id)
                ?.enqueue(callback)
    }

    fun writeReviewCall(context: Context, name: String, text: String, rating: String, productID: String, callback: Callback<BaseModel>) {
        val baseModelCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).writeReview(name, text, rating, productID, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        baseModelCall.enqueue(callback)
    }

    fun customerLogoutCall(context: Context, logoutCallback: Callback<CustomerLogout>) {
        val logoutCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).customerLogout(AppSharedPreference.getWkToken(context,
                Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        logoutCall.enqueue(logoutCallback)
    }

    fun myAccountCall(context: Context, myAccountCallback: Callback<MyAccount>) {
        val accountCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).myAccount(AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        accountCall.enqueue(myAccountCallback)
    }

    fun addSocailLogin(context: Context, firstName: String, lastName: String, email: String, personId: String, socailLoginCallback: Callback<SocialLogin>) {
        val socailLoginCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).addSocailLogin(firstName, email, lastName, personId, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                AppSharedPreference.getCustomerFirebaseToken(context))
        socailLoginCall.enqueue(socailLoginCallback)
    }


    fun addSocailLogin(context: Context, firstName: String, lastName: String, email: String, personId: String) {
        FirebaseCustomEvents.sendSocialLoginEvent(context)
        var socailLoginCallback = object : Callback<SocialLogin> {
            override fun onFailure(call: Call<SocialLogin>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(call: Call<SocialLogin>, response: Response<SocialLogin>) {
                if (SweetAlertBox.sweetAlertDialog != null) {
                    SweetAlertBox.dissmissSweetAlertBox()
                }
                if (response.body()?.error == 1) {
                    MakeToast().shortToast(context, response.body()?.message)
                } else {
                    AppSharedPreference.editSharedPreference(context,
                            Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS, response.body()?.cartTotal)
                    AppSharedPreference.editSharedPreference(context,
                            Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CUSTOMER_EMAIL, response.body()?.email!!)
                    AppSharedPreference.editSharedPreference(context,
                            Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CUSTOMER_ID, response.body()?.customerId!!)
                    AppSharedPreference.editSharedPreference(context,
                            Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CUSTOMER_NAME, response.body()?.firstname!!)
                    AppSharedPreference.editBooleanSharedPreference(context,
                            Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_IS_LOGGED_IN, true)
                }
            }
        }
        SweetAlertBox().showProgressDialog(context)
        val socailLoginCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).addSocailLogin(firstName, email, lastName, personId, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                AppSharedPreference.getCustomerFirebaseToken(context))
        socailLoginCall.enqueue(RetrofitCustomCallback(socailLoginCallback, context))
    }

    fun getSellerOrderCall(context: Context, page: String, filterOrder: String, filterDate: String, filterName: String, filterStatus: String, sellerOrderCallback: Callback<SellerOrder>) {
        val sellerOrderCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).getSellerOrder(page, filterOrder, filterDate, filterName, filterStatus, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        sellerOrderCall.enqueue(sellerOrderCallback)
    }

    fun getSellerOrderNewCall(context: Context, orderId: String, sellerOrderCallback: Callback<SellerOrderHistory>) {
        val sellerOrderCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).getSellerOrderNew(orderId, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        sellerOrderCall.enqueue(sellerOrderCallback)
    }

    fun getSellerDashboardCall(context: Context, range: String, sellerDashboardCallback: Callback<SellerDashboard>) {
        val sellerDashboardCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).getSellerDashboar(range, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        sellerDashboardCall.enqueue(sellerDashboardCallback)
    }

    fun getSellDataCall(context: Context, sellDataCallback: Callback<GetSellData>) {
        val sellDataCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).getSellData(Utils.screenWidth, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        sellDataCall.enqueue(sellDataCallback)
    }

    fun getSellerProfileCall(context: Context, id: String, sellerProfileCallback: Callback<SellerProfile>) {
        val sellerProfileCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).getSellerProfile(Utils.screenWidth, id, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        sellerProfileCall.enqueue(sellerProfileCallback)
    }

    fun getSellerWriteAReviewCall(context: Context, seller_id: String, name: String, text: String, price_rating: String, value_rating: String, quality_rating: String, sellerWriteAReviewCallback: Callback<SellerWriteAReview>) {
        val sellerWriteAReviewCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).getSellerReview(seller_id, name, text, price_rating, value_rating, quality_rating, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        sellerWriteAReviewCall.enqueue(sellerWriteAReviewCallback)
    }

    fun getEmptyCartCall(context: Context, emptyCartCallback: Callback<EmptyCart>) {
        val emptyCartCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).getEmptyCart(AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        emptyCartCall.enqueue(emptyCartCallback)
    }

    fun getAddressCall(context: Context, getAddressCallback: Callback<GetAddress>) {
        val getAddressCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).getAdress(AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        getAddressCall.enqueue(getAddressCallback)
    }

    fun deleteAddressCall(context: Context, addressId: String, baseModelCallback: Callback<BaseModel>) {
        val baseModelCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).deleteAddress(addressId, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        baseModelCall.enqueue(baseModelCallback)
    }


    /* Implementing changes from vlooey to retrofit*/

    fun accountInfo(context: Context, firstName: String, lastName: String, emailAddr: String, accinfoPhoneValue: String, accinfoFaxValue: String, baseModelCallback: RetrofitCustomCallback<BaseModel>) {
        val accountInfoCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).accountInfo(firstName, lastName, emailAddr, accinfoPhoneValue, accinfoFaxValue, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        accountInfoCall.enqueue(baseModelCallback)
    }


    fun contactSeller(context: Context, seller_id: String, subject: String, message: String, baseModelCallback: RetrofitCustomCallback<BaseModel>) {
        val accountInfoCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).contactSaeller(seller_id, subject, message, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        accountInfoCall.enqueue(baseModelCallback)
    }

    fun applyCoupanCode(context: Context, coupan: String, baseModelCallback: RetrofitCustomCallback<BaseModel>) {
        val accountInfoCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).applyCoupan(coupan, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        accountInfoCall.enqueue(baseModelCallback)
    }


    fun applyVoucherCode(context: Context, coupan: String, baseModelCallback: RetrofitCustomCallback<BaseModel>) {
        val accountInfoCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).applyVoucher(coupan, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        accountInfoCall.enqueue(baseModelCallback)
    }

    fun editPassword(context: Context, newPassword: String, baseModelCallback: RetrofitCustomCallback<BaseModel>) {
        val accountInfoCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).editPassword(newPassword, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        accountInfoCall.enqueue(baseModelCallback)
    }

    fun getTransactionInfo(context: Context, page: String, baseModelCallback: RetrofitCustomCallback<TransactionInfoDataModel>) {
        val getTransactionInfoCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).getTransactionInfo(page, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        getTransactionInfoCall.enqueue(baseModelCallback)
    }

    fun getRewardPoint(context: Context, page: String, baseModelCallback: RetrofitCustomCallback<RewardData>) {
        val getTransactionInfoCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).getRewardPoints(page, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        getTransactionInfoCall.enqueue(baseModelCallback)
    }


    fun addHistory(context: Context, orderId: String, selected_order_status_id: String, notifyAdmin: String, notify: String, commentToAdmin: String, baseModelCallback: RetrofitCustomCallback<AddHistory>) {
        val accountInfoCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).addHistory(orderId, selected_order_status_id, notifyAdmin, notify, commentToAdmin, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        accountInfoCall.enqueue(baseModelCallback)
    }


    fun addHistory(context: Context, orderId: String, selected_order_status_id: String, product_ids: String, commentToAdmin: String, baseModelCallback: RetrofitCustomCallback<AddHistory>) {
        val accountInfoCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).addHistory(orderId, selected_order_status_id, product_ids, commentToAdmin, AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        accountInfoCall.enqueue(baseModelCallback)
    }

    fun addAddress(context: Context, customerId: String, addressId: String?, firstName: String, lastName: String, company: String, streetAdd1: String,
                   streetAdd2: String, city: String, state: String, zip: String, country_id: String, defaultAddress: Int,
                   baseModelCallback: RetrofitCustomCallback<BaseModel>) {
        val setNewsletterCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).addAddress(customerId, addressId, firstName, lastName,
                company, streetAdd1, streetAdd2, city, state, zip, country_id, defaultAddress.toString(),
                AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        setNewsletterCall.enqueue(baseModelCallback)
    }


    fun registerCalling(context: Context, baseModelCallback: RetrofitCustomCallback<RagisterData>) {
        val getTransactionInfoCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).registerUser(AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        getTransactionInfoCall.enqueue(baseModelCallback)
    }


    fun getGdprStatusCalling(context: Context, baseModelCallback: RetrofitCustomCallback<GdprModel>) {
        val getTransactionInfoCall = ApiClient.getClient(context)!!.create(ApiInteface::class.java).getGdprStatus(AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        getTransactionInfoCall.enqueue(baseModelCallback)
    }


}
