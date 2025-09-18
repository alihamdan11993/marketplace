package webkul.opencart.mobikul.marketplace.addProduct.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import webkul.opencart.mobikul.marketplace.addProduct.model.generalmodel.ProductDescription
import webkul.opencart.mobikul.marketplace.addProduct.model.generalrequestmodel.GeneralReqModel
import webkul.opencart.mobikul.marketplace.databinding.FragmentGeneralBinding

class GeneralFragment : androidx.fragment.app.Fragment() {

    private lateinit var fragmentGeneralBinding: FragmentGeneralBinding
    private var productDescription: ProductDescription? = null
    private lateinit var mData: GeneralReqModel
    var pos: Int = 0
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        fragmentGeneralBinding = FragmentGeneralBinding.inflate(LayoutInflater.from(context), container, false)
        mData = GeneralReqModel()
        fragmentGeneralBinding.data = mData
        mData.languageId = ID
        return fragmentGeneralBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (productDescription != null) {
            mData.description = productDescription?.description!!
            mData.productName = productDescription?.name!!
            mData.metaTagTitle = productDescription?.metaTitle!!
            mData.metaTagKeyDescription = productDescription?.metaDescription!!
            mData.metaTagKeywords = productDescription?.metaKeyword!!
            mData.productTag = productDescription?.tag!!
            mData.metaTagKeyDescription = productDescription?.metaDescription!!
            fragmentGeneralBinding.data = mData
        }
    }

    fun getBinding(): FragmentGeneralBinding = fragmentGeneralBinding

    //    companion object {
    lateinit var ID: String
//    }

    fun setProductDescription(productDescription: ProductDescription) {
        this.productDescription = productDescription
    }

    fun setId(id: String) {
        ID = id
        Log.d("LanguageId", "------->" + ID)
    }

    fun setPosition(pos: Int) {
        this.pos = pos
    }

    fun getFragmentId(): String = ID

}
