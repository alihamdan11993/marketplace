package webkul.opencart.mobikul

import android.app.Activity
import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.drawable.LayerDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.content.res.AppCompatResources
import androidx.appcompat.widget.SearchView
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView.OnScrollListener
import com.bignerdranch.expandablerecyclerview.Adapter.ExpandableRecyclerAdapter
import com.bignerdranch.expandablerecyclerview.Model.ParentListItem
import com.bignerdranch.expandablerecyclerview.ViewHolder.ChildViewHolder
import com.bignerdranch.expandablerecyclerview.ViewHolder.ParentViewHolder
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.dagger.AppModule
import webkul.opencart.mobikul.dagger.ContextModule
import webkul.opencart.mobikul.dagger.DaggerAppComponent
import webkul.opencart.mobikul.databinding.ActivityBaseNavigationDrawerBinding
import webkul.opencart.mobikul.databinding.ActivityCategoryBinding
import webkul.opencart.mobikul.handlers.CategoryActivityHandler
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.model.customcollection.CustomCollectionModel
import webkul.opencart.mobikul.model.manufactureInfomodel.Manufacture
import webkul.opencart.mobikul.model.productcategory.Category
import webkul.opencart.mobikul.model.productcategory.ProductCategory
import webkul.opencart.mobikul.model.productsearch.ProductSearch
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.offline.database.DataBaseHandler
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.SweetAlertBox
import java.util.*
import kotlin.collections.ArrayList

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */

class CategoryActivity : BaseActivity(), SortByData {
    private var categoryId: String? = null
    private var customId: String? = null
    private var categoryName: String? = null
    private var recyclerView: androidx.recyclerview.widget.RecyclerView? = null
    private var mLayoutManager: androidx.recyclerview.widget.LinearLayoutManager? = null
    var mAdapter: CategoryAdapter? = null
    private var mDrawerLayout: androidx.drawerlayout.widget.DrawerLayout? = null
    var viewSwticherImageView: ImageView? = null
    private var categoryViewShared: SharedPreferences? = null
    var searchQuery: String? = ""
    private var queryStringJSON: String? = null
    var mTotalItems: Int = 0
    protected var pageNumber = 1
    private var loading = false
    internal var sortData: Array<String?>? = arrayOf("", "", "")
    internal var productTotal: Int = 0
    private var subchildList: List<ParentListItem>? = null
    var extras: Bundle? = null
    private var searchView: SearchView? = null
    private var manufacturerId: String? = null
    private var manufacturerTitle: String? = null
    private var subCategoryRecyclerView: androidx.recyclerview.widget.RecyclerView? = null
    private var parentListItems: MutableList<ParentListItem>? = null
    private var mOfflineDataBaseHandler: DataBaseHandler? = null
    private var categoryBinding: ActivityBaseNavigationDrawerBinding? = null
    var mBinding: ActivityCategoryBinding? = null
    private var productCategoryCallbackLazy: Callback<ProductCategory>? = null
    private var manufactureCallbackLazy: Callback<Manufacture>? = null
    private var productSearchCallbackLazy: Callback<ProductSearch>? = null
    private var productCategoryCallback: Callback<ProductCategory>? = null
    private var manufactureCallback: Callback<Manufacture>? = null
    private var productCategory: ProductCategory? = null
    private var mProductSearchCallback: Callback<ProductSearch>? = null
    private val mPageLimit = "20"
    private var mCategoryHandler: CategoryActivityHandler? = null
    private var mTitle: TextView? = null

