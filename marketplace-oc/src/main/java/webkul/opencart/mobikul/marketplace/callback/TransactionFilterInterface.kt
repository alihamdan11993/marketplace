package webkul.opencart.mobikul.marketplace.callback

import webkul.opencart.mobikul.marketplace.model.transactionInfo.TransactionRequest


interface TransactionFilterInterface {

    fun filterData(transactionRequest: TransactionRequest)

}