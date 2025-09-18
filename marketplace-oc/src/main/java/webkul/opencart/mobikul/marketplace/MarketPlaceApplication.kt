package webkul.opencart.mobikul.marketplace


import webkul.opencart.mobikul.CategoryActivity
import webkul.opencart.mobikul.ViewProductSimple
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.marketplace.activity.ActivitySellerInvoice
import webkul.opencart.mobikul.marketplace.addProduct.activity.AddProduct
import webkul.opencart.mobikul.marketplace.addProduct.productList.ProductList
import webkul.opencart.mobikul.marketplace.fragment.Review

open class MarketPlaceApplication : MobikulApplication() {

    override fun onCreate() {
        super.onCreate()
    }

    override fun viewCategoryGrid(): Class<*> {
        return CategoryActivity::class.java
    }

    override fun viewMarketPlaceHome(): Class<*>? {
        return MarketPlaceHome::class.java
    }

    override fun viewSellerDashBoard(): Class<*>? {
        return SellerDashboard::class.java
    }

    override fun addProduct(): Class<*>? {
        return AddProduct::class.java
    }

    override fun productList(): Class<*>? {
        return ProductList::class.java
    }

    override fun viewSellerOrderHistory(): Class<*>? {
        return SellerOrderHistory::class.java
    }

    override fun viewSellerProfile(): Class<*>? {
        return SellerProfile::class.java
    }

    fun viewSellerDashBoard1(): Class<*> {
        return SellerDashboard::class.java
    }

    override fun sellerReview(): Class<*>? {
        return ReviewListActivity::class.java
    }

    override fun sellerTransaction(): Class<*>? {
        return SellerTransactions::class.java
    }

    override fun sellerInvoice(): Class<*>? {
        return ActivitySellerInvoice::class.java
    }

    override fun viewProductSimple(): Class<*> {
        return ViewProductSimple::class.java
    }
    /*override fun getMainActivity() : Class<*>? {
        return null
    }*/
}