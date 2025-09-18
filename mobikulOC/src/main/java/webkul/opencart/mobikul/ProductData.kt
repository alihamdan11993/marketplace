package webkul.opencart.mobikul

class ProductData(var productName: String, var description: String,
                  var shortDescription: String, var availability: String, var price: Double?,
                  var msrpEnabled: Int, var isInRange: Int, var priceFormat: PriceFormat,
                  var msrpDisplayActualPriceType: Int, var formatedPrice: String, internal var specialPrice: String) {
    var currentPrice: Double? = null//price after adding custion options

}

class PriceFormat(var pattern: String, var precision: Int)
