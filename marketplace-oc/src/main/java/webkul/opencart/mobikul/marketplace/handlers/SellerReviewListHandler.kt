package webkul.opencart.mobikul.marketplace.handlers

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.google.android.material.bottomsheet.BottomSheetDialog
import org.json.JSONArray
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.SortByData
import webkul.opencart.mobikul.adapter.SortItemAdapterForSearch
import webkul.opencart.mobikul.databinding.SorterBotttomSheetBinding
import webkul.opencart.mobikul.helper.addFragment
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.marketplace.SellerReviewAction
import webkul.opencart.mobikul.marketplace.adapter.SellerReviewListAdapter
import webkul.opencart.mobikul.marketplace.callback.GetSellerListActionCallBack
import webkul.opencart.mobikul.marketplace.fragment.Review
import webkul.opencart.mobikul.marketplace.fragment.ReviewFilterFragment
import webkul.opencart.mobikul.marketplace.model.sellerProductModel.Sort
import webkul.opencart.mobikul.model.sellerprofilemodel.SellerReviewList
import webkul.opencart.mobikul.model.SortListData
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox

class SellerReviewListHandler(var context: Context, var sellerReviewList: SellerReviewList? = null,
                              var adapter : SellerReviewListAdapter? = null, var reviewFragmentReference: Review) : GetSellerListActionCallBack {


    private var reviewFragmentRef: SortByData? = null
    private var sortData: Array<String?>? = null

    /* ****************************************************************************
    * **************************** REVIEW FRAGMENT CLICK EVENT ****************************
    * *************************************************************************************/

    /**
     * Method is called after clicking on delete button on review list.
     * Method is used to delete all selected reviews from list.
     * If there is no review is selected by user then show msg for selecting the review first.
     * Else show alert dialog for final confirmation.
     * If user clicks on yes button on alert dialog then call api to delete select reviews.
     * After getting successfully response from server side, call review list api again to show updated data on UI.
     * @author Mobikul Team
     * @see BaseModel
     * @see RetrofitCustomCallback
     * @see ApiCallback
     * @see BaseActivity
     */
    fun deleteReview() {
        if (reviewFragmentReference.listSelectedReviewItem.size == 0){
            Toast.makeText(context, context.resources.getString(R.string.error_review_list_delete), Toast.LENGTH_SHORT).show()
        } else {

            val builder = AlertDialog.Builder(context)
            builder.setMessage(R.string.alert_review_list_delete_msg)
            builder.setPositiveButton(context.resources.getString(R.string.yes)){dialogInterface, which ->
                // call api
                var jsonArray = JSONArray()
                for (item in reviewFragmentReference.listSelectedReviewItem){
                    jsonArray.put(item)
                }

                var callBackDeleteReviews = object : Callback<BaseModel> {
                    override fun onFailure(call: Call<BaseModel>, t: Throwable) {
                        SweetAlertBox.Companion.dissmissSweetAlertBox()
                        dialogInterface.dismiss()
                    }

                    override fun onResponse(call: Call<BaseModel>, response: Response<BaseModel>) {
                        reviewFragmentReference.callApi()
                        SweetAlertBox.Companion.dissmissSweetAlertBox()
                        dialogInterface.dismiss()
                    }
                }
                SweetAlertBox.instance.showProgressDialog(context as BaseActivity)
                ApiCallback.deleteReviews(context as BaseActivity, jsonArray, RetrofitCustomCallback(callBackDeleteReviews, context as BaseActivity))
            }
            builder.setNeutralButton(context.resources.getString(R.string.no)){dialogInterface , which ->
                dialogInterface.dismiss()
            }
            val alertDialog: AlertDialog = builder.create()
            alertDialog.setCancelable(false)
            alertDialog.show()
        }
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
    fun clickSortBy(list : ArrayList<SortListData>) {
        var sheetBinding = SorterBotttomSheetBinding.inflate(LayoutInflater.from(context))
        var sheetDialog = BottomSheetDialog(context!!, webkul.opencart.mobikul.R.style.BottomSheetDialogTheme)
        var sortList: androidx.recyclerview.widget.RecyclerView? = null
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
        sortList!!.adapter = reviewFragmentRef?.let { sortData?.let { it1 -> SortItemAdapterForSearch(context, sortOptionList, it, sheetDialog!!, it1) } }
        sheetDialog?.show()
    }

    /**
     * Method is called when we click on filter option on review list page.
     * This method is used to open window for filter selection.
     * Add filter fragmnent.
     * @author Mobikul Team
     * @see BaseActivity
     * @see ReviewFilterFragment
     */
    fun clickFilter() {
        var instance = ReviewFilterFragment.getInstance(reviewFragmentReference.sellerListReq)
        (context as BaseActivity).addFragment(R.id.container, instance, ReviewFilterFragment::class.java.simpleName)
    }
    /* ****************************************************************************
    * **************************** REVIEW LIST CLICK EVENT ****************************
    * *************************************************************************************/

    /**
     * Method is called when we click on checkbox of any review.
     * It just simply check, whether review was previously selected or not. Also, save selected review ids.
     * If review was already selected then unselect it & remove review id from saved list.
     * Else select the review & save review id in list.
     * @param view clicked view reference
     * @author Mobikul Team
     */
    fun checked() {
        sellerReviewList?.let {
            if (sellerReviewList!!.isSelected) {
                sellerReviewList!!.isSelected = false
                reviewFragmentReference.listSelectedReviewItem.remove(it.review_id)
            } else {
                sellerReviewList!!.isSelected = true
                reviewFragmentReference.listSelectedReviewItem.add(it.review_id)
            }
        }
    }

    /**
     * Method is used to open editable rating dialog.
     * @author Mobikul Team
     * @see SellerReviewAction
     */
    fun editReview(view: View) {
        view.tag?.let {
            SellerReviewAction(context, getSellerListActionCallBack = this).editSellerReview(it.toString().trim())
        }
    }

    fun showReview(view: View) {
    }

    /* ****************************************************************************
    * **************************** HELPER METHOD ********************************
    * ***************************************************************************/

    fun setSortByData(sortByData: SortByData) {
        this.reviewFragmentRef = sortByData
    }

    fun setSortData(sortData: Array<String?>) {
        this.sortData = sortData
    }

    /* ****************************************************************************
    * **************************** INTERFACE METHOD ********************************
    * *************************************************************************************/

    /**
     * Method is used to call review list api again, so that updated review list will be shown on screen.
     * @author Mobikul Team
     */
    override fun updateREviewList() {
        reviewFragmentReference.callApi()
    }

}