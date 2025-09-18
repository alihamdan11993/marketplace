package webkul.opencart.mobikul.marketplace.addProduct.productList

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import androidx.databinding.DataBindingUtil
import android.net.ConnectivityManager
import android.os.Bundle
import androidx.appcompat.widget.Toolbar
import android.view.Menu
import android.view.View
import android.widget.TextView
import android.widget.Toast
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.marketplace.addProduct.adapter.ProductListAdapter
import webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel.Product
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.marketplace.databinding.ActivityProductListBinding
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import java.util.ArrayList

class ProductList : BaseActivity() {

    private var totalItems: Int = 0
    private var pageNumber: Int = 1
    private var pageLimit: Int = 10
    private var productTotal: Int = 10
    private var loading: Boolean = false
    private var mToast: Toast? = null
    var adapter: ProductListAdapter? = null
    val productList = ArrayList<Product>()

    override fun onBackPressed() {
        overridePendingTransition(webkul.opencart.mobikul.R.anim.nothing, R.anim.fadeout)
        super.onBackPressed()
    }

    fun isInterNetAvailable(): Boolean {
        val conMgr = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        return (netInfo == null || !netInfo.isConnected || !netInfo.isAvailable)
    }

    private lateinit var mProductListBinding: ActivityProductListBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mProductListBinding = DataBindingUtil.setContentView(this, R.layout.activity_product_list)
        mProductListBinding.productList.addOnScrollListener(ScrollListener)
        setToolbar()
        mProductListBinding.listcategoryRequestBar.visibility = View.GONE
        if (isInterNetAvailable()) {
            showDialog(this)
        } else {
            makeApiCall()
        }
    }

    private fun makeApiCall() {
        val callback = object : Callback<webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel.ProductList> {
            override fun onFailure(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel.ProductList>?,
                                   t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel.ProductList>?,
                                    response: Response<webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel.ProductList>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                mProductListBinding.listcategoryRequestBar.visibility = View.GONE
                if (response?.body()?.error != 1 && response?.body()?.products?.size != 0) {
                    mProductListBinding.errorTv.visibility = View.GONE
                    setProduct(response!!.body()!!.products!!)
                    productTotal = response.body()!!.total!!
                } else {
                    mProductListBinding.productList.visibility = View.GONE
                    mProductListBinding.errorTv.visibility = View.VISIBLE
                }
            }
        }
        SweetAlertBox.instance.showProgressDialog(this)
        ApiCallback.productlist(this, pageNumber, pageLimit,
                RetrofitCustomCallback<webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel.ProductList>(callback, this))
    }

    private fun setProduct(products: List<Product>) {
        if (products.size > 0) {
            for (i in 0..products.size - 1) {
                productList.add(products.get(i))
            }
        }
        totalItems = productList.size
        println(" =============>   "+totalItems)
        if (adapter == null) {
            adapter = ProductListAdapter(this, productList)
            mProductListBinding.productList.adapter = adapter
            mProductListBinding.productList.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
        } else {
            adapter?.notifyDataSetChanged()
        }
    }

    private fun setToolbar() {
        val toolbar = mProductListBinding.toolbar!!.findViewById<Toolbar>(R.id.toolbar)
        val title = mProductListBinding.toolbar!!.findViewById<TextView>(R.id.title)
        title.setText(R.string.product_list)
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
        return true
    }

    private val ScrollListener = object : androidx.recyclerview.widget.RecyclerView.OnScrollListener() {

        override fun onScrolled(recyclerView: androidx.recyclerview.widget.RecyclerView, dx: Int, dy: Int) {
            super.onScrolled(recyclerView, dx, dy)

            var lastCompletelyVisibleItemPosition = 0
            lastCompletelyVisibleItemPosition = (recyclerView!!.getLayoutManager() as androidx.recyclerview.widget.LinearLayoutManager).findLastVisibleItemPosition()

            try {
                if (mToast != null)
                    mToast!!.setText((lastCompletelyVisibleItemPosition + 1).toString() + resources.getString(R.string.of_toast_for_no_of_item) + productTotal)
                else
                    mToast = Toast.makeText(this@ProductList, (lastCompletelyVisibleItemPosition + 1).toString() + resources.getString(R.string.of_toast_for_no_of_item) + productTotal, Toast.LENGTH_SHORT)
            } catch (e1: Resources.NotFoundException) {
                e1.printStackTrace()
            }

            if (dy > 5) {
                mToast!!.show()
            }

            try {
                println(" pppp === " + lastCompletelyVisibleItemPosition + " " + totalItems + "   " + productTotal + "  pagelimit " + pageLimit + " pageNumber == " + pageNumber)
                if (lastCompletelyVisibleItemPosition == totalItems - 1 && totalItems < productTotal) {
                    if (!loading) {
                        mProductListBinding!!.listcategoryRequestBar.setVisibility(View.VISIBLE)
                        loading = true
                        pageNumber++
                        println("onScrolled: ------------>" + "LastPostion" + lastCompletelyVisibleItemPosition +
                                "Total Items:-->" + totalItems + "ProductTotal:-->" + productTotal + "  pageNumber " + pageNumber)
                        fetchMoreData()
                    }
                }
            } catch (e: NumberFormatException) {
                e.printStackTrace()
            }

        }
    }

    fun fetchMoreData() {
        val callback = object : Callback<webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel.ProductList> {
            override fun onFailure(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel.ProductList>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel.ProductList>?,
                                    response: Response<webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel.ProductList>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                mProductListBinding.listcategoryRequestBar.visibility = View.GONE
                if (response?.body()?.error != 1 && response?.body()?.products?.size != 0) {
                    mProductListBinding.errorTv.visibility = View.GONE
                    loading = false
                    setProduct(response!!.body()!!.products!!)
                    //totalItems = response!!.body()!!.products!!.size
                    productTotal = response!!.body()!!.total!!
                } else {
                    mProductListBinding.productList.visibility = View.GONE
                    mProductListBinding.errorTv.visibility = View.VISIBLE
                }
            }

        }

        ApiCallback.productlist(this, pageNumber, pageLimit,
                RetrofitCustomCallback<webkul.opencart.mobikul.marketplace.addProduct.model.productlistmodel.ProductList>(callback, this))

        if (!loading)
            SweetAlertBox().showProgressDialog(this@ProductList)
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == 101 && resultCode == Activity.RESULT_OK) {
            finish()
            startActivity(intent)
            overridePendingTransition(0, 0)
        }
        super.onActivityResult(requestCode, resultCode, data)
    }
}
