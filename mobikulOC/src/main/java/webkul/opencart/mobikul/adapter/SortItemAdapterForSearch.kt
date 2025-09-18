package webkul.opencart.mobikul.adapter

import android.content.Context
import com.google.android.material.bottomsheet.BottomSheetDialog
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView

import java.util.ArrayList

import webkul.opencart.mobikul.SortByData
import webkul.opencart.mobikul.databinding.SortItemLayoutForSearchBinding

class SortItemAdapterForSearch(internal var mContext: Context,
                               var categories: ArrayList<webkul.opencart.mobikul.model.productsearch.Sort>,
                               var sortByData: SortByData,
                               var sheetDialog: BottomSheetDialog,
                               sortData: Array<String?>) : androidx.recyclerview.widget.RecyclerView.Adapter<SortItemAdapterForSearch.MyViewHolder>() {
    private var selectedPosition = -1
    internal var sortData: Array<String?>

    init {
        this.sortData = if (sortData[0] === "" && sortData[1] === "") arrayOf() else sortData
        this.selectedPosition = if (sortData[2] == "") -1 else Integer.parseInt(sortData[2]!!)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val sortItemLayoutBinding = SortItemLayoutForSearchBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return MyViewHolder(sortItemLayoutBinding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        println(categories[position].text)
        holder.label.text = categories[position].text
        holder.radioButton.isChecked = selectedPosition == -1 && position == 0 || selectedPosition == position
        holder.llParent.setOnClickListener {
            selectedPosition = position
            notifyDataSetChanged()
            val a = arrayOfNulls<String>(3)
            a[0] = categories[position].value
            a[1] = categories[position].order
            a[2] = position.toString() + ""
            sortByData.datavalue(a)
            sheetDialog.dismiss()
        }
        holder.radioButton.setOnClickListener { holder.llParent.performClick() }
    }

    override fun getItemCount(): Int {
        return categories.size
    }

    inner class MyViewHolder(itemView: SortItemLayoutForSearchBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView.root) {
        internal var label: TextView
        internal var radioButton: RadioButton
        internal var llParent: LinearLayout

        init {
            label = itemView.label
            radioButton = itemView.radioButton
            llParent = itemView.llParent
        }
    }
}
