package webkul.opencart.mobikul.marketplace.adapter

import android.content.Context
import androidx.core.content.ContextCompat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout

import java.util.ArrayList

import webkul.opencart.mobikul.marketplace.adapterModel.SellDataLatestProductAdapterModel
import webkul.opencart.mobikul.marketplace.handlers.SellDataLatestProductHandler
import webkul.opencart.mobikul.marketplace.databinding.CardViewForSellerBinding

import android.graphics.Paint.*

class SellDataLatestProductAdapter(private val mContext: Context, private val latestProductAdapterModels: ArrayList<SellDataLatestProductAdapterModel>) : androidx.recyclerview.widget.RecyclerView.Adapter<SellDataLatestProductAdapter.MyHolder>() {

    override fun getItemCount(): Int {
        return latestProductAdapterModels.size
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val cardViewForSellerBinding = CardViewForSellerBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return MyHolder(cardViewForSellerBinding)
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        val sellDataLatestProductAdapterModel = latestProductAdapterModels.get(position)
        if (sellDataLatestProductAdapterModel.getSpecial() !== 0) {
            holder.cardViewForSellerBinding.newPrice.setText(sellDataLatestProductAdapterModel.formattedPrice)
            holder.cardViewForSellerBinding.price.setVisibility(View.VISIBLE)
            holder.cardViewForSellerBinding.price.setText(sellDataLatestProductAdapterModel.price)
            holder.cardViewForSellerBinding.price.setTextColor(ContextCompat.getColor(mContext, webkul.opencart.mobikul.R.color.gray_btn_bg_pressed_color))
            holder.cardViewForSellerBinding.price.setPaintFlags(STRIKE_THRU_TEXT_FLAG)
        } else {
            holder.cardViewForSellerBinding.price.setVisibility(View.GONE)
            holder.cardViewForSellerBinding.newPrice.setText(sellDataLatestProductAdapterModel.price)
        }
        holder.cardViewForSellerBinding.setData(sellDataLatestProductAdapterModel)
        holder.cardViewForSellerBinding.setHandler(SellDataLatestProductHandler(mContext))
        holder.cardViewForSellerBinding.executePendingBindings()
    }

    class MyHolder(var cardViewForSellerBinding: CardViewForSellerBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(cardViewForSellerBinding.getRoot()) {
        private val productImage: ImageView

        init {
            productImage = cardViewForSellerBinding.productImage
            val params = LinearLayout.LayoutParams(
                    (webkul.opencart.mobikul.helper.Utils.deviceScreenWidth / 2.2).toInt(),
                    (webkul.opencart.mobikul.helper.Utils.deviceScreenWidth / 2.2).toInt())
            productImage.setLayoutParams(params)
        }
    }
}
