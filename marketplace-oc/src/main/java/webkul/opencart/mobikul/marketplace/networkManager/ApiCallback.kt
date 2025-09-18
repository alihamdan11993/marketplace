package webkul.opencart.mobikul.marketplace.networkManager

import android.content.Context
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Callback
import webkul.opencart.mobikul.Model.MPSellerListModel.SellerListModel
import webkul.opencart.mobikul.Model.MpSellerLatestProductModel.SellerLatestProductModel
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.helper.Utils
import webkul.opencart.mobikul.marketplace.addProduct.helper.AddProductConstant
import webkul.opencart.mobikul.marketplace.addProduct.model.AddProductModel
import webkul.opencart.mobikul.marketplace.addProduct.model.attributefiltermodel.Attributeresponse
import webkul.opencart.mobikul.marketplace.addProduct.model.attributemodel.Attribute
import webkul.opencart.mobikul.marketplace.addProduct.model.datamodel.Data
import webkul.opencart.mobikul.marketplace.addProduct.model.discountmodel.Discount
import webkul.opencart.mobikul.marketplace.addProduct.model.generalmodel.General
import webkul.opencart.mobikul.marketplace.addProduct.model.imagesmodel.GetImageData
import webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.*
import webkul.opencart.mobikul.marketplace.addProduct.model.manufacturefiltermodel.ManufactureModel
import webkul.opencart.mobikul.marketplace.addProduct.model.optionfiltermodel.OptionFilterModel
import webkul.opencart.mobikul.marketplace.addProduct.model.optionmodel.Option
import webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel.ProductList
import webkul.opencart.mobikul.marketplace.addProduct.model.producttabmodel.ProductTab
import webkul.opencart.mobikul.marketplace.addProduct.model.specialmodel.Special
import webkul.opencart.mobikul.marketplace.model.sellerCategoryModel.MpCategoryList
import webkul.opencart.mobikul.marketplace.model.sellerReview.*
import webkul.opencart.mobikul.marketplace.model.transactionInfo.TransactionInfoDataModel
import webkul.opencart.mobikul.marketplace.model.transactionInfo.TransactionRequest
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.model.fileupload.FileUpload
import webkul.opencart.mobikul.networkManager.ApiClient
import webkul.opencart.mobikul.networkManager.ApiInteface
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
object ApiCallback {


//    fun sellerAutocomplete(context: Context, autoCompleteText:String, sellerAutocompleteCallBack: Callback<AutocompleteCustDataResponse>) {
//        val sellerAutocomplete = ApiClient.getClient(context)!!.create(NetworkInterface::class.java).sellerAutocomplete(autoCompleteText)
//        sellerAutocomplete.enqueue(sellerAutocompleteCallBack)
//    }

    fun sellerAutocomplete(context: Context, autoCompleteText:String, sellerAutocompleteCallBack: Callback<ResponseBody>) {
        val sellerAutocomplete = ApiClient.getClient(context)!!.create(NetworkInterface::class.java).sellerAutocomplete(autoCompleteText)
        sellerAutocomplete.enqueue(sellerAutocompleteCallBack)
    }

    fun editSellerReview(context: Context, editReviewCallBack: Callback<BaseModel>, custId:String, custName:String, comment:String, reviewAttri: JSONObject, status: String) {
        val editReview = ApiClient.getClient(context)!!.create(NetworkInterface::class.java).editSellerReview(AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                custId, custName, comment, reviewAttri, status)
        editReview.enqueue(editReviewCallBack)
    }

    fun writeSellerReview(context: Context, writeAReviewCallBack: Callback<BaseModel>, sellerId:String, name:String, comment:String, reviewAttri: JSONObject) {
        val writeAReview = ApiClient.getClient(context)!!.create(NetworkInterface::class.java).writeSellerReview(AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                sellerId, name, comment, reviewAttri)
        writeAReview.enqueue(writeAReviewCallBack)
    }

