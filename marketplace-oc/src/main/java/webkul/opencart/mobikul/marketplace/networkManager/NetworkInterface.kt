package webkul.opencart.mobikul.marketplace.networkManager

import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.http.*
import webkul.opencart.mobikul.Model.MPSellerListModel.SellerListModel
import webkul.opencart.mobikul.Model.MpSellerLatestProductModel.SellerLatestProductModel
import webkul.opencart.mobikul.marketplace.addProduct.model.AddProductModel
import webkul.opencart.mobikul.marketplace.addProduct.model.attributefiltermodel.Attributeresponse
import webkul.opencart.mobikul.marketplace.addProduct.model.attributemodel.Attribute
import webkul.opencart.mobikul.marketplace.addProduct.model.choosecategory.Category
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
import webkul.opencart.mobikul.marketplace.model.sellerReview.AutocompleteCustDataResponse
import webkul.opencart.mobikul.marketplace.model.sellerReview.SellerReviewDetailsResponse
import webkul.opencart.mobikul.marketplace.model.sellerReview.SellerReviewField
import webkul.opencart.mobikul.marketplace.model.sellerReview.SellerReviewListResponse
import webkul.opencart.mobikul.marketplace.model.transactionInfo.TransactionInfoDataModel
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.model.fileupload.FileUpload
import webkul.opencart.mobikul.networkManager.ApiInteface

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
interface NetworkInterface {

    //    ADD PRODUCT


    @Multipart
    @POST("?route=api/wkrestapi/marketplace/upload")
    fun fileUploadCallNew(
            @Part("type") requestBody: RequestBody, @Part("wk_token") requestBody1: RequestBody,
            @Part file: MultipartBody.Part): Call<FileUpload>

    @FormUrlEncoded
    @POST(PRODUCT_DELETE)
    fun deleteProduct(
            @Field("wk_token") wkToken: String,
            @Field("product_id") productId: String
    ): Call<BaseModel>

    @FormUrlEncoded
    @POST(PRODUCT_LIST)
    fun productlist(
            @Field("page") page1: Int,
            @Field("limit") limit1: Int,
            @Field("width") width: String,
            @Field("wk_token") wkToken: String): Call<ProductList>

    @FormUrlEncoded
    @POST(SUBMIT_PRODUCT)
    fun addProduct(
            @Field("product_id") product_id: String?,
            @Field("wk_token") wkToken: String): Call<AddProductModel>

    @FormUrlEncoded
    @POST(SELLER_ADD_PRODUCT_AUTOCOMPLETE_API)
    fun getFilterOption(
            @Field("filter_name") filterName: String,
            @Field("function") function: String,
            @Field("wk_token") wkToken: String
    ): Call<OptionFilterModel>

    @FormUrlEncoded
    @POST(SELLER_ADD_PRODUCT_AUTOCOMPLETE_API)
    fun manufactureFilter(
            @Field("filter_name") filterName: String,
            @Field("function") function: String,
            @Field("wk_token") wkToken: String
    ): Call<ManufactureModel>

    @GET(ADD_PRODUCT_CATEGORY)
    fun categoryFilter(
            @Query("category_id") categoryId: String
    ): Call<Category>

    @FormUrlEncoded
    @POST(SELLER_ADD_PRODUCT_AUTOCOMPLETE_API)
    fun filterName(
            @Field("filter_name") filterName: String,
            @Field("function") function: String,
            @Field("wk_token") wkToken: String
    ): Call<FilterDataModel>

    @FormUrlEncoded
    @POST(SELLER_ADD_PRODUCT_AUTOCOMPLETE_API)
    fun downloadFilter(
            @Field("filter_name") filterName: String,
            @Field("function") function: String,
            @Field("wk_token") wkToken: String
    ): Call<DownloadableProductModel>

    @FormUrlEncoded
    @POST(SELLER_ADD_PRODUCT_AUTOCOMPLETE_API)
    fun relatedProductFilter(
            @Field("wk_token") wkToken: String,
            @Field("function") function: String,
            @Field("filter_name") filterName: String
    ): Call<RelatedProductModel>

    @FormUrlEncoded
    @POST(SELLER_ADD_PRODUCT_AUTOCOMPLETE_API)
    fun attributeFilter(
            @Field("filter_name") filterName: String,
            @Field("function") function: String,
            @Field("wk_token") wkToken: String
    ): Call<Attributeresponse>

