package webkul.opencart.mobikul.activity

import android.content.res.Resources
import androidx.databinding.DataBindingUtil
import android.os.Bundle
import androidx.appcompat.content.res.AppCompatResources
import android.view.View
import android.widget.Toast
import androidx.appcompat.widget.Toolbar
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.adapter.ViewMoreAdapter
import webkul.opencart.mobikul.adapterModel.HomePageAdapteModel
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.handlers.CategoryActivityHandler
import webkul.opencart.mobikul.model.productcategory.Sort
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.SortByData
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.ViewMoreDataForLatest
import webkul.opencart.mobikul.databinding.ActivityViewmoreBinding
import webkul.opencart.mobikul.helper.setToolbar
import java.util.ArrayList

class ViewMoreActivity : BaseActivity(), SortByData {
    private var mBinding: ActivityViewmoreBinding? = null
    private var mAdapter: ViewMoreAdapter? = null
    private var mToast: Toast? = null
    private var totalItems: Int = 0
    private var pageNumber: Int = 1
    private var pageLimit: Int = 10
    private var productTotal: Int = 10
    private var loading: Boolean = false
    val homePageAdapteModels = ArrayList<HomePageAdapteModel>()
    internal var sortData: Array<String?>? = arrayOf("", "", "")
    private var categoryActivityHandler: CategoryActivityHandler? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_viewmore)
        setToolbar(mBinding!!.toolbar!!.findViewById(R.id.toolbar) as Toolbar,intent.getStringExtra("title"),true)
        val sort = AppCompatResources.getDrawable(this, R.drawable.ic_sort)
        mBinding?.sort?.setCompoundDrawablesRelativeWithIntrinsicBounds(sort, null, null, null)
        mBinding?.handlers = CategoryActivityHandler(this)
        categoryActivityHandler = mBinding!!.handlers
        categoryActivityHandler?.setSortByData(this)
        categoryActivityHandler?.setSortData(this.sortData!!)
        mBinding!!.viewList?.isNestedScrollingEnabled = false
        mBinding!!.viewList?.addOnScrollListener(ScrollListener)
        mBinding!!.viewList?.layoutManager = androidx.recyclerview.widget.GridLayoutManager(this@ViewMoreActivity, 2)
    }

    override fun onResume() {
        super.onResume()
        if (intent != null && intent.hasExtra("type"))
            fetchMoreData(intent.extras?.getString("type", "")?:"")
    }

    private val ScrollListener = object : androidx.recyclerview.widget.RecyclerView.OnScrollListener() {

        override fun onScrolled(recyclerView: androidx.recyclerview.widget.RecyclerView, dx: Int, dy: Int) {
            super.onScrolled(recyclerView, dx, dy)

            var lastCompletelyVisibleItemPosition = 0
            try {
                lastCompletelyVisibleItemPosition = (recyclerView.getLayoutManager() as androidx.recyclerview.widget.GridLayoutManager).findLastVisibleItemPosition()
            } catch (exception: Exception) {
                lastCompletelyVisibleItemPosition = (recyclerView.getLayoutManager() as androidx.recyclerview.widget.LinearLayoutManager).findLastVisibleItemPosition()
            }
            try {
                if (mToast != null)
                    mToast!!.setText((lastCompletelyVisibleItemPosition + 1).toString() + resources.getString(R.string.of_toast_for_no_of_item) + productTotal)
                else
                    mToast = Toast.makeText(this@ViewMoreActivity, (lastCompletelyVisibleItemPosition + 1).toString() + resources.getString(R.string.of_toast_for_no_of_item) + productTotal, Toast.LENGTH_SHORT)
            } catch (e1: Resources.NotFoundException) {
                e1.printStackTrace()
            }

            if (dy > 5) {
                mToast!!.show()
            }

            if (dy < -80 || dy > 80) {
                mBinding!!.notificationLayout.setVisibility(View.GONE)
            }

            try {
                if (lastCompletelyVisibleItemPosition == totalItems - 1 && totalItems < productTotal) {
                    if (!loading) {
                        mBinding!!.listcategoryRequestBar.setVisibility(View.VISIBLE)
                        loading = true
                        pageNumber++
                        fetchMoreData(intent.extras?.getString("type", "")?:"")
                    }
                }
            } catch (e: NumberFormatException) {
                e.printStackTrace()
            }

        }
    }

    fun fetchMoreData(type: String) {
        val latestMore = object : Callback<ViewMoreDataForLatest> {
            override fun onResponse(call: Call<ViewMoreDataForLatest>, response: Response<ViewMoreDataForLatest>) {
                loading = false
                if (response.body()!!.error == 0) {
                    mBinding!!.listcategoryRequestBar.visibility = View.GONE
                    if (SweetAlertBox.sweetAlertDialog != null) {
                        SweetAlertBox.dissmissSweetAlertBox()
                    }
                    val viewMoreFeatured: ViewMoreDataForLatest? = response.body()
                    if (response.body()!!.sorts != null && response.body()!!.sorts!!.size > 0) {
                        val sortDataModels = ArrayList<Sort>()
                        if (viewMoreFeatured!!.sorts!!.isNotEmpty()) {
                            viewMoreFeatured!!.sorts?.let {
                                it.map { f ->
                                    println(" Value === " + f.value + " " + f.order)
                                    sortDataModels.add(f)
                                }
                            }
                        }
                        if (sortDataModels.size > 0) {
                            categoryActivityHandler!!.setSortList(sortDataModels)
                        }
                    }
                    if (response.body()!!.latestProduct != null && response.body()!!.latestProduct!!.size > 0) {
                        if (viewMoreFeatured!!.latestProduct!!.isNotEmpty()) {
                            viewMoreFeatured.latestProduct?.let {
                                it.map { f ->
                                    homePageAdapteModels.add(HomePageAdapteModel(f.thumb, f.price!!, f.name!!,
                                            f.productId!!, f.special!!.toString(), f.formattedSpecial!!,
                                            f.isHasOption, f.isWishlistStatus!!, f.dominant_color, f.isAR))
                                }
                            }
                        }
                        totalItems = homePageAdapteModels.size
                        productTotal = response.body()!!.productTotal
                        if (mAdapter == null) {
                            mAdapter = ViewMoreAdapter(this@ViewMoreActivity, homePageAdapteModels)
                            mBinding!!.viewList?.adapter = mAdapter
                        } else {
                            mAdapter?.notifyDataSetChanged()
                        }
                    }
                }
            }

            override fun onFailure(call: Call<ViewMoreDataForLatest>, t: Throwable) {
                t.printStackTrace()
            }
        }

        RetrofitCallback.getProductCarousal(this, type,
                pageNumber.toString(),
                pageLimit.toString(),
                sortData!![1],
                sortData!![0],
                RetrofitCustomCallback(latestMore, this))

        if (!loading)
            SweetAlertBox().showProgressDialog(this@ViewMoreActivity)
    }


    override fun datavalue(data: Array<String?>) {
        pageNumber = 1
        totalItems = 0
        if (data != null)
            sortData = data
        categoryActivityHandler?.setSortData(this.sortData!!)
        homePageAdapteModels.clear()
        fetchMoreData(intent.extras?.getString("type", "")?:"")
    }

}
