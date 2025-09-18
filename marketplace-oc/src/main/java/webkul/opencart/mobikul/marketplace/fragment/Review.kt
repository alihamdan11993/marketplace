package webkul.opencart.mobikul.marketplace.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.SortByData
import webkul.opencart.mobikul.helper.Constant

import webkul.opencart.mobikul.model.sellerprofilemodel.SellerProfile
import webkul.opencart.mobikul.marketplace.adapterModel.SellerProfileReviewAdapterModel
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.marketplace.adapter.SellerReviewListAdapter
import webkul.opencart.mobikul.marketplace.databinding.FragmentReviewBinding
import webkul.opencart.mobikul.marketplace.handlers.SellerReviewListHandler
import webkul.opencart.mobikul.marketplace.model.sellerReview.SellerListReq
import webkul.opencart.mobikul.model.sellerprofilemodel.SellerReviewList
import webkul.opencart.mobikul.marketplace.model.sellerReview.SellerReviewListResponse
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import kotlin.collections.ArrayList

class Review : androidx.fragment.app.Fragment(), SortByData {

    var listSelectedReviewItem = ArrayList<String>()
        get() = field

    var sellerListReq = SellerListReq()
    internal var sortData: Array<String?>? = arrayOf("", "", "")

    var reviewBinding: FragmentReviewBinding? = null
    private var sellerProfileReviewListAdapter : SellerReviewListAdapter ?= null
    private var listReview = ArrayList<SellerReviewList>()
    private var reviewListCall : Callback<SellerReviewListResponse> ?= null

    companion object {
        fun getInstance(strReqFrom: String) : Review{
            var review = Review()
            var bundle = Bundle()
            bundle.putString("ReqFrom", strReqFrom)
            review.arguments = bundle
            return review
        }
    }

