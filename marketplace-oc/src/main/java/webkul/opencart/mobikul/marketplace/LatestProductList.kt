package webkul.opencart.mobikul.marketplace

import androidx.databinding.DataBindingUtil
import android.os.Bundle
import androidx.appcompat.widget.Toolbar
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.model.mpSellerLatestProductModel.Product
import webkul.opencart.mobikul.Model.MpSellerLatestProductModel.SellerLatestProductModel
import webkul.opencart.mobikul.marketplace.adapter.LatestProductListAdapter
import webkul.opencart.mobikul.marketplace.databinding.ActivityLatestProductListBinding
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox

class LatestProductList : BaseActivity() {
    private lateinit var mBinding: ActivityLatestProductListBinding
    private var page: Int = 1
    private var limit: Int = 10
    private var loading: Boolean = false
    private var total: Int = 0
    private var currentItems: Int = 0
    private var mAdapter: LatestProductListAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_latest_product_list)
        makeApiCall()
        setToolbar()
    }

    private fun setToolbar() {
        val toolbar = mBinding.toolbar!!.findViewById<View>(webkul.opencart.mobikul.R.id.toolbar) as Toolbar
        setSupportActionBar(toolbar)
        val title = mBinding.toolbar!!.findViewById<View>(webkul.opencart.mobikul.R.id.title) as TextView
        title.text = getString(webkul.opencart.mobikul.R.string.latest_product_label)
        val actionBar = supportActionBar
        actionBar!!.setDisplayHomeAsUpEnabled(true)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return super.onOptionsItemSelected(item)
    }

    private fun makeApiCall() {
        val callback = object : Callback<SellerLatestProductModel> {
            override fun onFailure(call: Call<SellerLatestProductModel>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
                t?.printStackTrace()
            }

            override fun onResponse(call: Call<SellerLatestProductModel>?, response: Response<SellerLatestProductModel>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response?.body()?.products != null &&
                        response.body()?.products?.size != 0) {
                    setProducts(response.body()?.products!!)
                    total = response.body()?.total!!
                    currentItems = response.body()?.products?.size!!
                }
            }
        }
        SweetAlertBox.instance.showProgressDialog(this)
        ApiCallback.getSellerLatestProduct(this, page.toString(),
                limit.toString(),
                RetrofitCustomCallback(callback, this))
    }

    private fun setProducts(products: ArrayList<Product>) {
        mAdapter = LatestProductListAdapter(this, products)
        mBinding.recyclerview.adapter = mAdapter
        mBinding.recyclerview.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
        mBinding.recyclerview.addOnScrollListener(object : androidx.recyclerview.widget.RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: androidx.recyclerview.widget.RecyclerView, dx: Int, dy: Int) {
                val lastCompletelyVisibleItemPosition = (recyclerView?.getLayoutManager() as androidx.recyclerview.widget.LinearLayoutManager).findLastVisibleItemPosition()
                if (lastCompletelyVisibleItemPosition == currentItems - 1 && currentItems < (total)) {
                    if (!loading) {
                        loading = true
                        page++
                        makeLazyCall()
                    }
                }
                super.onScrolled(recyclerView, dx, dy)
            }
        })
    }

    private fun makeLazyCall() {
        val callback = object : Callback<SellerLatestProductModel> {
            override fun onFailure(call: Call<SellerLatestProductModel>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<SellerLatestProductModel>?, response: Response<SellerLatestProductModel>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                loading = false
                if (response?.body()?.products != null &&
                        response.body()?.products?.size != 0) {
                    mAdapter?.addAll(response.body()?.products!!)
                    currentItems = currentItems + response.body()?.products?.size!!
                }
            }
        }
        SweetAlertBox.instance.showProgressDialog(this)
        ApiCallback.getSellerLatestProduct(this, page.toString(),
                limit.toString(),
                RetrofitCustomCallback(callback, this))
    }
}
