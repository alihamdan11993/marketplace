package webkul.opencart.mobikul.marketplace.addProduct.activity

import android.annotation.SuppressLint
import androidx.databinding.DataBindingUtil
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.appcompat.widget.Toolbar
import android.util.Log
import android.view.*
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.marketplace.addProduct.adapter.DiscountAdapter
import webkul.opencart.mobikul.marketplace.addProduct.callback.GetDateTime
import webkul.opencart.mobikul.marketplace.addProduct.handler.DiscountHandler
import webkul.opencart.mobikul.marketplace.addProduct.helper.GetCalender
import webkul.opencart.mobikul.marketplace.addProduct.helper.Utils
import webkul.opencart.mobikul.marketplace.addProduct.model.discountmodel.ProductDiscount
import webkul.opencart.mobikul.marketplace.addProduct.model.discountrequestmodel.DiscountReqModel
import webkul.opencart.mobikul.marketplace.addProduct.model.specialmodel.ProductSpecial
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.marketplace.databinding.ActivityDiscountBinding
import webkul.opencart.mobikul.marketplace.databinding.AddProductDiscountLayoutBinding
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import java.util.*
import kotlin.collections.ArrayList

class Discount : BaseActivity() {
    private lateinit var mDiscountBinding: ActivityDiscountBinding
    private lateinit var mAdapter: DiscountAdapter
    private var mDiscountMenu: Menu? = null
    private var valueCallback: GetSpinnerValue? = null
    private var PRODUCT_ID: String? = null
    private var mRequestModel: DiscountReqModel? = null
    var model : DiscountReqModel ?= null
    var isAddCase = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mDiscountBinding = DataBindingUtil.setContentView(this, R.layout.activity_discount)
        customerGroups = ArrayList()
        checkForSpecial()
    }

    private fun checkForSpecial() {
        if (Utils.getProductId(this) != "") {
            PRODUCT_ID = Utils.getProductId(this)
        }
        if (intent.hasExtra("Special")) {
            makeSpecialApiCall()
            setToolbar(getString(R.string.special))
            IS_SPECIAL = true
        } else {
            IS_SPECIAL = false
            makeApiCall()
            setToolbar(getString(R.string.discount))
        }
        modelList = ArrayList()
        mDiscountBinding.handler = DiscountHandler(this, modelList)
    }

    private fun makeSpecialApiCall() {
        val callback = object : Callback<webkul.opencart.mobikul.marketplace.addProduct.model.specialmodel.Special> {
            override fun onFailure(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.specialmodel.Special>?, t: Throwable?) {

            }

            override fun onResponse(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.specialmodel.Special>?,
                                    response: Response<webkul.opencart.mobikul.marketplace.addProduct.model.specialmodel.Special>?) {
                if (response?.body()?.error != 1) {
                    response?.body()?.tab?.special?.customerGroups?.map {
                        customerGroups?.add(
                                webkul.opencart.mobikul.marketplace.addProduct.model.CustomerGroup(
                                        it.customerGroupId, it.approval, it.sortOrder,
                                        it.languageId, it.name, it.description))
                    }

                    if (response?.body()?.tab?.special?.productSpecials?.size != 0) {
                        setSpecialData(response?.body()?.tab?.special?.productSpecials)
                    }
                }
            }
        }
        ApiCallback.addProductSpecial(this, SPECIAL_FUNCTION, PRODUCT_ID, RetrofitCustomCallback(callback, this))
    }

    private fun setSpecialData(productSpecials: List<ProductSpecial>?) {
        IS_SPECIAL = true
        val model = ArrayList<DiscountReqModel>()
        productSpecials?.map {
            val m = DiscountReqModel()
            m.customerGroupId = it.customerGroupId!!
            m.customerGroup = getCustomerGroupName(it.customerGroupId)
            m.price = it.price!!
            m.dateStarted = it.dateStart!!
            m.dateEnd = it.dateEnd!!
            m.priority = it.priority!!
            model.add(m)
        }
        modelList?.addAll(model)
        showRecyclerView(true)
    }

    private fun makeApiCall() {
        val callback = object : Callback<webkul.opencart.mobikul.marketplace.addProduct.model.discountmodel.Discount> {
            override fun onFailure(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.discountmodel.Discount>?, t: Throwable?) {

            }

            override fun onResponse(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.discountmodel.Discount>?,
                                    response: Response<webkul.opencart.mobikul.marketplace.addProduct.model.discountmodel.Discount>?) {
                if (response?.body()?.error != 1) {
                    response?.body()?.tab?.discount?.customerGroups?.map {
                        customerGroups?.add(
                                webkul.opencart.mobikul.marketplace.addProduct.model.CustomerGroup(
                                        it.customerGroupId, it.approval, it.sortOrder,
                                        it.languageId, it.name, it.description))
                    }
                }
                if (response?.body()?.tab?.discount?.productDiscounts?.size != 0) {
                    setRecyclerData(response?.body()?.tab?.discount?.productDiscounts)
                }
            }
        }
        ApiCallback.addProductDiscount(this, FUNCTION, PRODUCT_ID, RetrofitCustomCallback(callback, this))
    }

    private fun setRecyclerData(productDiscounts: List<ProductDiscount>?) {
        val model = ArrayList<DiscountReqModel>()
        productDiscounts?.map {
            var m = DiscountReqModel()
            m.customerGroupId = it.customerGroupId!!
            m.customerGroup = getCustomerGroupName(it.customerGroupId)
            m.price = it.price!!
            m.dateStarted = it.dateStart!!
            m.dateEnd = it.dateEnd!!
            m.quantity = it.quantity!!
            m.priority = it.priority!!
            model.add(m)
        }
        modelList?.addAll(model)
        showRecyclerView(true)
    }

    private fun getCustomerGroupName(customerGroupId: String?): String {
        return customerGroups?.filter { f -> f.customerGroupId == customerGroupId }?.single()?.name!!
    }

    private fun addLayout() {
        val singleDiscountLayoutBinding = AddProductDiscountLayoutBinding.inflate(LayoutInflater.from(this))
        if (IS_SPECIAL) {
            singleDiscountLayoutBinding.qtyEdt.visibility = View.GONE
            singleDiscountLayoutBinding.qtyTv.visibility = View.GONE
        }
        model = DiscountReqModel()
        singleDiscountLayoutBinding.data = model
        valueCallback = object : GetSpinnerValue {
            override fun getValue(value: String, id: String) {
                model?.customerGroup = value
                model?.customerGroupId = id
            }
        }
        addDate(singleDiscountLayoutBinding)
        mDiscountBinding.discountContainer.removeAllViews()
        singleDiscountLayoutBinding.remove.setOnClickListener {
            modelList?.remove(model!!)
            showRecyclerView(false)
        }
        setCustomerGroupSpinner(singleDiscountLayoutBinding, valueCallback, null)
        modelList!!.add(model!!)
        mDiscountBinding.discountContainer.addView(singleDiscountLayoutBinding.root)
    }

    fun showLayout(discountModel: DiscountReqModel) {
        mDiscountBinding.recyclerview.visibility = View.GONE
        mDiscountBinding.scrollView.visibility = View.VISIBLE
        mDiscountMenu?.findItem(R.id.add)?.setIcon(ContextCompat.getDrawable(this, R.drawable.add_product_check))
        mDiscountMenu?.findItem(R.id.add)?.title = getString(R.string.discount)
        val singleDiscountLayoutBinding = AddProductDiscountLayoutBinding.inflate(LayoutInflater.from(this))
        if (IS_SPECIAL) {
            singleDiscountLayoutBinding.qtyEdt.visibility = View.GONE
            singleDiscountLayoutBinding.qtyTv.visibility = View.GONE
        }
        val model = discountModel
        singleDiscountLayoutBinding.data = model
        valueCallback = object : GetSpinnerValue {
            override fun getValue(value: String, id: String) {
                model.customerGroup = value
                model.customerGroupId = id
            }
        }
        addDate(singleDiscountLayoutBinding)
        mDiscountBinding.discountContainer.removeAllViews()
        singleDiscountLayoutBinding.remove.setOnClickListener {
            modelList!!.remove(model)
            showRecyclerView(false)
        }
        setCustomerGroupSpinner(singleDiscountLayoutBinding, valueCallback, discountModel.customerGroup)
        if (modelList!!.contains(model)) {
            modelList!!.remove(model)
            modelList!!.add(model)
        }
        mDiscountBinding.discountContainer.addView(singleDiscountLayoutBinding.root)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun addDate(singleDiscountLayoutBinding: AddProductDiscountLayoutBinding) {
        singleDiscountLayoutBinding.startDate.setCompoundDrawablesWithIntrinsicBounds(null, null,
                ContextCompat.getDrawable(this, R.drawable.calender), null)
        singleDiscountLayoutBinding.endDate.setCompoundDrawablesWithIntrinsicBounds(null, null,
                ContextCompat.getDrawable(this, R.drawable.calender), null)
        singleDiscountLayoutBinding.startDate.setOnTouchListener { _, event ->
            val right = 2
            if (event.action == MotionEvent.ACTION_UP) {
                if (event.rawX >= (singleDiscountLayoutBinding.startDate.right - singleDiscountLayoutBinding.startDate.compoundDrawables[right].bounds.width())) {
                    GetCalender.getDate(this, Calendar.getInstance(), object : GetDateTime {
                        override fun getCalenderData(date: String) {
                            Log.d("CalenderDate", "------->" + date)
                            singleDiscountLayoutBinding.startDate.setText(date)
                        }
                    })
                    return@setOnTouchListener true
                }
            }
            return@setOnTouchListener false
        }
        singleDiscountLayoutBinding.endDate.setOnTouchListener { _, event ->
            val right = 2
            if (event.action == MotionEvent.ACTION_UP) {
                if (event.rawX >= (singleDiscountLayoutBinding.endDate.right - singleDiscountLayoutBinding.endDate.compoundDrawables[right].bounds.width())) {
                    GetCalender.getDate(this, Calendar.getInstance(),object : GetDateTime {
                        override fun getCalenderData(date: String) {
                            Log.d("CalenderDate", "------->" + date)
                            singleDiscountLayoutBinding.endDate.setText(date)
                        }
                    })
                    return@setOnTouchListener true
                }
            }
            return@setOnTouchListener false
        }
    }

    private fun setCustomerGroupSpinner(singleDiscountLayoutBinding: AddProductDiscountLayoutBinding,
                                        valueCallback: GetSpinnerValue?, customerGroup: String?) {
        val spinner = singleDiscountLayoutBinding.customerGrpSpinner
        val list = ArrayList<String>()
        var selection = 0
        customerGroups?.map {
            list.add(it.name!!)
        }
        val adapter = ArrayAdapter(this, android.R.layout.simple_expandable_list_item_1, list)
        spinner.adapter = adapter
        if (customerGroup != null) {
            for (i in list.indices) {
                selection++
                if (customerGroup == list.get(i)) {
                    break
                }
            }
            spinner.setSelection(selection - 1)
        }

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(p0: AdapterView<*>?) {
            }

            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                valueCallback?.getValue(list.get(p2), customerGroups?.get(p2)?.customerGroupId!!)
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        return true
    }

    override fun onBackPressed() {
        if (mDiscountMenu?.findItem(R.id.add)?.title == getString(R.string.add)) {
            super.onBackPressed()
        } else {
            if (model != null) {
                modelList?.remove(model!!)
                showRecyclerView(IS_SPECIAL)
                model == null
            } else {

                showRecyclerView(IS_SPECIAL)
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val id = item?.itemId
        when (id) {
            android.R.id.home -> {
                onBackPressed()
            }

            R.id.add -> {
                if (mDiscountMenu?.findItem(R.id.add)?.title == getString(R.string.add)) {
                    editDiscountLayout()
                } else {
                    showRecyclerView(true)
                }
            }
        }
        return true
    }

    private fun showRecyclerView(save: Boolean) {
        mDiscountBinding.recyclerview.visibility = View.VISIBLE
        mDiscountBinding.scrollView.visibility = View.GONE
        mDiscountMenu?.findItem(R.id.add)?.setIcon(ContextCompat.getDrawable(this, R.drawable.add_product_icon))
        mDiscountMenu?.findItem(R.id.add)?.title = getString(R.string.add)
        if (save) {
            mAdapter = DiscountAdapter(this, modelList, true)
            mDiscountBinding.recyclerview.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL,
                    false)
            mDiscountBinding.recyclerview.adapter = mAdapter
        }
    }

    private fun editDiscountLayout() {
        mDiscountBinding.recyclerview.visibility = View.GONE
        mDiscountBinding.scrollView.visibility = View.VISIBLE
        mDiscountMenu?.findItem(R.id.add)?.setIcon(ContextCompat.getDrawable(this, R.drawable.add_product_check))
        mDiscountMenu?.findItem(R.id.add)?.title = getString(R.string.discount)
        addLayout()
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.add_prouduct_menu, menu)
        mDiscountMenu = menu
        return true
    }

    private fun setToolbar(titleText: String) {
        val toolbar = mDiscountBinding.toolbar!!.findViewById<Toolbar>(R.id.toolbar)
        val title: TextView = mDiscountBinding.toolbar!!.findViewById<TextView>(R.id.title)
        title.text = titleText
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setDisplayShowHomeEnabled(true)
        }
    }

    fun removeLayout(model: DiscountReqModel) {
        modelList?.remove(model)
        mAdapter.notifyDataSetChanged()
    }

    companion object {
        val FUNCTION = "discount"
        val SPECIAL_FUNCTION = "special"
        var IS_SPECIAL: Boolean = false
        var customerGroups: ArrayList<webkul.opencart.mobikul.marketplace.addProduct.model.CustomerGroup>? = null
        var modelList: ArrayList<DiscountReqModel>? = null
    }

    interface GetSpinnerValue {
        fun getValue(value: String, id: String)
    }

}
