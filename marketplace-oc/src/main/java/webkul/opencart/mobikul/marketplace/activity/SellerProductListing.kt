package webkul.opencart.mobikul.marketplace.activity

import android.app.Dialog
import androidx.databinding.DataBindingUtil
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.appcompat.content.res.AppCompatResources
import androidx.appcompat.widget.Toolbar
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.adapter.SellerProfileLatestProductsAdapter
import webkul.opencart.mobikul.marketplace.adapterModel.SellerProfileLatestProductAdapterModel
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.marketplace.databinding.ActivitySellerProductListingBinding
import webkul.opencart.mobikul.marketplace.databinding.CategoryFilterSingleLayoutBinding
import webkul.opencart.mobikul.marketplace.databinding.FilterCategoryDialogLayoutBinding
import webkul.opencart.mobikul.marketplace.model.sellerCategoryModel.MpCategoryList
import webkul.opencart.mobikul.marketplace.model.sellerProductModel.Category
import webkul.opencart.mobikul.marketplace.model.sellerProductModel.Product
import webkul.opencart.mobikul.marketplace.model.sellerProductModel.SellerLatestProductModel
import webkul.opencart.mobikul.marketplace.model.sellerProductModel.Sort
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox

class SellerProductListing : BaseActivity() {
    private lateinit var mBinding: ActivitySellerProductListingBinding
    private var page: Int = 1
    private var limit: Int = 10
    private var sort: String? = null
    private var order: String? = null
    private var path: String? = null
    private var loading: Boolean = false
    private var currentItems: Int = 0
    private var totalItems: Int = 0
    private var mAdapter: SellerProfileLatestProductsAdapter? = null
    private var sorts: ArrayList<Sort>? = null
    private var categories: ArrayList<Category>? = null
    private var prevCategories: ArrayList<Category>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_seller_product_listing)
        mBinding.filter.setCompoundDrawablesWithIntrinsicBounds(
                AppCompatResources.getDrawable(this, webkul.opencart.mobikul.R.drawable.ic_filter),
                null, null, null)
        mBinding.sort.setCompoundDrawablesRelativeWithIntrinsicBounds(
                AppCompatResources.getDrawable(this, webkul.opencart.mobikul.R.drawable.ic_sort),
                null, null, null)
        mBinding.sort.setOnClickListener {
            if (sorts != null && sorts?.size != 0)
                showSortDialog()
        }
        mBinding.filter.setOnClickListener {
            if (prevCategories != null && prevCategories?.size != 0)
                showFilterDialog(prevCategories)
        }
        setToolbar()
        makeApiCall()
    }

    val set = HashSet<Dialog>()
    var prevCheckbox: CheckBox? = null

    private fun showFilterDialog(list: ArrayList<Category>?) {
        val dialog = Dialog(this)
        set.add(dialog)
        val linearLayout = LinearLayout(this)
        linearLayout.orientation = LinearLayout.VERTICAL
        linearLayout.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val categoryBinding = FilterCategoryDialogLayoutBinding.inflate(LayoutInflater.from(this))
        categoryBinding.categoryContainer.addView(linearLayout)
        dialog.setContentView(categoryBinding.root)
        dialog.window?.setLayout(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT)
        categoryBinding.cancel.setOnClickListener {
            prevCheckbox = null
            path = null
            set.map {
                it.dismiss()
            }
        }
        categoryBinding.apply.setOnClickListener {
            set.map {
                it.dismiss()
            }
            makeApiCall()
        }
        list?.map {
            val binding = CategoryFilterSingleLayoutBinding.inflate(LayoutInflater.from(this@SellerProductListing))
            if (!it.children!!) {
                binding.arrow.visibility = View.INVISIBLE
            }
            if (prevCheckbox != null && path != null && path == it.path) {
                binding.title.isChecked = true
            }
            binding.title.text = it.name
            binding.title.setOnClickListener { clk ->
                if (prevCheckbox == null) {
                    prevCheckbox = binding.title
                    binding.title.isChecked = true
                } else {
                    prevCheckbox?.isChecked = false
                    prevCheckbox = binding.title
                    binding.title.isChecked = true
                }
                path = it.path
            }
            binding.arrow.setOnClickListener { a ->
                makeCategoryApiCall(it.path)
            }
            linearLayout.addView(binding.root)
        }
        dialog.show()
    }

    private fun makeCategoryApiCall(path: String?) {
        val callback = object : Callback<MpCategoryList> {
            override fun onFailure(call: Call<MpCategoryList>?, t: Throwable?) {

            }

            override fun onResponse(call: Call<MpCategoryList>?, response: Response<MpCategoryList>?) {
                if (response?.body()?.error != 1) {
                    categories = response?.body()?.categories
                    showFilterDialog(categories)
                }
            }
        }
        ApiCallback.getSellerProductCategory(this, path!!, intent.getStringExtra("id")?.toString()?:"", callback)
    }

    private fun showSortDialog() {
        val dialog = Dialog(this)
        val linearLayout = LinearLayout(this)
        linearLayout.orientation = LinearLayout.VERTICAL
        linearLayout.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(linearLayout)
        dialog.window?.setLayout(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT)
        sorts?.map { t ->
            val textview = TextView(this@SellerProductListing)
            textview.setText(t.text)
            textview.setTextSize(16f)
            textview.setTextColor(ContextCompat.getColor(this@SellerProductListing, R.color.text_color))
            textview.textAlignment = View.TEXT_ALIGNMENT_CENTER
            textview.setPadding(10, 10, 10, 15)
            textview.setOnClickListener {
                dialog.dismiss()
                sort = t.sort
                order = t.order
                makeApiCall()
            }
            val view = View(this@SellerProductListing)
            view.layoutParams = ViewGroup.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1)
            view.setBackgroundColor(ContextCompat.getColor(this@SellerProductListing, R.color.light_gray_color1))
            linearLayout.addView(textview)
            linearLayout.addView(view)
        }
        dialog.show()
    }

    private fun setToolbar() {
        val toolbar = mBinding.toolbar!!.findViewById<View>(webkul.opencart.mobikul.R.id.toolbar) as Toolbar
        setSupportActionBar(toolbar)
        val title = mBinding.toolbar!!.findViewById<View>(webkul.opencart.mobikul.R.id.title) as TextView
        title.text = getString(webkul.opencart.mobikul.R.string.latest_product_label)
        val actionBar = supportActionBar
        actionBar?.setDisplayHomeAsUpEnabled(true)
    }

    private fun makeApiCall() {
        val callback = object : Callback<SellerLatestProductModel> {
            override fun onFailure(call: Call<SellerLatestProductModel>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<SellerLatestProductModel>?, response: Response<SellerLatestProductModel>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response?.body()?.error != 1) {
                    sorts = response?.body()?.sorts
                    prevCategories = response?.body()?.categories
                    totalItems = response?.body()?.productTotal!!
                    currentItems = response.body()?.products?.size!!
                    setProductData(response.body()?.products!!)
                }
            }
        }
        if (set.size != 0) {
            set.map {
                it.dismiss()
            }
        }
        SweetAlertBox.instance.showProgressDialog(this)
        ApiCallback.getSellerProductList(this, sort, order,
                page.toString(),
                limit.toString(), path,
                intent.getStringExtra("id")?.toString()?:"",
                RetrofitCustomCallback(callback, this))
    }

    private fun setProductData(products: ArrayList<Product>) {
        var list = ArrayList<SellerProfileLatestProductAdapterModel>()
        products.map {
            list.add(SellerProfileLatestProductAdapterModel(it.productId,
                    it.thumb,
                    it.name,
                    it.price,
                    it.special!!,
                    it.hasOption!!,
                    it.rating!!,
                    it.formattedSpecial, it.wishlist_status))
        }
        mAdapter = SellerProfileLatestProductsAdapter(this, list)
        mBinding.recyclerview.adapter = mAdapter
        mBinding.recyclerview.layoutManager = androidx.recyclerview.widget.GridLayoutManager(this, 2)
        mBinding.recyclerview.addOnScrollListener(object : androidx.recyclerview.widget.RecyclerView.OnScrollListener() {

            override fun onScrolled(recyclerView: androidx.recyclerview.widget.RecyclerView, dx: Int, dy: Int) {

                val lastCompletelyVisibleItemPosition = (recyclerView.layoutManager as androidx.recyclerview.widget.GridLayoutManager).findLastVisibleItemPosition()
                if (lastCompletelyVisibleItemPosition == currentItems - 1 && currentItems < (totalItems)) {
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
                if (response?.body()?.error != 1) {
                    currentItems = currentItems + response?.body()?.products?.size!!
                    val list = ArrayList<SellerProfileLatestProductAdapterModel>()
                    response.body()?.products?.map {
                        list.add(SellerProfileLatestProductAdapterModel(it.productId,
                                it.thumb,
                                it.name,
                                it.price,
                                it.special!!,
                                it.hasOption!!,
                                it.rating!!,
                                it.formattedSpecial, it.wishlist_status))
                    }
                    mAdapter?.addAll(list)
                }
            }
        }
        SweetAlertBox.instance.showProgressDialog(this)
        ApiCallback.getSellerProductList(this, sort, order,
                page.toString(),
                limit.toString(), path,
                intent.getStringExtra("id")?.toString()?:"",
                RetrofitCustomCallback(callback, this))
    }
}
