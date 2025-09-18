package webkul.opencart.mobikul.marketplace

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.*
import kotlinx.android.synthetic.main.custom_review_dialog_mp.*
import kotlinx.android.synthetic.main.item_seller_review_dynamic_rating.view.*
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.analytics.MobikulApplication
import webkul.opencart.mobikul.marketplace.callback.GetSellerListActionCallBack
import webkul.opencart.mobikul.marketplace.databinding.ItemSellerReviewDynamicRatingBinding
import webkul.opencart.mobikul.marketplace.model.sellerReview.ReviewField
import webkul.opencart.mobikul.marketplace.model.sellerReview.SellerReviewDetailsResponse
import webkul.opencart.mobikul.marketplace.model.sellerReview.SellerReviewField
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.SweetAlertBox
import java.util.*

class SellerReviewAction(var context: Context, var idSellerId: String = "0", var getSellerListActionCallBack: GetSellerListActionCallBack?= null) {

    /**
     * Method is called to show seller-review-alert to add the review.
     * This method is used to get dynamic field of review alert.
     * After getting data from server, this method calls showReviewAlert method as pass dynamic field values.
     * @author Mobikul Team
     * @see ApiCallback
     * @see SweetAlertBox
     * @see SellerReviewField
     * @see RetrofitCustomCallback
     */
    fun addSellerReview() {
        if (AppSharedPreference.isLogin(context)) {
            var reviewDynamicField = object : Callback<SellerReviewField> {
                override fun onResponse(call: Call<SellerReviewField>, response: Response<SellerReviewField>) {
                    SweetAlertBox.dissmissSweetAlertBox()
                    response.body()?.let {
                        showReviewAlert(listField = it.listField)
                    }
                }
                override fun onFailure(call: Call<SellerReviewField>, t: Throwable) {
                    SweetAlertBox.dissmissSweetAlertBox()
                }
            }
            ApiCallback.getSellerReviewDynamicFieldCall(context, RetrofitCustomCallback(reviewDynamicField, context))
        } else {
            val alert = AlertDialog.Builder(context)
            alert.setNegativeButton(context.getResources().getString(android.R.string.cancel), object : DialogInterface.OnClickListener {
                override fun onClick(dialog: DialogInterface, which: Int) {
                    dialog.dismiss()
                }
            })
            alert.setPositiveButton(context.getResources().getString(android.R.string.ok), object : DialogInterface.OnClickListener {
                override fun onClick(dialog: DialogInterface, which: Int) {
                    dialog.dismiss()
                    dialog.dismiss()
                    val intent = Intent(context, ((context as Activity).application as MobikulApplication).getMainActivity())
                    intent.putExtra("add_profile_fragment", true)
                    context.startActivity(intent)
                }
            })
            alert.setMessage(context.getResources().getString(R.string.you_are_not_logged_in_please_login_to_continue))
            val alertBox = alert.create()
            alertBox.show()

            val negButton: Button = (alertBox as AlertDialog).getButton(DialogInterface.BUTTON_NEGATIVE)
            val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(20, 0, 20, 0)
            negButton.setLayoutParams(params)
        }

    }

    /**
     * Method is called to show seller-review-alert to edit the review.
     * Method is used to get review data from the server and then calls showReviewAlert to show alert dialog with filled data.
     * @author Mobikul Team
     * @see ApiCallback
     * @see SellerReviewDetailsResponse
     * @see RetrofitCustomCallback
     */
    fun editSellerReview(reviewId: String?) {
        reviewId?.let {
            val reviewIdCallBack = object : Callback<SellerReviewDetailsResponse> {
                override fun onResponse(call: Call<SellerReviewDetailsResponse>, response: Response<SellerReviewDetailsResponse>) {
                    response.body()?.let {
                        showReviewAlert(it, listField = it.listField)
                    }
                }
                override fun onFailure(call: Call<SellerReviewDetailsResponse>, t: Throwable) {
                }
            }
            ApiCallback.getReviewDetails(context, it, RetrofitCustomCallback(reviewIdCallBack, context))

        }
    }

