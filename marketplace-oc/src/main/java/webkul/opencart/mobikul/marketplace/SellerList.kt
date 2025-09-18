package webkul.opencart.mobikul.marketplace

import androidx.databinding.DataBindingUtil
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.appcompat.widget.Toolbar
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.marketplace.model.mpsellerListModel.Partner
import webkul.opencart.mobikul.Model.MPSellerListModel.SellerListModel
import webkul.opencart.mobikul.marketplace.adapter.SellerListAdapter
import webkul.opencart.mobikul.marketplace.databinding.ActivitySellerListBinding
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox

class SellerList : AppCompatActivity() {
    private lateinit var mBinding: ActivitySellerListBinding
    private var page: Int = 1
    private var limit: Int = 10
    private var loading: Boolean = false
    private var total: Int = 0
    private var currentItems: Int = 0
    private var mAdapter: SellerListAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_seller_list)
        makeApiCall()
        setToolbar()
    }

    private fun setToolbar() {
        val toolbar = mBinding.toolbar!!.findViewById<View>(webkul.opencart.mobikul.R.id.toolbar) as Toolbar
        setSupportActionBar(toolbar)
        val title = mBinding.toolbar!!.findViewById<View>(webkul.opencart.mobikul.R.id.title) as TextView
        title.text = getString(webkul.opencart.mobikul.R.string.title_seller_page)
        val actionBar = supportActionBar
        actionBar!!.setDisplayHomeAsUpEnabled(true)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        var id = item?.itemId
        if (id == android.R.id.home) {
            onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun makeApiCall() {
        val callback = object : Callback<SellerListModel> {
            override fun onFailure(call: Call<SellerListModel>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
                t?.printStackTrace()
            }

            override fun onResponse(call: Call<SellerListModel>?, response: Response<SellerListModel>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response?.body()?.partners != null
                        && response.body()?.partners?.size != 0) {
                    setPartners(response.body()?.partners!!)
                    total = response.body()?.total!!
                    currentItems = response.body()?.partners?.size!!
                }
            }

        }
        SweetAlertBox.instance.showProgressDialog(this)
        ApiCallback.getSellerList(this, page.toString(),
                limit.toString(),
                RetrofitCustomCallback(callback, this))
    }

    private fun setPartners(partners: ArrayList<Partner>) {
        mAdapter = SellerListAdapter(this, partners)
        mBinding.sellerList.adapter = mAdapter
        mBinding.sellerList.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
        mBinding.sellerList.addOnScrollListener(object : androidx.recyclerview.widget.RecyclerView.OnScrollListener() {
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
        val callback = object : Callback<SellerListModel> {
            override fun onFailure(call: Call<SellerListModel>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<SellerListModel>?, response: Response<SellerListModel>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                loading = false
                if (response?.body()?.partners != null
                        && response.body()?.partners?.size != 0) {
                    mAdapter?.addAll(response.body()?.partners!!)
                    currentItems = currentItems + response.body()?.partners?.size!!
                }
            }

        }
        SweetAlertBox.instance.showProgressDialog(this)
        ApiCallback.getSellerList(this, page.toString(),
                limit.toString(),
                RetrofitCustomCallback(callback, this))
    }
}
