package webkul.opencart.mobikul.marketplace.handlers

import android.content.Context
import android.widget.DatePicker
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.callback.TransactionFilterInterface
import webkul.opencart.mobikul.marketplace.fragment.TransactionFilterFragment
import webkul.opencart.mobikul.marketplace.model.transactionInfo.TransactionRequest
import java.text.DecimalFormat

class TransactionFilterHandler(var context: Context, var transactionFilterFragment: TransactionFilterFragment) {

    /**
     * Method is called when we click on date selection option.
     * Method is used to set either previous selected date or current date on date picker.
     * Method is used to visible datepicker.
     * @author Mobikul Team
     */
    fun onClickDateSelection() {
        transactionFilterFragment.mBinding!!.data!!.isReqToShowDatePicket = true
        println(transactionFilterFragment.mBinding!!.data!!.filter_date)
        if (!transactionFilterFragment.mBinding!!.data!!.filter_date.equals("")) {
            var yearMonthDat = transactionFilterFragment.mBinding!!.data!!.filter_date.split("-")
            transactionFilterFragment.mBinding!!.data!!.year = yearMonthDat[0]
            transactionFilterFragment.mBinding!!.data!!.month = yearMonthDat[1]
            transactionFilterFragment.mBinding!!.data!!.date = yearMonthDat[2]
        }
    }

    /**
     * Method is called when we click on submit button after selecting filter date.
     * Set isReqToShowDatePicket value false so datapicker will be gone.
     * Set filter_date value so that date will be shown in textView.
     * @author Mobikul Team
     */
    fun onClickDatPicketSubmit(view:DatePicker) {
        transactionFilterFragment.mBinding!!.data!!.isReqToShowDatePicket = false
        val formatter = DecimalFormat("00")
        println(view.year.toString()+"-"+formatter.format(view.month+1)+"-"+formatter.format(view.dayOfMonth+1))
        transactionFilterFragment.mBinding!!.data!!.filter_date = view.year.toString()+"-"+formatter.format(view.month+1)+"-"+formatter.format(view.dayOfMonth)
    }

    /**
     * Method is used to reset all filter option and call TransactionFilterInterface method to call transaction api again.
     * @author Mobikul Team
     * @see TransactionFilterInterface
     * @see BaseActivity
     * @see TransactionRequest
     */
    fun onClickResetButton() {
        transactionFilterFragment.mBinding!!.data = TransactionRequest()
        (context as TransactionFilterInterface).filterData(transactionRequest = transactionFilterFragment.mBinding!!.data!!)
        (context as BaseActivity).supportFragmentManager.popBackStackImmediate()
    }

    /**
     * Method is used to call TransactionFilterInterface method to call transaction api for applied filter.
     * @author Mobikul Team
     * @see TransactionFilterInterface
     * @see BaseActivity
     * @see TransactionRequest
     */
    fun onClickApplyButton() {
        transactionFilterFragment.mBinding?.let {
            (context as TransactionFilterInterface).filterData(transactionRequest = transactionFilterFragment.mBinding!!.data!!)
            (context as BaseActivity).supportFragmentManager.popBackStackImmediate()
        }
    }

}