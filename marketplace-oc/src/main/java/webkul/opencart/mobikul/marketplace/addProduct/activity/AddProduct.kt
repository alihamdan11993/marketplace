package webkul.opencart.mobikul.marketplace.addProduct.activity

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.databinding.DataBindingUtil
import android.net.ConnectivityManager
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.appcompat.widget.Toolbar
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import android.widget.Toast
import kotlinx.android.synthetic.main.activity_add_product.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.marketplace.addProduct.handler.AddProductHandler
import webkul.opencart.mobikul.marketplace.addProduct.helper.AddProductConstant
import webkul.opencart.mobikul.marketplace.addProduct.helper.Utils
import webkul.opencart.mobikul.marketplace.addProduct.model.AddProductModel
import webkul.opencart.mobikul.marketplace.addProduct.model.producttabmodel.ProductTab
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.addProduct.productList.ProductList
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.marketplace.databinding.ActivityAddProductBinding
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback

class AddProduct : BaseActivity() {
    fun isInterNetAvailable(): Boolean {
        val conMgr = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        return (netInfo == null || !netInfo.isConnected || !netInfo.isAvailable)
    }

    private var mSaveMenu: Menu? = null
    private lateinit var addProductBinding: ActivityAddProductBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        addProductBinding = DataBindingUtil.setContentView(this, R.layout.activity_add_product)
        setToolbar()
        addProductBinding.handler = AddProductHandler(this)
        if (!intent.hasExtra(AddProductConstant.PRODUCT_ID)) {
            Utils.addProductId(this, "")
        }
        if (isInterNetAvailable()) {
            showDialog(this)
        } else {
            makeApiCall()
        }
    }

    private fun makeApiCall() {
        val callBack = object : Callback<ProductTab> {

            override fun onFailure(call: Call<ProductTab>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<ProductTab>?, response: Response<ProductTab>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response?.body()?.error != 1) {
                    err?.visibility = View.GONE
                    addProductBinding.data = response?.body()?.mpAllowedProductTab
                    AppSharedPreference.addProductGeneral(this@AddProduct, response?.body()?.mpAllowedProductTab?.general!!)
                    AppSharedPreference.addProductData(this@AddProduct, response.body()?.mpAllowedProductTab?.data!!)
                    AppSharedPreference.addProductLinks(this@AddProduct, response.body()?.mpAllowedProductTab?.links!!)
                    AppSharedPreference.addProductAttribute(this@AddProduct, response.body()?.mpAllowedProductTab?.attribute!!)
                    AppSharedPreference.addProductOptions(this@AddProduct, response.body()?.mpAllowedProductTab?.options!!)
                    AppSharedPreference.addProductDiscount(this@AddProduct, response.body()?.mpAllowedProductTab?.discount!!)
                    AppSharedPreference.addProductSpecial(this@AddProduct, response.body()?.mpAllowedProductTab?.special!!)
                    AppSharedPreference.addProductImages(this@AddProduct, response.body()?.mpAllowedProductTab?.images!!)
                } else {
                    err?.visibility = View.VISIBLE
                    err?.text = response.body()?.message
                }
            }
        }
        SweetAlertBox.instance.showProgressDialog(this)
        ApiCallback.addProductTab(this, RetrofitCustomCallback<ProductTab>(callBack, this))
    }



    private fun setToolbar() {
        val toolbar = addProductBinding.toolbar!!.findViewById<Toolbar>(R.id.toolbar)
        val title = addProductBinding.toolbar!!.findViewById<TextView>(R.id.title)
        if (!intent.hasExtra(AddProductConstant.PRODUCT_ID)) {
            title.setText(R.string.add_product)
        } else {
            title.setText(R.string.edit_product)
        }
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setDisplayShowHomeEnabled(true)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.save_product, menu)
        mSaveMenu = menu
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val id = item.itemId
        when (id) {

            android.R.id.home -> {
                hideKeyword(this)
                onBackPressed()
            }

            R.id.save -> {
                saveProduct()
            }
        }

        return true
    }

    private fun saveProduct() {
        var productId: String? = null
        if (intent.hasExtra(AddProductConstant.PRODUCT_ID)) {
            productId = Utils.getProductId(this)
        }
        val callback = object : Callback<AddProductModel> {
            override fun onFailure(call: Call<AddProductModel>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<AddProductModel>?, response: Response<AddProductModel>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                Toast.makeText(this@AddProduct, response?.body()?.message, Toast.LENGTH_LONG).show()
                if (response?.body()?.error != 1) {
                    if (productId != null) {
                        setResult(Activity.RESULT_OK)
                        finish()
                    } else {
                        finish()
                        startActivity(Intent(this@AddProduct, ProductList::class.java))
                    }
                } else {
                    if (response.body()?.general!!) {
                        addProductBinding.generalContainer.background = ContextCompat.getDrawable(this@AddProduct, R.drawable.addproduct_background_err)
                    } else {
                        addProductBinding.generalContainer.background = ContextCompat.getDrawable(this@AddProduct, R.drawable.background_addproudct)
                    }
                    if (response.body()?.data!!) {
                        addProductBinding.dataContainer.background = ContextCompat.getDrawable(this@AddProduct, R.drawable.addproduct_background_err)
                    } else {
                        addProductBinding.dataContainer.background = ContextCompat.getDrawable(this@AddProduct, R.drawable.background_addproudct)
                    }
                    if (response.body()?.links!!) {
                        addProductBinding.linkContainer.background = ContextCompat.getDrawable(this@AddProduct, R.drawable.addproduct_background_err)
                    } else {
                        addProductBinding.linkContainer.background = ContextCompat.getDrawable(this@AddProduct, R.drawable.background_addproudct)
                    }
                }
            }
        }
        SweetAlertBox.instance.showProgressDialog(this)
        ApiCallback.addProduct(this, productId, RetrofitCustomCallback(callback, this))
    }

}