    /* *********************************************************
    * ******************** LIFE CYCLE METHOD *******************
    * **********************************************************/

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        reviewBinding = FragmentReviewBinding.inflate(LayoutInflater.from(activity), container, false)
        sellerProfileReviewListAdapter = SellerReviewListAdapter(context as BaseActivity, listReview, "0", this, false)
        val noReview = TextView(activity)
        noReview.text = activity!!.resources.getString(R.string.no_review_text)
        noReview.textSize = 16f
        noReview.setPadding(5, 5, 5, 5)
        reviewBinding!!.noReview.addView(noReview)
        reviewBinding!!.noReview.visibility = View.VISIBLE
        reviewBinding!!.llReviewList.visibility = View.GONE
        return reviewBinding!!.getRoot()
    }

    /**
     * This is life cycle method and we can override this method.
     * Here, we call api method to get review list.
     * @param savedInstanceState saved instance
     * @author Mobikul Team
     */
    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        if (arguments != null && arguments!!.containsKey("ReqFrom")) {
            reviewBinding!!.isUserCanEditOption = arguments!!.getString("ReqFrom").equals(Constant.REVIEW_LIST_REQ_FROM_USER_PROFILE)
        } else {
            reviewBinding!!.isUserCanEditOption = false
        }
        callApi()
    }


    /* *********************************************************
    * ******************** HELPER METHODS *******************
    * **********************************************************/

    private var totalRecord: Int = 0
    private var mTotalRenderedItem: Int = 0
    private var isLoadingList = false

    val scrollListener = object : RecyclerView.OnScrollListener() {
        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
            super.onScrolled(recyclerView, dx, dy)
            var lastCompletelyVisibleItemPosition = (recyclerView.layoutManager as androidx.recyclerview.widget.LinearLayoutManager).findLastVisibleItemPosition()
            println(" ***************************** lastCompletelyVisibleItemPosition "+lastCompletelyVisibleItemPosition+" ----- "+mTotalRenderedItem+" ---- "+totalRecord)
            if (lastCompletelyVisibleItemPosition == mTotalRenderedItem - 1 && mTotalRenderedItem < totalRecord && !isLoadingList) {
                sellerListReq!!.page += 1
                isLoadingList = true
                callApi(true)
            }
        }
    }

    /* *********************************************************
    * ******************** CAll BACK METHODS *******************
    * **********************************************************/

    /**
     * Method is interface method and we can override it.
     * Method is used to get selected sorting information.
     * First index contains selected sorting & second index contains sorting order.
     * @author Mobikul Team
     */
    override fun datavalue(data: Array<String?>) {
        sortData = data
        reviewBinding!!.handler!!.setSortData(data)
        sellerListReq.sort = data[0]!!
        sellerListReq.order = data[1]!!
        callApi()
    }

    /**
     * Method is used to get filtered data and call api to get filtered list.
     * @author Mobikul Team
     * @see SellerListReq
     */
    fun filterData(filterData: SellerListReq) {
        sellerListReq.filter_createdate = filterData.filter_createdate
        sellerListReq.filter_customer = filterData.filter_customer
        sellerListReq.filter_status = filterData.filter_status
        callApi()
    }

    /* **********************************************************************
    * **************************** API METHOD ***************************
    * *********************************************************************/

    /**
     * Method is used to call review list api. After getting successfully response from server side & fragment is added to main activity then list will be rendered on UI.
     * @author Mobikul Team
     * @see SellerReviewListResponse
     * @see SellerReviewListHandler
     * @see SellerReviewListAdapter
     * @see BaseActivity
     * @see SweetAlertBox
     * @see RetrofitCustomCallback
     */
    fun callApi(isReqFromScrolling:Boolean = false) {
        reviewListCall = object : Callback<SellerReviewListResponse> {
            override fun onFailure(call: Call<SellerReviewListResponse>, t: Throwable) {
                SweetAlertBox.Companion.dissmissSweetAlertBox()
            }
            override fun onResponse(call: Call<SellerReviewListResponse>, response: Response<SellerReviewListResponse>) {
                SweetAlertBox.Companion.dissmissSweetAlertBox()
                if (isAdded) {
                    var handler = SellerReviewListHandler(context as BaseActivity, null, null, this@Review)
                    handler.setSortByData(this@Review)
                    handler.setSortData(sortData!!)
                    reviewBinding?.handler = handler
                    response.body()?.let {
                        if (it.reviewList.size > 0) {
                            reviewBinding!!.llReviewList.visibility = View.VISIBLE
                            reviewBinding!!.noReview.visibility = View.GONE
                            reviewBinding!!.data = it
                            if (isReqFromScrolling) {
                                isLoadingList = false
                                mTotalRenderedItem += reviewBinding!!.data!!.reviewList.size
                                sellerProfileReviewListAdapter!!.addItem(reviewBinding!!.data!!.reviewList)
                            } else {
                                sellerProfileReviewListAdapter = SellerReviewListAdapter(context as BaseActivity, it.reviewList, it.review_edit_delete_status, this@Review, reviewBinding!!.isUserCanEditOption!!)
                                reviewBinding!!.reviewRecyclerview.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(activity, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
                                reviewBinding!!.reviewRecyclerview.adapter = sellerProfileReviewListAdapter
                                reviewBinding!!.reviewRecyclerview.addOnScrollListener(scrollListener)
                                mTotalRenderedItem += reviewBinding!!.data!!.reviewList.size
                                totalRecord = it.total
                            }
                        } else {
                            reviewBinding!!.noReview.visibility = View.VISIBLE
                            reviewBinding!!.llReviewList.visibility = View.GONE
                        }
                    }
                }
            }
        }
        SweetAlertBox.instance.showProgressDialog(context as BaseActivity)
        ApiCallback.getSellerRevieList(context as BaseActivity, sellerListReq ,RetrofitCustomCallback(reviewListCall, context as BaseActivity))
    }


    /* ******************************************************************
    * ********************* UNUSED CODE ***************************
    * *******************************************************************/

    private var sellerProfile: SellerProfile? = null
    private var recyclerView: androidx.recyclerview.widget.RecyclerView? = null
    private var reviewAdapterModels: ArrayList<SellerProfileReviewAdapterModel>? = null
    /*override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        reviewBinding = FragmentReviewBinding.inflate(LayoutInflater.from(activity), container, false)
        reviewAdapterModels = ArrayList()
        recyclerView = reviewBinding!!.reviewRecyclerview
        if (sellerProfile != null) {
            if (sellerProfile!!.feedbacks!!.size != 0) {
                for (i in 0 until sellerProfile!!.feedbacks!!.size) {
                    reviewAdapterModels!!.add(SellerProfileReviewAdapterModel(sellerProfile!!.feedbacks!![i].nickname,
                            sellerProfile!!.feedbacks!![i].summary,
                            sellerProfile!!.feedbacks!![i].review,
                            sellerProfile!!.feedbacks!![i].createdate,
                            sellerProfile!!.feedbacks!![i].reviewAttributes))
                }
            } else {
                val noReview = TextView(activity)
                noReview.text = activity!!.resources.getString(R.string.no_review_text)
                noReview.textSize = 16f
                noReview.setPadding(5, 5, 5, 5)
                reviewBinding!!.noReview.addView(noReview)
            }
            adapter = SellerProfileReviewAdapter(activity!!, reviewAdapterModels!!)
            recyclerView!!.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(activity, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
            recyclerView!!.adapter = adapter
        }
        return reviewBinding!!.getRoot()
    }


    override fun getSellerProfileData(sellerProfile: SellerProfile) {
        this.sellerProfile = sellerProfile
    }

    */

}