    private val ScrollListener = object : OnScrollListener() {

        override fun onScrolled(recyclerView: androidx.recyclerview.widget.RecyclerView, dx: Int, dy: Int) {
            super.onScrolled(recyclerView, dx, dy)
            var lastCompletelyVisibleItemPosition = 0
            if (categoryViewShared!!.getBoolean("isGridView", false)) {
                try {
                    lastCompletelyVisibleItemPosition = (recyclerView.layoutManager as androidx.recyclerview.widget.GridLayoutManager).findLastVisibleItemPosition()
                } catch (exception: Exception) {
                    lastCompletelyVisibleItemPosition = (recyclerView.layoutManager as androidx.recyclerview.widget.LinearLayoutManager).findLastVisibleItemPosition()
                }

            } else {
                try {
                    lastCompletelyVisibleItemPosition = (recyclerView.layoutManager as androidx.recyclerview.widget.LinearLayoutManager).findLastVisibleItemPosition()
                } catch (exception: Exception) {
                    lastCompletelyVisibleItemPosition = (recyclerView.layoutManager as androidx.recyclerview.widget.GridLayoutManager).findLastVisibleItemPosition()
                }

            }
            try {
                if (lastCompletelyVisibleItemPosition == mTotalItems - 1 && mTotalItems < productTotal) {
                    if (!loading) {
                        mBinding?.listcategoryRequestBar?.visibility = View.VISIBLE
                        lazyLoadListenter()
                        loading = true
                        pageNumber++
                        if (searchQuery != "" && searchQuery!!.length != 0) {
                            sortData!![0]?.let {
                                sortData!![1]?.let { it1 ->
                                    RetrofitCallback.productSearchCall(this@CategoryActivity, searchQuery!!, pageNumber.toString(),
                                            webkul.opencart.mobikul.helper.Utils.screenWidth, mPageLimit, it, it1,
                                            RetrofitCustomCallback(productSearchCallbackLazy, this@CategoryActivity))
                                }
                            }
                        }
                        if (extras!!.containsKey("manufacturer_id")) {
                            sortData!![0]?.let {
                                RetrofitCallback.manufactureInfoCall(this@CategoryActivity, pageNumber.toString(),
                                        mPageLimit, webkul.opencart.mobikul.helper.Utils.screenWidth, manufacturerId!!,
                                        it, sortData!![1]!!, RetrofitCustomCallback(manufactureCallbackLazy, this@CategoryActivity))
                            }
                        } else if (intent.extras?.containsKey("type")?:false && intent.extras?.get("type")!!.toString().equals("custom", ignoreCase = true)) {
                            makeLazyCustomCall()
                        } else if (categoryId != null) {
                            sortData!![0]?.let {
                                sortData!![1]?.let { it1 ->
                                    RetrofitCallback.productCategoryCall(this@CategoryActivity, categoryId!!, pageNumber.toString(),
                                            webkul.opencart.mobikul.helper.Utils.screenWidth, mPageLimit, it, it1, filter,
                                            RetrofitCustomCallback(productCategoryCallbackLazy, this@CategoryActivity))
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

        }

    }

    private fun makeLazyCustomCall() {
        val callback = object : Callback<CustomCollectionModel> {
            override fun onFailure(call: Call<CustomCollectionModel>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(call: Call<CustomCollectionModel>, response: Response<CustomCollectionModel>) {
                if (response.body()?.error != 1) {
                    mBinding!!.listcategoryRequestBar.visibility = View.GONE
                    mTotalItems = mTotalItems + response.body()!!.products?.size!!
                    mAdapter!!.addAll(items(response.body()!!.products))
                    mAdapter!!.notifyDataSetChanged()
                    loading = false
                }
            }
        }

        if (customId != null) {
            DaggerAppComponent.builder()
                    .appModule(AppModule())
                    .contextModule(ContextModule(this))
                    .build()
                    .getApiInterface()
                    ?.getCustomCollection(
                            pageNumber.toString(),
                            webkul.opencart.mobikul.helper.Utils.screenWidth,
                            mPageLimit,
                            customId!!,
                            AppSharedPreference.getWkToken(this, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
                    ?.enqueue(RetrofitCustomCallback(callback, this))
        }
    }

    val filter: String?
        get() {
            val builder = StringBuilder()
            if (filterName?.size != 0) {
                for (`object` in filterName?.toTypedArray()!!) {
                    builder.append(`object`).append(",")
                }
                return builder.toString().substring(0, builder.toString().length - 1)
            } else {
                return null
            }
        }

    override fun onDestroy() {
        super.onDestroy()
        filterName?.clear()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        if (extras!!.containsKey("isNotification")) {
            val i = Intent(this@CategoryActivity, (application as MobikulApplication).getMainActivity())
            i.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(i)
        }
        this.finish()
    }

    fun getIntentExtras(extras: Bundle?) {
        if (extras != null) {
            /*In case of Search by user*/
            if ("android.intent.action.SEARCH" == intent.action) {
                searchQuery = intent.getStringExtra(SearchManager.QUERY)
                mBinding!!.shopByButtonLayout.visibility = View.GONE
            }
            if (intent.hasExtra("search")) {
                searchQuery = intent.getStringExtra("search")
                mBinding!!.shopByButtonLayout.visibility = View.GONE
                mTitle!!.text = searchQuery
            } else if (extras.containsKey("searchTerm")) {
                searchQuery = extras.getString("searchTerm")
                mBinding!!.shopByButtonLayout.visibility = View.GONE
                setTitle(webkul.opencart.mobikul.helper.Utils.fromHtml(searchQuery.toString()))
            } else if (extras.containsKey("queryStringJSON")) {
                queryStringJSON = extras.getString("queryStringJSON")
                mBinding!!.shopByButtonLayout.visibility = View.GONE
            } else if (extras.containsKey("type") && extras.get("type")!!.toString().equals("custom", ignoreCase = true)) {
                customId = extras.getString("id")
                mTitle!!.text = extras.getString("title")
            } else {
                if (extras.containsKey("manufacturer_id")) {
                    manufacturerId = extras.getString("manufacturer_id")
                    manufacturerTitle = extras.getString("imageTitle")
                    mTitle!!.text = webkul.opencart.mobikul.helper.Utils.fromHtml(manufacturerTitle.toString())
                    mBinding!!.shopByButtonLayout.visibility = View.GONE
                } else {
                    categoryId = extras.getString("ID")
                    categoryName = extras.get("CATEGORY_NAME").toString()
                    mTitle!!.text = webkul.opencart.mobikul.helper.Utils.fromHtml(categoryName.toString())
                }
                try {
                    if (extras.containsKey("drawerData"))
                        drawerJsonObject = JSONObject(extras.getString("drawerData"))
                } catch (e: JSONException) {
                    e.printStackTrace()
                }

                mDrawerLayout = categoryBinding!!.drawerLayout
                subCategoryRecyclerView = mBinding!!.subCategoryRecyclerView
            }/*In case of Search Terms*/
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        categoryBinding = DataBindingUtil.setContentView(this, R.layout.activity_base_navigation_drawer)
        filterName = HashSet()
        val contentFrame = categoryBinding!!.baseContentFrame
        mBinding = ActivityCategoryBinding.inflate(layoutInflater)
        mCategoryHandler = CategoryActivityHandler(this@CategoryActivity)
        mBinding!!.handlers = mCategoryHandler
        contentFrame.addView(mBinding!!.root)
        recyclerView = mBinding!!.myRecyclerView
        extras = intent.extras
        mTitle = mBinding!!.toolbar?.findViewById(R.id.title)
        mTitle!!.typeface = null
        getIntentExtras(extras)
        val toolbar = mBinding!!.toolbar?.findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar!!
        actionBar.setDisplayHomeAsUpEnabled(true)
        viewSwticherImageView = mBinding!!.viewSwitcher
        categoryViewShared = getSharedPreferences("categoryView", Context.MODE_PRIVATE)
        val filter = AppCompatResources.getDrawable(this, R.drawable.ic_filter)
        val sort = AppCompatResources.getDrawable(this, R.drawable.ic_sort)
        val shopBy = mBinding!!.filter
        val sortBy = mBinding!!.sort
        shopBy.setCompoundDrawablesWithIntrinsicBounds(filter, null, null, null)
        sortBy.setCompoundDrawablesRelativeWithIntrinsicBounds(sort, null, null, null)
        setCategoryCallback()
        if (categoryViewShared!!.getBoolean("isGridView", false)) {
            mLayoutManager = androidx.recyclerview.widget.GridLayoutManager(this, 2)
            val list = AppCompatResources.getDrawable(this@CategoryActivity, R.drawable.ic_list_view)
            (viewSwticherImageView as ImageView).setImageDrawable(list)
        } else {
            mLayoutManager = androidx.recyclerview.widget.LinearLayoutManager(this)
            val block = AppCompatResources.getDrawable(this@CategoryActivity, R.drawable.ic_block_view)
            (viewSwticherImageView as ImageView).setImageDrawable(block)
        }
        recyclerView!!.layoutManager = mLayoutManager
        mOfflineDataBaseHandler = DataBaseHandler(this)
        mCategoryHandler?.setSortByData(this)
    }

    private fun makeApiCall() {
        try {
            if (!searchQuery!!.isEmpty()) {
                webkul.opencart.mobikul.helper.Utils.setRecentSearchData(searchQuery.toString(), this@CategoryActivity)
                SweetAlertBox().showProgressDialog(this@CategoryActivity)
                RetrofitCallback.productSearchCall(this@CategoryActivity, searchQuery!!,
                        pageNumber.toString(), webkul.opencart.mobikul.helper.Utils.screenWidth.toString(), mPageLimit, "", "",
                        RetrofitCustomCallback(mProductSearchCallback, this@CategoryActivity))
            } else if (extras!!.containsKey("manufacturer_id")) {
                isOnline()
                if (isInternetAvailable) {
                    SweetAlertBox().showProgressDialog(this@CategoryActivity)
                    RetrofitCallback.manufactureInfoCall(this@CategoryActivity, pageNumber.toString(), mPageLimit,
                            webkul.opencart.mobikul.helper.Utils.screenWidth.toString(), manufacturerId!!, "", "",
                            RetrofitCustomCallback(manufactureCallback, this@CategoryActivity))
                } else {
                    val databaseCursor = mOfflineDataBaseHandler!!.selectFromOfflineDB("manufacturerInfo", manufacturerId!! + "")
                    if (databaseCursor != null) {
                        if (databaseCursor.count != 0) {
                            databaseCursor.moveToFirst()
                            val responseData = databaseCursor.getString(0)
                            databaseCursor.close()
//                            manufacturerInfoResponse(responseData)
                        }
                    } else {
                        showDialog(this)
                    }
                }
            } else if (extras!!.containsKey("type") && extras!!.get("type")!!.toString().equals("custom", ignoreCase = true)) {
                makeCustomCollectionCall(customId)
            } else {
                isOnline()
                if (isInternetAvailable) {
                    SweetAlertBox().showProgressDialog(this@CategoryActivity)
                    RetrofitCallback.productCategoryCall(this@CategoryActivity, categoryId!!, pageNumber.toString(),
                            webkul.opencart.mobikul.helper.Utils.screenWidth.toString(), mPageLimit, "", "", null,
                            RetrofitCustomCallback(productCategoryCallback, this@CategoryActivity))
                } else {
                    val databaseCursor = mOfflineDataBaseHandler!!.selectFromOfflineDB("productCategory", categoryId!! + "")
                    if (databaseCursor != null && databaseCursor.count != 0) {
                        databaseCursor.moveToFirst()
                        val responseData = databaseCursor.getString(0)
                        databaseCursor.close()
                        productCategory = Gson().fromJson(responseData, ProductCategory::class.java)
                        setProductCategoryData(productCategory)
                    } else {
                        showDialog(this)
                    }
                }
            }
        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }

    private fun makeCustomCollectionCall(customId: String?) {
        val callback = object : Callback<CustomCollectionModel> {
            override fun onFailure(call: Call<CustomCollectionModel>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(call: Call<CustomCollectionModel>, response: Response<CustomCollectionModel>) {
                if (response.body()?.error != 1) {
                    if (response.body()?.products?.isNotEmpty()!!) {
                        customCollectionResponse(response.body())
                    }
                }
            }
        }
        if (customId != null) {
            DaggerAppComponent.builder()
                    .appModule(AppModule())
                    .contextModule(ContextModule(this))
                    .build()
                    .getApiInterface()
                    ?.getCustomCollection(
                            pageNumber.toString(),
                            webkul.opencart.mobikul.helper.Utils.screenWidth,
                            mPageLimit,
                            customId,
                            AppSharedPreference.getWkToken(this, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
                    ?.enqueue(RetrofitCustomCallback(callback, this))
        }
    }

    private fun setCategoryCallback() {
        mCategoryHandler!!.setSortData(sortData!!)
        productCategoryCallback = object : Callback<ProductCategory> {
            override fun onResponse(call: Call<ProductCategory>, response: Response<ProductCategory>) {
                if (response.body()!!.error == 1) {
                    Log.d(TAG, "onResponse: ")
                } else {
                    productCategory = response.body()
                    SweetAlertBox.dissmissSweetAlertBox()
                    if (categoryViewShared!!.getBoolean("isGridView", false)) {
                        mLayoutManager = androidx.recyclerview.widget.GridLayoutManager(this@CategoryActivity, 2)
                        val list = AppCompatResources.getDrawable(this@CategoryActivity, R.drawable.ic_list_view)
                        viewSwticherImageView?.setImageDrawable(list)
                    } else {
                        mLayoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@CategoryActivity)
                        val block = AppCompatResources.getDrawable(this@CategoryActivity, R.drawable.ic_block_view)
                        viewSwticherImageView?.setImageDrawable(block)
                    }
                    recyclerView!!.layoutManager = mLayoutManager
                    setProductCategoryData(productCategory)
                }
            }

            override fun onFailure(call: Call<ProductCategory>, t: Throwable) {
                t.printStackTrace()
            }
        }

        mProductSearchCallback = object : Callback<ProductSearch> {
            override fun onResponse(call: Call<ProductSearch>, response: Response<ProductSearch>) {
                if (response.body()!!.error == 1) {
                    Log.d(TAG, "onResponse: ")
                } else {
                    val productSearch = response.body()
                    SweetAlertBox.dissmissSweetAlertBox()
                    if (categoryViewShared!!.getBoolean("isGridView", false)) {
                        mLayoutManager = androidx.recyclerview.widget.GridLayoutManager(this@CategoryActivity, 2)
                        val list = AppCompatResources.getDrawable(this@CategoryActivity, R.drawable.ic_list_view)
                        viewSwticherImageView?.setImageDrawable(list)
                    } else {
                        mLayoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@CategoryActivity)
                        val block = AppCompatResources.getDrawable(this@CategoryActivity, R.drawable.ic_block_view)
                        viewSwticherImageView?.setImageDrawable(block)
                    }
                    recyclerView!!.layoutManager = mLayoutManager
                    mCategoryHandler!!.getproductSearchSortBy(productSearch!!)
                    productTotal = Integer.parseInt(response.body()!!.productTotal!!)
                    val categoryTitle = mBinding!!.notificationMessage
                    mAdapter = null
                    categoryTitle.text = "Total " + productTotal + " " + resources.getString(R.string.items_found)
                    mAdapter = productSearch!!.products?.let { productSearchItems(it) }?.let { CategoryAdapter(this@CategoryActivity, it) }
                    try {
                        mTotalItems = mTotalItems + productSearch!!.products?.size!!
                    } catch (e: Exception) {
                        mTotalItems = mTotalItems + 0
                    }

                    if (mTotalItems == 0) {
                        mBinding!!.funtionBar.visibility = View.GONE
                        mBinding!!.errorTv.visibility = View.VISIBLE
                    } else {
                        mBinding!!.funtionBar.visibility = View.VISIBLE
                        mBinding!!.errorTv.visibility = View.GONE
                    }
                    recyclerView!!.adapter = mAdapter
                    recyclerView!!.addOnScrollListener(ScrollListener)
                    mBinding!!.listCategoryContainer.visibility = View.VISIBLE
                }
            }

            override fun onFailure(call: Call<ProductSearch>, t: Throwable) {
                t.printStackTrace()
            }
        }

        manufactureCallback = object : Callback<Manufacture> {
            override fun onResponse(call: Call<Manufacture>, response: Response<Manufacture>) {
                mCategoryHandler!!.getManufactureInfo(response.body()!!)
                SweetAlertBox.dissmissSweetAlertBox()
                if (categoryViewShared!!.getBoolean("isGridView", false)) {
                    mLayoutManager = androidx.recyclerview.widget.GridLayoutManager(this@CategoryActivity, 2)
                    val list = AppCompatResources.getDrawable(this@CategoryActivity, R.drawable.ic_list_view)
                    viewSwticherImageView?.setImageDrawable(list)
                } else {
                    mLayoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@CategoryActivity)
                    val block = AppCompatResources.getDrawable(this@CategoryActivity, R.drawable.ic_block_view)
                    viewSwticherImageView?.setImageDrawable(block)
                }
                recyclerView!!.layoutManager = mLayoutManager
                val categoryTitle = mBinding!!.notificationMessage
                productTotal = Integer.parseInt(response.body()!!.manufacturers?.productTotal.toString())
                mAdapter = null
                categoryTitle.text = "Total " + +productTotal + resources.getString(R.string.items_found)
                mAdapter = CategoryAdapter(this@CategoryActivity, manufactureItems(response.body()))
                mTotalItems = mTotalItems + response.body()!!.manufacturers?.products?.size!!
                if (mTotalItems == 0) {
                    mBinding!!.funtionBar.visibility = View.GONE
                    mBinding!!.errorTv.visibility = View.VISIBLE
                } else {
                    mBinding!!.funtionBar.visibility = View.VISIBLE
                    mBinding!!.errorTv.visibility = View.GONE
                }
                recyclerView!!.adapter = mAdapter
                recyclerView!!.addOnScrollListener(ScrollListener)
                mBinding!!.listCategoryContainer.visibility = View.VISIBLE
                mDrawerLayout!!.visibility = View.VISIBLE
            }

            override fun onFailure(call: Call<Manufacture>, t: Throwable) {}
        }
    }

    private fun setProductCategoryData(productCategory: ProductCategory?) {
        val catgoryOfflineData = GsonBuilder().create().toJson(productCategory)
        mOfflineDataBaseHandler!!.updateIntoOfflineDB("productCategory", catgoryOfflineData, categoryId!! + "")
        mCategoryHandler!!.getproductCategorySortBy(productCategory!!)
        mCategoryHandler!!.getproductCategorySortBy(productCategory)
        productTotal = Integer.parseInt(productCategory.categoryData?.productTotal!!)
        if (productCategory.categoryData?.categories?.size != 0) {
            mBinding!!.subCategoryRecyclerView.visibility = View.VISIBLE
            productCategory.categoryData?.categories?.let { prepareSubCategoryData(it) }
            subCategoryRecyclerView!!.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@CategoryActivity)
            subCategoryRecyclerView!!.adapter = parentListItems?.let { CategoryExpandableRecyclerAdapter(this@CategoryActivity, it) }
        }
        val categoryTitle = mBinding!!.notificationMessage
        if (productCategory.categoryData?.products?.size != 0 || productCategory.categoryData?.categories?.size == 0) {
            categoryTitle.text = resources.getString(R.string.total) + " " + productTotal + " " + resources.getString(R.string.items_found)
        } else {
            categoryTitle.visibility = View.GONE
        }
        mAdapter = productCategory.categoryData?.products?.let { productCategoryItems(it) }?.let { CategoryAdapter(this@CategoryActivity, it) }
        mTotalItems = mTotalItems + productCategory.categoryData?.products?.size!!
        if (productCategory.categoryData?.products?.size == 0) {
            mBinding?.errorTv?.visibility = View.VISIBLE
        }

        if (productCategory.categoryData?.products?.size == 0) {
            mBinding?.funtionBar?.visibility = View.GONE
            mBinding?.errorTv?.visibility = View.VISIBLE
        } else {
            mBinding?.funtionBar?.visibility = View.VISIBLE
            mBinding?.errorTv?.visibility = View.GONE
        }
        recyclerView?.adapter = mAdapter
        recyclerView?.addOnScrollListener(ScrollListener)
        mBinding?.listCategoryContainer?.visibility = View.VISIBLE
        mDrawerLayout?.visibility = View.VISIBLE
    }

    fun customCollectionResponse(backResult: CustomCollectionModel?) {
        productTotal = backResult?.productTotal!!
        mBinding?.notificationMessage?.visibility = View.GONE
        mAdapter = CategoryAdapter(this@CategoryActivity, items(backResult?.products))
        mTotalItems = mTotalItems + backResult?.products?.size!!
        recyclerView?.adapter = mAdapter
        mBinding?.funtionBar?.visibility = View.GONE
        recyclerView?.addOnScrollListener(ScrollListener)
        mBinding?.listCategoryContainer?.visibility = View.VISIBLE
    }

    private fun prepareSubCategoryData(subCategoryList: List<Category>) {
        parentListItems = ArrayList()
        var subcategoryParentListItems = ArrayList<SubcategoryParentListItem>()
        var viewAllSubcategoryParentListItem: SubcategoryParentListItem? = null
        viewAllSubcategoryParentListItem = SubcategoryParentListItem(resources.getString(R.string.view))
        subcategoryParentListItems.add(viewAllSubcategoryParentListItem)
        subchildList = ArrayList()
        var subcategoryParentListItem = subcategoryParentListItems[0]
        var childItemList = ArrayList<SubcategoryChildListItem>()
        for (j in subCategoryList.indices) {
            childItemList.add(SubcategoryChildListItem(
                    subCategoryList[j].name, 0, j + 1
            ))
        }
        subcategoryParentListItem.mChildItemList = childItemList
        parentListItems!!.add(subcategoryParentListItem)
    }

    private fun lazyLoadListenter() {
        productCategoryCallbackLazy = object : Callback<ProductCategory> {
            override fun onResponse(call: Call<ProductCategory>, response: Response<ProductCategory>) {
                mBinding!!.listcategoryRequestBar.visibility = View.GONE
                mTotalItems = mTotalItems + response.body()!!.categoryData?.products?.size!!
                mAdapter!!.addAll(response.body()!!.categoryData?.products?.let { productCategoryItems(it) }!!)
                mAdapter!!.notifyDataSetChanged()
                loading = false
            }

            override fun onFailure(call: Call<ProductCategory>, t: Throwable) {
                t.printStackTrace()
            }
        }
        productSearchCallbackLazy = object : Callback<ProductSearch> {
            override fun onResponse(call: Call<ProductSearch>, response: Response<ProductSearch>) {
                mBinding!!.listcategoryRequestBar.visibility = View.GONE
                mTotalItems = mTotalItems + response.body()!!.products?.size!!
                mAdapter!!.addAll(response.body()!!.products?.let { productSearchItems(it) }!!)
                mAdapter!!.notifyDataSetChanged()
                loading = false

            }

            override fun onFailure(call: Call<ProductSearch>, t: Throwable) {
                t.printStackTrace()
            }
        }
        manufactureCallbackLazy = object : Callback<Manufacture> {
            override fun onResponse(call: Call<Manufacture>, response: Response<Manufacture>) {
                mBinding!!.listcategoryRequestBar.visibility = View.GONE
                mTotalItems = mTotalItems + response.body()!!.manufacturers?.products?.size!!
                mAdapter!!.addAll(manufactureItems(response.body()))
                mAdapter!!.notifyDataSetChanged()
                loading = false
            }

            override fun onFailure(call: Call<Manufacture>, t: Throwable) {
                t.printStackTrace()
            }
        }

    }


    override fun datavalue(data: Array<String?>) {
        mCategoryHandler!!.setSortData(data)
        pageNumber = 1
        mTotalItems = 0
        if (data != null)
            sortData = data
        mCategoryHandler!!.setSortData(sortData!!)
        Log.d(TAG, "onActivityResult: " + sortData!![0] + "  " + sortData!![1])
        SweetAlertBox().showProgressDialog(this@CategoryActivity)
        mBinding!!.notificationLayout.visibility = View.VISIBLE
        if (!searchQuery!!.isEmpty()) {
            sortData!![1]?.let {
                RetrofitCallback.productSearchCall(this@CategoryActivity, searchQuery!!, pageNumber.toString(),
                        webkul.opencart.mobikul.helper.Utils.screenWidth.toString(), mPageLimit, sortData!![0]!!, it,
                        RetrofitCustomCallback(mProductSearchCallback, this@CategoryActivity))
            }
        } else if (extras!!.containsKey("manufacturer_id")) {
            sortData!![0]?.let {
                RetrofitCallback.manufactureInfoCall(this@CategoryActivity, pageNumber.toString(),
                        mPageLimit, webkul.opencart.mobikul.helper.Utils.screenWidth.toString(), manufacturerId!!, it, sortData!![1]!!,
                        RetrofitCustomCallback(manufactureCallback, this@CategoryActivity))
            }
        } else {
            sortData!![0]?.let {
                sortData!![1]?.let { it1 ->
                    RetrofitCallback.productCategoryCall(this@CategoryActivity, categoryId!!, pageNumber.toString(),
                            webkul.opencart.mobikul.helper.Utils.screenWidth.toString(), mPageLimit, it, it1, filter,
                            RetrofitCustomCallback(productCategoryCallback, this@CategoryActivity))
                }
            }
        }
    }

    internal inner class CategoryExpandableRecyclerAdapter(var ctx: Context, parentItemList: List<ParentListItem>) : ExpandableRecyclerAdapter<CategoryExpandableRecyclerAdapter.CrimeParentViewHolder, CategoryExpandableRecyclerAdapter.CrimeChildViewHolder>(parentItemList) {
        var mInflater: LayoutInflater

        init {
            mInflater = LayoutInflater.from(ctx)
        }

        override fun onCreateParentViewHolder(parentViewGroup: ViewGroup): CrimeParentViewHolder {
            val view = mInflater.inflate(R.layout.item_subcategory_fragment_elv_group, parentViewGroup, false)
            return CrimeParentViewHolder(view)
        }

        override fun onCreateChildViewHolder(childViewGroup: ViewGroup): CrimeChildViewHolder {
            val view = mInflater.inflate(R.layout.item_subcategory_fragment_elv_child, childViewGroup, false)
            return CrimeChildViewHolder(view)
        }

        override fun onBindParentViewHolder(parentViewHolder: CrimeParentViewHolder, position: Int, parentListItem: ParentListItem) {
            val subcategoryParentListItem = parentListItem as SubcategoryParentListItem
            parentViewHolder.lblListHeader.text = subcategoryParentListItem.getmTitle()?.let { webkul.opencart.mobikul.helper.Utils.fromHtml(it) }
            if (position == 0) {
                parentViewHolder.lblListHeader.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.down_green_arrow, 0)
            }
            try {
                if (productCategory!!.categoryData?.products?.size == 0 && productCategory!!.categoryData?.categories?.size != 0) {
                    parentViewHolder.isExpanded = true
                    parentViewHolder.onExpansionToggled(false)
                    if (parentViewHolder.parentListItemExpandCollapseListener != null) {
                        parentViewHolder.parentListItemExpandCollapseListener.onParentListItemExpanded(parentViewHolder.adapterPosition)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

        }

        override fun onBindChildViewHolder(childViewHolder: CrimeChildViewHolder, position: Int, childListItem: Any) {
            val subcategoryChildListItem = childListItem as SubcategoryChildListItem
            childViewHolder.txtListChild.text = subcategoryChildListItem.title?.let { webkul.opencart.mobikul.helper.Utils.fromHtml(it) }
            childViewHolder.txtListChild.setOnClickListener {
                val intent: Intent
                intent = Intent(ctx, (application as MobikulApplication)!!.viewCategoryGrid())
                intent.putExtra("ID", productCategory!!.categoryData?.categories?.get(position - 1)?.path)
                intent.putExtra("CATEGORY_NAME", productCategory!!.categoryData?.categories?.get(position - 1)?.name)
                ctx.startActivity(intent)
            }
        }

        inner class CrimeParentViewHolder(itemView: View) : ParentViewHolder(itemView) {

            var lblListHeader: TextView

            init {
                lblListHeader = itemView.findViewById(R.id.lblListHeader)
                lblListHeader.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.down_green_arrow, 0)
            }

            override fun onClick(v: View?) {
                if (isExpanded) {
                    lblListHeader.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.up_green_arrow, 0)
                    collapseView()
                } else {
                    lblListHeader.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.down_green_arrow, 0)
                    expandView()
                }
            }
        }

        inner class CrimeChildViewHolder(itemView: View) : ChildViewHolder(itemView) {

            var txtListChild: TextView

            init {
                txtListChild = itemView
                        .findViewById<View>(R.id.lblListItem) as TextView
            }
        }

    }

    internal fun productSearchItems(products: List<webkul.opencart.mobikul.model.productsearch.Product>): MutableList<Product> {
        val productList = ArrayList<Product>()
        for (i in products.indices) {
            val discount = getString(R.string.sale)
            val model = ""
            val instock = ""
            productList.add(Product(products[i].name,
                    products[i].thumb, products[i].price, products[i].description,
                    products[i].rating!!, getString(R.string.add_to_cart), getString(R.string.add_to_wishlist),
                    "Discount", "0", "0", "3", products[i].special,
                    "0", "Model", products[i].productId,
                    products[i].hasOption!!, products[i].wishlistStatus!!,
                    "instock", products[i].formattedSpecial,
                    products[i].dominantColor, products[i].ar))
        }
        return productList
    }

    internal fun productCategoryItems(products: List<webkul.opencart.mobikul.model.productcategory.Product>): MutableList<Product> {
        val productList = ArrayList<Product>()
        for (i in products.indices) {
            val discount = getString(R.string.sale)
            val model = ""
            val instock = ""
            Log.d(TAG, "productCategoryItems: wishlist === " + products[i].wishlist_status + "   " + products[i].hasOption)
            productList.add(Product(products[i].name, products[i].thumb, products[i].price, products[i].description,
                    products[i].rating!!, getString(R.string.add_to_cart), getString(R.string.add_to_wishlist),
                    "Discount", "0", "0", "3", products[i].special,
                    "0", "Model", products[i].productId,
                    products[i].hasOption!!,
                    if (products[i].wishlist_status == null) false else products[i].wishlist_status!!,
                    "instock", products[i].formattedSpecial,
                    products[i].dominantColor, products[i].ar))
        }
        return productList
    }


    internal fun manufactureItems(manufacture: Manufacture?): MutableList<Product> {
        val products = ArrayList<Product>()
        try {
            for (i in 0 until manufacture!!.manufacturers?.products?.size!!) {
                var discount = getString(R.string.sale)
                var model = ""
                val instock = ""
                if (manufacture.manufacturers?.products!![i].special != null)
                    discount = manufacture.manufacturers?.products!![i].special.toString()
                if (manufacture.manufacturers?.products!![i].name != null)
                    model = manufacture.manufacturers?.products!![i].name!!
                products.add(Product(manufacture.manufacturers?.products!![i].name,
                        manufacture.manufacturers?.products!![i].thumb,
                        manufacture.manufacturers?.products!![i].price,
                        manufacture.manufacturers?.products!![i].description,
                        manufacture.manufacturers?.products!![i].rating!!, "ADD TO CART", "Add to Wishlist", discount, "0", "0", "3",
                        manufacture.manufacturers?.products!![i].special, "0", model,
                        manufacture.manufacturers?.products!![i].productId,
                        manufacture.manufacturers?.products!![i].hasOption!!,
                        if (manufacture.manufacturers?.products!![i].wishlistStatus == null) false else manufacture.manufacturers?.products!![i].wishlistStatus!!,
                        instock,
                        manufacture.manufacturers?.products!![i].formattedSpecial,
                        manufacture.manufacturers?.products!![i].dominantColor,
                        manufacture.manufacturers?.products!![i].ar))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return products
    }

    internal fun items(categoryData: ArrayList<webkul.opencart.mobikul.model.customcollection.Product>?): MutableList<Product> {
        val products = ArrayList<Product>()
        for (i in 0 until categoryData?.size!!) {
            val eachProduct = categoryData.get(i)
            var discount = getString(R.string.sale)
            var model = ""
            var instock = ""
            if (eachProduct.stock != null && eachProduct.stock?.isNotEmpty()!!)
                instock = eachProduct.stock!!
            eachProduct?.wishlistStatus?.let {
                eachProduct?.rating?.let { it1 ->
                    Product(
                            eachProduct?.name,
                            eachProduct?.thumb,
                            eachProduct?.price,
                            eachProduct.description,
                            it1,
                            "ADD TO CART",
                            "Add to Wishlist",
                            discount,
                            "0",
                            "0",
                            "3",
                            eachProduct?.special?.toString(),
                            "0",
                            model,
                            eachProduct?.productId,
                            eachProduct?.hasOption!!,
                            it,
                            instock,
                            eachProduct?.formattedSpecial,
                            eachProduct?.dominantColor,
                            eachProduct?.isAr)
                }
            }?.let { products.add(it) }

        }
        return products
    }

    fun home(v: View) {
        val homeIntent = Intent(this, (application as MobikulApplication).getMainActivity())
        homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        startActivity(homeIntent)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == INTENT_SORT_BY_REQUEST) {
            if (resultCode == Activity.RESULT_OK) {
                pageNumber = 1
                mTotalItems = 0
                if (data != null)
                    sortData = data.extras!!.getStringArray("sortData")
                mCategoryHandler?.setSortData(sortData!!)
                SweetAlertBox().showProgressDialog(this@CategoryActivity)
                mBinding!!.notificationLayout.visibility = View.VISIBLE
                if (!searchQuery!!.isEmpty()) {
                    sortData!![0]?.let {
                        sortData!![1]?.let { it1 ->
                            RetrofitCallback.productSearchCall(this@CategoryActivity, searchQuery!!, pageNumber.toString(),
                                    webkul.opencart.mobikul.helper.Utils.screenWidth.toString(), mPageLimit, it, it1,
                                    RetrofitCustomCallback(mProductSearchCallback, this@CategoryActivity))
                        }
                    }
                } else if (extras!!.containsKey("manufacturer_id")) {
                    sortData!![0]?.let {
                        sortData!![1]?.let { it1 ->
                            RetrofitCallback.manufactureInfoCall(this@CategoryActivity, pageNumber.toString(),
                                    mPageLimit, webkul.opencart.mobikul.helper.Utils.screenWidth.toString(), manufacturerId!!, it, it1,
                                    RetrofitCustomCallback(manufactureCallback, this@CategoryActivity))
                        }
                    }
                } else {
                    sortData!![0]?.let {
                        sortData!![1]?.let { it1 ->
                            RetrofitCallback.productCategoryCall(this@CategoryActivity, categoryId!!, pageNumber.toString(),
                                    webkul.opencart.mobikul.helper.Utils.screenWidth.toString(), mPageLimit, it, it1, filter,
                                    RetrofitCustomCallback(productCategoryCallback, this@CategoryActivity))
                        }
                    }
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if ("android.intent.action.SEARCH" == intent.action || intent.extras!!.containsKey("searchTerm")) {
            menuInflater.inflate(R.menu.search_results, menu)
            super.menu = menu
            val searchManager = getSystemService(Context.SEARCH_SERVICE) as SearchManager
            searchView = menu.findItem(R.id.search).actionView as SearchView
            val theTextArea = searchView!!.findViewById<View>(R.id.search_src_text) as SearchView.SearchAutoComplete
            theTextArea.setHintTextColor(ContextCompat.getColor(this@CategoryActivity, R.color.light_gray))
            theTextArea.setTextColor(ContextCompat.getColor(this@CategoryActivity, R.color.light_gray))
            searchView!!.setSearchableInfo(searchManager.getSearchableInfo(componentName))
            searchView!!.setQuery(searchQuery, false)
            searchView!!.clearFocus()
            searchView!!.setIconifiedByDefault(false)
            val shared = getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Context.MODE_PRIVATE)
            val isLoggedIn = shared.getBoolean("isLoggedIn", false)
            val isSeller = shared.getString("isSeller", "")
            val loginMenuItem = menu.findItem(R.id.login)
            val signupMenuItem = menu.findItem(R.id.signup)
            menu.findItem(R.id.marketPlace).isVisible = true
            if (isLoggedIn) {
                loginMenuItem.title = resources.getString(R.string.logout_title)
                signupMenuItem.isVisible = false
                if (isSeller!!.equals("1", ignoreCase = true)) {
                    menu.findItem(R.id.sellerDashboard).isVisible = true
                    menu.findItem(R.id.sellerOrder).isVisible = true
                }
            }
            return true
        }
        return super.onCreateOptionsMenu(menu)
    }

    fun applyFilter() {
        SweetAlertBox().showProgressDialog(this@CategoryActivity)
        sortData!![0]?.let {
            sortData!![1]?.let { it1 ->
                RetrofitCallback.productCategoryCall(this@CategoryActivity, categoryId!!, pageNumber.toString(),
                        webkul.opencart.mobikul.helper.Utils.screenWidth, mPageLimit, it, it1, filter,
                        RetrofitCustomCallback(productCategoryCallback, this@CategoryActivity))
            }
        }
    }


    public override fun onResume() {
        super.onResume()
        makeApiCall()
        if (AppSharedPreference.getWishlistStatus(this)) {
            SweetAlertBox().showProgressDialog(this@CategoryActivity)
            mBinding!!.notificationLayout.visibility = View.VISIBLE
            if (!searchQuery!!.isEmpty()) {
                sortData!![1]?.let {
                    sortData!![0]?.let { it1 ->
                        RetrofitCallback.productSearchCall(this@CategoryActivity, searchQuery!!, pageNumber.toString(),
                                webkul.opencart.mobikul.helper.Utils.screenWidth.toString(), mPageLimit, it1, it,
                                RetrofitCustomCallback(mProductSearchCallback, this@CategoryActivity))
                    }
                }
            } else if (extras!!.containsKey("manufacturer_id")) {
                sortData!![0]?.let {
                    sortData!![1]?.let { it1 ->
                        RetrofitCallback.manufactureInfoCall(this@CategoryActivity, pageNumber.toString(),
                                mPageLimit, webkul.opencart.mobikul.helper.Utils.screenWidth.toString(), manufacturerId!!, it, it1,
                                RetrofitCustomCallback(manufactureCallback, this@CategoryActivity))
                    }
                }
            } else {
                sortData!![0]?.let {
                    sortData!![1]?.let { it1 ->
                        RetrofitCallback.productCategoryCall(this@CategoryActivity, categoryId!!, pageNumber.toString(),
                                webkul.opencart.mobikul.helper.Utils.screenWidth.toString(), mPageLimit, it, it1, filter,
                                RetrofitCustomCallback(productCategoryCallback, this@CategoryActivity))
                    }
                }
            }
            AppSharedPreference.updateWishlistStatus(this, false)
        }

        if (itemCart != null) {
            val customerDataShared = getSharedPreferences("customerData", Context.MODE_PRIVATE)
            val icon = itemCart!!.icon as LayerDrawable
            customerDataShared.getString("cartItems", "0")?.let { Utils.setBadgeCount(this, icon, it) }
        }
    }

    companion object {
        val INTENT_SORT_BY_REQUEST = 2
        internal var drawerJsonObject: JSONObject? = null
        private val TAG = "CategoryActivity"
        var filterName: HashSet<String>? = null
    }
}
