package webkul.opencart.mobikul.marketplace.addProduct.handler

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.os.Vibrator
import androidx.core.content.ContextCompat
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.addProduct.adapter.RelatedProductDialogAdapter
import webkul.opencart.mobikul.marketplace.addProduct.model.recurivecategorymodel.RecurisveCategory
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.marketplace.addProduct.activity.*
import webkul.opencart.mobikul.marketplace.addProduct.adapter.AddProductFilterListAdapter
import webkul.opencart.mobikul.marketplace.addProduct.adapter.DownloadProductDialogAdapter
import webkul.opencart.mobikul.marketplace.addProduct.adapter.FilterDialogAdapter
import webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.DownloadableProductModel
import webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.FilterDataModel
import webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.RelatedProductModel
import webkul.opencart.mobikul.marketplace.addProduct.model.manufacturefiltermodel.Manufacture
import webkul.opencart.mobikul.marketplace.databinding.AddProductOptionsDialogBinding
import webkul.opencart.mobikul.networkManager.ApiClient
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import webkul.opencart.mobikul.marketplace.networkManager.NetworkInterface
import webkul.opencart.mobikul.marketplace.databinding.ActivityLinksBinding
import webkul.opencart.mobikul.marketplace.databinding.ActivityOptionBinding

/**
 * Webkul Software. *
 *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */

class LinkHandler(val mContext: Context, val mLinksBinding: ActivityLinksBinding) {
    private var vibrateObject: Vibrator? = null
    var is_category = false
        get() = field

