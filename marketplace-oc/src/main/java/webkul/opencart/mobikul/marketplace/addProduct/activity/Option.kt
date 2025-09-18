package webkul.opencart.mobikul.marketplace.addProduct.activity

import android.annotation.SuppressLint
import android.app.Dialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import android.widget.*
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import kotlinx.android.synthetic.main.fragment_review.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.marketplace.addProduct.adapter.OptionDialogAdapter
import webkul.opencart.mobikul.marketplace.addProduct.adapter.OptionTitleAdapter
import webkul.opencart.mobikul.marketplace.addProduct.callback.GetDateTime
import webkul.opencart.mobikul.marketplace.addProduct.handler.OptionHandler
import webkul.opencart.mobikul.marketplace.addProduct.helper.AddProductConstant
import webkul.opencart.mobikul.marketplace.addProduct.helper.GetCalender
import webkul.opencart.mobikul.marketplace.addProduct.helper.Utils
import webkul.opencart.mobikul.marketplace.addProduct.model.optionfiltermodel.OptionFilterModel
import webkul.opencart.mobikul.marketplace.addProduct.model.optionfiltermodel.OptionValue
import webkul.opencart.mobikul.marketplace.addProduct.model.optionmodel.ProductOption
import webkul.opencart.mobikul.marketplace.databinding.*
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.HashSet

class Option : BaseActivity() {

