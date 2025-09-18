package webkul.opencart.mobikul.callback

interface BillingAddressId {
    fun getAddressID(id: String)
    fun getGuestShippingMethod(shippingMethod: webkul.opencart.mobikul.model.shippingmethodmodel.ShippingMethod)
}