    /*@FormUrlEncoded
    @POST(SELLER_ADD_PRODUCT_AUTOCOMPLETE_API)
    fun optionFilter(
            @Field("filter_name") filterName: String,
            @Field("function") function: String,
            @Field("wk_token") wkToken: String
    ): Call<BaseModel>
*/
    @FormUrlEncoded
    @POST(SET_PRODUCT_DATA)
    fun setImages(
            @Field("wk_token") wkToken: String,
            @Field("function") function: String,
            @Field("product_image") productImages: JSONArray?
    ): Call<BaseModel>


    @FormUrlEncoded
    @POST(SET_PRODUCT_DATA)
    fun setLinkData(
            @Field("wk_token") wkToken: String,
            @Field("function") function: String,
            @Field("product_option_tab") productOptionTab: String,
            @Field("manufacturer") manufacturer: String,
            @Field("manufacturer_id") manufacturerId: String,
            @Field("product_category") productCategory: JSONArray?,
            @Field("product_filter") productFilter: JSONArray?,
            @Field("product_related") productRelated: JSONArray?,
            @Field("product_download") download: JSONArray?
    ): Call<BaseModel>

    @FormUrlEncoded
    @POST(SET_PRODUCT_DATA)
    fun setOptionData(
            @Field("wk_token") wkToken: String,
            @Field("function") function: String,
            @Field("product_option_tab") productOptionTab: String,
            @Field("product_option") productOption: JSONArray
    ): Call<BaseModel>

    @FormUrlEncoded
    @POST(SET_PRODUCT_DATA)
    fun setProductDataTab(
            @Field("wk_token") wkToken: String,
            @Field("function") function: String,
            @Field("model") model: String,
            @Field("sku") sku: String,
            @Field("upc") upc: String,
            @Field("ean") ean: String,
            @Field("jan") jan: String,
            @Field("isbn") isbn: String,
            @Field("mpn") mpn: String,
            @Field("location") location: String,
            @Field("prevPrice") prevPrice: String,
            @Field("price") price: String,
            @Field("tax_class_id") taxClassId: String,
            @Field("quantity") quantity: String,
            @Field("minimum") minimum: String,
            @Field("subtract") subtract: String,
            @Field("stock_status_id") stockStatusId: String,
            @Field("shipping") shipping: String,
          //  @Field("keyword") keyword: String,
            @Field("image") image: String,
            @Field("date_available") dateAvailable: String,
            @Field("length") length: String,
            @Field("width") width: String,
            @Field("height") height: String,
            @Field("length_class_id") lengthClassId: String,
            @Field("weight") weight: String,
            @Field("weight_class_id") weightClassId: String,
            @Field("sort_order") sortOrder: String//,
       //     @Field("status") status: Int
    ): Call<BaseModel>

    @FormUrlEncoded
    @POST(SET_PRODUCT_DATA)
    fun setProductAttributeData(
            @Field("wk_token") wkToken: String,
            @Field("function") function: String,
            @Field("product_attribute_tab") productAttributeTab: String,
            @Field("product_attribute") productArray: JSONArray?
    ): Call<BaseModel>

    @FormUrlEncoded
    @POST(SET_PRODUCT_DATA)
    fun setImagesData(
            @Field("wk_token") wktoken: String,
            @Field("function") function: String,
            @Field("product_image") productImage: JSONArray): Call<BaseModel>

    @FormUrlEncoded
    @POST(SET_PRODUCT_DATA)
    fun setProductGeneralData(
            @Field("wk_token") wkToken: String,
            /*@Field("product_id") String product_id,*/
            @Field("function") function: String,
            @Field("product_description") productDescription: JSONArray
    ): Call<BaseModel>

    @FormUrlEncoded
    @POST(SET_PRODUCT_DATA)
    fun setProductDiscountData(
            @Field("wk_token") wkToken: String,
            @Field("function") function: String,
            @Field("product_discount_tab") productDiscountTab: String,
            @Field("product_discount") productDiscount: JSONArray?
    ): Call<BaseModel>

    @FormUrlEncoded
    @POST(SET_PRODUCT_DATA)
    fun setProductSpecialData(
            @Field("wk_token") wkToken: String,
            @Field("function") function: String,
            @Field("product_special_tab") productDiscountTab: String,
            @Field("product_special") productDiscount: JSONArray?
    ): Call<BaseModel>

    @FormUrlEncoded
    @POST(ADD_PRODUCT)
    fun addProductSpecial(
            @Field("wk_token") wkToken: String,
            @Field("function") function: String,
            @Field("product_id") productId: String?
    ): Call<Special>

    @FormUrlEncoded
    @POST(ADD_PRODUCT)
    fun addProductDiscount(
            @Field("wk_token") wkToken: String,
            @Field("function") function: String,
            @Field("product_id") productId: String?
    ): Call<Discount>

