package webkul.opencart.mobikul.marketplace

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Point
import android.os.Bundle
import com.google.android.material.tabs.TabLayout
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView

import com.github.mikephil.charting.charts.HorizontalBarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet
import com.github.mikephil.charting.utils.ViewPortHandler

import org.json.JSONObject

import java.util.ArrayList

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.helper.Utils
import webkul.opencart.mobikul.callback.GetSellerDashdoardData
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.marketplace.callback.GetSellerDashBoardAdapter
import webkul.opencart.mobikul.marketplace.databinding.CustomTabBinding
import webkul.opencart.mobikul.marketplace.databinding.FragmentOneBinding

class OneFragment : androidx.fragment.app.Fragment(), ValueFormatter, GetSellerDashdoardData, GetSellerDashBoardAdapter {
    private var screenWidth: Int = 0
    private var chartData: Array<String>? = null
    private var dropdown: Spinner? = null
    private var pagerAdapter: SellerDashboard.ViewPagerAdapter? = null
    private var sizex: Int = 0
    private var chart: HorizontalBarChart? = null
    private var fragmentOneBinding: FragmentOneBinding? = null
    private var sellerDashboard: webkul.opencart.mobikul.model.sellerdashboardmodel.SellerDashboard? = null
    private var sellerDashboardCall: Callback<webkul.opencart.mobikul.model.sellerdashboardmodel.SellerDashboard>? = null
    private var tabBinding: CustomTabBinding? = null

    private//
    val dataSet: ArrayList<BarDataSet>
        get() {
            var dataSets: ArrayList<BarDataSet>? = null
            val valueSet1 = ArrayList<BarEntry>()
            val customerStockList = ArrayList<BarEntry>()

            for (i in sellerDashboard!!.data!!.chartdata!!.order!!.data!!.size - 1 downTo 0) {
                val barEntry1 = BarEntry(java.lang.Float.parseFloat(sellerDashboard!!.data!!.chartdata!!.order!!.data!![i][1].toString()), i)
                valueSet1.add(barEntry1)
            }

            for (i in sellerDashboard!!.data!!.chartdata!!.customer!!.data!!.size - 1 downTo 0) {
                val barEntry1 = BarEntry(java.lang.Float.parseFloat(sellerDashboard!!.data!!.chartdata!!.customer!!.data!![i][1].toString()), i)
                customerStockList.add(barEntry1)
            }

            val barDataSet1 = BarDataSet(valueSet1, "Orders")
            barDataSet1.color = Color.rgb(255, 224, 177)
            val barDataSet2 = BarDataSet(customerStockList, "Customer")
            barDataSet2.color = Color.rgb(245, 124, 31)
            dataSets = ArrayList()
            dataSets.add(barDataSet1)
            dataSets.add(barDataSet2)
            return dataSets
        }

    private val xAxisValues: ArrayList<String>
        get() {
            val xAxisList = ArrayList<String>()
            sizex = sellerDashboard!!.data!!.chartdata!!.xaxis!!.size - 1
            for (i in sizex downTo 0) {
                if (sellerDashboard!!.data!!.chartdata!!.range!!.compareTo("today", ignoreCase = true) == 0) {
                    xAxisList.add(sellerDashboard!!.data!!.chartdata!!.xaxis!![i][1] + "")
                }
                xAxisList.add(sellerDashboard!!.data!!.chartdata!!.xaxis!![i][1])
            }

            return xAxisList
        }

    override fun getFormattedValue(value: Float, entry: Entry, dataSetIndex: Int, viewPortHandler: ViewPortHandler): String {
        return Math.round(value).toString() + ""
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        fragmentOneBinding = FragmentOneBinding.inflate(inflater, container, false)
        if (sellerDashboard != null) {
            try {
                setData(sellerDashboard)
            } catch (e: Exception) {
                e.printStackTrace()
            }

        }
        return fragmentOneBinding!!.root
    }

