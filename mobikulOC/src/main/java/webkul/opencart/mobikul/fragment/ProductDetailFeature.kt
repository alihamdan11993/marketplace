package webkul.opencart.mobikul.fragment

import android.os.Bundle
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import androidx.core.content.ContextCompat
import androidx.appcompat.content.res.AppCompatResources
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.adapter.ProductFeatureAdapter
import webkul.opencart.mobikul.adapterModel.ProductFeatureAdapterModel
import webkul.opencart.mobikul.databinding.FragmentDetailFeatureBinding
import webkul.opencart.mobikul.model.getproduct.ProductDetail
import java.util.ArrayList

class ProductDetailFeature : BottomSheetDialogFragment() {

    private lateinit var mBinding: FragmentDetailFeatureBinding
    private var data: ProductDetail? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = FragmentDetailFeatureBinding.inflate(inflater, container, false)
        mBinding.toolbar.navigationIcon = AppCompatResources.getDrawable(activity!!, R.drawable.cross)
        mBinding.toolbar.setNavigationOnClickListener {
            this.dialog?.dismiss()
        }
        mBinding.toolbar.title = activity?.getString(R.string.features)
        if (data != null)
            setData(data!!)
        return mBinding.root
    }

    private fun setData(productDetail: ProductDetail) {
        val layout = mBinding.recyclerview
        if (productDetail.attributeGroups!!.size != 0) {
            val recyclerView = androidx.recyclerview.widget.RecyclerView(activity!!)
            val adapter: ProductFeatureAdapter
            val featureAdapterModels = ArrayList<ProductFeatureAdapterModel>()
            for (i in 0 until productDetail.attributeGroups!!.size) {
                val name = ArrayList<String>()
                val text = ArrayList<String>()
                for (j in 0 until productDetail.attributeGroups!!.get(i).attribute!!.size) {
                    name.add(productDetail.attributeGroups!!.get(i).attribute!!.get(j).name!!)
                    text.add(productDetail.attributeGroups!!.get(i).attribute!!.get(j).text!!)
                }
                featureAdapterModels.add(ProductFeatureAdapterModel(
                        productDetail.attributeGroups!!.get(i).name,
                        name, text))
            }
            adapter = ProductFeatureAdapter(activity!!, featureAdapterModels)
            recyclerView.adapter = adapter
            recyclerView.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(activity, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
            layout.addView(recyclerView)
        } else {
            val textView = TextView(activity)
            textView.text = activity!!.resources.getString(R.string.no_feature_available)
            textView.setTextColor(ContextCompat.getColor(activity!!, R.color.gray))
            textView.textSize = 16f
            textView.setPadding(20, 20, 20, 20)
            textView.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            textView.gravity = View.TEXT_ALIGNMENT_CENTER
            layout.addView(textView)
        }
    }

    override fun onStart() {
        val view = dialog?.findViewById<FrameLayout>(R.id.design_bottom_sheet)
        view?.layoutParams?.height = ViewGroup.LayoutParams.MATCH_PARENT
        super.onStart()
    }

    fun getData(data: ProductDetail) {
        this.data = data
    }
}
