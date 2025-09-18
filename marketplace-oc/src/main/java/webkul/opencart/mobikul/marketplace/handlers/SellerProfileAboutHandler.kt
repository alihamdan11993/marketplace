package webkul.opencart.mobikul.marketplace.handlers

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.EditText
import android.widget.TextView
import kotlinx.android.synthetic.main.custom_review_dialog_mp.*

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.marketplace.databinding.ContactUsBinding
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.model.sellerprofilemodel.SellerProfile
import webkul.opencart.mobikul.model.sellerwritereviewmodel.SellerWriteAReview
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.MakeToast
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.marketplace.callback.GetSellerId
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.marketplace.SellerReviewAction
import webkul.opencart.mobikul.marketplace.activity.SellerReviewsActivity
import webkul.opencart.mobikul.marketplace.databinding.ItemSellerReviewDynamicRatingBinding
import webkul.opencart.mobikul.marketplace.model.sellerReview.SellerReviewField
import webkul.opencart.mobikul.model.sellerprofilemodel.Feedback


class SellerProfileAboutHandler(private val mContext: Context) : GetSellerId {
    private var dialog: Dialog? = null
    private val currentRating = arrayOf<String>("","","")
    private var writeAReviewCallback: Callback<SellerWriteAReview>? = null
    private var reviewDynamicField: Callback<SellerReviewField>? = null
    private var sellerId: String? = null

    fun onClickWriteReview(view: View, sellerProfile: SellerProfile) {
        //(mContext as webkul.opencart.mobikul.marketplace.SellerProfile).addSellerReview()
        SellerReviewAction(mContext, sellerId!!).addSellerReview()
/*
        if (AppSharedPreference.isLogin(mContext)) {
            reviewDynamicField = object : Callback<SellerReviewField> {
                override fun onResponse(call: Call<SellerReviewField>, response: Response<SellerReviewField>) {
                    SweetAlertBox.dissmissSweetAlertBox()
                    dialog = Dialog(mContext)
                    dialog!!.requestWindowFeature(Window.FEATURE_NO_TITLE)
                    dialog!!.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE or WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
                    dialog!!.setContentView(R.layout.custom_review_dialog_mp)
                    dialog!!.show()
                    response.body()?.let {
                        for (item in it.listField) {
                            if (item.field_status.equals("1")) {
                                val ratingView = ItemSellerReviewDynamicRatingBinding.inflate(LayoutInflater.from(mContext))
                                ratingView.tvFieldName.setText(item.field_name)
                                ratingView.rating.tag = item.field_id
                                dialog!!.llReviewDynamicField.addView(ratingView.root)
                            }
                        }
                    }
                    val cancel = dialog!!.findViewById(R.id.btn_cancel) as TextView
                    dialog!!.setTitle(null)
                    cancel.setOnClickListener(object : View.OnClickListener {
                        override fun onClick(v: View) {
                            dialog!!.dismiss()
                        }
                    })
                    val apply = dialog!!.findViewById(R.id.btn_apply) as TextView
                    apply.setOnClickListener(object : View.OnClickListener {

                        override fun onClick(v: View) {
                            onReviewSubmit(dialog)
                        }
                    })

                }
                override fun onFailure(call: Call<SellerReviewField>, t: Throwable) {
                    SweetAlertBox.dissmissSweetAlertBox()
                }
            }
            ApiCallback.getSellerReviewDynamicFieldCall(mContext, RetrofitCustomCallback(reviewDynamicField, mContext))

        } else {
            val alert = AlertDialog.Builder(mContext)
            alert.setNegativeButton(mContext.getResources().getString(android.R.string.ok), object : DialogInterface.OnClickListener {
                override fun onClick(dialog: DialogInterface, which: Int) {
                    dialog.dismiss()
                }
            })
            alert.setMessage(mContext.getResources().getString(R.string.you_are_not_logged_in_please_login_to_continue)).show()
        }*/
    }

    fun onClickSellerReview(view: View, list: List<Feedback>) {
        SellerReviewsActivity.openSellerReviewsActivity(mContext, list as ArrayList<Feedback>)
    }

