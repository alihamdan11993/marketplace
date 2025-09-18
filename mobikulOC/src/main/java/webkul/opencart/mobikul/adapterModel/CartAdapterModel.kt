package webkul.opencart.mobikul.adapterModel

import android.content.Context
import android.text.Html
import android.util.Log
import android.widget.Toast
import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import webkul.opencart.mobikul.BR

import webkul.opencart.mobikul.model.viewcartmodel.Option
import java.lang.Exception


/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class CartAdapterModel(var context: Context, var imageUrl: String?, productTitle: String, var productPrice: String?,
                       var productId: String?, var productModel: String?, var productKey: String?,
                       var total: String?, var subTotal: String?, private var Quantity: String?,
                       private var Stock: Boolean, var option: List<Option>?, var reward: String?,
                       var dominantColor: String, var wishListStatus: Boolean?,var isAr:Boolean?) : BaseObservable() {

    var prevSavedQty: String? = Quantity
    var productTitle: String? = null
        get() = Html.fromHtml(field).toString()

    var hasOption: Boolean? = false
        get() = option?.size != 0

    var quantity: String?
        @Bindable
        get() {
            Log.d("CartQuantity", "getQuantity:------------> " + Quantity!!)
            return Quantity
        }
        set(quantity) = try {
            if (quantity == null || quantity.trim().equals(""))
                Quantity = ""
            else if (Integer.parseInt(quantity) >= 1) {
                Quantity = quantity
            } else {
                Quantity = 1.toString()
            }
            notifyPropertyChanged(BR.quantity)
        } catch (ex:Exception) {
            println("Set old value "+prevSavedQty)
            Quantity = prevSavedQty
            Toast.makeText(context, "Cart limit exceeded", Toast.LENGTH_SHORT).show()
            notifyPropertyChanged(BR.quantity)
           ex.printStackTrace()
        }

    val stock: Boolean?
        get() = java.lang.Boolean.valueOf(Stock)

    fun isStock(): Boolean {
        return Stock
    }

    fun setStock(stock: Boolean) {
        Stock = stock
    }

    init {
        this.productTitle = productTitle
    }
}
