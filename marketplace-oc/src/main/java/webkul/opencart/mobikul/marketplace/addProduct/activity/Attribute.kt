package webkul.opencart.mobikul.marketplace.addProduct.activity

import androidx.databinding.DataBindingUtil
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.appcompat.widget.Toolbar
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import android.widget.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.marketplace.addProduct.handler.AttributeHandler
import webkul.opencart.mobikul.marketplace.addProduct.helper.Utils
import webkul.opencart.mobikul.marketplace.addProduct.model.attributefiltermodel.AttributeFilter
import webkul.opencart.mobikul.marketplace.addProduct.model.attributemodel.Language
import webkul.opencart.mobikul.marketplace.addProduct.model.attributemodel.ProductAttribute
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.marketplace.addProduct.model.attributefiltermodel.Attributeresponse
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.marketplace.databinding.ActivityAttributeBinding
import webkul.opencart.mobikul.marketplace.databinding.AddProductAttributeLayoutBinding
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import java.util.ArrayList

class Attribute : BaseActivity() {
    private lateinit var attributeBinding: ActivityAttributeBinding
    private var attributeMenu: Menu? = null
    private var languages: List<Language>? = null
    private var PRODUCT_ID: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        attributeBinding = DataBindingUtil.setContentView(this, R.layout.activity_attribute)
        ATTRIBUTE_SET = HashSet()
        setToolbar()
        makeApiCall()
        attributeBinding.handler = AttributeHandler(this, ATTRIBUTE_SET)
    }

    private fun makeApiCall() {
        if (Utils.getProductId(this) != "") {
            PRODUCT_ID = Utils.getProductId(this)
        }
        val callback = object : Callback<webkul.opencart.mobikul.marketplace.addProduct.model.attributemodel.Attribute> {
            override fun onFailure(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.attributemodel.Attribute>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<webkul.opencart.mobikul.marketplace.addProduct.model.attributemodel.Attribute>?,
                                    response: Response<webkul.opencart.mobikul.marketplace.addProduct.model.attributemodel.Attribute>?) {
                if (response?.body()?.error != 1) {
                    languages = response?.body()?.tab?.attribute?.languages?.languages
                    attributeBinding.handler!!.setLanguageList(languages!!)
                }
                if (response?.body()?.tab?.attribute?.productAttributes?.size != 0) {
                    addEditAttributeLayout(response?.body()?.tab?.attribute?.productAttributes)
                }
                SweetAlertBox.dissmissSweetAlertBox()
            }
        }
        SweetAlertBox.instance.showProgressDialog(this)
        ApiCallback.addProductAttribute(this, FUNCTION, PRODUCT_ID, RetrofitCustomCallback(callback, this))
    }

    private fun addEditAttributeLayout(productAttributes: List<ProductAttribute>?) {
        attributeBinding.attributeContainer.visibility = View.VISIBLE
        attributeBinding.recyclerview.visibility = View.GONE
        productAttributes?.map { p ->
            val layoutBinding = AddProductAttributeLayoutBinding.inflate(LayoutInflater.from(this))
            ATTRIBUTE_SET?.add(layoutBinding)
            layoutBinding.attributeName.setText(p.attributeName)
            layoutBinding.attributeName.setTag(p.attributeId)
            setAttributeTextListener(layoutBinding)
            layoutBinding.remove.setOnClickListener {
                attributeBinding.attributeContainer.removeView(layoutBinding.root)
                ATTRIBUTE_SET?.remove(layoutBinding)
            }
            var count = 0
            p.attributeDescription?.map {
                addAttributeText(LanguageLayoutData(it.name!!, it.languageId!!, it.text!!), layoutBinding.attributeText, count++)
            }
            attributeBinding.attributeContainer.addView(layoutBinding.root)
        }
    }

    private fun setToolbar() {
        val toolbar = attributeBinding.toolbar!!.findViewById<Toolbar>(R.id.toolbar)
        val title = attributeBinding.toolbar!!.findViewById<TextView>(R.id.title)
        title.setText(R.string.attribute)
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setDisplayShowHomeEnabled(true)
        }
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.add_prouduct_menu, menu)
        attributeMenu = menu
        return true
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val id: Int = item!!.itemId
        when (id) {
            android.R.id.home -> {
                onBackPressed()
            }
            R.id.add -> {
                attributeBinding.attributeContainer.visibility = View.VISIBLE
                attributeBinding.recyclerview.visibility = View.GONE
                setAttributeLayout()
            }
        }
        return true
    }

    private fun setAttributeLayout() {
        val layoutBinding = AddProductAttributeLayoutBinding.inflate(LayoutInflater.from(this))
        ATTRIBUTE_SET?.add(layoutBinding)
        setAttributeTextListener(layoutBinding)
        layoutBinding.remove.setOnClickListener {
            attributeBinding.attributeContainer.removeView(layoutBinding.root)
            ATTRIBUTE_SET?.remove(layoutBinding)
        }
        var count = 0
        languages?.map {
            addAttributeText(LanguageLayoutData(it.name!!, it.languageId!!, ""), layoutBinding.attributeText, count++)
        }
        attributeBinding.attributeContainer.addView(layoutBinding.root)
    }

    private fun setAttributeTextListener(layoutBinding: AddProductAttributeLayoutBinding) {
        layoutBinding.attributeName.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
                layoutBinding.attributeName.setTag(null)
                //if (p0.toString().length > 2) {
                    makeAttributeFilterCall(p0.toString(), layoutBinding.attributeName)
                //}
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

        })
    }

    private fun makeAttributeFilterCall(text: String, attributeName: AutoCompleteTextView) {
        var adapter: ArrayAdapter<String>? = null
        ApiCallback.attributeFilter(this, text, object : Callback<Attributeresponse> {
            override fun onFailure(call: Call<Attributeresponse>?, t: Throwable?) {
                t?.printStackTrace()
            }

            override fun onResponse(call: Call<Attributeresponse>?, response: Response<Attributeresponse>?) {
                if (response?.body() != null && response?.body()?.result?.size != 0) {
                    val list = ArrayList<String>()
                    for (i in 0 until response?.body()?.result?.size!!) {
                        list.add(response?.body()!!.result?.get(i)?.name!!)
                    }
                    adapter = ArrayAdapter<String>(this@Attribute,
                            android.R.layout.simple_dropdown_item_1line,
                            list)
                    attributeName.setAdapter(adapter)
                    adapter?.notifyDataSetChanged()
                    attributeName.setOnItemClickListener { adapterView, view, i, l ->
                        attributeName.setTag(response.body()!!.result?.get(i)?.attributeId)
                    }
                }
            }
        })
    }

    private fun addAttributeText(it: LanguageLayoutData, attributeText: LinearLayout, count: Int) {
        val editText = EditText(this)
        val textView = TextView(this)
//        editText.setTag(count)
        textView.setText(it.name)
        editText.setText(it.content!!)
        textView.setTextColor(ContextCompat.getColor(this, R.color.black))
        textView.setPadding(8, 8, 8, 8)
        textView.setTextSize(12f)
        editText.background = ContextCompat.getDrawable(this, R.drawable.border)
        editText.setPadding(10, 15, 10, 15)
        val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        editText.layoutParams = params!!
        editText.setHint(getString(R.string.text))
        editText.setTag(it.id)
        params.setMargins(4, 4, 4, 4)
        attributeText.addView(textView)
        attributeText.addView(editText)
    }

    data class LanguageLayoutData(var name: String, var id: String, var content: String)
    companion object {
        val FUNCTION: String = "attribute"
        var ATTRIBUTE_SET: HashSet<AddProductAttributeLayoutBinding>? = null
    }
}