    private lateinit var optionBinding: ActivityOptionBinding
    private var mOptionMenu: Menu? = null
    var mTitleList: ArrayList<Title>? = null
    private var PRODUCT_ID: String? = null
    var count = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        optionBinding = DataBindingUtil.setContentView(this, R.layout.activity_option)
        optionBinding.handler = OptionHandler(this)
        //CHECKBOX_SET = HashSet()
        CHECKBOX_SETS = HashSet()
        TIME_SET = HashSet()
        TEXT_SET = HashSet()
        mTitleList = ArrayList()
        setToolbar()
        makeApiCall()
    }

    private fun makeApiCall() {
        if (Utils.getProductId(this) != "") {
            PRODUCT_ID = Utils.getProductId(this)
        }
        val callback = object : Callback<webkul.opencart.mobikul.marketplace.addProduct.model.optionmodel.Option> {
            override fun onFailure(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.optionmodel.Option>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()

            }

            override fun onResponse(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.optionmodel.Option>?, response: Response<webkul.opencart.mobikul.marketplace.addProduct.model.optionmodel.Option>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response?.body()?.error != 1 && response?.body()?.tab?.options?.productOptions?.size != 0) {
                    response?.body()?.tab?.options?.let { setProductOptionLayout(it.productOptions as MutableList<ProductOption>,
                            it.optionValues as MutableList<webkul.opencart.mobikul.marketplace.addProduct.model.optionmodel.OptionValue>) }
                    addOptionList()
                }
            }
        }
        SweetAlertBox.instance.showProgressDialog(this)
        ApiCallback.addProductOption(this, FUNCTION, PRODUCT_ID,
                RetrofitCustomCallback<webkul.opencart.mobikul.marketplace.addProduct.model.optionmodel.Option>(callback, this))
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        return true
    }

    private fun setToolbar() {
        val toolbar = optionBinding.toolbar!!.findViewById<Toolbar>(R.id.toolbar)
        val title = optionBinding.toolbar!!.findViewById<TextView>(R.id.title)
        title.setText(R.string.option)
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setDisplayShowHomeEnabled(true)
        }
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.add_prouduct_menu, menu)
        mOptionMenu = menu
        return true
    }

    override fun onBackPressed() {
        if (!(mOptionMenu?.findItem(R.id.add)?.title == getString(R.string.add))) {
            optionBinding.optionContainer.visibility = View.GONE
            optionBinding.optionContainer.removeAllViews()
            optionBinding.recyclerview.visibility = View.VISIBLE
            mOptionMenu?.findItem(R.id.add)?.setIcon(ContextCompat.getDrawable(this, R.drawable.ic_add))
            mOptionMenu?.findItem(R.id.add)?.title = getString(R.string.add)
        } else {
            super.onBackPressed()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val id = item?.itemId
        when (id) {

            android.R.id.home -> {
                onBackPressed()
            }

            R.id.add -> {
                if (mOptionMenu?.findItem(R.id.add)?.title == getString(R.string.add)) {
                    ADDED = false
                    optionBinding.optionContainer.visibility = View.VISIBLE
                    //optionBinding.recyclerview.visibility = View.GONE
                    showOptionDialog()
                } else {
                    mOptionMenu?.findItem(R.id.add)?.setIcon(ContextCompat.getDrawable(this, R.drawable.ic_add))
                    mOptionMenu?.findItem(R.id.add)?.title = getString(R.string.add)
                    if (ADDED) {
                        optionBinding.optionContainer.visibility = View.GONE
                        optionBinding.optionContainer.removeAllViews()
                        optionBinding.recyclerview.visibility = View.VISIBLE
                        addOptionList()
                    }
                }
            }
        }
        return true
    }

    @SuppressLint("WrongConstant")
    private fun addOptionList() {
        optionBinding.recyclerview.apply {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@Option, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
            adapter = OptionTitleAdapter(this@Option, mTitleList!!)
        }
    }

    fun removeItem(model: Title, position: Int) {
        removeFromSet(model.type, model.id)
        mTitleList?.removeAt(position)
    }

    private fun removeFromSet(type: String, id: String) {
        when (type) {
            AddProductConstant.CHECKBOX, AddProductConstant.RADIO, AddProductConstant.SELECT -> {
                for (obj in CHECKBOX_SETS?.toArray()!!) {
                    val binding = obj as ItemAddProductOptionCheckboxLayoutBinding
                    var childBinding = DataBindingUtil.findBinding<AddProductOptionCheckboxLayoutBinding>(binding.llParentOption.getChildAt(0))!!
                    if (childBinding.optionId.getTag() == id) {
                        CHECKBOX_SETS?.remove(binding)
                        break
                    }
                }
            }
            AddProductConstant.TIME, AddProductConstant.DATE_TIME, AddProductConstant.DATE -> {
                for (obj in TIME_SET?.toArray()!!) {
                    val binding = obj as AddProductDatetimeOptionBinding
                    if (binding.optionId.getTag() == id) {
                        TIME_SET?.remove(binding)
                        break
                    }
                }
            }

            AddProductConstant.TEXTAREA, AddProductConstant.TEXT, AddProductConstant.FILE -> {
                for (obj in TEXT_SET?.toArray()!!) {
                    val binding = obj as AddProductTextOptionBinding
                    if (binding.optionId.getTag() == id) {
                        TEXT_SET?.remove(binding)
                        break
                    }
                }
            }
        }
    }

    private fun showOptionDialog() {
        val dialog = Dialog(this)
        val optionDialog = AddProductOptionsDialogBinding.inflate(LayoutInflater.from(this))
        dialog.setContentView(optionDialog.root)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        optionDialog.addOption.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
                if (p0.toString().length > 2) {
                    getFilterOption(
                        p0.toString(),
                        optionDialog.optionRecyclerview,
                        dialog,
                        optionDialog
                    )
                } else {
                    optionDialog.optionRecyclerview.visibility = View.GONE
                    optionDialog.dataNotFound.visibility = View.VISIBLE
                }
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

        })
        getFilterOption("", optionDialog.optionRecyclerview, dialog, optionDialog)
        dialog.show()
    }

    private fun getFilterOption(
        text: String,
        optionRecyclerview: androidx.recyclerview.widget.RecyclerView,
        dialog: Dialog,
        binding: AddProductOptionsDialogBinding
    ) {
        ApiCallback.getFilterOption(this, text, object : Callback<OptionFilterModel> {
            override fun onFailure(call: Call<OptionFilterModel>?, t: Throwable?) {
                t?.printStackTrace()
            }

            @SuppressLint("WrongConstant")
            override fun onResponse(
                call: Call<OptionFilterModel>?,
                response: Response<OptionFilterModel>?
            ) {
                if (response?.body() != null && response.body()?.list?.size != 0) {
                    binding.optionRecyclerview.visibility = View.VISIBLE
                    binding.dataNotFound.visibility = View.GONE
                    val adapter = OptionDialogAdapter(this@Option, response.body()?.list!!, dialog)
                    optionRecyclerview.layoutManager =
                        androidx.recyclerview.widget.LinearLayoutManager(
                            this@Option,
                            androidx.recyclerview.widget.LinearLayoutManager.VERTICAL,
                            false
                        )
                    optionRecyclerview.adapter = adapter
                    adapter.notifyDataSetChanged()
                } else {
                    binding.optionRecyclerview.visibility = View.GONE
                    binding.dataNotFound.visibility = View.VISIBLE
                }
            }
        })
    }

    fun showOption(model: Title, position: Int) {
        mOptionMenu?.findItem(R.id.add)?.title = getString(R.string.option)
        optionBinding.recyclerview.visibility = View.GONE
        optionBinding.optionContainer.visibility = View.VISIBLE
        mOptionMenu?.findItem(R.id.add)?.setIcon(ContextCompat.getDrawable(this, R.drawable.add_product_check))
        when (model.type) {
            AddProductConstant.CHECKBOX, AddProductConstant.RADIO, AddProductConstant.SELECT -> {
                for (obj in CHECKBOX_SETS?.toArray()!!) {
                    val binding = obj as ItemAddProductOptionCheckboxLayoutBinding
                    println(" ***************** "+binding.root.getTag(R.string.option))
                    if (binding.root.getTag(R.string.option).equals(model.prodOptionId)) {
                        optionBinding.optionContainer.addView(binding.root)
                        break
                    }
                }
            }
            AddProductConstant.TIME, AddProductConstant.DATE_TIME, AddProductConstant.DATE -> {
                for (obj in TIME_SET?.toArray()!!) {
                    val binding = obj as AddProductDatetimeOptionBinding
                    if (binding.root.getTag(R.string.option).equals(model.prodOptionId)) {
                        optionBinding.optionContainer.addView(binding.root)
                        break
                    }
                }
            }

            AddProductConstant.TEXTAREA, AddProductConstant.TEXT, AddProductConstant.FILE -> {
                for (obj in TEXT_SET?.toArray()!!) {
                    val binding = obj as AddProductTextOptionBinding
                    println(" ***************** "+binding.root.getTag(R.string.option))
                    if (binding.root.getTag(R.string.option).equals(model.prodOptionId)) {
                        optionBinding.optionContainer.addView(binding.root)
                        break
                    }
                }
            }
        }
    }

    fun getOption(type: String, optionId: String?, optionValue: List<OptionValue>?, name: String) {
        optionBinding.recyclerview.visibility = View.GONE
        ADDED = true
        var tag = "new"+(count++)
        mTitleList?.add(Title(name, optionId!!, type, tag))
        mOptionMenu?.findItem(R.id.add)?.setIcon(ContextCompat.getDrawable(this, R.drawable.add_product_check))
        mOptionMenu?.findItem(R.id.add)?.title = getString(R.string.option)
        when (type) {
            AddProductConstant.CHECKBOX -> {
                addCheckBoxOptionLayout(optionId, optionValue, name, type, tag)
            }
            AddProductConstant.RADIO -> {
                addCheckBoxOptionLayout(optionId, optionValue, name, type, tag)
            }
            AddProductConstant.SELECT -> {
                addCheckBoxOptionLayout(optionId, optionValue, name, type, tag)
            }
            AddProductConstant.DATE -> {
                addDateLayoutOption(optionId, TYPE.DATE, name, type, tag)
            }
            AddProductConstant.DATE_TIME -> {
                addDateLayoutOption(optionId, TYPE.DATE_TIME, name, type, tag)
            }
            AddProductConstant.TIME -> {
                addDateLayoutOption(optionId, TYPE.TIME, name, type, tag)
            }
            AddProductConstant.TEXT -> {
                addTextLayout(optionId, name, type, tag)
            }
            AddProductConstant.TEXTAREA -> {
                addTextLayout(optionId, name, type, tag)
            }
            AddProductConstant.FILE -> {
                addFileLayout(optionId, name, type, tag)
            }
        }
    }

    private fun addFileLayout(optionId: String?, name: String, type: String, tag: String) {
        val textBinding = AddProductTextOptionBinding.inflate(LayoutInflater.from(this))
        textBinding.optionId.setTag(optionId)
        textBinding.mainLinear.setTag(R.string.tag_option_name, name)
        textBinding.root.setTag(type)

        textBinding.root.setTag(R.string.option, tag)
        textBinding.text.visibility = View.GONE
        TEXT_SET?.add(textBinding)
        addRequiredSpinner(textBinding.requiredSpinner)
        optionBinding.optionContainer.addView(textBinding.root, 0)

    }

    private fun addTextLayout(optionId: String?, name: String, type: String, tag: String) {
        val textBinding = AddProductTextOptionBinding.inflate(LayoutInflater.from(this))
        textBinding.optionId.setTag(optionId)
        textBinding.mainLinear.setTag(R.string.tag_option_name, name)
        textBinding.root.setTag(type)
        textBinding.root.setTag(R.string.option, tag)
        TEXT_SET?.add(textBinding)
        addRequiredSpinner(textBinding.requiredSpinner)
        optionBinding.optionContainer.addView(textBinding.root, 0)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun addDateLayoutOption(optionId: String?, type: TYPE, name: String, type1: String, tag: String) {
        val dateTimeBinding = AddProductDatetimeOptionBinding.inflate(LayoutInflater.from(this))
        dateTimeBinding.optionId.setTag(optionId)
        dateTimeBinding.mainLinear.setTag(R.string.tag_option_name, name)
        dateTimeBinding.root.setTag(type1)

        dateTimeBinding.root.setTag(R.string.option, tag)
        TIME_SET?.add(dateTimeBinding)
        dateTimeBinding.date.setCompoundDrawablesWithIntrinsicBounds(null, null,
                ContextCompat.getDrawable(this, R.drawable.calender), null)
        dateTimeBinding.time.setCompoundDrawablesWithIntrinsicBounds(null, null,
                ContextCompat.getDrawable(this, R.drawable.calender), null)
        addRequiredSpinner(dateTimeBinding.requiredSpinner)
        dateTimeBinding.date.setOnClickListener({
            var entertedDate = dateTimeBinding.date.text
            val calender = Calendar.getInstance()
            if (!entertedDate.isEmpty() && entertedDate.contains("-")) {
                val data = entertedDate.split("-")
                calender.set(Calendar.YEAR, data[0].toInt())
                calender.set(Calendar.MONTH, data[1].toInt()-1)
                calender.set(Calendar.DAY_OF_MONTH, data[2].toInt())
            }
            GetCalender.getDate(this, calender, object : GetDateTime {
                override fun getCalenderData(date: String) {
                    dateTimeBinding.date.setText(date)
                }
            })
        })
        dateTimeBinding.time.setOnClickListener({
            var enterteTime = dateTimeBinding.time.text
            val calender = Calendar.getInstance()
            if (!enterteTime.isEmpty() && enterteTime.contains(":")) {
                val data = enterteTime.split(":")
                calender.set(Calendar.HOUR_OF_DAY, data[0].toInt())
                calender.set(Calendar.MINUTE, data[1].toInt())
            }
            GetCalender.getTime(this, calender, object : GetDateTime {
                override fun getCalenderData(date: String) {
                    dateTimeBinding.time.setText(date)
                }
            })
        })
        if (type == TYPE.DATE_TIME) {

        } else if (type == TYPE.DATE) {
            dateTimeBinding.time.visibility = View.GONE
        } else {
            dateTimeBinding.date.visibility = View.GONE
        }
        optionBinding.optionContainer.addView(dateTimeBinding.root, 0)
    }

    private fun addCheckBoxOptionLayout(optionId: String?, optionValue: List<OptionValue>?, name: String, type: String, tag: String) {
        val main = ItemAddProductOptionCheckboxLayoutBinding.inflate(LayoutInflater.from(this))
        main.root.setTag(type)
        main.root.setTag(R.string.option, tag)

        println(" >>>>>>>>>>>>>>>   "+tag)

        main.btnMore.setOnClickListener({
            addCheckBoxOptionLayout(main, optionId, optionValue, name, type, tag)
        })


        addRequiredSpinner(main.requiredSpinner)
        addCheckBoxOptionLayout(main, optionId, optionValue, name, type, tag)
        optionBinding.optionContainer.addView(main.root, 0)
        CHECKBOX_SETS?.add(main)
    }

    private fun addCheckBoxOptionLayout(itemAddProductOptionCheckboxLayoutBinding:ItemAddProductOptionCheckboxLayoutBinding,
                                        optionId: String?, optionValue: List<OptionValue>?, name: String, type: String, tag: String) {

        val checkboxBinding = AddProductOptionCheckboxLayoutBinding.inflate(LayoutInflater.from(this))
        checkboxBinding.optionId.setTag(optionId)
        checkboxBinding.mainLinear.setTag(name)
        checkboxBinding.root.setTag(type)
        checkboxBinding.root.setTag(R.string.option, tag)

        var lastChildTag: String ?= "0"
        if (itemAddProductOptionCheckboxLayoutBinding.llParentOption.childCount > 0) {
            val view = itemAddProductOptionCheckboxLayoutBinding.llParentOption.getChildAt(itemAddProductOptionCheckboxLayoutBinding.llParentOption.childCount-1)
            lastChildTag = view.getTag(R.string.view_id).toString()
        }

        val viewTag = lastChildTag.toString().toInt()+1
        checkboxBinding.root.setTag(R.string.view_id, viewTag.toString())
        checkboxBinding.ivDelete.setTag(R.string.view_id, viewTag.toString())

        checkboxBinding.ivHideShow.setOnClickListener {
            if (checkboxBinding.mainLinear.visibility == View.VISIBLE) {
                checkboxBinding.ivHideShow.setImageResource(R.drawable.ic_keyboard_arrow_down)
                checkboxBinding.mainLinear.visibility = View.GONE
            } else {
                checkboxBinding.ivHideShow.setImageResource(R.drawable.ic_keyboard_arrow_up)
                checkboxBinding.mainLinear.visibility = View.VISIBLE
            }
        }

        checkboxBinding.ivDelete.setOnClickListener {
            val tag = it.getTag(R.string.view_id).toString()
            println(" >>>>>>>>>>  "+tag+" -----  "+itemAddProductOptionCheckboxLayoutBinding.llParentOption.findViewWithTag<View>(tag))
            for (childcount in 0..(itemAddProductOptionCheckboxLayoutBinding.llParentOption.childCount-1)) {
                var childView = itemAddProductOptionCheckboxLayoutBinding.llParentOption.getChildAt(childcount)
                val binding = DataBindingUtil.findBinding<AddProductOptionCheckboxLayoutBinding>(childView)!!
                println(" >>>>>>>>>>>>  "+binding.root.getTag(webkul.opencart.mobikul.R.string.view_id))
                if (binding.root.getTag(webkul.opencart.mobikul.R.string.view_id).equals(tag)) {
                    itemAddProductOptionCheckboxLayoutBinding.llParentOption.removeViewAt(childcount)
                    break
                }
            }
        }
        addOptionValueSpinner(checkboxBinding.optionSpinner, optionValue)
        addSubstockSpinner(checkboxBinding.substockSpinner)
        addPriceSpinner(checkboxBinding.priceSpinner)
        addPointsSpinner(checkboxBinding.pointSpinner)
        addWeightSpinner(checkboxBinding.weightSpinner )
        itemAddProductOptionCheckboxLayoutBinding.llParentOption.addView(checkboxBinding.root)

    }

    private fun addWeightSpinner(spinner: Spinner, weight_prefix: String = "+") {
        val list = ArrayList<String>()
        list.add(getString(R.string.add))
        list.add(getString(R.string.subtract))
        val adapter = ArrayAdapter(this, android.R.layout.simple_expandable_list_item_1, list)
        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                if (p2 == 0) {
                    spinner.setTag("+")
                } else {
                    spinner.setTag("-")
                }
            }
        }
        if (weight_prefix.equals("+"))
            spinner.setSelection(0)
        if (weight_prefix.equals("-"))
            spinner.setSelection(1)
    }

    private fun addPointsSpinner(spinner: Spinner, required: String = "+") {
        val list = ArrayList<String>()
        list.add(getString(R.string.add))
        list.add(getString(R.string.subtract))
        val adapter = ArrayAdapter(this, android.R.layout.simple_expandable_list_item_1, list)
        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                if (p2 == 0) {
                    spinner.setTag("+")
                } else {
                    spinner.setTag("-")
                }
            }
        }
        if (required.equals("+"))
            spinner.setSelection(0)
        if (required.equals("-"))
            spinner.setSelection(1)
    }

    private fun addPriceSpinner(spinner: Spinner, required: String = "+") {
        val list = ArrayList<String>()
        list.add(getString(R.string.add))
        list.add(getString(R.string.subtract))
        val adapter = ArrayAdapter(this, android.R.layout.simple_expandable_list_item_1, list)
        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                if (p2 == 0) {
                    spinner.setTag("+")
                } else {
                    spinner.setTag("-")
                }
            }
        }
        if (required.equals("+"))
            spinner.setSelection(0)
        if (required.equals("-"))
            spinner.setSelection(1)
    }

    private fun addSubstockSpinner(spinner: Spinner, required: String = "1") {
        val list = ArrayList<String>()
        list.add(getString(R.string.yes))
        list.add(getString(R.string.no))
        val adapter = ArrayAdapter(this, android.R.layout.simple_expandable_list_item_1, list)
        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                if (p2 == 0) {
                    spinner.setTag("1")
                } else {
                    spinner.setTag("0")
                }
            }
        }
        if (required.equals("0"))
            spinner.setSelection(1)
        if (required.equals("1"))
            spinner.setSelection(0)
    }

    private fun addOptionValueSpinner(spinner: Spinner, optionValue: List<OptionValue>?, optionPrevSelectedVal: String = "") {
        val list = ArrayList<String>()
        var selectedpos = 0
        var count = 0
        optionValue?.map {
            list.add(it.name!!)
            if (optionPrevSelectedVal.equals(it.optionValueId))
                selectedpos = count
            count++
        }
        val adapter = ArrayAdapter(this, android.R.layout.simple_expandable_list_item_1, list)
        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                spinner.setTag(optionValue?.get(p2)?.optionValueId)
            }
        }
        spinner.setSelection(selectedpos)
    }

    private fun addRequiredSpinner(spinner: Spinner, isRequired : String = "1") {
        val list = ArrayList<String>()
        list.add(getString(R.string.yes))
        list.add(getString(R.string.no))
        val adapter = ArrayAdapter(this, android.R.layout.simple_expandable_list_item_1, list)
        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                if (p2 == 0) {
                    spinner.setTag("1")
                } else {
                    spinner.setTag("0")
                }
            }
        }
        if (isRequired.equals("0"))
            spinner.setSelection(1)
        if (isRequired.equals("1"))
            spinner.setSelection(0)
    }

    companion object {
        val FUNCTION: String = "options"
        var ADDED: Boolean = false
        var CHECKBOX_SETS: HashSet<ItemAddProductOptionCheckboxLayoutBinding>? = null
        //        var CHECKBOX_SET: HashSet<AddProductOptionCheckboxLayoutBinding>? = null
        var TEXT_SET: HashSet<AddProductTextOptionBinding>? = null
        var TIME_SET: HashSet<AddProductDatetimeOptionBinding>? = null
    }

    /*fun getCheckboxSet(): HashSet<AddProductOptionCheckboxLayoutBinding>? {
        return CHECKBOX_SET
    }
*/
    fun getCheckboxSets(): HashSet<ItemAddProductOptionCheckboxLayoutBinding>? {
        return CHECKBOX_SETS
    }

    fun getTextSet(): HashSet<AddProductTextOptionBinding>? {
        return TEXT_SET
    }

    fun getTimeSet(): HashSet<AddProductDatetimeOptionBinding>? {
        return TIME_SET
    }

    enum class TYPE {
        TIME,
        DATE_TIME,
        DATE
    }

    data class Title(val title: String, val id: String, val type: String, val prodOptionId: String )

    private fun setProductOptionLayout(productOptions: MutableList<ProductOption>, optionList: MutableList<webkul.opencart.mobikul.marketplace.addProduct.model.optionmodel.OptionValue>) {
        productOptions.map {
            when (it.type) {
                AddProductConstant.CHECKBOX -> {
                    for (item in optionList) {
                        if (item.optionId.equals(it.optionId)) {
                            var viewTag = ""
                            if (it.productOptionId.isNullOrBlank()) {
                                viewTag = "new"+(count++)
                            } else {
                                viewTag = it.productOptionId.toString()
                            }
                            mTitleList?.add(Title(it.name!!, it.optionId!!, it.type!!, viewTag))
                            var list = ArrayList<OptionValue>()
                            for (listdata in item.optionValues!! ){
                                list.add(OptionValue().apply {
                                    this.optionValueId = listdata.optionValueId
                                    this.name = listdata.name
                                    this.image = listdata.image
                                })
                            }
                            addOptionSet(it, list, viewTag)
                            optionList.remove(item)
                            break
                        }
                    }
                }
                AddProductConstant.RADIO -> {
                    for (item in optionList) {
                        if (item.optionId.equals(it.optionId)) {
                            var viewTag = ""
                            if (it.productOptionId.isNullOrBlank()) {
                                viewTag = "new"+(count++)
                            } else {
                                viewTag = it.productOptionId.toString()
                            }
                            mTitleList?.add(Title(it.name!!, it.optionId!!, it.type!!, viewTag))
                            var list = ArrayList<OptionValue>()
                            for (listdata in item.optionValues!! ){
                                list.add(OptionValue().apply {
                                    this.optionValueId = listdata.optionValueId
                                    this.name = listdata.name
                                    this.image = listdata.image
                                })
                            }
                            addOptionSet(it, list, viewTag)
                            optionList.remove(item)
                            break
                        }
                    }
                }
                AddProductConstant.SELECT -> {
                    for (item in optionList) {
                        if (item.optionId.equals(it.optionId)) {
                            var viewTag = ""
                            if (it.productOptionId.isNullOrBlank()) {
                                viewTag = "new"+(count++)
                            } else {
                                viewTag = it.productOptionId.toString()
                            }
                            mTitleList?.add(Title(it.name!!, it.optionId!!, it.type!!, viewTag))
                            var list = ArrayList<OptionValue>()
                            for (listdata in item.optionValues!! ){
                                list.add(OptionValue().apply {
                                    this.optionValueId = listdata.optionValueId
                                    this.name = listdata.name
                                    this.image = listdata.image
                                })
                            }
                            addOptionSet(it, list, viewTag)
                            optionList.remove(item)
                            break
                        }
                    }
                }
                AddProductConstant.DATE -> {
                    var viewTag = ""
                    if (it.productOptionId.isNullOrBlank()) {
                        viewTag = "new"+(count++)
                    } else {
                        viewTag = it.productOptionId.toString()
                    }
                    mTitleList?.add(Title(it.name!!, it.optionId!!, it.type!!, viewTag))
                    setTimeOption(it, it.type!!, TYPE.DATE, AddProductConstant.DATE, viewTag)
                }
                AddProductConstant.DATE_TIME -> {
                    var viewTag = ""
                    if (it.productOptionId.isNullOrBlank()) {
                        viewTag = "new"+(count++)
                    } else {
                        viewTag = it.productOptionId.toString()
                    }
                    println(" Date Time ==== " + it.name!!)
                    mTitleList?.add(Title(it.name!!, it.optionId!!, it.type!!, viewTag))
                    setTimeOption(it, it.type!!, TYPE.DATE_TIME, AddProductConstant.DATE_TIME, viewTag)
                }
                AddProductConstant.TIME -> {
                    var viewTag = ""
                    if (it.productOptionId.isNullOrBlank()) {
                        viewTag = "new"+(count++)
                    } else {
                        viewTag = it.productOptionId.toString()
                    }
                    mTitleList?.add(Title(it.name!!, it.optionId!!, it.type!!, viewTag))
                    setTimeOption(it, it.type!!, TYPE.TIME, AddProductConstant.TIME, viewTag)
                }
                AddProductConstant.TEXT -> {
                    var viewTag = ""
                    if (it.productOptionId.isNullOrBlank()) {
                        viewTag = "new"+(count++)
                    } else {
                        viewTag = it.productOptionId.toString()
                    }
                    mTitleList?.add(Title(it.name!!, it.optionId!!, it.type!!, viewTag))
                    setTextSetData(it, viewTag)
                }
                AddProductConstant.TEXTAREA -> {
                    var viewTag = ""
                    if (it.productOptionId.isNullOrBlank()) {
                        viewTag = "new"+(count++)
                    } else {
                        viewTag = it.productOptionId.toString()
                    }
                    mTitleList?.add(Title(it.name!!, it.optionId!!, it.type!!, viewTag))
                    setTextSetData(it, viewTag)
                }
                AddProductConstant.FILE -> {
                    var viewTag = ""
                    if (it.productOptionId.isNullOrBlank()) {
                        viewTag = "new"+(count++)
                    } else {
                        viewTag = it.productOptionId.toString()
                    }
                    mTitleList?.add(Title(it.name!!, it.optionId!!, it.type!!, viewTag))
                    setTextSetData(it, viewTag)
                }
                else -> {

                }
            }
        }
    }

    private fun setTimeOption(it: ProductOption, type1: String, type:TYPE, tag: String, viewTag: String) {
        val dateTimeBinding = AddProductDatetimeOptionBinding.inflate(LayoutInflater.from(this))
        dateTimeBinding.optionId.setTag(it.optionId)
        dateTimeBinding.root.setTag(it.type)
        dateTimeBinding.root.setTag(R.string.option, viewTag)
        dateTimeBinding.mainLinear.setTag(R.string.tag_option_name, it.name)
        var date: String = ""
        it.optionValue = if (it.optionValue?.contains("\n")?:false) it.optionValue?.replace("\n", "") else it.optionValue
        if (tag == AddProductConstant.TIME) {
            dateTimeBinding.time.setText(it.optionValue)
        } else if (tag == AddProductConstant.DATE_TIME) {
            if (it.optionValue != "" && it.optionValue?.length!! > 2) {
                dateTimeBinding.date.setText(it.optionValue?.indexOf(" ")?.let { it1 -> it.optionValue?.substring(0, it1) })
                dateTimeBinding.time.setText(it.optionValue?.length?.let { it1 -> it.optionValue?.indexOf(" ")?.let { it2 -> it.optionValue?.substring(it2, it1) } })
            }
        } else {
            dateTimeBinding.date.setText(it.optionValue)
        }

        dateTimeBinding.date.setCompoundDrawablesWithIntrinsicBounds(null, null,
                ContextCompat.getDrawable(this, R.drawable.calender), null)
        dateTimeBinding.time.setCompoundDrawablesWithIntrinsicBounds(null, null,
                ContextCompat.getDrawable(this, R.drawable.calender), null)
        addRequiredSpinner(dateTimeBinding.requiredSpinner, it.required?.toString()?:"1")
        dateTimeBinding.date.setOnClickListener({
            var entertedDate = dateTimeBinding.date.text
            val calender = Calendar.getInstance()
            if (!entertedDate.isEmpty() && entertedDate.contains("-")) {
                val data = entertedDate.split("-")
                calender.set(Calendar.YEAR, data[0].toInt())
                calender.set(Calendar.MONTH, data[1].toInt()-1)
                calender.set(Calendar.DAY_OF_MONTH, data[2].toInt())
            }
            GetCalender.getDate(this,calender, object : GetDateTime {
                override fun getCalenderData(date: String) {
                    dateTimeBinding.date.setText(date)
                }
            })
        })
        dateTimeBinding.time.setOnClickListener({
            var enterteTime = dateTimeBinding.date.text
            val calender = Calendar.getInstance()
            if (!enterteTime.isEmpty() && enterteTime.contains(":")) {
                val data = enterteTime.split(":")
                calender.set(Calendar.HOUR_OF_DAY, data[0].toInt())
                calender.set(Calendar.MINUTE, data[1].toInt())
            }
            GetCalender.getTime(this, calender, object : GetDateTime {
                override fun getCalenderData(date: String) {
                    dateTimeBinding.time.setText(date)
                }
            })
        })
        if (type.equals(TYPE.DATE_TIME)) {

        } else if (type.equals(TYPE.DATE)) {
            dateTimeBinding.time.visibility = View.GONE
        } else {
            dateTimeBinding.date.visibility = View.GONE
        }
        dateTimeBinding.root.setTag(tag)
        dateTimeBinding.requiredSpinner.setTag(it.required)
        TIME_SET?.add(dateTimeBinding)
    }

    private fun setTextSetData(it: ProductOption, viewTag: String) {
        val textBinding = AddProductTextOptionBinding.inflate(LayoutInflater.from(this))
        if (it.type == AddProductConstant.FILE)
            textBinding.text.visibility = View.GONE
        textBinding.optionId.setTag(it.optionId)
        textBinding.root.setTag(it.type)
        textBinding.root.setTag(R.string.option, viewTag)
        textBinding.requiredSpinner.setTag(it.required)
        addRequiredSpinner(textBinding.requiredSpinner, it.required?.toString()?:"0")
        textBinding.text.setText(it.optionValue)
        textBinding.mainLinear.setTag(R.string.tag_option_name, it.name)
        TEXT_SET?.add(textBinding)
    }

    private fun addOptionSet(it: ProductOption, list: ArrayList<OptionValue>, viewTag: String) {
        val mainBidning = ItemAddProductOptionCheckboxLayoutBinding.inflate(LayoutInflater.from(this))
        mainBidning.root.setTag(it.type)
        mainBidning.root.setTag(R.string.option, viewTag)

        mainBidning.requiredSpinner.setTag(it.required)
        addRequiredSpinner(mainBidning.requiredSpinner, it.required?.toString()?:"0")
        val size = it.productOptionValue?.size?:0
        for (count in 0..(size-1)) {

            val checkboxBinding = AddProductOptionCheckboxLayoutBinding.inflate(LayoutInflater.from(this))
            checkboxBinding.optionId.setTag(it.optionId)
            checkboxBinding.mainLinear.setTag(it.name)
            checkboxBinding.root.setTag(it.type)
            checkboxBinding.root.setTag(R.string.option, viewTag)
//            checkboxBinding.requiredSpinner.setTag(it.required)
            checkboxBinding.weightSpinner.setTag(it.productOptionValue?.get(count)?.weightPrefix)
            checkboxBinding.pointSpinner.setTag(it.productOptionValue?.get(count)?.pointsPrefix)
            checkboxBinding.priceSpinner.setTag(it.productOptionValue?.get(count)?.pricePrefix)
            checkboxBinding.optionSpinner.setTag(it.productOptionValue?.get(count)?.optionValueId)
            checkboxBinding.substockSpinner.setTag(it.productOptionValue?.get(count)?.subtract)
            checkboxBinding.weight.setText(it.productOptionValue?.get(count)?.weight)
            checkboxBinding.qty.setText(it.productOptionValue?.get(count)?.quantity)
            checkboxBinding.price.setText(it.productOptionValue?.get(count)?.price)
            checkboxBinding.points.setText(it.productOptionValue?.get(count)?.points)

//            addRequiredSpinner(checkboxBinding.requiredSpinner, it.required?.toString()?:"0")
            addOptionValueSpinner(checkboxBinding.optionSpinner, list, it.productOptionValue?.get(count)?.optionValueId?.toString()?:"")
            addSubstockSpinner(checkboxBinding.substockSpinner, it.productOptionValue?.get(count)?.subtract?.toString()?:"0")
            addPriceSpinner(checkboxBinding.priceSpinner, it.productOptionValue?.get(count)?.pricePrefix?.toString()?:"+")
            addPointsSpinner(checkboxBinding.pointSpinner, it.productOptionValue?.get(count)?.pricePrefix?.toString()?:"+")
            addWeightSpinner(checkboxBinding.weightSpinner, it.productOptionValue?.get(count)?.weightPrefix?.toString()?:"+")

            mainBidning.llParentOption.addView(checkboxBinding.root)

            checkboxBinding.ivHideShow.setOnClickListener {
                if (checkboxBinding.mainLinear.visibility == View.VISIBLE) {
                    checkboxBinding.ivHideShow.setImageResource(R.drawable.ic_keyboard_arrow_down)
                    checkboxBinding.mainLinear.visibility = View.GONE
                } else {
                    checkboxBinding.ivHideShow.setImageResource(R.drawable.ic_keyboard_arrow_up)
                    checkboxBinding.mainLinear.visibility = View.VISIBLE
                }
            }

            checkboxBinding.root.setTag(R.string.view_id, count.toString())
            checkboxBinding.ivDelete.setTag(R.string.view_id, count)

            checkboxBinding.ivDelete.setOnClickListener {
                val tag = it.getTag(R.string.view_id).toString()
                println(" >>>>>>>>>>  "+tag+" -----  "+mainBidning.llParentOption.findViewWithTag<View>(tag))
                for (childcount in 0..(mainBidning.llParentOption.childCount-1)) {
                    var childView = mainBidning.llParentOption.getChildAt(childcount)
                    val binding = DataBindingUtil.findBinding<AddProductOptionCheckboxLayoutBinding>(childView)!!
                    println(" >>>>>>>>>>>>  "+binding.root.getTag(webkul.opencart.mobikul.R.string.view_id))
                    if (binding.root.getTag(webkul.opencart.mobikul.R.string.view_id).equals(tag)) {
                        mainBidning.llParentOption.removeViewAt(childcount)
                        break
                    }
                }
            }
        }

        CHECKBOX_SETS?.add(mainBidning)
    }


}
