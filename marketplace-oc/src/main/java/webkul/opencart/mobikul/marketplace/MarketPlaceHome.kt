package webkul.opencart.mobikul.marketplace

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.databinding.DataBindingUtil
import android.graphics.drawable.LayerDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import com.google.android.material.snackbar.Snackbar
import androidx.core.app.ActivityCompat
import androidx.appcompat.widget.Toolbar
import android.view.View
import android.widget.TextView

import java.util.ArrayList

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.Utils
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.marketplace.adapter.SellDataAdapter
import webkul.opencart.mobikul.marketplace.adapter.SellDataLatestProductAdapter
import webkul.opencart.mobikul.marketplace.adapterModel.SellDataAdapterModel
import webkul.opencart.mobikul.marketplace.adapterModel.SellDataLatestProductAdapterModel
import webkul.opencart.mobikul.marketplace.databinding.ActivityMarketPlaceHomeBinding
import webkul.opencart.mobikul.model.getselldatamodel.GetSellData
import webkul.opencart.mobikul.model.getselldatamodel.Latest
import webkul.opencart.mobikul.model.getselldatamodel.Partner
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox

class MarketPlaceHome : BaseActivity() {
    private var mBinding: ActivityMarketPlaceHomeBinding? = null

    override fun onResume() {
        if (itemCart != null) {
            val customerDataShared = getSharedPreferences(Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Context.MODE_PRIVATE)
            val icon = itemCart!!.icon as LayerDrawable
            Utils.setBadgeCount(this, icon, customerDataShared.getString("cartItems", "0")?.toString()?:"")
        }
        super.onResume()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            1 -> {
                if (grantResults.size > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    if (ActivityCompat.checkSelfPermission(this,
                                    Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                        // TODO: Consider calling
                        return
                    }
                } else {
                    if (!ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.ACCESS_COARSE_LOCATION)) {
                        val snackbar = Snackbar.make(currentFocus!!,
                                resources.getString(webkul.opencart.mobikul.R.string.allow_permission_setting), Snackbar.LENGTH_LONG)
                        snackbar.setAction(resources.getString(webkul.opencart.mobikul.R.string.settings), object : View.OnClickListener {
                            override fun onClick(v: View) {
                                if (this == null) {
                                    return
                                }
                                val intent = Intent()
                                intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                                val uri = Uri.fromParts("package", packageName, null)
                                intent.data = uri
                                startActivity(intent)
                            }
                        })
                        snackbar.show()
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        checkPermission()
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_market_place_home)
        setToolbar()
        mBinding!!.viewAllSeller.setOnClickListener { view ->
            val intent = Intent(this@MarketPlaceHome, SellerList::class.java)
            startActivity(intent)
        }
        mBinding!!.viewAllProduct.setOnClickListener { view ->
            val intent = Intent(this@MarketPlaceHome, LatestProductList::class.java)
            startActivity(intent)
        }
        makeApiCall()
    }

    fun makeApiCall() {
        val marketPlaceHomeLayout = mBinding!!.marketPlaceHomeLayout
        marketPlaceHomeLayout.visibility = View.GONE
        val sellDataCallback = object : Callback<GetSellData> {
            override fun onResponse(call: Call<GetSellData>, response: Response<GetSellData>) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response.body()!!.data!!.textLongTimeSeller != null && response.body()!!.data!!.textLongTimeSeller!!.length > 1) {
                    mBinding!!.label2Heading.text = response.body()!!.data!!.textLongTimeSeller!!.toUpperCase()
                }
                marketPlaceHomeLayout.visibility = View.VISIBLE
                mBinding!!.marketPlaceProgress.visibility = View.GONE
                setPartnerData(response.body()!!.data!!.partners!!)
                mBinding!!.label3Heading.text = response.body()!!.data!!.textLatestProduct!!.toUpperCase()
                setLatestProduct(response.body()!!.data!!.latest!!)
            }

            override fun onFailure(call: Call<GetSellData>, t: Throwable) {
                t.printStackTrace()
                SweetAlertBox.dissmissSweetAlertBox()
            }
        }
        SweetAlertBox.instance.showProgressDialog(this)
        RetrofitCallback.getSellDataCall(this@MarketPlaceHome, RetrofitCustomCallback(sellDataCallback, this@MarketPlaceHome))
    }

    private fun checkPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 1)
        }
    }

    private fun setToolbar() {
        val title = mBinding!!.toolbar?.findViewById<TextView>(R.id.title)
        title?.setText(R.string.title_seller_page)
        toolbarLoginActivity = mBinding!!.toolbar?.findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbarLoginActivity)
        val actionBar = supportActionBar!!
        actionBar.setDisplayHomeAsUpEnabled(true)
    }

    private fun setLatestProduct(latest: List<Latest>) {
        if (latest.size != 0) {
            val latestProductRecyclerView = mBinding!!.latestProduct
            val adapter: SellDataLatestProductAdapter
            latestProductRecyclerView.isNestedScrollingEnabled = false
            val latestProductAdapterModels = ArrayList<SellDataLatestProductAdapterModel>()
            val check = if (latest.size > 30) 20 else latest.size
            for (i in 0 until check) {
                latestProductAdapterModels.add(SellDataLatestProductAdapterModel(
                        latest[i].productId,
                        latest[i].sellerName,
                        latest[i].country,
                        latest[i].avatar,
                        latest[i].sellerHref,
                        latest[i].thumb,
                        latest[i].name,
                        latest[i].description,
                        latest[i].price,
                        latest[i].special,
                        latest[i].tax,
                        latest[i].hasOption!!,
                        latest[i].stock,
                        if (latest[i].rating != null)
                            java.lang.Double.parseDouble(latest[i].rating!!.toString())
                        else
                            0.0,
                        latest[i].href,
                        latest[i].customerId,
                        latest[i].formattedPrice))
            }
            adapter = SellDataLatestProductAdapter(this@MarketPlaceHome, latestProductAdapterModels)
            latestProductRecyclerView.adapter = adapter
            latestProductRecyclerView.layoutManager = androidx.recyclerview.widget.GridLayoutManager(this@MarketPlaceHome, 2)
            mBinding!!.latestProduct.isNestedScrollingEnabled = false
        } else {
            mBinding!!.viewAllProduct.visibility = View.GONE
        }
    }

    private fun setPartnerData(partners: List<Partner>) {
        val recyclerView = androidx.recyclerview.widget.RecyclerView(this@MarketPlaceHome)
        val sellDataAdapterModels = ArrayList<SellDataAdapterModel>()
        if (partners.size != 0) {
            mBinding!!.errorTv.visibility = View.GONE
            for (i in partners.indices) {
                sellDataAdapterModels.add(SellDataAdapterModel(this@MarketPlaceHome,
                        partners[i].thumb,
                        partners[i].country,
                        partners[i].name!!.toUpperCase(),
                        partners[i].totalProducts!!,
                        partners[i].customerId))
            }
        } else {
            mBinding!!.errorTv.visibility = View.VISIBLE
            mBinding!!.errorTv.text = getString(R.string.no_partner)
            mBinding!!.label2Heading.visibility = View.GONE
            mBinding!!.label1Heading.visibility = View.GONE
            mBinding!!.viewAllSeller.visibility = View.GONE
        }
        val sellDataAdapter = SellDataAdapter(this@MarketPlaceHome, sellDataAdapterModels)
        recyclerView.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@MarketPlaceHome, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
        recyclerView.adapter = sellDataAdapter
        recyclerView.isNestedScrollingEnabled = false
        mBinding!!.landingSellersContainer.addView(recyclerView)
    }

}