    private fun setData(sellerDashboard: webkul.opencart.mobikul.model.sellerdashboardmodel.SellerDashboard?) {
        val display = activity!!.windowManager.defaultDisplay
        val size = Point()
        display.getSize(size)
        screenWidth = size.x
        if (sellerDashboard != null) {
            chart = fragmentOneBinding!!.chart
            putDataInDashBoard(fragmentOneBinding!!.root)
        }
        drawChart(fragmentOneBinding!!.root)
        val data = BarData(xAxisValues, dataSet as List<IBarDataSet>?)
        data.isHighlightEnabled = true
        data.setValueFormatter(OneFragment())
        if (sizex > 12) {
            data.setValueTextSize(3f)
        }
        chart!!.data = data
        chart!!.setPinchZoom(true)
        chart!!.isDoubleTapToZoomEnabled = true
        chart!!.setTouchEnabled(false) // use for not scroll
        chart!!.isClickable = false
        chart!!.xAxis.position = XAxis.XAxisPosition.BOTTOM
        chart!!.setDrawGridBackground(false)
        chart!!.setDrawBorders(false)
        chart!!.setDescription("Analysis")
        chart!!.invalidate()
    }

    private fun putDataInDashBoard(view: View) {
        val incomeReviewContainer = fragmentOneBinding!!.yourIncomeLayout
        val headings = arrayOf("order", "sale", "customer")
        val icon = intArrayOf(R.drawable.icon_orders, R.drawable.icon_sales, R.drawable.icon_buyers)
        val background1 = intArrayOf(-0xdb8e5d, -0xbd5ebb, -0xea4451)
        val background2 = intArrayOf(-0xe09e73, -0xbe67b9, -0xdd505a)
        val order = sellerDashboard!!.data!!.order
        val sale = sellerDashboard!!.data!!.sale
        val customer = sellerDashboard!!.data!!.customer
        for (i in 0..2) {
            val inflater = mContext!!
                    .getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val totalLayout = inflater.inflate(R.layout.dashboard_all_total_layout, null)
            incomeReviewContainer.addView(totalLayout)
            when (i) {
                0 -> {
                    (totalLayout.findViewById<View>(R.id.totalHeading) as TextView).text = order!!.headingTitle!!.replace(' ', '\n')
                    (totalLayout.findViewById<View>(R.id.totalHeadingValue) as TextView).text = order.percentage.toString() + "%"
                    (totalLayout.findViewById<View>(R.id.totalValue) as TextView).text = order.total.toString()
                }
                1 -> {
                    (totalLayout.findViewById<View>(R.id.totalHeading) as TextView).text = sale!!.headingTitle!!.replace(' ', '\n')
                    (totalLayout.findViewById<View>(R.id.totalHeadingValue) as TextView).text = sale.percentage!!.toString() + "%"
                    (totalLayout.findViewById<View>(R.id.totalValue) as TextView).text = sale.total.toString()
                }
                2 -> {
                    (totalLayout.findViewById<View>(R.id.totalHeading) as TextView).text = customer!!.headingTitle!!.replace(' ', '\n')
                    (totalLayout.findViewById<View>(R.id.totalHeadingValue) as TextView).text = customer.percentage!!.toString() + "%"
                    (totalLayout.findViewById<View>(R.id.totalValue) as TextView).text = customer.total.toString()
                }
            }
            totalLayout.findViewById<View>(R.id.icon).setBackgroundResource(icon[i])
            val width = Utils.deviceScreenWidth
            val parms = LinearLayout.LayoutParams(width / 3 - 10, LinearLayout.LayoutParams.WRAP_CONTENT)
            totalLayout.layoutParams = parms
            totalLayout.findViewById<View>(R.id.heading).setBackgroundColor(background1[i])
            totalLayout.findViewById<View>(R.id.iconPart).setBackgroundColor(background2[i])
            totalLayout.findViewById<View>(R.id.viewMore).setBackgroundColor(background1[i])
            totalLayout.findViewById<View>(R.id.viewMore).setOnClickListener {
                val i = Intent(mContext, SellerOrderHistory::class.java)
                startActivity(i)
            }
        }
    }

    private fun setupTabIcons(tabLayout: TabLayout) {
        tabBinding = CustomTabBinding.inflate(LayoutInflater.from(activity), null)
        val tabOne = tabBinding!!.tab
        tabOne.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        tabOne.text = "CHECK" + "\n" + " ANALYTICS"
        tabLayout.getTabAt(0)!!.customView = tabOne

        val tabTwo = CustomTabBinding.inflate(LayoutInflater.from(activity), null).tab
        tabTwo.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        tabTwo.text = "GOOGLE" + "\n" + "MAP"
        tabLayout.getTabAt(1)!!.customView = tabTwo

        val tabThree = CustomTabBinding.inflate(LayoutInflater.from(activity), null).tab
        tabThree.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        tabThree.text = "LATEST" + "\n" + "ORDER"
        tabLayout.getTabAt(2)!!.customView = tabThree
    }