    fun onClickSubmit() {
        val callback = object : Callback<BaseModel> {

            override fun onFailure(call: Call<BaseModel>?, t: Throwable?) {
                t?.printStackTrace()
            }

            override fun onResponse(call: Call<BaseModel>?, response: Response<BaseModel>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response?.body()?.error != 1 && AppSharedPreference.addProductAttributeStatus(mContext)) {
                    //val intent = Intent(mContext, Attribute::class.java)
                    //mContext.startActivity(intent)
                    (mContext as BaseActivity).finish()
                } else {
                    mContext as Activity
                    mContext.finish()
                }
            }
        }
        mContext as Links
        var manufId = ""
        for (item in listManufacture) {
            if (item.name?.equals(mLinksBinding.manufactureAuto.text.toString(), true)?:false) {
                manufId = item.manufactureId?.toString()?:""
            }
        }
        if (is_category && getProductCategory(mContext)?.length() == 0) {
            mLinksBinding.llCategory.background = ContextCompat.getDrawable(mContext, R.drawable.req_tab)
            vibrateObject = mContext.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            // Vibrate for 200 milliseconds
            vibrateObject?.vibrate(200)
            mLinksBinding.llCategory.startAnimation(AnimationUtils.loadAnimation(mContext, R.anim.shake));
//            MakeToast().longToast(mContext, mContext.getString(R.string.category_req))
        } else {
            SweetAlertBox.instance.showProgressDialog(mContext)
            ApiCallback.setLinkData(mContext, Links.FUNCTION,
                    "1", mContext.getBinding().manufactureAuto.text.toString(),
                    manufId, getProductCategory(mContext), getProductFilter(mContext),
                    getProductRelated(mContext), getDownloadableProd(mContext), RetrofitCustomCallback(callback, mContext))
        }
    }

    private fun getDownloadableProd(mContext: Links): JSONArray? {
        val array = JSONArray()
        for (id in mContext.getDownloadSet()?.toArray()!!) {
            array.put(id.toString())
        }
        return array
    }

    private fun getProductRelated(mContext: Links): JSONArray? {
        val array = JSONArray()
        for (id in mContext.getRelatedSet()?.toArray()!!) {
            array.put(id.toString())
        }
        return array
    }

    private fun getProductFilter(mContext: Links): JSONArray? {
        val array = JSONArray()
        for (id in mContext.getFilterSet()?.toArray()!!) {
            array.put(id.toString())
        }
        return array
    }

    private fun getProductCategory(mContext: Links): JSONArray? {
        val array = JSONArray()
        for (id in mContext.getCategorySet()?.toArray()!!) {
            array.put(id.toString())
        }
        return array
    }

    fun onClickCategory() {
        ApiClient.getClient(mContext)
                ?.create(NetworkInterface::class.java)
                ?.categoryFilter("0")
                ?.enqueue(object : Callback<webkul.opencart.mobikul.marketplace.addProduct.model.choosecategory.Category> {
                    override fun onFailure(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.choosecategory.Category>?, t: Throwable?) {

                    }

                    override fun onResponse(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.choosecategory.Category>?,
                                            response: Response<webkul.opencart.mobikul.marketplace.addProduct.model.choosecategory.Category>?) {
                        if (response?.body()?.categories != null && response.body()!!.categories!!.isNotEmpty()) {
                            mContext as Links
                            mContext.mSaveMenu?.findItem(R.id.save)?.setVisible(true)
                            mContext.getBinding().container.visibility = View.GONE
                            mContext.getBinding().categoriesContainer.visibility = View.VISIBLE
                            mContext.setTitle(mContext.getString(R.string.choose_category))

                            val list = ArrayList<RecurisveCategory>()
                            response.body()?.categories?.map {
                                list.add(RecurisveCategory(it.name, it.categoryId, it.count!!))
                            }

                            mContext.chooseCategory1(list)
                        }
                    }
                })
    }

    fun onClickFilter() {
        var intent = Intent(mContext, AddFilter::class.java)
        intent.putExtra("Filter", (mContext as Links).listActualFilterList)
        (mContext as BaseActivity).startActivityForResult(intent, 101)
        /*val dialog = Dialog(mContext)
        val optionDialog = ActivityOptionBinding.inflate(LayoutInflater.from(mContext))
        dialog.setContentView(optionDialog.root)
        val title = optionDialog.toolbar!!.findViewById<TextView>(R.id.title)
        title.text = mContext.getString(R.string.filter)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)

        optionDialog.recyclerview.apply {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(mContext, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
            adapter = AddProductFilterListAdapter(mContext, (mContext as Links).listActualFilterList)
        }
        dialog.show()*/

    /*    val dialog = Dialog(mContext)
        val optionDialog = AddProductOptionsDialogBinding.inflate(LayoutInflater.from(mContext))
        dialog.setContentView(optionDialog.root)
        optionDialog.title.text = mContext.getString(R.string.filter)
        optionDialog.addOption.setHint(mContext.getString(R.string.filter))
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        optionDialog.addOption.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
                if (p0.toString().length > 2) {
                    ApiCallback.filterName(mContext, p0.toString(), object : Callback<FilterDataModel> {
                        override fun onFailure(call: Call<FilterDataModel>?, t: Throwable?) {
                            t?.printStackTrace()
                        }
                        override fun onResponse(call: Call<FilterDataModel>?, response: Response<FilterDataModel>?) {
                            if (response?.body() != null && response.body()?.result!!.size != 0) {
                                val adapter = FilterDialogAdapter(mContext, response.body()?.result!!, dialog)
                                optionDialog.optionRecyclerview
                                optionDialog.optionRecyclerview.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(mContext, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
                                optionDialog.optionRecyclerview.adapter = adapter
                            }
                        }
                    })
                }
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }
        })
        dialog.show()*/
    }

    fun onClickDownload() {
        var intent = Intent(mContext, AddDownloads::class.java)
        intent.putExtra("Downloads", (mContext as Links).listActualDownloadsList)
        (mContext as BaseActivity).startActivityForResult(intent, 101)
    }

    fun onClickRelatedProduct() {
        var intent = Intent(mContext, AddRelatedProduct::class.java)
        intent.putExtra("RelatedProduct", (mContext as Links).listActualRelatedList)
        (mContext as BaseActivity).startActivityForResult(intent, 101)
        /*val dialog = Dialog(mContext)
        val optionDialog = AddProductOptionsDialogBinding.inflate(LayoutInflater.from(mContext))
        dialog.setContentView(optionDialog.root)
        optionDialog.title.text = mContext.getString(R.string.related_products)
        optionDialog.addOption.hint = mContext.getString(R.string.related_products)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        optionDialog.addOption.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
                if (p0.toString().length > 2) {
                    ApiCallback.relatedProductFilter(mContext, p0.toString(), object : Callback<RelatedProductModel> {
                        override fun onFailure(call: Call<RelatedProductModel>?, t: Throwable?) {

                        }

                        override fun onResponse(call: Call<RelatedProductModel>?, response: Response<RelatedProductModel>?) {
                            if (response?.body() != null && response.body()?.result!!.size != 0) {
                                val adapter = RelatedProductDialogAdapter(mContext, response.body()?.result!!, dialog)
                                optionDialog.optionRecyclerview
                                optionDialog.optionRecyclerview.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(mContext,
                                        RecyclerView.VERTICAL, false)
                                optionDialog.optionRecyclerview.adapter = adapter
                            }
                        }
                    })
                }
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }
        })
        dialog.show()*/
    }

    var listManufacture = ArrayList<Manufacture>()
    fun saveManufList(list : ArrayList<Manufacture>) {
        this.listManufacture = list
    }

}
