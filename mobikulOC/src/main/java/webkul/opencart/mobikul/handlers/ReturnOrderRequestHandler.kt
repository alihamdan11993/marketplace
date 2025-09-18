package webkul.opencart.mobikul.handlers

import android.app.Activity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.utils.Validation
import webkul.opencart.mobikul.databinding.ActivityReturnOrderRequestBinding
import webkul.opencart.mobikul.helper.Utils

class ReturnOrderRequestHandler(val mContext: Activity, val product_id: String, val returnOrderBinding: ActivityReturnOrderRequestBinding) {

    fun onClickSubmit() {
        val firstName: String = returnOrderBinding.fname.text.toString()
        val lastName: String = returnOrderBinding.lname.text.toString()
        val email: String = returnOrderBinding.email.text.toString()
        val telephone: String = returnOrderBinding.telephone.text.toString()
        val orderId: String = returnOrderBinding.orderId.text.toString()
        val dateOrder: String = returnOrderBinding.dateAdded.text.toString()
        val productName: String = returnOrderBinding.productName.text.toString()
        val model: String = returnOrderBinding.productCode.text.toString()
        val quantity: String = returnOrderBinding.productQty.text.toString()
        var returnReasonId: String = ""
        if (returnOrderBinding.reason.getTag() != null) {
            returnReasonId = returnOrderBinding.reason.getTag().toString()
        }

        val opened: String = if (returnOrderBinding.yes.isChecked) {
            "1"
        } else {
            "0"
        }
        val comment: String = returnOrderBinding.comment.text.toString()
        if (firstName.trim() == "") {
            returnOrderBinding.fname.requestFocus()
            returnOrderBinding.fname.setError(mContext.getString(R.string.fname_is_required))
        } else if (lastName.trim() == "") {
            returnOrderBinding.lname.requestFocus()
            returnOrderBinding.lname.setError(mContext.getString(R.string.lname_is_required))
        } else if (email.trim() == "") {
            returnOrderBinding.email.requestFocus()
            returnOrderBinding.email.setError(mContext.getString(R.string.email_is_required))
        } else if (!Validation.isEmailValid(email)) {
            returnOrderBinding.email.requestFocus()
            returnOrderBinding.email.setError(mContext.getString(R.string.enter_valid_email))
        } else if (!(telephone.trim().length > 3 && telephone.trim().length < 32)) {
            returnOrderBinding!!.telephone.requestFocus()
            returnOrderBinding!!.telephone.setError(mContext.resources.getString(R.string.number_error))
        } else if (orderId.trim().equals("")) {
            returnOrderBinding!!.orderId.requestFocus()
            returnOrderBinding!!.orderId.setError(mContext.resources.getString(R.string.enter_valid_order_id))
        } else if (productName.trim().equals("")) {
            returnOrderBinding!!.productName.requestFocus()
            returnOrderBinding!!.productName.setError(mContext.resources.getString(R.string.product_name_req))
        } else if (model.trim().equals("")) {
            returnOrderBinding!!.productCode.requestFocus()
            returnOrderBinding!!.productCode.setError(mContext.resources.getString(R.string.product_code_req ))
        } else {
            val callback = object : Callback<BaseModel> {
                override fun onFailure(call: Call<BaseModel>?, t: Throwable?) {
                    SweetAlertBox.dissmissSweetAlertBox()
                }

                override fun onResponse(call: Call<BaseModel>?, response: Response<BaseModel>?) {
                    SweetAlertBox.dissmissSweetAlertBox()
                    if (response!!.body()!!.error != 1) {
                        SweetAlertBox().showPopUp(mContext, mContext.getString(R.string.ok), response.body()!!.message, mContext.resources.getString(R.string.prod_return), false)
                    }
                }
            }
            SweetAlertBox().showProgressDialog(mContext)
            RetrofitCallback.addReturnDataRequest(mContext, product_id, firstName, lastName, email, telephone, orderId,
                    dateOrder, productName, model, quantity, returnReasonId, opened, comment, RetrofitCustomCallback(callback, mContext))

        }

    }

}