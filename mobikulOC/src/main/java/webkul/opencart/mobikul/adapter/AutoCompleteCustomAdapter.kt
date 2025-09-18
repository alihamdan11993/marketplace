package webkul.opencart.mobikul.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Filter
import android.widget.TextView

import java.util.ArrayList

import webkul.opencart.mobikul.R

class AutoCompleteCustomAdapter(val mContext: Context, private val itemLayout: Int, private var dataList: List<String>?) : ArrayAdapter<String>(mContext, itemLayout, dataList!!) {

    private val listFilter = ListFilter()
    private var dataListAllItems: List<String>? = null

    override fun getCount(): Int {
        return dataList!!.size
    }

    override fun getItem(position: Int): String? {
        return dataList!![position]
    }

    override fun getView(position: Int, view: View?, parent: ViewGroup): View {
        var view = view
        if (view == null) {
            view = LayoutInflater.from(parent.context).inflate(itemLayout, parent, false)
        }
        val strName = view!!.findViewById<TextView>(R.id.search)
        strName.text = getItem(position)
        return view
    }

    override fun getFilter(): Filter {
        return listFilter
    }

    inner class ListFilter : Filter() {
        private val lock = Any()

        override fun performFiltering(prefix: CharSequence?): Filter.FilterResults {
            val results = Filter.FilterResults()
            if (dataListAllItems == null) {
                synchronized(lock) {
                    dataListAllItems = ArrayList(dataList!!)
                }
            }
            if (prefix == null || prefix.length == 0) {
                synchronized(lock) {
                    results.values = dataListAllItems
                    results.count = dataListAllItems?.size!!
                }
            } else {
                val searchStrLowerCase = prefix.toString().toLowerCase()
                val matchValues = ArrayList<String>()
                for (dataItem in dataListAllItems!!) {
                    if (dataItem.toLowerCase().contains(searchStrLowerCase)) {
                        matchValues.add(dataItem)
                    }
                }
                results.values = matchValues
                results.count = matchValues.size
            }

            return results
        }

        override fun publishResults(constraint: CharSequence?, results: Filter.FilterResults?) {
            if (results?.values != null) {
                dataList = results.values as ArrayList<String>
            } else {
                dataList = null
            }
            if (results?.count!! > 0) {
                notifyDataSetChanged()
            } else {
                notifyDataSetInvalidated()
            }
        }

    }
}