    @FormUrlEncoded
    @POST(ADD_PRODUCT)
    fun addProductAttribute(
            @Field("wk_token") wkToken: String,
            @Field("function") function: String,
            @Field("product_id") productId: String?
    ): Call<Attribute>

    @FormUrlEncoded
    @POST(ADD_PRODUCT)
    fun addProduct(
            @Field("wk_token") wkToken: String,
            @Field("function") function: String,
            @Field("product_id") productId: String?
    ): Call<Links>

    @FormUrlEncoded
    @POST(ADD_PRODUCT)
    fun addProductOption(
            @Field("wk_token") wkToken: String,
            @Field("function") function: String,
            @Field("product_id") productId: String?
    ): Call<Option>

    @FormUrlEncoded
    @POST(ADD_PRODUCT)
    fun getImages(
            @Field("wk_token") wkToken: String,
            @Field("function") function: String,
            @Field("product_id") productId: String?
    ): Call<GetImageData>


    @FormUrlEncoded
    @POST(ADD_PRODUCT)
    fun addProductGeneral(
            @Field("wk_token") wkToken: String,
            @Field("function") function: String,
            @Field("product_id") id: String?
    ): Call<General>

    @FormUrlEncoded
    @POST(ADD_PRODUCT)
    fun addProductData(
            @Field("wk_token") wkToken: String,
            @Field("function") function: String,
            @Field("product_id") id: String?
    ): Call<Data>

    @FormUrlEncoded
    @POST(ADD_PRODUCT_TAB)
    fun getAddProudctTAB(
            @Field("wk_token") wkToken: String
    ): Call<ProductTab>


    @FormUrlEncoded
    @POST(Companion.GET_SELLERS_LIST)
    fun getSellerList(
            @Field("wk_token") wkToken: String,
            @Field("page") page: String,
            @Field("limit") limit: String
    ): Call<SellerListModel>


    @FormUrlEncoded
    @POST(Companion.GET_SELLERS_LATEST_PRODUCT)
    fun getSellerLatestProduct(
            @Field("wk_token") wkToken: String,
            @Field("page") page: String,
            @Field("limit") limit: String
    ): Call<SellerLatestProductModel>


    @FormUrlEncoded
    @POST(Companion.GET_SELLER_PRODUCT)
    fun getSellerProduct(
            @Field("width") width: String,
            @Field("wk_token") wkToken: String,
            @Field("sort") sort: String?,
            @Field("order") order: String?,
            @Field("page") page: String,
            @Field("limit") limit: String,
            @Field("path") path: String?,
            @Field("id") id: String
    ): Call<webkul.opencart.mobikul.marketplace.model.sellerProductModel.SellerLatestProductModel>

    @FormUrlEncoded
    @POST(Companion.GET_SELLER_PRODUCT_CATEGORY)
    fun getSellerProductCategory(@Field("wk_token") wkToken: String,
                                 @Field("path") path: String,
                                 @Field("id") id: String): Call<MpCategoryList>

    @FormUrlEncoded
    @POST(Companion.CONTACT_SELLER)
    fun contactSeller(@Field("wk_token") wkToken: String,
                      @Field("seller_id") sellerId: String,
                      @Field("message") message: String,
                      @Field("subject") subject: String): Call<BaseModel>



    @FormUrlEncoded
    @POST(Companion.SELLER_REVIEW_DYNAMIC_FIELDS)
    fun getSellerReviewDynamicField(
            @Field("wk_token") wk_token: String
    ): Call<SellerReviewField>

    @FormUrlEncoded
    @POST(Companion.SELLER_REVIEW_DETAILS)
    fun getReviewDetails(
            @Field("wk_token") wk_token: String,
            @Field("review_id") review_id: String
    ): Call<SellerReviewDetailsResponse>

    @FormUrlEncoded
    @POST(Companion.SELLER_WRITE_A_REVIEW)
    fun writeSellerReview(
            @Field("wk_token") wk_token: String,
            @Field("seller_id") seller_id: String,
            @Field("name") name: String,
            @Field("text") text: String,
            @Field("review_attributes") jsonObject: JSONObject
    ): Call<BaseModel>

    @FormUrlEncoded
    @POST(Companion.SELLER_EDIT_A_REVIEW)
    fun editSellerReview(
            @Field("wk_token") wk_token: String,
            @Field("cust_id") seller_id: String,
            @Field("customer") name: String,
            @Field("text") text: String,
            @Field("review_attributes") jsonObject: JSONObject,
            @Field("status") status: String
    ): Call<BaseModel>


//    @GET(Companion.SELLER_REVIEW_AUTOCOMPLETE)
//    fun sellerAutocomplete(@Query("filter_customer") filter_customer: String
//    ): Call<AutocompleteCustDataResponse>

