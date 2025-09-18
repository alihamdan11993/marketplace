package webkul.opencart.mobikul.marketplace

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.content.res.AppCompatResources
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TableRow
import android.widget.TextView

import webkul.opencart.mobikul.callback.GetSellerDashdoardData
import webkul.opencart.mobikul.model.sellerdashboardmodel.SellerDashboard
import webkul.opencart.mobikul.ViewMyOrderActivity
import webkul.opencart.mobikul.marketplace.databinding.FragmentFourBinding


class FourFragment : androidx.fragment.app.Fragment(), GetSellerDashdoardData {
    private var sellerDashboard: webkul.opencart.mobikul.model.sellerdashboardmodel.SellerDashboard? = null
    private var fragmentFourBinding: FragmentFourBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        fragmentFourBinding = FragmentFourBinding.inflate(inflater, container, false)
        if (sellerDashboard != null) {
            setOrderViewData(fragmentFourBinding!!.root)
        }
        return fragmentFourBinding!!.root
    }

    private fun setOrderViewData(view: View) {
        val color = Color.parseColor("#FFFFFF")
        if (sellerDashboard!!.data!!.orders != null && sellerDashboard!!.data!!.orders!!.size != 0) {
            for (i in 0 until sellerDashboard!!.data!!.orders!!.size) {
                val inflater = mContext!!
                        .getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
                val convertView = inflater.inflate(R.layout.seller_dashboard_order, null)
                (view.findViewById<View>(R.id.orderLayout) as LinearLayout).addView(convertView)
                val margin = (10 * resources.displayMetrics.density).toInt()
                val layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
                layoutParams.setMargins(margin / 2, margin / 2, margin / 2, margin / 2)
                val viewDetails = convertView.findViewById<Button>(R.id.view_detail)
                viewDetails.tag = sellerDashboard!!.data!!.orders!![i].orderId
                viewDetails.setOnClickListener { view ->
                    val idOfChild = view.tag as String
                    val i = Intent(activity, ViewMyOrderActivity::class.java)
                    i.putExtra("mOrderId", idOfChild)
                    i.putExtra("status", sellerDashboard!!.data!!.orders!![0].status)
                    i.putExtra("isSeller", idOfChild)
                    startActivity(i)
                }

                val orderView = convertView.findViewById<TextView>(webkul.opencart.mobikul.R.id.myorderId)
                orderView.text = "#" + sellerDashboard!!.data!!.orders!![i].orderId!!

                orderView.textSize = 16f
                orderView.setBackgroundColor(color)
                val dateView = convertView.findViewById<TextView>(webkul.opencart.mobikul.R.id.myorderdate)
                dateView.text = sellerDashboard!!.data!!.orders!![i].dateAdded
                dateView.setBackgroundColor(color)

                val shiptoView = convertView.findViewById<TextView>(webkul.opencart.mobikul.R.id.myorderCustomerName)
                shiptoView.text = sellerDashboard!!.data!!.orders!![i].customer
                shiptoView.setBackgroundColor(color)

                val ordertotalView = convertView.findViewById<TextView>(webkul.opencart.mobikul.R.id.myorderordertotal)
                ordertotalView.text = sellerDashboard!!.data!!.orders!![i].total
                ordertotalView.setBackgroundColor(color)

                val noOfProducts = convertView.findViewById<TableRow>(webkul.opencart.mobikul.R.id.noOfProRow)
                noOfProducts.visibility = View.GONE

                val statusView = convertView.findViewById<TextView>(webkul.opencart.mobikul.R.id.myorderstatus)
                val pending_order = AppCompatResources.getDrawable(activity!!, webkul.opencart.mobikul.R.drawable.pending_order)
                when (sellerDashboard!!.data!!.orders!![i].status) {
                    "Pending" -> {
                        statusView.setCompoundDrawablesRelativeWithIntrinsicBounds(pending_order, null, null, null)
                        statusView.text = sellerDashboard!!.data!!.orders!![i].status
                        statusView.setBackgroundColor(color)
                    }
                }

            }
        } else {
            view.findViewById<View>(R.id.error_tv1).visibility = View.VISIBLE
            view.findViewById<View>(R.id.orderLayout).visibility = View.GONE
        }

    }


    override fun getSellerDashboardData(context: Context, sellerDashboard: SellerDashboard) {
        mContext = context
        this.sellerDashboard = sellerDashboard
    }

    companion object {

        private var mContext: Context? = null
    }
}
