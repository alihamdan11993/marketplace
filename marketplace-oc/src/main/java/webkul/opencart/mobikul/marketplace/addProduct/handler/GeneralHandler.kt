package webkul.opencart.mobikul.marketplace.addProduct.handler

import android.animation.ObjectAnimator
import android.app.Activity
import android.content.Context
import android.text.TextUtils
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.marketplace.addProduct.activity.General
import webkul.opencart.mobikul.marketplace.addProduct.fragment.GeneralFragment
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.marketplace.databinding.ActivityGeneralBinding
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */

class GeneralHandler(val mContext: Context, val fragmentList: ArrayList<GeneralFragment>?, var mGeneralBinding: ActivityGeneralBinding) {
    private var PRODUCT_ID: String? = null
    fun onClickSaveContinue() {
        val obj = JSONArray()
        prepareRequest(obj, fragmentList)
        val callback = object : Callback<BaseModel> {
            override fun onFailure(call: Call<BaseModel>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<BaseModel>?, response: Response<BaseModel>?) {
                if (response?.body()?.error != 1) {
                    (mContext as Activity).finish()
//                    val intent = Intent(mContext, Data::class.java)
//                    mContext.startActivity(intent)
                } else {
                    Toast.makeText(mContext, response?.body()?.message, Toast.LENGTH_LONG).show()
                }
                SweetAlertBox.dissmissSweetAlertBox()
            }
        }
        if (validation()) {
            SweetAlertBox.instance.showProgressDialog(mContext)
            ApiCallback.setProductGeneralData(mContext/*, PRODUCT_ID*/, General.FUNCTION, obj, RetrofitCustomCallback(callback, mContext))
        }
    }

    private fun validation(): Boolean {
        fragmentList?.map {
            if (TextUtils.isEmpty(it.getBinding().productEdt.text)) {
                (mContext as General).pager?.setCurrentItem(it.pos)
                it.getBinding().productEdt.requestFocus()
                it.getBinding().productEdt.setError(mContext.getString(R.string.product_name_req))
                ObjectAnimator.ofFloat(it.getBinding().productName, "translationX", 0.0f, 25.0f, -25.0f, 25.0f, -25.0f,
                        15.0f, -15.0f, 6.0f, -6.0f, 0.0f)
                        .setDuration(1400)
                        .start()
                return false
            } else if (it.getBinding().productEdt.text.length < 4) {
                (mContext as General).pager?.setCurrentItem(it.pos)
                it.getBinding().productEdt.requestFocus()
                it.getBinding().productEdt.setError(mContext.getString(R.string.product_name_length_validation))
                ObjectAnimator.ofFloat(it.getBinding().productName, "translationX", 0.0f, 25.0f, -25.0f, 25.0f, -25.0f,
                        15.0f, -15.0f, 6.0f, -6.0f, 0.0f)
                        .setDuration(1400)
                        .start()
                return false
            } else if (it.getBinding().productEdt.text.length > 255) {
                (mContext as General).pager?.setCurrentItem(it.pos)
                it.getBinding().productEdt.requestFocus()
                it.getBinding().productEdt.setError(mContext.getString(R.string.product_name_length_validation))
                ObjectAnimator.ofFloat(it.getBinding().productName, "translationX", 0.0f, 25.0f, -25.0f, 25.0f, -25.0f,
                        15.0f, -15.0f, 6.0f, -6.0f, 0.0f)
                        .setDuration(1400)
                        .start()
                return false
            } else if (TextUtils.isEmpty(it.getBinding().data?.metaTagTitle)) {
                (mContext as General).pager?.setCurrentItem(it.pos)
                it.getBinding().metaTagTitle.requestFocus()
                it.getBinding().metaTagTitle.setError(mContext.getString(R.string.meta_tag_title_req))
                ObjectAnimator.ofFloat(it.getBinding().metaTagTitle, "translationX", 0.0f, 25.0f,
                        -25.0f, 25.0f, -25.0f, 15.0f, -15.0f, 6.0f, -6.0f, 0.0f)
                        .setDuration(1400)
                        .start()
                return false
            } else if (it.getBinding().data?.metaTagTitle!!.length > 64) {
                (mContext as General).pager?.setCurrentItem(it.pos)
                it.getBinding().metaTagTitle.requestFocus()
                it.getBinding().metaTagTitle.setError(mContext.getString(R.string.meta_tag_title_length_validation))
                ObjectAnimator.ofFloat(it.getBinding().metaTagTitle, "translationX", 0.0f, 25.0f,
                        -25.0f, 25.0f, -25.0f, 15.0f, -15.0f, 6.0f, -6.0f, 0.0f)
                        .setDuration(1400)
                        .start()
                return false
            }
        }

        return true
    }


    private fun prepareRequest(descriptionArray: JSONArray, fragmentList: ArrayList<GeneralFragment>?) {
        fragmentList?.map {
            val descriptionObject = JSONObject()
            descriptionObject.put("name", it.getBinding().data?.productName?.trim())
            descriptionObject.put("description", it.getBinding().data?.description?.trim())
            descriptionObject.put("meta_title", it.getBinding().data?.metaTagTitle?.trim())
            descriptionObject.put("meta_description", it.getBinding().data?.metaTagKeyDescription?.trim())
            descriptionObject.put("meta_keyword", it.getBinding().data?.metaTagKeywords?.trim())
            descriptionObject.put("tag", it.getBinding().data?.productTag?.trim())
            descriptionObject.put("language_id", it.getBinding().data?.languageId?.trim())
            descriptionArray.put(descriptionObject)
        }
    }
}
