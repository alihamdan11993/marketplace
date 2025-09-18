package webkul.opencart.mobikul.marketplace.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import webkul.opencart.mobikul.marketplace.R

class ReviewListBottomSheet : BottomSheetDialogFragment() {


    override fun onCreateView(inflater: LayoutInflater,
                              container: ViewGroup?,
                              savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.item_review_list_sorting, container, false)

    companion object {
        const val TAG = "ReviewListBottomSheet"
    }


}