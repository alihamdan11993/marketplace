package webkul.opencart.mobikul.marketplace.fragment

import android.os.Bundle
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.DatePicker
import androidx.fragment.app.Fragment
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.adapter.AutoCompleteCustomAdapter
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.marketplace.databinding.FragmentFilterReviewBinding
import webkul.opencart.mobikul.marketplace.handlers.ReviewFilterFragmentHandler
import webkul.opencart.mobikul.marketplace.model.sellerReview.SellerListReq

class ReviewFilterFragment : Fragment() {

    var fragmentFilterReviewBinding : FragmentFilterReviewBinding? = null
    var adapter : AutoCompleteCustomAdapter?=null
    var sellerListReq = SellerListReq()

    companion object {
        fun getInstance(sellerListReq : SellerListReq) : ReviewFilterFragment{
            var reviewFilterFragment = ReviewFilterFragment().apply {
                this.sellerListReq.filter_createdate = sellerListReq.filter_createdate
                this.sellerListReq.filter_customer = sellerListReq.filter_customer
                this.sellerListReq.filter_status = sellerListReq.filter_status
            }
            return reviewFilterFragment
        }
    }

    /* *******************************************************************
    * *********************** LIFE CYCLE METHOD ***********************
    * *******************************************************************/

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        fragmentFilterReviewBinding = FragmentFilterReviewBinding.inflate(LayoutInflater.from(activity), container, false)
        return fragmentFilterReviewBinding!!.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        fragmentFilterReviewBinding!!.data = sellerListReq

        var arrayList = ArrayList<String>()
        arrayList.add(resources.getString(R.string.status_selection_msg))
        arrayList.add(resources.getString(R.string.disable))
        arrayList.add(resources.getString(R.string.enable))
        fragmentFilterReviewBinding!!.spinReviewStatusFilter.adapter = ArrayAdapter(context as BaseActivity, android.R.layout.simple_spinner_dropdown_item, arrayList)
        fragmentFilterReviewBinding!!.spinReviewStatusFilter.setSelection(sellerListReq.filter_status?.toInt()?:0)

        fragmentFilterReviewBinding!!.handler = ReviewFilterFragmentHandler(context as BaseActivity, this)
    }

    /* *******************************************************************
    * *********************** HELPER METHOD ***********************
    * *******************************************************************/

    /**
     * Methos is used to set autocompletedview suggestion list.
     * Get list in params and set it.
     * @param list string list which will be shown in autocompleteview suggestion list
     * @author Mobikul Team
     * @see BaseActivity
     */
    fun updateAutoCompleteList(list:ArrayList<String>) {
        adapter = AutoCompleteCustomAdapter(context as BaseActivity, R.layout.search_product, list)
        fragmentFilterReviewBinding!!.etReviewCustomerFilter.setAdapter(adapter)
        fragmentFilterReviewBinding!!.etReviewCustomerFilter.threshold = 1
    }

}