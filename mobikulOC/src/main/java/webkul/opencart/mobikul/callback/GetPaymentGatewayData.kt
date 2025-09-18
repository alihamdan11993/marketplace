package webkul.opencart.mobikul.callback

import webkul.opencart.mobikul.model.confirmmodel.Apgsenangpay

interface GetPaymentGatewayData {
    fun getData(apgsenangpay: Apgsenangpay, orderId: String)
}
