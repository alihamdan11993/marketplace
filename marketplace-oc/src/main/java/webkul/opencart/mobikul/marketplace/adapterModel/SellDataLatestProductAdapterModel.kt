package webkul.opencart.mobikul.marketplace.adapterModel


class SellDataLatestProductAdapterModel(var productId: String?, var sellerName: String?, var countryName: String?, var avatar: String?,
                                        var sellerHref: String?, var thumb: String?, var productName: String?, var description: String?,
                                        var price: String?, private var special: Double?, var tax: String?, var hasOption: Boolean, var stock: String?,
                                        var rating: Double, var href: String?, var customerId: String?, var formattedPrice: String?) {

    fun getSpecial(): Int {
        return special!!.toInt()
    }

    fun setSpecial(special: Int) {
        this.special = special.toDouble()
    }
}
