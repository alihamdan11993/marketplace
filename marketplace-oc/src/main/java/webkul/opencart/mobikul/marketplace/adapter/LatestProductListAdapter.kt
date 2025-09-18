package webkul.opencart.mobikul.marketplace.adapter

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.drawable.LayerDrawable
import androidx.core.content.ContextCompat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.model.mpSellerLatestProductModel.Product
import webkul.opencart.mobikul.Utils
import webkul.opencart.mobikul.ViewProductSimple
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.marketplace.LatestProductList
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.marketplace.SellerProfile
import webkul.opencart.mobikul.marketplace.databinding.LatestProductListLayoutBinding
import webkul.opencart.mobikul.model.addtocart.AddToCartModel
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.utils.Validation

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */

class LatestProductListAdapter(val mContext: Context, val products: ArrayList<Product>) : androidx.recyclerview.widget.RecyclerView.Adapter<LatestProductListAdapter.MyHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val binding = LatestProductListLayoutBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return MyHolder(binding)
    }

    override fun getItemCount(): Int {
        return products.size
    }

    fun addAll(list: ArrayList<Product>) {
        products.addAll(list)
        this.notifyDataSetChanged()
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        if (Validation.checkSpecialPrice(products.get(position).special.toString())) {
            holder.binding.price.textSize = 12f
            holder.binding.price.setTextColor(ContextCompat.getColor(mContext, R.color.gray))
            holder.binding.price.paintFlags = holder.binding.price.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.binding.specialPrice.visibility = View.GONE
        }
        holder.binding.sellerImg.setOnClickListener {
            val i = Intent(mContext, SellerProfile::class.java)
            i.putExtra("id", products.get(position).customerId)
            mContext.startActivity(i)
        }
        holder.binding.productImg.setOnClickListener {
            val intent = Intent(mContext, ((mContext as BaseActivity).application as MobikulApplication).viewProductSimple())
            intent.putExtra("idOfProduct", products.get(position).productId)
            intent.putExtra("nameOfProduct", products.get(position).name)
            mContext.startActivity(intent)
        }
        holder.binding.addToCart.setOnClickListener {
            if (!products.get(position).hasOption!!) {
                addToCart(products.get(position).productId)
            } else {
                val intent = Intent(mContext, ((mContext as BaseActivity).application as MobikulApplication).viewProductSimple())
                intent.putExtra("idOfProduct", products.get(position).productId)
                intent.putExtra("nameOfProduct", products.get(position).name)
                mContext.startActivity(intent)
            }
        }
        holder.binding.data = products.get(position)
        holder.binding.executePendingBindings()
    }

    private fun addToCart(id: String?) {
        val cartModelCallback = object : Callback<AddToCartModel> {
            override fun onResponse(call: Call<AddToCartModel>, response: Response<AddToCartModel>) {
                response.body()?.let {
                    MakeToast().shortToast(mContext, response.body()!!.message)
                    if (it.error == 1) {

                    } else {
                        val total = response.body()!!.total//!!.substring(0, response.body()!!.total!!.indexOf(" "))
                        AppSharedPreference.editSharedPreference(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_NAME, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS, total)
                        val icon = (mContext as LatestProductList).itemCart!!.icon as LayerDrawable
                        Utils.setBadgeCount(mContext, icon, AppSharedPreference.getCartItems(mContext, Constant.CUSTOMER_SHARED_PREFERENCE_KEY_CART_ITEMS))
                    }

                }
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onFailure(call: Call<AddToCartModel>, t: Throwable) {

            }
        }
        SweetAlertBox().showProgressDialog(mContext)
        RetrofitCallback.addToCartWithoutOptionCall(mContext, id!!, "1", null, RetrofitCustomCallback(cartModelCallback, mContext))
    }

    class MyHolder(val binding: LatestProductListLayoutBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root)

}