    @GET(Companion.SELLER_REVIEW_AUTOCOMPLETE)
    fun sellerAutocomplete(@Query("filter_customer") filter_customer: String
    ): Call<ResponseBody>


    @FormUrlEncoded
    @POST(Companion.GET_SELLER_REVIEW_LIST)
    fun getSellerRevieList(
            @Field("wk_token") wk_token: String,
            @Field("page") page: Int,
            @Field("limit") limit: String,
            @Field("sort") sort: String?,
            @Field("order") order: String?,
            @Field("filter_customer") filter_customer: String?,
            @Field("filter_status") filter_status: String?,
            @Field("filter_createdate") filter_createdate: String?
    ): Call<SellerReviewListResponse>


    @FormUrlEncoded
    @POST(Companion.SELLER_REVIEW_LIST_DELETE)
    fun deleteReviews(
            @Field("wk_token") wk_token: String,
            @Field("review_ids") review_ids: JSONArray
    ): Call<BaseModel>

    @FormUrlEncoded
    @POST(GET_TRANSACTION_INFO)
    fun getTransactionInfo(
            @Field("filter_id") filter_id: String,
            @Field("filter_details") filter_details: String,
            @Field("filter_date") filter_date: String,
            @Field("filter_amount") filter_amount: String,
            @Field("sort") sort: String,
            @Field("order") order: String,
            @Field("page") page: Int,
            @Field("limit") limit: String
    ): Call<TransactionInfoDataModel>

    companion object {
        //    ADD PRODUCT
        const val ADD_PRODUCT_TAB = "?route=api/wkrestapi/marketplace/getProductTabs"
        const val ADD_PRODUCT = "?route=api/wkrestapi/marketplace/getProductData"
        const val SET_PRODUCT_DATA = "?route=api/wkrestapi/marketplace/setProductData"
        const val ADD_PRODUCT_MANUFACTURE = "?route=api/wkrestapi/marketplace/manufacturer"
        const val ADD_PRODUCT_CATEGORY = "?route=account/customerpartner/addproduct/getcategories"
        const val ADD_PRODUCT_FILTER = "?route=api/wkrestapi/marketplace/filter"
        const val ADD_PRODUCT_DOWNLOAD = "?route=api/wkrestapi/marketplace/download"
        const val ADD_PRODUCT_RELATED = "?route=api/wkrestapi/marketplace/product"
        const val ADD_PRODUCT_ATTRIBUTE = "?route=api/wkrestapi/marketplace/attribute"
        const val ADD_PRODUCT_OPTION = "?route=api/wkrestapi/marketplace/option"
        const val SUBMIT_PRODUCT = "?route=api/wkrestapi/marketplace/addProduct"
        const val PRODUCT_LIST = "?route=api/wkrestapi/marketplace/productList"
        const val PRODUCT_DELETE = "?route=api/wkrestapi/marketplace/deleteProduct"
        //    ADD PRODUCT

        const val GET_SELLERS_LIST = "?route=api/wkrestapi/marketplace/getSellers"
        const val GET_SELLERS_LATEST_PRODUCT = "?route=api/wkrestapi/marketplace/getLatestProducts"
        const val GET_SELLER_PRODUCT = "?route=api/wkrestapi/marketplace/getSellerProducts"
        const val GET_SELLER_PRODUCT_CATEGORY = "?route=api/wkrestapi/marketplace/getSellerSubCategory"

        const val CONTACT_SELLER = "?route=api/wkrestapi/marketplace/contactToSeller"

        const val SELLER_REVIEW_DETAILS = "index.php?route=api/wkrestapi/marketplace/getReviewDetails"
        const val SELLER_REVIEW_DYNAMIC_FIELDS = "index.php?route=api/wkrestapi/marketplace/getReviewFields"
        const val GET_SELLER_REVIEW_LIST = "index.php?route=api/wkrestapi/marketplace/getReviews"
        const val SELLER_REVIEW_LIST_DELETE = "index.php?route=api/wkrestapi/marketplace/deleteReviews"
        const val SELLER_WRITE_A_REVIEW = "index.php?route=api/wkrestapi/marketplace/writeReview"
        const val SELLER_EDIT_A_REVIEW = "index.php?route=api/wkrestapi/marketplace/editReview"
        const val SELLER_REVIEW_AUTOCOMPLETE = "index.php?route=account/customerpartner/review/autocomplete"

        const val SELLER_ADD_PRODUCT_AUTOCOMPLETE_API = "index.php?route=api/wkrestapi/marketplace/autocomplete"
        const val GET_TRANSACTION_INFO = "index.php?route=api/wkrestapi/marketplace1/getTransactions"//

    }

}