    private fun drawChart(view: View) {
        sellerDashboardCall = object : Callback<webkul.opencart.mobikul.model.sellerdashboardmodel.SellerDashboard> {
            override fun onResponse(call: Call<webkul.opencart.mobikul.model.sellerdashboardmodel.SellerDashboard>, response: Response<webkul.opencart.mobikul.model.sellerdashboardmodel.SellerDashboard>) {
                if (SweetAlertBox.sweetAlertDialog != null) {
                    SweetAlertBox.sweetAlertDialog!!.dismissWithAnimation()
                }
                sellerDashboard = response.body()
                val fragmentTransaction = activity!!.supportFragmentManager.beginTransaction()
                if (pagerAdapter != null) {
                    val fragment = pagerAdapter!!.getItem(0) as OneFragment
                    fragmentTransaction.detach(fragment)
                    fragmentTransaction.attach(fragment)
                    fragmentTransaction.commitAllowingStateLoss()
                    pagerAdapter!!.notifyDataSetChanged()
                }
            }

            override fun onFailure(call: Call<webkul.opencart.mobikul.model.sellerdashboardmodel.SellerDashboard>, t: Throwable) {

            }
        }

        try {
            val horizontalLabels = arrayOfNulls<String>(sellerDashboard!!.data!!.chartdata!!.xaxis!!.size)
            for (i in 0 until sellerDashboard!!.data!!.chartdata!!.xaxis!!.size) {
                var label = sellerDashboard!!.data!!.chartdata!!.xaxis!![i][1]
                if (sellerDashboard!!.data!!.chartdata!!.range!!.equals("week", ignoreCase = true) || sellerDashboard!!.data!!.chartdata!!.range!!.equals("year", ignoreCase = true))
                    if (screenWidth < 1200)
                        label = label.replace("(.{1})".toRegex(), "$1\n")
                horizontalLabels[i] = label
            }

            chartData = sellerDashboard!!.data!!.chart!!.textDay?.let { sellerDashboard!!.data!!.chart!!.textWeek?.let { it1 -> arrayOf<String>(it, it1, sellerDashboard!!.data!!.chart!!.textMonth!!, sellerDashboard!!.data!!.chart!!.textYear!!) } }

            dropdown = view.findViewById<View>(R.id.chartSpinner) as Spinner
            val adapter = ArrayAdapter(mContext!!, android.R.layout.simple_spinner_dropdown_item, chartData!!)
            dropdown!!.adapter = adapter
            //   }
            var index = 0

            for (i in chartData!!.indices) {
                if (chartData!![i].equals(sellerDashboard!!.data!!.chartdata!!.range!!, ignoreCase = true)) {
                    index = i
                    break
                }
            }

            dropdown!!.setSelection(index, false)

            val check = intArrayOf(0)
            dropdown!!.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(parent: AdapterView<*>, v: View, position: Int, id: Long) {
                    SweetAlertBox().showProgressDialog(activity!!)
                    val jo = JSONObject()
                    try {
                        jo.put("range", chartData!![position].toLowerCase())
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    RetrofitCallback.getSellerDashboardCall(activity!!, chartData!![position].toLowerCase(), RetrofitCustomCallback(sellerDashboardCall, activity!!))
                    Log.d("mAdapterList yes", chartData!![position] + "")
                }

                override fun onNothingSelected(parent: AdapterView<*>) {
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    override fun getSellerDashboardData(context: Context, sellerDashboard: webkul.opencart.mobikul.model.sellerdashboardmodel.SellerDashboard) {
        mContext = context
        this.sellerDashboard = sellerDashboard
    }

    override fun getPagerAdapter(pagerAdapter: SellerDashboard.ViewPagerAdapter) {
        this.pagerAdapter = pagerAdapter
    }

    companion object {
        private var mContext: Context? = null
        internal var i = 0
    }
}// Required empty public constructor
