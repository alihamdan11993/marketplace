package webkul.opencart.mobikul.marketplace.handlers

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import com.google.android.material.bottomsheet.BottomSheetDialog
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.SellerTransactions
import webkul.opencart.mobikul.SortByData
import webkul.opencart.mobikul.adapter.SortItemAdapterForSearch
import webkul.opencart.mobikul.databinding.SorterBotttomSheetBinding
import webkul.opencart.mobikul.marketplace.fragment.TransactionFilterFragment
import webkul.opencart.mobikul.helper.addFragment
import webkul.opencart.mobikul.model.SortListData
import androidx.recyclerview.widget.RecyclerView
import webkul.opencart.mobikul.marketplace.R

class PointsTransactionHandler(var context:Context) {

    private var transactionActivityRef: SortByData? = null
    private var sortData: Array<String?>? = null

    /* ****************************************************
    * ****************** TRANSACTION WORK ******************
    * ******************************************************/

    /**
     * Method is called when we click on filter option.
     * Method is used to add TransactionFilterFragment fragment & make frame layout visible.
     * @author Mobikul Team
     * @see SellerTransactions
     * @see TransactionFilterFragment
     * @see BaseActivity
     */
    fun clickFilter() {
        (context as webkul.opencart.mobikul.marketplace.SellerTransactions).mBinding.llContainer.visibility = View.VISIBLE
        var transactionFilterFragment = TransactionFilterFragment.getInstance((context as webkul.opencart.mobikul.marketplace.SellerTransactions).transactionRequest!!)
        (context as BaseActivity).addFragment(R.id.llContainer, transactionFilterFragment, TransactionFilterFragment::class.java.simpleName)
    }


    /**
     * Method is used to show sorting options. Call SortItemAdapterForSearch adapter to set data on layout.
     * Pass sortOptionList list which contains sorting option list, pass review fragment ref for call back method, pass bottomsheetdialog which act as parent of adpter children and pass previous selected sorting option (0-> text, 1-> value, 2-> order).
     * @param list sorting option list
     * @author Mobikul Team
     * @see SortItemAdapterForSearch
     * @see Sort
     * @see SortListData
     */
    fun clickSortBy(list : List<SortListData>) {
        var sheetBinding = SorterBotttomSheetBinding.inflate(LayoutInflater.from(context))
        var sheetDialog = BottomSheetDialog(context!!, R.style.BottomSheetDialogTheme)
        var sortList: RecyclerView? = null
        sheetDialog?.getWindow()?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        sheetDialog?.setContentView(sheetBinding!!.root)
        sortList = sheetBinding!!.sortList
        sortList?.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
        val sortOptionList = java.util.ArrayList<webkul.opencart.mobikul.model.productsearch.Sort>()
        sortOptionList.add(webkul.opencart.mobikul.model.productsearch.Sort(context.getString(R.string.default1), "", ""))
        for (i in 0..list.size!! - 1) {
            list.get(i)?.let {
                println("******************  "+it.text)
                sortOptionList.add(webkul.opencart.mobikul.model.productsearch.Sort(it.text, it.value, it.order))
            }
        }
        sortList!!.adapter = transactionActivityRef?.let { sortData?.let { it1 -> SortItemAdapterForSearch(context, sortOptionList, it, sheetDialog!!, it1) } }
        sheetDialog?.show()
    }

    /* ****************************************************************************
    * **************************** HELPER METHOD ********************************
    * ***************************************************************************/

    /**
     * Method is used to get reference of class which implement SortByData class.
     * Through reference, call interface method.
     * @param sortByData reference of class
     * @author Mobikul Team
     * @see SortListData
     */
    fun setSortByData(sortByData: SortByData) {
        this.transactionActivityRef = sortByData
    }

    /**
     * Method is used to get previous selected sorting data.
     * @param sortData list contains sorting & order info.
     * @author Mobikul Team
     */
    fun setSortData(sortData: Array<String?>) {
        this.sortData = sortData
    }

}