    fun onReviewSubmit(dialog: Dialog?) {
        val userNameET = dialog!!.findViewById(R.id.user_name) as EditText
        val userName = userNameET.getText().toString().trim()
        val cmtET = dialog!!.findViewById(R.id.cmt) as EditText
        val cmt = cmtET.getText().toString().trim()

        var isFormValidated = true
        if (userName == "") {
            userNameET.requestFocus()
            userNameET.setError(mContext.getString(R.string.name) + " " + mContext.getResources().getString(R.string.is_require_text))
            isFormValidated = false
        } else if (cmt == "") {
            cmtET.requestFocus()
            cmtET.setError(mContext.getString(R.string.comment) + " " + mContext.getResources().getString(R.string.is_require_text))
            isFormValidated = false
        } else if (cmt.length < 25) {
            cmtET.requestFocus()
            cmtET.setError(mContext.getResources().getString(R.string.review_text_must_be_between_25_and_1000_characters_))
            isFormValidated = false
        }
        if (isFormValidated) {
            submitYourReview(dialog, userName, cmt, currentRating)
        }
    }

    private fun submitYourReview(dialog: Dialog, username: String, cmt: String, rating: Array<String>) {
        writeAReviewCallback = object : Callback<SellerWriteAReview> {
            override fun onResponse(call: Call<SellerWriteAReview>, response: Response<SellerWriteAReview>) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response.body()?.data != null) {
                    MakeToast().shortToast(mContext, response.body()?.data)
                }
            }

            override fun onFailure(call: Call<SellerWriteAReview>, t: Throwable) {
                SweetAlertBox.dissmissSweetAlertBox()
            }
        }
        if (sellerId != null) {
            SweetAlertBox().showProgressDialog(mContext)
            RetrofitCallback.getSellerWriteAReviewCall(mContext, sellerId!!, username,
                    cmt, rating[0], rating[1], rating[2],
                    RetrofitCustomCallback(writeAReviewCallback, mContext))
            dialog.dismiss()
        }
    }

    fun onClickContactUs() {
        if (AppSharedPreference.isLogin(mContext)) {
            val dialog = Dialog(mContext)
            val binding = ContactUsBinding.inflate(LayoutInflater.from(mContext))
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog.setContentView(binding.getRoot())
            dialog.getWindow()?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            dialog.show()
            binding.submit.setOnClickListener(object : View.OnClickListener {
                override fun onClick(view: View) {
                    if (TextUtils.isEmpty(binding.subject.getText().toString())) {
                        binding.subjectTV.setErrorEnabled(true)
                        binding.subjectTV.setError(mContext.getString(R.string.subject_err))
                    } else if (TextUtils.isEmpty(binding.ask.getText().toString())) {
                        binding.subjectTV.setErrorEnabled(false)
                        binding.askTV.setErrorEnabled(true)
                        binding.askTV.setError(mContext.getString(R.string.ask_err))
                    } else {
                        binding.askTV.setErrorEnabled(false)
                        makeContactCall(binding.subject.getText().toString(),
                                binding.ask.getText().toString(),
                                (mContext as webkul.opencart.mobikul.marketplace.SellerProfile).getIntent().getStringExtra("id")?.toString()?:"")
                        dialog.dismiss()
                    }
                }
            })
        } else {
            val alert = AlertDialog.Builder(mContext)
            alert.setNegativeButton(mContext.getResources().getString(android.R.string.ok), object : DialogInterface.OnClickListener {
                override fun onClick(dialog: DialogInterface, which: Int) {
                    dialog.dismiss()
                }
            })
            alert.setMessage(mContext.getResources().getString(R.string.you_are_not_logged_in_please_login_to_continue)).show()
        }
    }

    private fun makeContactCall(s: String, s1: String, id: String) {
        val callback = object : Callback<BaseModel> {
            override fun onResponse(call: Call<BaseModel>, response: Response<BaseModel>) {
                SweetAlertBox.Companion.dissmissSweetAlertBox()
                MakeToast.Companion.instance.shortToast(mContext, response.body()?.message)
            }

            override fun onFailure(call: Call<BaseModel>, t: Throwable) {
                SweetAlertBox.Companion.dissmissSweetAlertBox()
            }
        }
        SweetAlertBox.instance.showProgressDialog(mContext)
        ApiCallback.contactSeller(mContext, id, s, s1, callback)
    }

    override fun getSellerId(id: String) {
        sellerId = id
    }
}
