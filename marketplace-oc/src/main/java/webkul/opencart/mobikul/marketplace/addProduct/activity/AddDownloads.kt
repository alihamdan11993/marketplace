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
import webkul.opencart.mobikul.marketplace.addProduct.adapter.AddDownloadsListAdapter
import webkul.opencart.mobikul.marketplace.addProduct.adapter.DownloadProductDialogAdapter
import webkul.opencart.mobikul.marketplace.addProduct.handler.AddDownloadsHandler
import webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel.DownloadableProductModel
import webkul.opencart.mobikul.marketplace.databinding.ActivityDownloadsBinding
import webkul.opencart.mobikul.marketplace.databinding.AddProductOptionsDialogBinding
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import webkul.opencart.mobikul.model.confirmmodel.Download

class AddDownloads : BaseActivity() {

    private var mBinding : ActivityDownloadsBinding?= null
    var listPrevRelatedProdId = HashSet<String>()
    var listPrevFilter = ArrayList<Download>()
    var listLocalFilter = ArrayList<Download>()
    private var mOptionMenu: Menu? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_downloads)
        setToolbar()
        listPrevFilter = intent.getParcelableArrayListExtra("Downloads")?: java.util.ArrayList()
        listLocalFilter = intent.getParcelableArrayListExtra("Downloads")?: java.util.ArrayList()
        for (item in listPrevFilter)
            listPrevRelatedProdId.add(item.downloadId!!)
        mBinding!!.recyclerview.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@AddDownloads,
                androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
        val adapter = AddDownloadsListAdapter(this@AddDownloads, listLocalFilter)
        mBinding!!.recyclerview.adapter = adapter
        mBinding!!.handler = AddDownloadsHandler(this)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        var intent = Intent().apply {
            putExtra("Downloads", listPrevFilter)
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
        title.setText(R.string.downloads)
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setDisplayShowHomeEnabled(true)
        }
    }

    fun getDownloadSet(): HashSet<String>? {
        return listPrevRelatedProdId
    }

    fun updateData(data : Download) {
        listLocalFilter.add(data)
        (mBinding!!.recyclerview.adapter as AddDownloadsListAdapter).updateData(listLocalFilter)
    }

    fun deleteData(data : Download) {
        listPrevRelatedProdId.remove(data.downloadId)
        listLocalFilter.remove(data)
        (mBinding!!.recyclerview.adapter as AddDownloadsListAdapter).updateData(listLocalFilter)
    }

    private fun showFilterDialog() {
        val dialog = Dialog(this)
        val optionDialog = AddProductOptionsDialogBinding.inflate(LayoutInflater.from(this))
        dialog.setContentView(optionDialog.root)
        optionDialog.title.text = getString(webkul.opencart.mobikul.R.string.downloads)
        optionDialog.addOption.hint = getString(webkul.opencart.mobikul.R.string.downloads)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        optionDialog.addOption.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
                //if (p0.toString().length > 2) {
                    ApiCallback.downloadFilter(this@AddDownloads, p0.toString(), object : Callback<DownloadableProductModel> {
                        override fun onFailure(call: Call<DownloadableProductModel>?, t: Throwable?) {

                        }

                        override fun onResponse(call: Call<DownloadableProductModel>?, response: Response<DownloadableProductModel>?) {
                            if (response?.body() != null && response.body()?.result!!.size != 0) {
                                val adapter = DownloadProductDialogAdapter(
                                    this@AddDownloads,
                                    response.body()?.result!!,
                                    dialog
                                )
                                optionDialog.optionRecyclerview
                                optionDialog.optionRecyclerview.layoutManager =
                                    androidx.recyclerview.widget.LinearLayoutManager(
                                        this@AddDownloads,
                                        RecyclerView.VERTICAL, false
                                    )
                                optionDialog.optionRecyclerview.adapter = adapter
                            } else {
                                optionDialog.optionRecyclerview.visibility = View.GONE
                                optionDialog.dataNotFound.visibility = View.VISIBLE
                            }

                        }
                    })
                //}
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }
        })
        dialog.show()
    }

}