    /**
     * Method is used to call edit or add review api.
     * First validate the alert review data and then call apis.
     * After getting successful response from server side, call callback method to update previous called view.
     * @author Mobikul Team
     * @param dialog
     * @see BaseModel
     * @see ApiCallback
     */
    private fun onSubmitReview(dialog: Dialog) {
        val userNameET = dialog.findViewById<EditText>(R.id.user_name)
        val cmtET = dialog.findViewById<EditText>(R.id.cmt)

        var isFormValidated = true
        if (userNameET.text.toString().trim().equals("")){
            userNameET.error = context.getString(R.string.name) + " " + context.resources.getString(R.string.is_require_text)
            isFormValidated = false
            userNameET.requestFocus()
            return
        }
        if (cmtET.text.toString().trim().equals("")){
            cmtET.error = context.getString(R.string.comment) + " " + context.resources.getString(R.string.is_require_text)
            isFormValidated = false
            cmtET.requestFocus()
            return
        } else if (cmtET.text.toString().trim().length < 25) {
            cmtET.error = context.getString(R.string.warning_enter_review_text)
            isFormValidated = false
            cmtET.requestFocus()
            return
        }
        if (isFormValidated) {
            var jsonObject = JSONObject()
            for (i in 0..(dialog.llReviewDynamicField.childCount-1)) {
                try {
                    var view = dialog.llReviewDynamicField.getChildAt(i)
                    if (view.rating.rating == null || view.rating.rating.toString().equals("") || view.rating.rating.toString().equals("0.0")) {
                        MakeToast.instance.shortToast(context, context.resources.getString(R.string.please_select_one_of_each_of_the_ratings))
                        webkul.opencart.mobikul.helper.Utils.objectAnimator((view))
                        return
                    }
                    jsonObject.put(view.rating.tag.toString(), view.rating.rating.toString())
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }
            }
            var callWriteReviewApi = object : Callback<BaseModel> {
                override fun onFailure(call: Call<BaseModel>, t: Throwable) {
                    SweetAlertBox.dissmissSweetAlertBox()
                    dialog.dismiss()
                }

                override fun onResponse(call: Call<BaseModel>, response: Response<BaseModel>) {
                    SweetAlertBox.dissmissSweetAlertBox()
                    dialog.dismiss()
                    Toast.makeText(context, response.body()!!.message, Toast.LENGTH_SHORT).show()
                    getSellerListActionCallBack?.let {
                        it.updateREviewList()
                    }
                }
            }
            SweetAlertBox().showProgressDialog(context)
            if (dialog.btn_apply.getTag() != null) {
                ApiCallback.editSellerReview(context, callWriteReviewApi, dialog.btn_apply.tag.toString(),
                        userNameET.text.toString().trim(), cmtET.text.toString(), jsonObject, dialog.spinnerStatus.selectedItemPosition.toString())
            } else {
                ApiCallback.writeSellerReview(context, callWriteReviewApi, idSellerId,
                        userNameET.text.toString().trim(), cmtET.text.toString(), jsonObject)
            }
        }

    }

    /**
     * Method is used to show alert dialog for review.
     * You can call this method for both add review and edit review functionality.
     * @param sellerReviewDetailsResp review details which you want to edit. It can be null if you call this method for add review.
     * @param listField review dynamic field list
     * @author Mobikul Team
     * @see SellerReviewDetailsResponse
     * @see ReviewField
     * @see ItemSellerReviewDynamicRatingBinding
     */
    private fun showReviewAlert(sellerReviewDetailsResp: SellerReviewDetailsResponse?= null, listField: ArrayList<ReviewField>) {
        var dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.getWindow()?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE or WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        dialog.setContentView(R.layout.custom_review_dialog_mp)
        dialog.show()
        sellerReviewDetailsResp?.let {
            dialog.user_name.setText(it.customer_name)
            dialog.cmt.setText(it.text)
            dialog.btn_apply.tag = it.customer_id.toString()

            dialog.status.visibility = View.VISIBLE
            dialog.spinnerStatus.visibility = View.VISIBLE

            var arrayList = ArrayList<String>()
            arrayList.add(context.resources.getString(R.string.disable))
            arrayList.add(context.resources.getString(R.string.enable))
            dialog.spinnerStatus.adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, arrayList)
            if (it.status.equals("0")) {
                dialog.spinnerStatus.setSelection(0)
            } else {
                dialog.spinnerStatus.setSelection(1)
            }
        }
        for (item in listField) {
            if (item.field_status.equals("1")) {
                val ratingView = ItemSellerReviewDynamicRatingBinding.inflate(LayoutInflater.from(context))
                ratingView.tvFieldName.setText(item.field_name)
                ratingView.rating.tag = item.field_id
                item.field_value?.let {
                    ratingView.rating.rating = it.toFloat()
                }
                dialog.llReviewDynamicField.addView(ratingView.root)
            }
        }
        val cancel = dialog.findViewById(R.id.btn_cancel) as TextView
        dialog.setTitle(null)
        cancel.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View) {
                dialog.dismiss()
            }
        })
        val apply = dialog.findViewById(R.id.btn_apply) as TextView
        apply.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View) {
                onSubmitReview(dialog)
            }
        })
    }


}