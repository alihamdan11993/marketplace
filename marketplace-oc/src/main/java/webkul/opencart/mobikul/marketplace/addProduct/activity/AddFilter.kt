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
import kotlinx.android.synthetic.main.activity_images.view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.marketplace.addProduct.adapter.AddProductFilterListAdapter
import webkul.opencart.mobikul.marketplace.addProduct.adapter.FilterDialogAdapter
import webkul.opencart.mobikul.marketplace.addProduct.handler.AddFilterHandler
import webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.FilterData
import webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.FilterDataModel
import webkul.opencart.mobikul.marketplace.databinding.ActivityFilterBinding
import webkul.opencart.mobikul.marketplace.databinding.AddProductOptionsDialogBinding
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback

class AddFilter : BaseActivity() {

    private var activityFilterBinding : ActivityFilterBinding?= null
    var listPrevFilterId = HashSet<String>()
    var listPrevFilter = ArrayList<FilterData>()
    var listLocalFilter = ArrayList<FilterData>()
    private var mOptionMenu: Menu? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityFilterBinding = DataBindingUtil.setContentView(this, R.layout.activity_filter)
        setToolbar()
        listPrevFilter = intent.getParcelableArrayListExtra("Filter")?: java.util.ArrayList()
        listLocalFilter = intent.getParcelableArrayListExtra("Filter")?: java.util.ArrayList()
        for (item in listPrevFilter)
            listPrevFilterId.add(item.filterId!!)
        activityFilterBinding!!.recyclerview.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@AddFilter,
                androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
        val adapter = AddProductFilterListAdapter(this@AddFilter, listLocalFilter)
        activityFilterBinding!!.recyclerview.adapter = adapter
        activityFilterBinding!!.handler = AddFilterHandler(this, listPrevFilter)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        var intent = Intent().apply {
            putExtra("Filter", listPrevFilter)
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
        val toolbar = activityFilterBinding!!.toolbar!!.findViewById<Toolbar>(R.id.toolbar)
        val title = activityFilterBinding!!.toolbar!!.findViewById<TextView>(R.id.title)
        title.setText(R.string.filter)
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setDisplayShowHomeEnabled(true)
        }
    }

    fun getFilterSet(): HashSet<String>? {
        return listPrevFilterId
    }

    fun updateData(data : FilterData) {
        listLocalFilter.add(data)
        (activityFilterBinding!!.recyclerview.adapter as AddProductFilterListAdapter).updateData(listLocalFilter)
    }

    fun deleteData(data : FilterData) {
        listPrevFilterId.remove(data.filterId)
        listLocalFilter.remove(data)
        (activityFilterBinding!!.recyclerview.adapter as AddProductFilterListAdapter).updateData(listLocalFilter)
    }

    private fun showFilterDialog() {
        val dialog = Dialog(this)
        val optionDialog = AddProductOptionsDialogBinding.inflate(LayoutInflater.from(this))
        dialog.setContentView(optionDialog.root)
        optionDialog.title.text = getString(R.string.filter)
        optionDialog.addOption.setHint(getString(R.string.filter))
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        optionDialog.addOption.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
                if (p0.toString().length > 2) {
                    ApiCallback.filterName(this@AddFilter, p0.toString(), object : Callback<FilterDataModel> {
                        override fun onFailure(call: Call<FilterDataModel>?, t: Throwable?) {
                            t?.printStackTrace()
                        }
                        override fun onResponse(call: Call<FilterDataModel>?, response: Response<FilterDataModel>?) {
                            if (response?.body() != null && response.body()?.result!!.size != 0) {
                                optionDialog.optionRecyclerview.visibility = View.VISIBLE
                                optionDialog.dataNotFound.visibility = View.GONE
                                val adapter = FilterDialogAdapter(this@AddFilter, response.body()?.result!!, dialog)
                                optionDialog.optionRecyclerview
                                optionDialog.optionRecyclerview.layoutManager =
                                    androidx.recyclerview.widget.LinearLayoutManager(
                                        this@AddFilter,
                                        androidx.recyclerview.widget.LinearLayoutManager.VERTICAL,
                                        false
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