package webkul.opencart.mobikul

import android.content.Context
import androidx.databinding.DataBindingUtil
import android.graphics.drawable.LayerDrawable
import android.os.Bundle
import androidx.appcompat.widget.Toolbar
import android.text.Html
import android.util.Log
import android.view.Menu
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView

import org.json.JSONException
import org.json.JSONObject

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.model.rewarddatamodels.RewardData
import webkul.opencart.mobikul.model.transactionInfo.TransactionInfoDataModel
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.databinding.PointAndTransactionDetailsBinding
import webkul.opencart.mobikul.databinding.TableRowLayoutBinding
import webkul.opencart.mobikul.helper.setToolbar

class PointsAndTransactions : BaseActivity() {
    private var mPtContainer: LinearLayout? = null
    var mSpinner: ProgressBar? = null
    lateinit var mBinding: PointAndTransactionDetailsBinding

    override fun onResume() {
        if (itemCart != null) {
            val customerDataShared = getSharedPreferences("customerData", Context.MODE_PRIVATE)
            val icon = itemCart!!.icon as LayerDrawable
            customerDataShared.getString("cartItems", "0")?.let { Utils.setBadgeCount(this, icon, it) }
        }
        super.onResume()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isOnline()
        if (!isInternetAvailable) {
            showDialog(this)
        } else {
            mBinding = DataBindingUtil.setContentView(this, R.layout.point_and_transaction_details)
            mPtContainer = mBinding.ptContainer
            mPtContainer!!.visibility = View.GONE
            if (intent.extras!!.containsKey("Points")) {
                setTransactionData()
            } else {
                setRewardData()
            }
        }
    }

    private fun setRewardData() {
        mBinding.heading.setText(R.string.your_transactions)
        setToolbar(mBinding.toolbar?.findViewById<View>(R.id.toolbar) as Toolbar, getString(R.string.your_transactions), true)
        val transactionInfoDataModelCallback = object : Callback<TransactionInfoDataModel> {
            override fun onResponse(call: Call<TransactionInfoDataModel>, response: Response<TransactionInfoDataModel>) {
                SweetAlertBox.dissmissSweetAlertBox()
                getTransactionInfoResponse(response.body())
            }

            override fun onFailure(call: Call<TransactionInfoDataModel>, t: Throwable) {
                t.printStackTrace()
            }
        }
        RetrofitCallback.getTransactionInfo(this, "1", RetrofitCustomCallback(transactionInfoDataModelCallback, this))
        mBinding.TableHeading3.setText(R.string.amount_usd_)
    }

    private fun setTransactionData() {
        mBinding.heading.setText(R.string.your_reward_points)
        setToolbar(mBinding.toolbar?.findViewById<View>(R.id.toolbar) as Toolbar, getString(R.string.your_reward_points), true)
        val rewardDataModelCallback = object : Callback<RewardData> {
            override fun onResponse(call: Call<RewardData>, response: Response<RewardData>) {
                SweetAlertBox.dissmissSweetAlertBox()
                getRewardInfoResponse(response.body())
            }

            override fun onFailure(call: Call<RewardData>, t: Throwable) {
                t.printStackTrace()
            }
        }
        SweetAlertBox().showProgressDialog(this)
        RetrofitCallback.getRewardPoint(this, "1", RetrofitCustomCallback(rewardDataModelCallback, this))
        mBinding.TableHeading3.setText(R.string.points)
    }

    fun getRewardInfoResponse(backresult: RewardData?) {
        try {
            if (backresult?.error == 0) {
                var str = backresult.rewardText?.let { webkul.opencart.mobikul.helper.Utils.fromHtml(it).toString() }
                str = str?.replace(backresult.totalPoints!!, "")
//                str = str?.substring(0, str.lastIndexOf(":"))
                mBinding.subHeading.text = Html.fromHtml(str + ": " + backresult.totalPoints)
                for (i in backresult.rewardData?.indices!!) {
                    val child = TableRowLayoutBinding.inflate(layoutInflater)
                    mBinding.tableLayout.addView(child.root)
                    val tableData1 = child.tableData1
                    tableData1.text = backresult?.rewardData!![i].date_added
                    tableData1.setPadding(5, 5, 5, 5)
                    val tableData2 = child.tableData2
                    tableData2.text = backresult?.rewardData!![i].description
                    tableData2.setPadding(5, 5, 5, 5)
                    val tableData3 = child.tableData3
                    tableData3.text = backresult?.rewardData!![i].points
                    tableData3.setPadding(5, 5, 5, 5)
                }
            } else {
                mBinding.errorTv.text = backresult?.message
                mBinding.errorTv.visibility = View.VISIBLE
                mBinding.dataContainer.visibility = View.GONE
            }
            mSpinner = mBinding.progress
            mSpinner?.visibility = View.GONE
            mPtContainer!!.visibility = View.VISIBLE
        } catch (e: Exception) {
            mSpinner = mBinding.progress
            mSpinner?.visibility = View.GONE
            mPtContainer?.visibility = View.VISIBLE
        }

    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.action_bell).isVisible = false
        return super.onPrepareOptionsMenu(menu)
    }

    fun getTransactionInfoResponse(backresult: TransactionInfoDataModel?) {
        try {
            if (backresult!!.error == 0) {
                var str : String = Html.fromHtml(backresult.transactionText).toString()
// if (str.contains(":")) {
//str = str.substring(0, str.lastIndexOf(":"))
// str = str.substring(0, str.lastIndexOf(":"));
                str = str?.replace(backresult.totalBalance!!, "")
                /*var str = Html.fromHtml(backresult.transactionText).toString()
                if (str.contains(":"))
                    str = str.substring(0, str.lastIndexOf(":"))*/
                mBinding.subHeading.text = str + " " + backresult.totalBalance
                for (i in 0 until backresult.transactionData!!.size) {
                    val child = TableRowLayoutBinding.inflate(layoutInflater)
                    mBinding.tableLayout.addView(child.root)
                    val tableData1 = child.tableData1
                    tableData1.text = backresult.transactionData!![i].date_added
                    tableData1.setPadding(5, 5, 5, 5)
                    val tableData2 = child.tableData2
                    tableData2.text = backresult.transactionData!![i].description
                    tableData2.setPadding(5, 5, 5, 5)
                    val tableData3 = child.tableData3
                    tableData3.text = backresult.transactionData!![i].amount
                    tableData3.setPadding(5, 5, 5, 5)
                }
            } else {
                mBinding.errorTv.text = backresult.message
                mBinding.errorTv.visibility = View.VISIBLE
                mBinding.dataContainer.visibility = View.GONE
            }
            mSpinner = mBinding.progress
            mSpinner?.visibility = View.GONE
            mPtContainer!!.visibility = View.VISIBLE
        } catch (e: Exception) {
            Log.d("Exception", e.toString())
            mSpinner = mBinding.progress
            mSpinner?.visibility = View.GONE
            mPtContainer!!.visibility = View.VISIBLE
        }

    }

}
