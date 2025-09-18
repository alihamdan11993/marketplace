package webkul.opencart.mobikul

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import webkul.opencart.mobikul.adapter.SubCategoryGridAdapter
import webkul.opencart.mobikul.databinding.SubcategoryFragmentListBinding
import java.util.ArrayList
import webkul.opencart.mobikul.model.subcategoryModel.Category


class SubcateryFragment : androidx.fragment.app.Fragment() {
    private var mContext: Subcategory? = null
    private lateinit var mBinding: SubcategoryFragmentListBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mBinding = SubcategoryFragmentListBinding.inflate(inflater, container, false)
        return mBinding.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        val recyclerView = mBinding.recyclerview
        mContext = activity as Subcategory?
        if (isAdded && categories != null) {
            recyclerView.adapter = SubCategoryGridAdapter(categories!!, activity!!)
            recyclerView.layoutManager = androidx.recyclerview.widget.GridLayoutManager(activity!!, 2)
        }
        recyclerView.isSelected = true
    }

    companion object {
        private var categories: ArrayList<Category>? = null
        fun newInstance(categories: ArrayList<Category>): SubcateryFragment {
            this.categories = categories
            return SubcateryFragment()
        }
    }
}
