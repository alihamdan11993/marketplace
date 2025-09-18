package webkul.opencart.mobikul.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import java.util.ArrayList
import webkul.opencart.mobikul.adapterModel.RightNavAdapterModel
import webkul.opencart.mobikul.handlers.LeftNavHandlers
import webkul.opencart.mobikul.helper.Utils
import webkul.opencart.mobikul.databinding.SubcategorySingleLayoutBinding


class SubcategoryAdapter(val list: ArrayList<RightNavAdapterModel>,
                         val mContext: Context) :
        androidx.recyclerview.widget.RecyclerView.Adapter<SubcategoryAdapter.Holder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val layoutBinding = SubcategorySingleLayoutBinding.inflate(LayoutInflater.from(mContext))
        return Holder(layoutBinding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val data = list[position]
        holder.layoutBinding.data = data
        holder.layoutBinding.subcategoryLayout.tag = position
        holder.layoutBinding.handler = LeftNavHandlers(mContext)
        holder.layoutBinding.executePendingBindings()
    }

    override fun getItemCount(): Int {
        return list.size
    }

    inner class Holder(val layoutBinding: SubcategorySingleLayoutBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(layoutBinding.root) {
        val subCategoryTxt: TextView
        val imageView: ImageView

        init {
            layoutBinding.subcategoryLayout.layoutParams = RelativeLayout.LayoutParams((Utils.deviceScreenWidth /5).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT)
            imageView = layoutBinding.subCategoryImage
            subCategoryTxt = layoutBinding.subcategoryTxt
            val params = LinearLayout.LayoutParams((Utils.deviceScreenWidth / 5).toInt(), (Utils.deviceScreenWidth / 5).toInt())
            params.setMargins(4, 2, 4, 2)
            imageView.setPadding(10, 10, 10, 10)
            imageView.layoutParams = params
        }
    }
}
