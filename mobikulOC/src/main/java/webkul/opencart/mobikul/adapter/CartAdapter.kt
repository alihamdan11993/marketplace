package webkul.opencart.mobikul.adapter

import android.content.Context
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.adapterModel.CartAdapterModel
import webkul.opencart.mobikul.databinding.CartOptionLayoutBinding
import webkul.opencart.mobikul.databinding.ItemCartBinding
import webkul.opencart.mobikul.handlers.CartHandler
import webkul.opencart.mobikul.model.viewcartmodel.ViewCart
import java.util.*


/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class CartAdapter(val mcontext: Context, val list: ArrayList<CartAdapterModel>, val viewCart: ViewCart) : androidx.recyclerview.widget.RecyclerView.Adapter<CartAdapter.MyHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val inflater = LayoutInflater.from(mcontext)
        val cartBinding = DataBindingUtil.inflate<ItemCartBinding>(inflater, R.layout.item_cart, parent, false)
        return MyHolder(cartBinding)
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        val cartData = this.list[position]
        holder.setIsRecyclable(false)
        holder.cartBinding.data = cartData
        cartData.option?.map {
            val binding = CartOptionLayoutBinding.inflate(LayoutInflater.from(mcontext))
            binding.title.text = Html.fromHtml(it.name).toString()
            binding.value.text = Html.fromHtml(it.value).toString()
            val view = View(mcontext)
            view.layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    1)
            view.setBackgroundColor(ContextCompat.getColor(mcontext, R.color.white))
            holder.cartBinding.optionsLL.addView(binding.root)
            holder.cartBinding.optionsLL.addView(view)
        }
        holder.cartBinding.handler = CartHandler(mcontext, viewCart, this)
        holder.cartBinding.delete.setCompoundDrawablesRelativeWithIntrinsicBounds(
                AppCompatResources.getDrawable(mcontext, R.drawable.delete_svg),
                null, null, null)
        if (cartData.wishListStatus!!) {
            holder.cartBinding.wishlist.text = mcontext.getText(R.string.remove_from_wishlist)
            holder.cartBinding.wishlist.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    AppCompatResources.getDrawable(mcontext, R.drawable.wishlist_selected),
                    null, null, null)
        } else {
            holder.cartBinding.wishlist.text = mcontext.getText(R.string.add_to_wishlist)
            holder.cartBinding.wishlist.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    AppCompatResources.getDrawable(mcontext, R.drawable.wishlishv3_product_page),
                    null, null, null)
        }

        holder.productqty.tag = position
        holder.cartBinding.addQty.tag = position
        holder.cartBinding.subQty.tag = position
        holder.cartBinding.executePendingBindings()
    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun getData(position: Int): CartAdapterModel {
        return list[position]
    }

    inner class MyHolder(val cartBinding: ItemCartBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(cartBinding.root) {
        val productqty: TextView

        init {
            productqty = cartBinding.qty
        }
    }

}
