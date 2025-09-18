package webkul.opencart.mobikul.marketplace.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.databinding.FragmentTransactionFilterBinding
import webkul.opencart.mobikul.marketplace.model.transactionInfo.TransactionRequest

class TransactionFilterFragment : Fragment() {

    var mBinding: FragmentTransactionFilterBinding? = null
    var transactionRequest = TransactionRequest()

    /**
     * If you need a function or a property to be tied to a class rather than to instances.
     */
    companion object {
        /**
         * Method is used to get instance of TransactionFilterFragment class.
         * Pass TransactionRequest object to get previous filter data
         * @param data pass TransactionRequest object
         * @author Mobikul Team
         * @see TransactionFilterFragment
         * @see TransactionRequest
         * @return return TransactionFilterFragment class object
         */
        fun getInstance(data: TransactionRequest) : TransactionFilterFragment {
            var obj = TransactionFilterFragment().apply {
                transactionRequest.filter_date = data.filter_date
                transactionRequest.filter_amount = data.filter_amount
                transactionRequest.filter_details = data.filter_details
                transactionRequest.filter_id = data.filter_id
                transactionRequest.wk_token = data.wk_token
            }
            return obj
        }
    }

    /* *******************************************************************
    * *********************** LIFE CYCLE METHOD ***********************
    * *******************************************************************/

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mBinding = FragmentTransactionFilterBinding.inflate(LayoutInflater.from(activity), container, false)
        return mBinding!!.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        try {
            mBinding!!.data = transactionRequest
            mBinding!!.datePickerFilterTransaction = mBinding!!.dpFilterTransaction
            mBinding!!.handler = webkul.opencart.mobikul.marketplace.handlers.TransactionFilterHandler(context as BaseActivity, this)
        } catch (ex:Exception) {
            ex.printStackTrace()
        }
    }

}