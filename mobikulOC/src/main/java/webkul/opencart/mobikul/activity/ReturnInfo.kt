package webkul.opencart.mobikul.activity

import android.app.ActionBar
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.net.ConnectivityManager
import android.os.Bundle
import android.text.Html
import android.view.View
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import kotlinx.android.synthetic.main.activity_return_info.*
import org.greenrobot.eventbus.Subscribe
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.eventbus.GlobalEventBus
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.model.orderreturnInfomodel.ReturnInfo
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.databinding.TableRowLayoutBinding
import webkul.opencart.mobikul.helper.setToolbar
import webkul.opencart.mobikul.model.dashboardorderInfo.History
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import java.util.ArrayList

class ReturnInfo : BaseActivity() {
    lateinit var mReturnId: String

    fun checkConn(): Boolean {
        val conMgr = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        return !(netInfo == null || !netInfo.isConnected || !netInfo.isAvailable)
    }

    override fun onBackPressed() {
        overridePendingTransition(R.anim.nothing, R.anim.fadeout)
        super.onBackPressed()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_return_info)
        setToolbar(findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar).findViewById(R.id.toolbar), getString(R.string.return_inforation), true)
        if (!checkConn()) {
            showDialog(this)
        } else {
            if (intent.hasExtra(Constant.RETURN_ID)) {
                makeApiCall(intent.extras?.getString(Constant.RETURN_ID, "")?:"")
            }
        }
    }

    @Subscribe
    fun getMessageEvent(message: String) {
        mReturnId = message
    }

    override fun onStart() {
        super.onStart()
        GlobalEventBus.mEventBus!!.register(this)
    }

    override fun onStop() {
        super.onStop()
        GlobalEventBus.mEventBus!!.unregister(this)
    }

    private fun makeApiCall(returnId: String) {
        val callback = object : Callback<ReturnInfo> {
            override fun onFailure(call: Call<ReturnInfo>?, t: Throwable?) {
            }

            override fun onResponse(call: Call<ReturnInfo>?, response: Response<ReturnInfo>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                setData(response!!.body())
                if(response.body()?.histories!=null&&response.body()?.histories?.isNotEmpty()!!){
                    order_history.visibility= View.VISIBLE
                    addHistory(response.body()?.histories!!)
                }
            }
        }
        SweetAlertBox().showProgressDialog(this)
        RetrofitCallback.returnInfoCall(this, returnId, RetrofitCustomCallback<ReturnInfo>(callback, this))
    }
    private fun addHistory(histories: ArrayList<History>) {
        val tableParams = TableLayout.LayoutParams(TableLayout.LayoutParams.MATCH_PARENT, TableLayout.LayoutParams.WRAP_CONTENT)
        val tableLayoutForOrderHistory = TableLayout(this)
        tableLayoutForOrderHistory.layoutParams = tableParams
        tableLayoutForOrderHistory.setBackgroundColor(Color.parseColor("#EEEEEE"))

        val childTotal = TableRowLayoutBinding.inflate(layoutInflater)
        tableLayoutForOrderHistory.addView(childTotal.root)

        val dateValueHeading = childTotal.tableData1
        dateValueHeading.layoutParams = TableRow.LayoutParams(ActionBar.LayoutParams.MATCH_PARENT, ActionBar.LayoutParams.MATCH_PARENT, .5.toInt().toFloat())
        dateValueHeading.setText(R.string.date_added)
        dateValueHeading.setTypeface(null, Typeface.BOLD)

        val orderStatusHeading = childTotal.tableData2
        orderStatusHeading.layoutParams = TableRow.LayoutParams(ActionBar.LayoutParams.MATCH_PARENT, ActionBar.LayoutParams.MATCH_PARENT, .5.toInt().toFloat())
        orderStatusHeading.setText(R.string.order_status)
        orderStatusHeading.setTypeface(null, Typeface.BOLD)

        val CommentHeading = childTotal.tableData3
        CommentHeading.layoutParams = TableRow.LayoutParams(ActionBar.LayoutParams.MATCH_PARENT, ActionBar.LayoutParams.MATCH_PARENT, 1f)
        CommentHeading.setText(R.string.comment)
        CommentHeading.setTypeface(null, Typeface.BOLD)
        for (i in 0 until histories!!.size) {
            val child1 = TableRowLayoutBinding.inflate(layoutInflater)
            tableLayoutForOrderHistory.addView(child1.root)
            val dateValue = child1.tableData1
            dateValue.text = histories[i].dateAdded

            dateValue.layoutParams = TableRow.LayoutParams(ActionBar.LayoutParams.MATCH_PARENT, ActionBar.LayoutParams.MATCH_PARENT, .5.toInt().toFloat())
            val orderStatus = child1.tableData2
            orderStatus.text = histories[i].status
            orderStatus.layoutParams = TableRow.LayoutParams(ActionBar.LayoutParams.MATCH_PARENT, ActionBar.LayoutParams.MATCH_PARENT, .5.toInt().toFloat())

            val Comment = child1.tableData3
            Comment.text = Html.fromHtml(histories[i].comment)
            Comment.layoutParams = TableRow.LayoutParams(ActionBar.LayoutParams.MATCH_PARENT, ActionBar.LayoutParams.MATCH_PARENT, 1f)
        }
        history_container.addView(tableLayoutForOrderHistory)
    }


    private fun setData(body: ReturnInfo?) {
        val returnIdTextView: TextView = findViewById(R.id.return_id) as TextView
        val orderId: TextView = findViewById(R.id.order_id) as TextView
        val dateAdded: TextView = findViewById(R.id.date_added) as TextView
        val orderDate: TextView = findViewById(R.id.order_date) as TextView
        val name: TextView = findViewById(R.id.product_name) as TextView
        val model: TextView = findViewById(R.id.model) as TextView
        val quantity: TextView = findViewById(R.id.quantity) as TextView
        val reason: TextView = findViewById(R.id.reason) as TextView
        val opened: TextView = findViewById(R.id.opened) as TextView
        val comment: TextView = findViewById(R.id.comment) as TextView
        returnIdTextView.text = body!!.returnId
        orderId.text = body.orderId
        dateAdded.text = body.dateAdded
        orderDate.text = body.dateOrdered
        name.text = body.product
        model.text = body.model
        quantity.text = body.quantity
        reason.text = body.reason
        opened.text = body.opened
        body.action?.let {
            tvLabelAction.visibility = View.VISIBLE
            tvAction.visibility = View.VISIBLE
            tvAction.setText(it)
        }
        if (!body.comment.equals("")) {
            comment.text = body.comment
        } else {
            comment.text = getString(R.string.no_comment_review)
        }
    }
}
