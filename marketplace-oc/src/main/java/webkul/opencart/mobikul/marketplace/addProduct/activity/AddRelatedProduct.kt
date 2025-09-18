package webkul.opencart.mobikul.marketplace.addProduct.activity

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.marketplace.addProduct.adapter.AddRelatedProdListAdapter
import webkul.opencart.mobikul.marketplace.addProduct.adapter.RelatedProductDialogAdapter
import webkul.opencart.mobikul.marketplace.addProduct.handler.AddRelatedProductHandler
import webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.RelatedProduct
import webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.RelatedProductModel
import webkul.opencart.mobikul.marketplace.databinding.ActivityRelatedProductBinding
import webkul.opencart.mobikul.marketplace.databinding.AddProductOptionsDialogBinding
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback

class AddRelatedProduct : BaseActivity() {

    private var mBinding : ActivityRelatedProductBinding?= null
    var listPrevRelatedProdId = HashSet<String>()
    var listPrevFilter = ArrayList<RelatedProduct>()
    var listLocalFilter = ArrayList<RelatedProduct>()
    private var mOptionMenu: Menu? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_related_product)
        setToolbar()
        listPrevFilter = intent.getParcelableArrayListExtra("RelatedProduct")?: java.util.ArrayList()
        listLocalFilter = intent.getParcelableArrayListExtra("RelatedProduct")?: java.util.ArrayList()
        for (item in listPrevFilter)
            listPrevRelatedProdId.add(item.productId!!)
        mBinding!!.recyclerview.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@AddRelatedProduct,
                androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
        val adapter = AddRelatedProdListAdapter(this@AddRelatedProduct, listLocalFilter)
        mBinding!!.recyclerview.adapter = adapter
        mBinding!!.handler = AddRelatedProductHandler(this)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        var intent = Intent().apply {
            putExtra("RelatedProduct", listPrevFilter)
        }
        setResult(101, intent)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.add_prouduct_menu, menu)
        mOptionMenu = menu
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val id = item?.itemId
        when (id) {
            android.R.id.home -> {
                onBackPressed()
            }
            R.id.add -> {
                if (mOptionMenu?.findItem(R.id.add)?.title == getString(R.string.add)) {
                    showFilterDialog()
                } else {
                    mOptionMenu?.findItem(R.id.add)?.setIcon(ContextCompat.getDrawable(this, R.drawable.ic_add))
                    mOptionMenu?.findItem(R.id.add)?.title = getString(R.string.add)
                }
            }
        }
        return true
    }

    /* *************************************************************
    * ****************** HELPER METHOD ************************
    * ************************************************************/

    private fun setToolbar() {
        val toolbar = mBinding!!.toolbar!!.findViewById<Toolbar>(R.id.toolbar)
        val title = mBinding!!.toolbar!!.findViewById<TextView>(R.id.title)
        title.setText(R.string.related_products)
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setDisplayShowHomeEnabled(true)
        }
    }

    fun getRelatedSet(): HashSet<String>? {
        return listPrevRelatedProdId
    }

    fun updateData(data : RelatedProduct) {
        listLocalFilter.add(data)
        (mBinding!!.recyclerview.adapter as AddRelatedProdListAdapter).updateData(listLocalFilter)
    }

    fun deleteData(data : RelatedProduct) {
        listPrevRelatedProdId.remove(data.productId)
        listLocalFilter.remove(data)
        (mBinding!!.recyclerview.adapter as AddRelatedProdListAdapter).updateData(listLocalFilter)
    }

    private fun showFilterDialog() {
        val dialog = Dialog(this)
        val optionDialog = AddProductOptionsDialogBinding.inflate(LayoutInflater.from(this))
        dialog.setContentView(optionDialog.root)
        optionDialog.title.text = getString(webkul.opencart.mobikul.R.string.related_products)
        optionDialog.addOption.hint = getString(webkul.opencart.mobikul.R.string.related_products)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        optionDialog.addOption.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
                if (p0.toString().length > 2) {
                    ApiCallback.relatedProductFilter(this@AddRelatedProduct, p0.toString(), object : Callback<RelatedProductModel> {
                        override fun onFailure(call: Call<RelatedProductModel>?, t: Throwable?) {

                        }

                        override fun onResponse(call: Call<RelatedProductModel>?, response: Response<RelatedProductModel>?) {
                            if (response?.body() != null && response.body()?.result!!.size != 0) {
                                optionDialog.dataNotFound.visibility = View.GONE
                                optionDialog.optionRecyclerview.visibility = View.VISIBLE
                                val adapter = RelatedProductDialogAdapter(
                                    this@AddRelatedProduct,
                                    response.body()?.result!!,
                                    dialog
                                )
                                optionDialog.optionRecyclerview.layoutManager =
                                    androidx.recyclerview.widget.LinearLayoutManager(
                                        this@AddRelatedProduct,
                                        RecyclerView.VERTICAL, false
                                    )
                                optionDialog.optionRecyclerview.adapter = adapter
                            } else {
                                optionDialog.optionRecyclerview.visibility = View.GONE
                                optionDialog.dataNotFound.visibility = View.VISIBLE
                            }
                        }
                    })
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
        dialog.show()
    }

}