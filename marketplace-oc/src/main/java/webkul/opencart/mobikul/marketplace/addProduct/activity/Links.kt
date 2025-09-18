package webkul.opencart.mobikul.marketplace.addProduct.activity

import android.content.Intent
import androidx.databinding.DataBindingUtil
import android.os.Bundle
import androidx.appcompat.widget.Toolbar
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.marketplace.addProduct.fragment.ChooseFragment
import webkul.opencart.mobikul.marketplace.addProduct.handler.LinkHandler
import webkul.opencart.mobikul.marketplace.addProduct.helper.Utils
import webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.Category
import webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.ProductCategories
import webkul.opencart.mobikul.marketplace.addProduct.model.manufacturefiltermodel.ManufactureModel
import webkul.opencart.mobikul.marketplace.addProduct.model.recurivecategorymodel.RecurisveCategory
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.marketplace.addProduct.helper.AddProductConstant
import webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.FilterData
import webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.RelatedProduct
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.marketplace.databinding.ActivityLinksBinding
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.model.confirmmodel.Download
import java.util.ArrayList

class Links : BaseActivity() {
    private lateinit var mLinksBinding: ActivityLinksBinding
    private var PRODUCT_ID: String? = null
    var mSaveMenu: Menu? = null
    private var mCategories: List<Category>? = null
    private var mTitle: TextView? = null
    private var mHandler: LinkHandler? = null
    var listActualFilterList = ArrayList<FilterData>()
    var listActualDownloadsList = ArrayList<Download>()
    var listActualRelatedList = ArrayList<RelatedProduct>()

