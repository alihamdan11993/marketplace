package webkul.opencart.mobikul.marketplace.adapter

import android.content.Context
import androidx.core.content.ContextCompat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout

import java.util.ArrayList

import webkul.opencart.mobikul.helper.Utils
import webkul.opencart.mobikul.marketplace.adapterModel.SellerProfileLatestProductAdapterModel
import webkul.opencart.mobikul.marketplace.handlers.SellerProfileLatestProductHandler
import webkul.opencart.mobikul.marketplace.databinding.SellerLatestProductViewBinding

import android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
import androidx.appcompat.content.res.AppCompatResources
import webkul.opencart.mobikul.R


class SellerProfileLatestProductsAdapter(private val mContext: Context, private val adapterModels: ArrayList<SellerProfileLatestProductAdapterModel>) : androidx.recyclerview.widget.RecyclerView.Adapter<SellerProfileLatestProductsAdapter.MyHolder>() {
    override fun getItemCount(): Int {
        return adapterModels.size
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val latestProductViewBinding = SellerLatestProductViewBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return MyHolder(latestProductViewBinding)
    }

    fun addAll(list: ArrayList<SellerProfileLatestProductAdapterModel>) {
        adapterModels.addAll(list)
        notifyDataSetChanged()
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        val adapterModel = adapterModels.get(position)
        if (adapterModel.specialPrice !== 0) {
            holder.latestProductViewBinding.newprice.setText(adapterModel.formattedPrice)
            holder.latestProductViewBinding.price.setVisibility(View.VISIBLE)
            holder.latestProductViewBinding.price.setText(adapterModel.price)
            holder.latestProductViewBinding.price.setTextColor(ContextCompat.getColor(mContext, webkul.opencart.mobikul.R.color.gray_btn_bg_pressed_color))
            holder.latestProductViewBinding.price.setPaintFlags(STRIKE_THRU_TEXT_FLAG)
        } else {
            holder.latestProductViewBinding.price.setVisibility(View.INVISIBLE)
            holder.latestProductViewBinding.newprice.setText(adapterModel.price)
        }
        adapterModel.wishlist_status?.let {
            if (it) {
                holder.latestProductViewBinding.AddTOWishList.setImageDrawable(AppCompatResources.getDrawable(mContext, R.drawable.wishlist_selected))
            } else {
                holder.latestProductViewBinding.AddTOWishList.setImageDrawable(AppCompatResources.getDrawable(mContext, R.drawable.wishlist_v3_unselected))
            }
            holder.latestProductViewBinding.AddTOWishList.tag = it
        }
        holder.latestProductViewBinding.setData(adapterModel)
        holder.latestProductViewBinding.setHandler(SellerProfileLatestProductHandler(mContext))
        holder.latestProductViewBinding.executePendingBindings()
    }

    class MyHolder(val latestProductViewBinding: SellerLatestProductViewBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(latestProductViewBinding.getRoot()) {
        private val productImage: ImageView
        private val cardView: androidx.cardview.widget.CardView

        init {
            productImage = latestProductViewBinding.productImage
            cardView = latestProductViewBinding.productCardv
            val params = LinearLayout.LayoutParams((Utils.deviceScreenWidth / 2.2).toInt(), (Utils.deviceScreenWidth / 2.2).toInt())
            productImage.setLayoutParams(params)
            cardView.setLayoutParams(RelativeLayout.LayoutParams(
                    Utils.deviceScreenWidth / 2, ViewGroup.LayoutParams.WRAP_CONTENT))//(Utils.deviceScreenWidth / 1.3).toInt()))
        }
    }
}
