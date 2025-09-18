package webkul.opencart.mobikul.contactus.viewmodel

import retrofit2.Response
import webkul.opencart.mobikul.contactus.model.GetStoreLocationResponse
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.networkManager.ApiClient
import webkul.opencart.mobikul.networkManager.ApiInteface
import webkul.opencart.mobikul.utils.AppSharedPreference

object Repository{

    suspend fun getStoreLocation(viewModel: ContactUsViewModel) : Response<GetStoreLocationResponse>{
        return ApiClient.getClient(viewModel.mContext)!!.create(ApiInteface::class.java).
                getStoreLocation(AppSharedPreference.getWkToken(viewModel.mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
    }

    suspend fun contactus(viewModel: ContactUsViewModel) : Response<BaseModel>{
        return ApiClient.getClient(viewModel.mContext)!!.create(ApiInteface::class.java).
                contactUs(AppSharedPreference.getWkToken(viewModel.mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME),
                        viewModel.contactUsForm.name!!,
                        viewModel.contactUsForm.email!!,
                        viewModel.contactUsForm.enquiry!!)
    }

}