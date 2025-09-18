package webkul.opencart.mobikul.marketplace.callback

import webkul.opencart.mobikul.model.sellerprofilemodel.SellerProfile


interface GetSellerProfileData {
    fun getSellerProfileData(sellerProfile: SellerProfile)
}
