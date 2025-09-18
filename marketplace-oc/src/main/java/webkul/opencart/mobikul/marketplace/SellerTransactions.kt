package webkul.opencart.mobikul.marketplace

import android.content.Context
import androidx.databinding.DataBindingUtil
import android.graphics.drawable.LayerDrawable
import android.os.Bundle
import androidx.appcompat.widget.Toolbar
import android.view.Menu
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.SortByData
import webkul.opencart.mobikul.Utils
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.marketplace.fragment.TransactionFilterFragment
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.helper.setToolbar
import webkul.opencart.mobikul.marketplace.adapter.TransactionDataAdapter
import webkul.opencart.mobikul.marketplace.callback.TransactionFilterInterface
import webkul.opencart.mobikul.marketplace.databinding.ActivitySellerTransactionBinding
import webkul.opencart.mobikul.marketplace.handlers.PointsTransactionHandler
import webkul.opencart.mobikul.marketplace.model.transactionInfo.TransactionInfoDataModel
import webkul.opencart.mobikul.marketplace.model.transactionInfo.TransactionRequest
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import webkul.opencart.mobikul.utils.AppSharedPreference

class SellerTransactions : BaseActivity(), TransactionFilterInterface, SortByData {

    internal var sortData: Array<String?> = arrayOf("", "", "")
    private var mPtContainer: LinearLayout? = null
    var mSpinner: ProgressBar? = null
    lateinit var mBinding: ActivitySellerTransactionBinding
    var transactionRequest : TransactionRequest?= null
        get() = field

    /* *****************************************************
    * ******************* LIFE CYCLE METHOD *****************
    * *******************************************************/

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isOnline()
        if (!isInternetAvailable) {
            showDialog(this)
        } else {
            mBinding = DataBindingUtil.setContentView(this, R.layout.activity_seller_transaction)
            mPtContainer = mBinding.ptContainer
            mPtContainer!!.visibility = View.GONE
            mBinding!!.handler = PointsTransactionHandler(this).apply {
                setSortByData(this@SellerTransactions)
                setSortData(sortData)
            }
            transactionRequest = TransactionRequest(wk_token = AppSharedPreference.getWkToken(this, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
            mBinding.isTransactionReq = true
            mBinding.heading.setText(R.string.your_transactions)
            setToolbar(mBinding.toolbar?.findViewById<View>(R.id.toolbar) as Toolbar, getString(R.string.your_transactions), true)
            getTransactionListData()
        }
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.action_bell).isVisible = false
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onResume() {
        if (itemCart != null) {
            val customerDataShared = getSharedPreferences("customerData", Context.MODE_PRIVATE)
            val icon = itemCart!!.icon as LayerDrawable
            Utils.setBadgeCount(this, icon, customerDataShared.getString("cartItems", "0")?.toString()?:"")
        }
        super.onResume()
    }

    override fun onBackPressed() {
        if (supportFragmentManager.getBackStackEntryCount() > 0) {
            val tag = supportFragmentManager.getBackStackEntryAt(supportFragmentManager.getBackStackEntryCount() - 1).getName()
            if (tag.equals(TransactionFilterFragment::class.java.simpleName)) {
                supportFragmentManager.popBackStackImmediate()
                mBinding.llContainer.visibility = View.GONE
                return
            }
        }
        finish()
    }

    /* *****************************************************
    * ********************* API METHOD **********************
    * *******************************************************/

    /**
     * Method is used to get transaction data from server.
     * Set response data in binding data, so that it will be shown on UI.
     * @author Mobikul Team
     * @see TransactionInfoDataModel
     * @see RetrofitCustomCallback
     * @see RetrofitCallback
     */
    private fun getTransactionListData(isScrollingReq:Boolean=false) {
        val transactionInfoDataModelCallback = object : Callback<TransactionInfoDataModel> {
            override fun onResponse(call: Call<TransactionInfoDataModel>, response: Response<TransactionInfoDataModel>) {
                SweetAlertBox.dissmissSweetAlertBox()
                mBinding.progress.visibility = View.GONE
                response.body()?.let {
                    if (isScrollingReq) {
                        isLoadingList = false
                        mTotalRenderedItem += it.transactionData!!.size
                        (mBinding.rvTransaction.adapter as TransactionDataAdapter).addData(response.body()!!.transactionData!!)
                    } else {
                        mBinding.tranaction = it
                        mTotalRenderedItem += it.transactionData!!.size
                        totalRecord = it.total
                    }

                }
            }

            override fun onFailure(call: Call<TransactionInfoDataModel>, t: Throwable) {
                t.printStackTrace()
            }
        }
        SweetAlertBox().showProgressDialog(this)
        ApiCallback.getSellerTransactionInfo(this, transactionRequest!!, RetrofitCustomCallback(transactionInfoDataModelCallback, this))
        mBinding.TableHeading3.setText(R.string.amount_usd_)
    }

    /* ***********************************************************
    * ********************** HELPER METHOD **********************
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
                transactionRequest!!.page += 1
                isLoadingList = true
                getTransactionListData(true)
            }
        }
    }

    /* ***********************************************************
    * ********************** CALLBACK METHOD **********************
    * **********************************************************/

    /**
     * This is override method.
     * Method is used to get updated trasnaction request data and call transaction api to get updated list.
     * @author Mobikul Team
     * @see TransactionRequest
     */
    override fun filterData(transactionRequest: TransactionRequest) {
        this.transactionRequest?.let {
            it.filter_date = transactionRequest.filter_date
            it.filter_amount = transactionRequest.filter_amount
            it.filter_id = transactionRequest.filter_id
            it.filter_details = transactionRequest.filter_details
            getTransactionListData()
        }
    }

    /**
     * This is override method.
     * Method is used to get selected sorting information.
     * First index contains selected sorting & second index contains sorting order.
     * @author Mobikul Team
     */
    override fun datavalue(data: Array<String?>) {
        sortData = data
        mBinding!!.handler!!.setSortData(data)
        transactionRequest!!.sort = data[0]!!
        transactionRequest!!.order = data[1]!!
        getTransactionListData()
    }
}
