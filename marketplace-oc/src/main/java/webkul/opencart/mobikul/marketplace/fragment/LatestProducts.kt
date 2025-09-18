package webkul.opencart.mobikul.marketplace.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import java.util.ArrayList

import webkul.opencart.mobikul.marketplace.activity.SellerProductListing
import webkul.opencart.mobikul.model.sellerprofilemodel.SellerProfile
import webkul.opencart.mobikul.marketplace.adapter.SellerProfileLatestProductsAdapter
import webkul.opencart.mobikul.marketplace.adapterModel.SellerProfileLatestProductAdapterModel
import webkul.opencart.mobikul.marketplace.callback.GetSellerProfileData
import webkul.opencart.mobikul.marketplace.databinding.FragmentLatestProductsBinding


class LatestProducts : androidx.fragment.app.Fragment(), GetSellerProfileData {
    private var latestProductsBinding: FragmentLatestProductsBinding? = null
    private var sellerProfile: SellerProfile? = null
    private var recyclerView: androidx.recyclerview.widget.RecyclerView? = null
    private var latestProductsAdapter: SellerProfileLatestProductsAdapter? = null
    private var latestProductAdapterModels: ArrayList<SellerProfileLatestProductAdapterModel>? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        latestProductsBinding = FragmentLatestProductsBinding.inflate(LayoutInflater.from(activity), container, false)
        recyclerView = latestProductsBinding!!.latestProductRecyclerview
        if (sellerProfile != null) {
            latestProductAdapterModels = ArrayList()
            if (sellerProfile!!.products!!.size != 0) {
                for (i in 0 until sellerProfile!!.products!!.size) {
                    latestProductAdapterModels!!.add(SellerProfileLatestProductAdapterModel(
                            sellerProfile!!.products!![i].productId,
                            sellerProfile!!.products!![i].thumb,
                            sellerProfile!!.products!![i].name,
                            sellerProfile!!.products!![i].price,
                            sellerProfile!!.products!![i].special!!,
                            sellerProfile!!.products!![i].hasOption!!,
                            sellerProfile!!.products!![i].rating!!,
                            sellerProfile!!.products!![i].formattedSpecial,
                            sellerProfile!!.products!![i].wishlist_status))
                }
                latestProductsAdapter = SellerProfileLatestProductsAdapter(activity!!, latestProductAdapterModels!!)
                recyclerView!!.adapter = latestProductsAdapter
                recyclerView!!.layoutManager = androidx.recyclerview.widget.GridLayoutManager(activity, 2)
            } else {
                latestProductsBinding!!.heading.setVisibility(View.VISIBLE)
                latestProductsBinding!!.viewAll.setVisibility(View.GONE)
            }
        }
        latestProductsBinding!!.viewAll.setOnClickListener(View.OnClickListener {
            val intent = Intent(activity, SellerProductListing::class.java)
            intent.putExtra("id", activity!!.intent.getStringExtra("id"))
            startActivity(intent)
        })
        return latestProductsBinding!!.getRoot()
    }

    override fun getSellerProfileData(sellerProfile: SellerProfile) {
        this.sellerProfile = sellerProfile
    }
}