    fun getBinding(): ActivityLinksBinding {
        return mLinksBinding
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mLinksBinding = DataBindingUtil.setContentView(this, R.layout.activity_links)
        mHandler = LinkHandler(this, mLinksBinding!!)
        mLinksBinding.handler = mHandler
        setToolbar()
        makeApiCall()
        CATEGORY_SET = HashSet()
        FILTER_SET = HashSet()
        DOWNLOAD_SET = HashSet()
        RELATED_SET = HashSet()
        setManufacturerTextWatcher()
        setCount()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == 101) {
            data?.let {
                if (it.hasExtra("Filter")) {
                    FILTER_SET = HashSet()
                    listActualFilterList = ArrayList()
                    val list: ArrayList<FilterData> = it.getParcelableArrayListExtra("Filter")?: ArrayList()
                    for (item in list) {
                        listActualFilterList.add(item)
                        FILTER_SET!!.add(item.filterId!!)
                    }
                } else if (it.hasExtra("RelatedProduct")) {
                    RELATED_SET = HashSet()
                    listActualRelatedList = ArrayList()
                    val list: ArrayList<RelatedProduct> = it.getParcelableArrayListExtra("RelatedProduct")?: ArrayList()
                    for (item in list) {
                        listActualRelatedList.add(item)
                        RELATED_SET!!.add(item.productId!!)
                    }
                } else if (it.hasExtra("Downloads")) {
                    DOWNLOAD_SET = HashSet()
                    listActualDownloadsList= ArrayList()
                    val list: ArrayList<Download> = it?.getParcelableArrayListExtra("Downloads")?: ArrayList()
                    for (item in list) {
                        listActualDownloadsList.add(item)
                        DOWNLOAD_SET!!.add(item.downloadId!!)
                    }
                }
            }
            showHome()
        }
    }

    private fun setCount() {
        mLinksBinding.llCategory.background = resources.getDrawable(R.drawable.background_addproudct)
        mLinksBinding.categoryCount.text = CATEGORY_SET?.size.toString()
        mLinksBinding.downloadCount.text = DOWNLOAD_SET?.size.toString()
        mLinksBinding.filterCount.text = FILTER_SET?.size.toString()
        mLinksBinding.relatedCount.text = RELATED_SET?.size.toString()
    }

    fun getCategorySet(): HashSet<String>? {
        return CATEGORY_SET
    }

    fun getFilterSet(): HashSet<String>? {
        return FILTER_SET
    }

    fun getDownloadSet(): HashSet<String>? {
        return DOWNLOAD_SET
    }

    fun getRelatedSet(): HashSet<String>? {
        return RELATED_SET
    }


    private fun setManufacturerTextWatcher() {
        mLinksBinding.manufactureAuto.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
                //if (p0.toString().length > 2) {
                    getManufacture(p0.toString(), mLinksBinding.manufactureAuto)
               // }
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }
        })
    }

    private fun getManufacture(text: String, manufactureAuto: AutoCompleteTextView) {
        var adapter: ArrayAdapter<String>? = null
        ApiCallback.getManufacturer(this, text, object : Callback<ManufactureModel> {
            override fun onFailure(call: Call<ManufactureModel>?, t: Throwable?) {
                t?.printStackTrace()
            }

            override fun onResponse(call: Call<ManufactureModel>?, response: Response<ManufactureModel>?) {
                if (response?.body()?.result?.size != 0) {
                    val list = ArrayList<String>()
                    for (i in 0 until response?.body()?.result!!.size) {
                        list.add(response.body()?.result!![i].name!!)
                    }
                    adapter = ArrayAdapter<String>(this@Links,
                            android.R.layout.simple_dropdown_item_1line,
                            list)
                    adapter!!.setNotifyOnChange(true)
                    manufactureAuto.setAdapter(adapter)
                    adapter!!.notifyDataSetChanged()
                    mHandler?.saveManufList(response.body()?.result!!)
                    manufactureAuto.setTag("")
                    manufactureAuto.setOnItemClickListener { adapterView, view, i, l ->
                        manufactureAuto.setTag(response.body()?.result!!.get(i).manufactureId)
                    }
                } else {
                    mHandler?.saveManufList(ArrayList())
                }
            }
        })
    }

    private fun makeApiCall() {
        if (Utils.getProductId(this) != "") {
            PRODUCT_ID = Utils.getProductId(this)
        }
        val callback = object : Callback<webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.Links> {
            override fun onFailure(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.Links>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.Links>?,
                                    response: Response<webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.Links>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response?.body()?.error != 1) {
                    mLinksBinding!!.manufactureAuto.setText(response!!.body()!!.tab?.links?.manufacturer?:"")
                    response!!.body()!!.tab?.links?.is_category?.let {
                        mLinksBinding.handler?.is_category = it
                    }
                    mCategories = response?.body()?.tab?.links?.categories
                    if (response?.body()?.tab?.links?.productCategories?.size != 0) {
                        response?.body()?.tab?.links?.productCategories?.map {
                            CATEGORY_SET?.add(it.categoryId!!)
                        }
                    }

                    if (response?.body()?.tab?.links?.productDownloads?.size != 0) {
                        response?.body()?.tab?.links?.productDownloads?.map {
                            DOWNLOAD_SET?.add(it.downloadId!!)
                            listActualDownloadsList.add(Download().apply {
                                downloadId = it.downloadId
                                name = it.name
                            })
                        }
                    }

                    if (response?.body()?.tab?.links?.productFilters?.size != 0) {
                        response?.body()?.tab?.links?.productFilters?.map {
                            FILTER_SET?.add(it.filterId!!)
                            listActualFilterList.add(it)
                        }
                    }

                    if (response?.body()?.tab?.links?.productRelateds?.size != 0) {
                        response?.body()?.tab?.links?.productRelateds?.map {
                            RELATED_SET?.add(it.productId!!)
                            listActualRelatedList.add(RelatedProduct().apply {
                                productId = it.productId
                                name = it.name
                            })
                        }
                    }
                    setCount()
                }
            }
        }
        SweetAlertBox.instance.showProgressDialog(this)
        ApiCallback.addProduct(this, FUNCTION, PRODUCT_ID,
                RetrofitCustomCallback<webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.Links>(callback, this))
    }

    private fun updateCount(productCategories: List<ProductCategories>?) {
        productCategories?.map {
            CATEGORY_SET?.add(it.categoryId!!)
        }
        setCount()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.save_product, menu)
        mSaveMenu = menu
        if (getBinding().categoriesContainer.visibility == View.VISIBLE) {
            mSaveMenu?.findItem(R.id.save)?.setVisible(true)
        } else {
            mSaveMenu?.findItem(R.id.save)?.setVisible(false)
        }
        return true
    }

    fun chooseCategory() {
        val list = ArrayList<RecurisveCategory>()
        mCategories?.map {
            list.add(RecurisveCategory(it.name, it.categoryId, it.children?.size!!))
        }
        val chooseFragment = ChooseFragment()
        chooseFragment.setListData(list)
        supportFragmentManager.beginTransaction()
                .replace(R.id.categories_container, chooseFragment, ChooseFragment::class.java.simpleName)
                .addToBackStack(ChooseFragment::class.java.simpleName)
                .commit()
    }


    fun chooseCategory1(categories: ArrayList<RecurisveCategory>) {
        val chooseFragment = ChooseFragment()
        chooseFragment.setListData(categories)
        supportFragmentManager.beginTransaction()
                .replace(R.id.categories_container, chooseFragment, ChooseFragment::class.java.simpleName)
                .addToBackStack(ChooseFragment::class.java.simpleName)
                .commit()

    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val id = item.itemId
        when (id) {
            android.R.id.home -> {
                onBackPressed()
            }
            R.id.save -> {
                showHome()
                mSaveMenu?.findItem(R.id.save)?.setVisible(false)
            }
        }
        return true
    }

    override fun onBackPressed() {
        if (supportFragmentManager.backStackEntryCount == 0) {
            super.onBackPressed()
        } else {
            supportFragmentManager.popBackStackImmediate()
            showHome()
        }
    }

    fun showHome() {
//        if (mLinksBinding.container.visibility == View.VISIBLE) {
////            mHandler?.onClickSubmit()
//        } else {
        mLinksBinding.container.visibility = View.VISIBLE
        mLinksBinding.categoriesContainer.visibility = View.GONE
        mSaveMenu?.findItem(R.id.save)?.setVisible(false)
        setTitle(getString(R.string.links))
        setCount()
//        }
    }

    fun setTitle(title: String) {
        mTitle?.text = title
    }

    private fun setToolbar() {
        val toolbar = mLinksBinding.toolbar!!.findViewById<Toolbar>(R.id.toolbar)
        mTitle = mLinksBinding.toolbar!!.findViewById<TextView>(R.id.title)
        mTitle?.setText(R.string.links)
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setDisplayShowHomeEnabled(true)
        }
    }

    companion object {
        val FUNCTION: String = "links"
        var CATEGORY_SET: HashSet<String>? = null
        var FILTER_SET: HashSet<String>? = null
        var DOWNLOAD_SET: HashSet<String>? = null
        var RELATED_SET: HashSet<String>? = null
    }
}