    fun deleteReviews(context: Context, reviewIds : JSONArray, sellerProfileCallback: Callback<BaseModel>) {
        val sellerReviewDynamicField = ApiClient.getClient(context)!!.create(NetworkInterface::class.java).deleteReviews(AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME), reviewIds)
        sellerReviewDynamicField.enqueue(sellerProfileCallback)
    }

    fun getSellerReviewDynamicFieldCall(context: Context, sellerProfileCallback: Callback<SellerReviewField>) {
        val sellerReviewDynamicField = ApiClient.getClient(context)!!.create(NetworkInterface::class.java).getSellerReviewDynamicField(AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
        sellerReviewDynamicField.enqueue(sellerProfileCallback)
    }

    fun getReviewDetails(context: Context, reviewId:String, reviewDetailsCallBack: Callback<SellerReviewDetailsResponse>) {
        val reviewDetails = ApiClient.getClient(context)!!.create(NetworkInterface::class.java).getReviewDetails(AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME), reviewId)
        reviewDetails.enqueue(reviewDetailsCallBack)
    }

    fun getSellerRevieList(context: Context, sellerListReq: SellerListReq, sellerReviewList: Callback<SellerReviewListResponse>) {
        var date : String ?= if (sellerListReq.filter_createdate.isNullOrBlank()) null else sellerListReq.filter_createdate.toString()
        date?.let {
            val tDate = it.split("/")
            date = tDate[2]+"-"+tDate[1]+"-"+tDate[0]
        }

        val sellerReviewDynamicField = ApiClient.getClient(context)!!.create(NetworkInterface::class.java).getSellerRevieList(AppSharedPreference.getWkToken(context, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                sellerListReq.page,
                sellerListReq.limit,
                if (sellerListReq.sort.isNullOrBlank()) null else sellerListReq.sort.toString(),
                if (sellerListReq.order.isNullOrBlank()) null else sellerListReq.order.toString(),
                if (sellerListReq.filter_customer.isNullOrBlank()) null else sellerListReq.filter_customer.toString(),
                if (sellerListReq.filter_status.isNullOrBlank()) null else if (sellerListReq.filter_status.toString().equals("0")) null else (sellerListReq.filter_status.toInt()-1).toString(),
                date)//sellerListReq.filter_createdate.isNullOrBlank()) null else sellerListReq.filter_createdate.toString())
        sellerReviewDynamicField.enqueue(sellerReviewList)
    }

    fun contactSeller(mContext: Context, sellerId: String, message: String, subject: String, callback: Callback<BaseModel>) {
        ApiClient.getClient(mContext)
                ?.create(NetworkInterface::class.java)
                ?.contactSeller(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        sellerId,
                        message,
                        subject)
                ?.enqueue(callback)
    }

    fun getSellerProductList(mContext: Context, sort: String?, order: String?, page: String,
                             limit: String, path: String?, id: String,
                             callback: Callback<webkul.opencart.mobikul.marketplace.model.sellerProductModel.SellerLatestProductModel>) {

        ApiClient.getClient(mContext)
                ?.create(NetworkInterface::class.java)
                ?.getSellerProduct(Utils.screenWidth,
                        AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        sort, order, page, limit, path, id)
                ?.enqueue(callback)
    }

    fun getSellerProductCategory(mContext: Context, path: String, id: String, callback: Callback<MpCategoryList>) {
        ApiClient.getClient(mContext)
                ?.create(NetworkInterface::class.java)
                ?.getSellerProductCategory(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        path, id)
                ?.enqueue(callback)
    }


    fun getSellerList(mContext: Context, page: String, limit: String, callback: Callback<SellerListModel>) {
        ApiClient.getClient(mContext)
                ?.create(NetworkInterface::class.java)
                ?.getSellerList(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        page,
                        limit)
                ?.enqueue(callback)
    }

    fun getSellerLatestProduct(mContext: Context, page: String, limit: String, callback: Callback<SellerLatestProductModel>) {
        ApiClient.getClient(mContext)
                ?.create(NetworkInterface::class.java)
                ?.getSellerLatestProduct(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        page,
                        limit)
                ?.enqueue(callback)
    }

    fun getImages(mContext: Context, function: String, productId: String?, callback: Callback<GetImageData>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .getImages(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        function,
                        productId)
                .enqueue(callback)
    }

    fun setLinkData(mContext: Context, function: String, productOptionTab: String,
                    manufacturer: String, manufacturerId: String, productCategory: JSONArray?,
                    productFilter: JSONArray?, productRelated: JSONArray?, downloadable: JSONArray?,
                    callback: Callback<BaseModel>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .setLinkData(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        function, productOptionTab, manufacturer, manufacturerId, productCategory,
                        productFilter, productRelated, downloadable)
                .enqueue(callback)
    }

    fun deleteProduct(mContext: Context, productId: String, callback: Callback<BaseModel>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .deleteProduct(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        productId)
                .enqueue(callback)
    }

    fun productlist(mContext: Context, page: Int, page_limit: Int, callback: Callback<ProductList>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .productlist(page, page_limit, Utils.screenWidth,
                        AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
                .enqueue(callback)
    }

    fun addProduct(mContext: Context, productId: String?, callback: Callback<AddProductModel>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .addProduct(productId, AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
                .enqueue(callback)
    }

    fun filterName(mContext: Context, text: String, callback: Callback<FilterDataModel>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .filterName(text, AddProductConstant.FUNCTION_NAME_AUTOCOMPLETE_FILTER, AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
                .enqueue(callback)
    }

    fun downloadFilter(mContext: Context, text: String, callback: Callback<DownloadableProductModel>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .downloadFilter(text, AddProductConstant.FUNCTION_NAME_AUTOCOMPLETE_DOWNLOAD,
                        AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
                .enqueue(callback)
    }

    fun relatedProductFilter(mContext: Context, text: String, callback: Callback<RelatedProductModel>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .relatedProductFilter(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME), AddProductConstant.FUNCTION_NAME_AUTOCOMPLETE_RELATED, text)
                .enqueue(callback)
    }

    fun setImages(mContext: Context, function: String, array: JSONArray?, callback: Callback<BaseModel>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .setImages(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        function,
                        array)
                .enqueue(callback)
    }

    fun setOptionData(mContext: Context, function: String, productOption: JSONArray, callback: Callback<BaseModel>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .setOptionData(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        function,
                        "1",
                        productOption)
                .enqueue(callback)
    }

    fun getFilterOption(mContext: Context, text: String, callback: Callback<OptionFilterModel>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .getFilterOption(text, AddProductConstant.FUNCTION_NAME_AUTOCOMPLETE_OPTION, AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
                .enqueue(callback)
    }

    fun getManufacturer(mContext: Context, text: String, callback: Callback<ManufactureModel>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .manufactureFilter(text, AddProductConstant.FUNCTION_NAME_AUTOCOMPLETE_MANUFACTURER, AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
                .enqueue(callback)
    }


    fun setProductDataTab(mContext: Context, function: String, model: String, sku: String,
                          upc: String, ean: String, jan: String, isbn: String, mpn: String,
                          location: String, prevPrice: String, price: String, taxClassID: String,
                          quantity: String, minimum: String, subtract: String, stockStatusId: String,
                          shipping: String, keyword: String, image: String, dateAvailable: String, length: String,
                          width: String, height: String, lengthClassId: String, weight: String, weightClassId: String,
                          sortOrder: String, status: Int, callback: Callback<BaseModel>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .setProductDataTab(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        function, model, sku, upc, ean, jan, isbn, mpn, location, prevPrice, price, taxClassID,
                        quantity, minimum, subtract, stockStatusId, shipping, /*keyword,*/ image, dateAvailable,
                        length, width, height, lengthClassId, weight, weightClassId, sortOrder/*, status*/)
                .enqueue(callback)
    }

    fun setAttributeData(mContext: Context, function: String, productAttribute: JSONArray?, callback: Callback<BaseModel>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .setProductAttributeData(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        function, "1", productAttribute)
                .enqueue(callback)
    }

    fun attributeFilter(mContext: Context, filterName: String, callback: Callback<Attributeresponse>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .attributeFilter(filterName, AddProductConstant.FUNCTION_NAME_AUTOCOMPLETE_ATTRIBUTE, AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
                .enqueue(callback)
    }

    fun setProductDiscountData(mContext: Context, function: String, productDiscount: JSONArray?, callback: Callback<BaseModel>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .setProductDiscountData(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        function, "1", productDiscount)
                .enqueue(callback)
    }

    fun setProductSpecialData(mContext: Context, function: String, productDiscount: JSONArray?, callback: Callback<BaseModel>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .setProductSpecialData(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        function, "1", productDiscount)
                .enqueue(callback)
    }

    fun setProductGeneralData(mContext: Context/*, String product_id*/, function: String, productDescription: JSONArray, callback: Callback<BaseModel>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .setProductGeneralData(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME), /*product_id,*/
                        function, productDescription)
                .enqueue(callback)
    }

    fun addProductTab(mContext: Context, callback: Callback<ProductTab>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .getAddProudctTAB(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
                .enqueue(callback)
    }

    fun addProductGetData(mContext: Context, function: String, id: String?, callback: Callback<Data>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .addProductData(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME), function, id)
                .enqueue(callback)
    }

    fun getMultipartFileNew(mContext: Context, requestBody: RequestBody, requestBody1: RequestBody, part: MultipartBody.Part, callback: Callback<FileUpload>) {
        val call = ApiClient.getClient(mContext)!!.create(NetworkInterface::class.java).fileUploadCallNew(requestBody, requestBody1, part)
        call.enqueue(callback)
    }

    fun addProductGeneral(mContext: Context, function: String, productId: String?, callback: Callback<General>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .addProductGeneral(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME), function, productId)
                .enqueue(callback)
    }

    fun addProductSpecial(mContext: Context, function: String, id: String?, callback: Callback<Special>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .addProductSpecial(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME), function, id)
                .enqueue(callback)
    }

    fun addProductDiscount(mContext: Context, function: String, id: String?, callback: Callback<Discount>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .addProductDiscount(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME), function, id)
                .enqueue(callback)
    }

    fun addProductAttribute(mContext: Context, function: String, id: String?, callback: Callback<Attribute>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .addProductAttribute(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME), function, id)
                .enqueue(callback)
    }

    fun addProduct(mContext: Context, function: String, id: String?, callback: Callback<Links>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .addProduct(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME), function, id)
                .enqueue(callback)
    }


    fun addProductOption(mContext: Context, function: String, id: String?, callback: Callback<Option>) {
        ApiClient.getClient(mContext)!!
                .create(NetworkInterface::class.java)
                .addProductOption(AppSharedPreference.getWkToken(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME), function, id)
                .enqueue(callback)
    }


    fun getSellerTransactionInfo(context: Context, /*page: String*/transactionRequest: TransactionRequest, baseModelCallback: RetrofitCustomCallback<TransactionInfoDataModel>) {
        val getTransactionInfoCall = ApiClient.getClient(context)!!.create(NetworkInterface::class.java).getTransactionInfo(transactionRequest.filter_id,
                transactionRequest.filter_details, transactionRequest.filter_date, transactionRequest.filter_amount,
                transactionRequest.sort, transactionRequest.order, transactionRequest.page, transactionRequest.limit)
        getTransactionInfoCall.enqueue(baseModelCallback)
    }


//    ADD PRODUCT
}
