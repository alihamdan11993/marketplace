package webkul.opencart.mobikul

import android.app.Activity
import android.content.Context
import androidx.databinding.DataBindingUtil
import android.graphics.Paint
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import webkul.opencart.mobikul.handlers.CategoryActivityHandler
import webkul.opencart.mobikul.helper.Utils
import webkul.opencart.mobikul.utils.Validation
import webkul.opencart.mobikul.databinding.ItemProductGridViewBinding
import webkul.opencart.mobikul.databinding.ItemProductListViewBinding
import webkul.opencart.mobikul.utils.AppSharedPreference

class CategoryAdapter(val mContext: Activity,
                       val mDataset: MutableList<Product>) : androidx.recyclerview.widget.RecyclerView.Adapter<CategoryAdapter.ViewHolder>() {

    var viewType: Int = 0

    init {
        val categoryViewShared = mContext.getSharedPreferences("categoryView", Context.MODE_PRIVATE)
        if (categoryViewShared.getBoolean("isGridView", false)) {
            viewType = LAYOUT_ITEM_GRID
        } else {
            viewType = LAYOUT_ITEM_LIST
        }
    }

    fun setType(viewType: Int) {
        this.viewType = viewType
    }

    override fun getItemViewType(position: Int): Int {
        return viewType
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryAdapter.ViewHolder {
        var gridViewBinding: ItemProductGridViewBinding? = null
        var listViewBinding: ItemProductListViewBinding? = null

        if (viewType == LAYOUT_ITEM_GRID) {
            gridViewBinding = DataBindingUtil.inflate(LayoutInflater.from(parent.context), R.layout.item_product_grid_view, parent, false)
        }

        if (viewType == LAYOUT_ITEM_LIST) {
            listViewBinding = DataBindingUtil.inflate(LayoutInflater.from(parent.context), R.layout.item_product_list_view, parent, false)
        }

        return if (gridViewBinding != null) {
            ViewHolder(gridViewBinding)
        } else {
            ViewHolder(listViewBinding!!)
        }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val perProduct = mDataset[position]
        if (holder.gridViewBinding != null) {
            holder.gridViewBinding?.data = perProduct
            holder.gridViewBinding?.handler = CategoryActivityHandler(mContext)
            holder.gridViewBinding?.executePendingBindings()
            if (AppSharedPreference.isHyperlocalEnable(mContext)) {
                holder.gridViewBinding?.addToCart?.visibility = View.GONE
            }
            if (Validation.checkSpecialPrice(perProduct.isFormatedSpecialPrice)) {
                holder.gridViewBinding?.newPrice?.setTextColor(ContextCompat.getColor(mContext, R.color.gray))
                holder.gridViewBinding?.newPrice?.setPadding(5, 5, 5, 5)
                holder.gridViewBinding?.newPrice?.textSize = 12f
                holder.gridViewBinding?.newPrice?.paintFlags = holder.gridViewBinding?.newPrice?.paintFlags?.or(Paint.STRIKE_THRU_TEXT_FLAG)!!
            } else {
                holder.gridViewBinding?.newPrice?.visibility = View.VISIBLE
                holder.gridViewBinding?.newPrice?.textSize = 14f
                holder.gridViewBinding?.newPrice?.setTextColor(ContextCompat.getColor(mContext, R.color.v3_price_color))
                holder.gridViewBinding?.newPrice?.paintFlags = 1
            }
        } else {
            holder.listViewBinding.data = perProduct
            holder.listViewBinding.handler = CategoryActivityHandler(mContext)
            holder.listViewBinding.executePendingBindings()
            if (AppSharedPreference.isHyperlocalEnable(mContext)) {
                holder.listViewBinding?.addToCart.visibility = View.GONE
            }
            if (Validation.checkSpecialPrice(perProduct.isFormatedSpecialPrice)) {
                holder.listViewBinding.newPrice.setTextColor(ContextCompat.getColor(mContext, R.color.gray))
                holder.listViewBinding.newPrice.setPadding(5, 5, 5, 5)
                holder.listViewBinding.newPrice.textSize = 12f
                holder.listViewBinding.newPrice.paintFlags = holder.listViewBinding?.newPrice?.let { it.paintFlags!! or Paint.STRIKE_THRU_TEXT_FLAG }!!
            } else {
                holder.listViewBinding.newPrice.visibility = View.VISIBLE
                holder.listViewBinding.newPrice.textSize = 14f
                holder.listViewBinding.newPrice.setTextColor(ContextCompat.getColor(mContext, R.color.v3_price_color))
                holder.listViewBinding.newPrice.paintFlags = 1
            }
        }
    }

    override fun getItemCount(): Int {
        return mDataset.size
    }

    fun addAll(items: List<Product>) {
        mDataset.addAll(items)
    }

    inner class ViewHolder : androidx.recyclerview.widget.RecyclerView.ViewHolder {
        internal lateinit var listViewBinding: ItemProductListViewBinding
        internal var gridViewBinding: ItemProductGridViewBinding? = null

        constructor(gridViewBinding: ItemProductGridViewBinding) : super(gridViewBinding.root) {
            this.gridViewBinding = gridViewBinding
            val productImageLayoutparams = gridViewBinding.productImageLayout.layoutParams as RelativeLayout.LayoutParams
            productImageLayoutparams.width = (Utils.deviceScreenWidth / 2)
            productImageLayoutparams.height = (Utils.deviceScreenWidth / 2)
            gridViewBinding.productImageLayout.layoutParams = productImageLayoutparams
            gridViewBinding.productImage.layoutParams = FrameLayout.LayoutParams(
                    (Utils.deviceScreenWidth / 2),
                    (Utils.deviceScreenWidth / 2))
        }

        constructor(listViewBinding: ItemProductListViewBinding) : super(listViewBinding.root) {
            this.listViewBinding = listViewBinding
            val productImageLayoutparams = listViewBinding.productImageLayout.layoutParams as RelativeLayout.LayoutParams
            productImageLayoutparams.width = (Utils.deviceScreenWidth / 2)
            productImageLayoutparams.height = (Utils.deviceScreenWidth / 2)
            listViewBinding.productImageLayout.layoutParams = productImageLayoutparams
            listViewBinding.productImage.layoutParams = FrameLayout.LayoutParams(
                    (Utils.deviceScreenWidth / 2),
                    (Utils.deviceScreenWidth / 2))
        }
    }

    companion object {
        var LAYOUT_ITEM_GRID = 0
        var LAYOUT_ITEM_LIST = 1
    }

}

