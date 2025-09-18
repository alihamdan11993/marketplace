package webkul.opencart.mobikul.fragment

import androidx.databinding.DataBindingUtil
import android.graphics.Color
import android.os.Bundle
import android.text.Html
import androidx.appcompat.content.res.AppCompatResources
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.LinearLayoutManager

import java.util.ArrayList

import webkul.opencart.mobikul.adapter.ConfirmOrderAdapter
import webkul.opencart.mobikul.adapterModel.ConfirmOrderAdapteModel
import webkul.opencart.mobikul.CheckoutActivity
import webkul.opencart.mobikul.handlers.ConfirmOrderhandler
import webkul.opencart.mobikul.callback.GetPaymentCode
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.databinding.FragmentConfirmOrderBinding


class ConfirmOrder : androidx.fragment.app.Fragment(), webkul.opencart.mobikul.callback.ConfirmOrder, GetPaymentCode {
    private var mBinding: FragmentConfirmOrderBinding? = null
    private var mConfirmOrderhandler: ConfirmOrderhandler? = null
    private var code: String? = null
    private var mConfirmOrderModel: webkul.opencart.mobikul.model.confirmmodel.ConfirmOrder? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_confirm_order, container, false)
        setDrawable()
        mConfirmOrderhandler = ConfirmOrderhandler(activity!!)
        mBinding!!.handler = mConfirmOrderhandler
        mBinding!!.shipToThisAddress.setOnCheckedChangeListener { buttonView, isChecked ->
            if (mBinding!!.shipToThisAddress!!.isChecked) {
                mConfirmOrderhandler!!.shipChecked(true)
            } else {
                mConfirmOrderhandler!!.shipChecked(false)
            }
        }
        if (mConfirmOrderModel != null) {
            setData()
        }
        return mBinding!!.root
    }

    private fun setDrawable() {
        val step5 = AppCompatResources.getDrawable(activity!!, R.drawable.checkout_selected)
        (activity as CheckoutActivity).mBinding!!.confirmPipeView.setBackgroundColor(Color.parseColor("#1D89E3"))
        (activity as CheckoutActivity).mBinding!!.confirmOrderImage.background = step5
    }

    private fun setData() {
        mConfirmOrderModel!!.`continue`!!.bank_instruction?.let {
            if (!it.isEmpty()) {
                mBinding!!.tvHeaderBrankDetails.visibility = View.VISIBLE
                mBinding!!.tvBankDetails.visibility = View.VISIBLE
                mBinding!!.tvBankDetails.setText(/*HtmlCompat.fromHtml(*/it/*, HtmlCompat.FROM_HTML_MODE_LEGACY)*/)
                mBinding!!.tvBankDetailsComment.visibility = View.VISIBLE
            }
        }
        mConfirmOrderModel!!.`continue`!!.orderDetails?.shippingMethod?.let {
            if (!it.isEmpty()) {
                mBinding!!.tvHeaderShippingMethod.visibility = View.VISIBLE
                mBinding!!.tvShippingMethod.visibility = View.VISIBLE
                mBinding!!.tvShippingMethod.setText(HtmlCompat.fromHtml(it, HtmlCompat.FROM_HTML_MODE_LEGACY))
            }

        }
        mConfirmOrderModel!!.`continue`!!.orderDetails?.paymentMethod?.let {
            if (!it.isEmpty()) {
                mBinding!!.tvHeaderPaymentMethod.visibility = View.VISIBLE
                mBinding!!.tvPaymentMethod.visibility = View.VISIBLE
                mBinding!!.tvPaymentMethod.setText(HtmlCompat.fromHtml(it, HtmlCompat.FROM_HTML_MODE_LEGACY))
            }
        }
        setPaymentAddress()
        setShippingAddressData()
        val list = ArrayList<ConfirmOrderAdapteModel>()
        for (i in 0 until mConfirmOrderModel!!.`continue`!!.orderDetails!!.products!!.size) {
            list!!.add(ConfirmOrderAdapteModel(activity,
                    mConfirmOrderModel!!.`continue`!!.orderDetails!!.products!![i].image,
                    mConfirmOrderModel!!.`continue`!!.orderDetails!!.products!![i].name,
                    mConfirmOrderModel!!.`continue`!!.orderDetails!!.products!![i].quantity!!,
                    mConfirmOrderModel!!.`continue`!!.orderDetails!!.products!![i].totalText!!,
                    mConfirmOrderModel!!.`continue`!!.orderDetails!!.products!![i].option,
                    mConfirmOrderModel!!.`continue`!!.orderDetails!!.products!![i].model,
                    mConfirmOrderModel!!.`continue`!!.orderDetails!!.products!![i].priceText
            ))
        }
        mBinding!!.confirmOrderRecyclerview!!.adapter = ConfirmOrderAdapter(activity!!, list!!)
        mBinding!!.confirmOrderRecyclerview!!.layoutManager = LinearLayoutManager(activity, LinearLayoutManager.VERTICAL, false)
        if (code == APGSENANGPAY) {
            mConfirmOrderhandler!!.getData(mConfirmOrderModel!!.`continue`!!.apgsenangpay!!, "")
        }
        for (i in 0 until mConfirmOrderModel!!.`continue`!!.totals!!.size) {
            val view = View.inflate(activity, R.layout.confirm_order_total, null) as LinearLayout
            val title = view.findViewById<View>(R.id.title) as TextView
            val cost = view.findViewById<View>(R.id.cost) as TextView
            title.text = mConfirmOrderModel!!.`continue`!!.totals!![i].title
            cost.text = mConfirmOrderModel!!.`continue`!!.totals!![i].text
            mBinding!!.productTotalLl!!.addView(view)
        }
    }

    private fun setShippingAddressData() {
        var isAddSomething = false
        val shippingCustomerName = TextView(activity)
        val shippingAddress = TextView(activity)
        val shippingCity = TextView(activity)
        val shippingContact = TextView(activity)
        var shippingAddr1 = mConfirmOrderModel!!.`continue`!!.orderDetails!!.shippingFirstname + " " + mConfirmOrderModel!!.`continue`!!.orderDetails!!.shippingLastname
        var shippingAddr2 = ""
        if (!mConfirmOrderModel!!.`continue`!!.orderDetails!!.shippingAddress1.isNullOrEmpty())
            shippingAddr2 = mConfirmOrderModel!!.`continue`!!.orderDetails!!.shippingAddress1!!
        if (!mConfirmOrderModel!!.`continue`!!.orderDetails!!.shippingAddress2.isNullOrEmpty()) {
            if (!shippingAddr2.isEmpty())
                shippingAddr2 += ","
            shippingAddr2 += mConfirmOrderModel!!.`continue`!!.orderDetails!!.shippingAddress2
        }
        if (!mConfirmOrderModel!!.`continue`!!.orderDetails!!.shippingCity.isNullOrEmpty()) {
            if (!shippingAddr2.isEmpty())
                shippingAddr2 += ","
            shippingAddr2 +=  mConfirmOrderModel!!.`continue`!!.orderDetails!!.shippingCity!!
        }
        var shippingAddr3 = ""
        if (!mConfirmOrderModel!!.`continue`!!.orderDetails!!.shippingZone .isNullOrEmpty()) {
            shippingAddr3 =  mConfirmOrderModel!!.`continue`!!.orderDetails!!.shippingZone!!
        }
        if (!mConfirmOrderModel!!.`continue`!!.orderDetails!!.shippingPostcode.isNullOrEmpty()) {
            if (!shippingAddr3.isEmpty()){
                shippingAddr3 += "-"
            }
            shippingAddr3 += mConfirmOrderModel!!.`continue`!!.orderDetails!!.shippingPostcode!!
        }


        if (!shippingAddr1.isBlank()) {
            println(" ******** 1 "+shippingAddr1)
            isAddSomething = true
            shippingCustomerName.text = shippingAddr1
            mBinding!!.shippingAddress!!.addView(shippingCustomerName)
        }
        if (!shippingAddr2.isBlank()) {
            println(" ******** 2 "+shippingAddr2)
            isAddSomething = true
            shippingAddress.text = shippingAddr2
            mBinding!!.shippingAddress!!.addView(shippingAddress)
        }
        if (!shippingAddr3.isBlank()) {
            println(" ******** 3 "+shippingAddr3)
            isAddSomething = true
            shippingCity.text = shippingAddr3
            mBinding!!.shippingAddress!!.addView(shippingCity)
        }
        if (!mConfirmOrderModel!!.`continue`!!.orderDetails!!.telephone.isNullOrEmpty()) {
            isAddSomething = true
            shippingContact.text = activity!!.resources.getString(R.string.telephone) + " -" + mConfirmOrderModel!!.`continue`!!.orderDetails!!.telephone
            mBinding!!.shippingAddress!!.addView(shippingContact)
        }
        if (!isAddSomething) {
            mBinding!!.shipToThisAddress!!.visibility = View.GONE
            mBinding!!.tvShippingAddrLabel!!.visibility = View.GONE
        }
    }

    private fun setPaymentAddress() {
        val paymentCustomerName = TextView(activity)
        val paymentAddress = TextView(activity)
        val paymentCity = TextView(activity)
        val paymentContact = TextView(activity)
        paymentCustomerName.text = mConfirmOrderModel!!.`continue`!!.orderDetails!!.paymentFirstname + " " + mConfirmOrderModel!!.`continue`!!.orderDetails!!.paymentLastname
        paymentAddress.text = mConfirmOrderModel!!.`continue`!!.orderDetails!!.paymentAddress1 + "," + mConfirmOrderModel!!.`continue`!!.orderDetails!!.paymentAddress2 + "," + mConfirmOrderModel!!.`continue`!!.orderDetails!!.paymentCity
        paymentCity.text = mConfirmOrderModel!!.`continue`!!.orderDetails!!.paymentZone + "-" + mConfirmOrderModel!!.`continue`!!.orderDetails!!.paymentPostcode
        paymentContact.text = activity!!.resources.getString(R.string.telephone) + " -" + mConfirmOrderModel!!.`continue`!!.orderDetails!!.telephone
        mBinding!!.billingAddress.addView(paymentCustomerName)
        mBinding!!.billingAddress.addView(paymentAddress)
        mBinding!!.billingAddress.addView(paymentCity)
        mBinding!!.billingAddress.addView(paymentContact)
    }


    override fun getConfirmOrder(confirmOrder: webkul.opencart.mobikul.model.confirmmodel.ConfirmOrder) {
        this.mConfirmOrderModel = confirmOrder
    }

    override fun getPaymentcode(code: String) {
        this.code = code
    }

    companion object {
        private val APGSENANGPAY = "arb"
    }
}
