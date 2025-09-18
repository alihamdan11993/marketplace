package webkul.opencart.mobikul.marketplace.addProduct.handler

import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import androidx.appcompat.app.AlertDialog
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.addProduct.activity.AddProduct
import webkul.opencart.mobikul.marketplace.addProduct.helper.AddProductConstant
import webkul.opencart.mobikul.marketplace.addProduct.productList.ProductList
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.ViewProductSimple
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback

/**
Webkul Software. *
@Mobikul
@PrestashopMobikulAndMarketplace
@author Webkul
@copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
@license https://store.webkul.com/license.html
 */

class ProductListHandler(val mContext: Context) {
    var connectionErrorDialog: AlertDialog? = null
    private lateinit var mBuilder: AlertDialog.Builder

    fun onClickDelete(data: webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel.Product) {
        val callback = object : Callback<BaseModel> {
            override fun onFailure(call: Call<BaseModel>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<BaseModel>?, response: Response<BaseModel>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response?.body()?.error != null) {
                    MakeToast.instance.shortToast(mContext, response.body()!!.message!!)
                    mContext as ProductList
                    mContext.finish()
                    mContext.startActivity(mContext.intent)
                    mContext.overridePendingTransition(0, 0)
                }
            }
        }

        mBuilder = AlertDialog.Builder(mContext, R.style.AlertDialogTheme)
                .setMessage(mContext.getString(R.string.delete_product))
                .setPositiveButton(mContext.resources.getString(R.string.yes), DialogInterface.OnClickListener { dialog, which ->
                    when (which) {
                        DialogInterface.BUTTON_POSITIVE -> {
                            SweetAlertBox.instance.showProgressDialog(mContext)
                            ApiCallback.deleteProduct(mContext, data.productId.toString(), RetrofitCustomCallback(callback, mContext))
                        }
                    }
                })
                .setNegativeButton(mContext.resources.getString(R.string.no), DialogInterface.OnClickListener { dialog, which ->
                    dialog.dismiss()
                })
                .setCancelable(false)
        connectionErrorDialog = mBuilder.create()
        connectionErrorDialog?.show()


    }

    fun onClickProduct(data: webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel.Product) {
        val intent = Intent(mContext, ((mContext as BaseActivity).application as MobikulApplication).viewProductSimple())
        intent.putExtra("idOfProduct", data.productId.toString())
        intent.putExtra("nameOfProduct", data.name)
        mContext.startActivity(intent)
    }

    fun onClickEdit(data: webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel.Product) {
        mContext as ProductList
        webkul.opencart.mobikul.marketplace.addProduct.helper.Utils.addProductId(mContext, data.productId.toString())
        val intent = Intent(mContext, AddProduct::class.java)
        intent.putExtra(AddProductConstant.PRODUCT_ID, data.productId.toString())
        mContext.startActivityForResult(intent, 101)
    }
}