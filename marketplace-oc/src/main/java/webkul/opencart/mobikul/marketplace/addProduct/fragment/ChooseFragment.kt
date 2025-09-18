package webkul.opencart.mobikul.marketplace.addProduct.fragment

import androidx.databinding.DataBindingUtil
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import webkul.opencart.mobikul.marketplace.addProduct.adapter.CategoryAdapter
import webkul.opencart.mobikul.marketplace.addProduct.model.recurivecategorymodel.RecurisveCategory

import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.databinding.ChooseCategoryBinding
import java.util.ArrayList

class ChooseFragment : androidx.fragment.app.Fragment() {
    var chooseCategoryBinding: ChooseCategoryBinding? = null
    var chooseCategoryRecyclerview: androidx.recyclerview.widget.RecyclerView? = null
    var list = ArrayList<RecurisveCategory>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        chooseCategoryBinding = DataBindingUtil.inflate(inflater, R.layout.choose_category, container, false)
        chooseCategoryRecyclerview = chooseCategoryBinding!!.chooseCategoryRecyclerview
        chooseCategoryRecyclerview!!.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context!!)
        chooseCategoryRecyclerview!!.adapter = CategoryAdapter(context!!,this.list)
        return chooseCategoryBinding!!.root
    }

    fun setListData(list: ArrayList<RecurisveCategory>) {
        this.list = list

    }

}
