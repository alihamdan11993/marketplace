package webkul.opencart.mobikul.marketplace.addProduct.activity

import androidx.databinding.DataBindingUtil
import android.os.Bundle
import androidx.appcompat.widget.Toolbar
import android.view.Menu
import android.widget.TextView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.marketplace.addProduct.adapter.GeneralAdapter
import webkul.opencart.mobikul.marketplace.addProduct.fragment.GeneralFragment
import webkul.opencart.mobikul.marketplace.addProduct.handler.GeneralHandler
import webkul.opencart.mobikul.marketplace.addProduct.helper.Utils
import webkul.opencart.mobikul.marketplace.addProduct.model.generalmodel.General
import webkul.opencart.mobikul.marketplace.addProduct.model.generalmodel.Language
import webkul.opencart.mobikul.marketplace.addProduct.model.generalmodel.Languages
import webkul.opencart.mobikul.marketplace.addProduct.model.generalmodel.ProductDescription
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.marketplace.databinding.ActivityGeneralBinding
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback

class General : BaseActivity() {

    private lateinit var mGeneralBinding: ActivityGeneralBinding
    private var PRODUCT_ID: String? = null
    var pager: androidx.viewpager.widget.ViewPager? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mGeneralBinding = DataBindingUtil.setContentView(this, R.layout.activity_general)
        fragmentList = ArrayList()
        setToolbar()
        makeApiCall()
        mGeneralBinding.handler = GeneralHandler(this, fragmentList, mGeneralBinding)
    }


    private fun makeApiCall() {
        if (Utils.getProductId(this) != "") {
            PRODUCT_ID = Utils.getProductId(this)
        }
        val callback = object : Callback<webkul.opencart.mobikul.marketplace.addProduct.model.generalmodel.General> {
            override fun onFailure(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.generalmodel.General>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.generalmodel.General>?,
                                    response: Response<webkul.opencart.mobikul.marketplace.addProduct.model.generalmodel.General>?) {
                if (response!!.body()!!.error == 0) {
                    SweetAlertBox.dissmissSweetAlertBox()
                    setUpViewPager(response?.body()?.tab?.general?.languages, response?.body()?.tab?.general?.productDescription)
                    if (response?.body()?.tab?.general?.productDescription?.size!! > 0) {
                        response?.body()?.tab?.general?.productDescription?.get(0)?.code
                    }
                } else {
                    SweetAlertBox.instance.showErrorPopUp(this@General, resources.getString(R.string.Error), response.body()!!.message)
                }
            }
        }
        SweetAlertBox.instance.showProgressDialog(this)
        ApiCallback.addProductGeneral(this, FUNCTION, PRODUCT_ID, RetrofitCustomCallback<General>(callback, this))
    }

    private fun setUpViewPager(languages: Languages?, productDescription: List<ProductDescription>?) {
        println(" break point ===== 1")
        pager = mGeneralBinding.pager
        val tab = mGeneralBinding.tablayout
        val frag = getFragmentList(languages?.languages, productDescription)
        pager?.offscreenPageLimit = frag.size
        pager?.adapter = GeneralAdapter(supportFragmentManager,
                frag,
                getTitleList(languages?.languages))
        tab.setupWithViewPager(pager)
    }

    private fun getTitleList(languages: List<Language>?): ArrayList<String> {
        val title = java.util.ArrayList<String>()
        for (i in languages!!.indices) {
            title.add(languages[i].name!!)
        }
        return title
    }

    private fun getFragmentList(languages: List<Language>?, productDescription: List<ProductDescription>?): ArrayList<androidx.fragment.app.Fragment> {
        val list = ArrayList<androidx.fragment.app.Fragment>()
        for (i in languages!!.indices) {
            val fragment = GeneralFragment()
            fragment.setPosition(i)
            fragment.setId(languages[i].laguageId!!)
            productDescription?.map {
                if (it.languageId == languages[i].laguageId?.toInt()) {
                    fragment.setProductDescription(it)
                    println(" break point ===== 3 ")
                }
            }
            list.add(fragment)
            fragmentList?.add(fragment)
        }
        return list
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        return true
    }

    private fun setToolbar() {
        val toolbar = mGeneralBinding.toolbar!!.findViewById<Toolbar>(R.id.toolbar)
        val title = mGeneralBinding.toolbar!!.findViewById<TextView>(R.id.title)
        title.setText(R.string.general)
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setDisplayShowHomeEnabled(true)
        }
    }

    companion object {
        val FUNCTION: String = "general"
        var fragmentList: ArrayList<GeneralFragment>? = null
    }

    override fun onDestroy() {
        fragmentList = null
        super.onDestroy()
    }
}
