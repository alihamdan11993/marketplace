package webkul.opencart.mobikul.marketplace.addProduct.handler

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.marketplace.addProduct.activity.Discount
import webkul.opencart.mobikul.marketplace.addProduct.activity.Images
import webkul.opencart.mobikul.marketplace.addProduct.model.discountrequestmodel.DiscountReqModel
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.SweetAlertBox

/**
 * Webkul Software. *
 *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class DiscountHandler(val mContext: Context, val modelList: ArrayList<DiscountReqModel>?) {

    fun onClickSubmit() {
        val callback = object : Callback<BaseModel> {
            override fun onFailure(call: Call<BaseModel>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<BaseModel>?, response: Response<BaseModel>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response?.body()?.error != 1 && !Discount.IS_SPECIAL) {
                    if (AppSharedPreference.addProductSpecialStatus(mContext)) {
                        //val intent = Intent(mContext, Discount::class.java)
                        //intent.putExtra("Special", "special")
                        //mContext.startActivity(intent)
                        mContext as Activity
                        mContext.finish()
                    } else {
                        if (AppSharedPreference.addProductImagesStatus(mContext)) {
                            //mContext.startActivity(Intent(mContext, Images::class.java))
                            mContext as Activity
                            mContext.finish()
                        } else {
                            mContext as Activity
                            mContext.finish()
                        }
                    }
                } else {
                    mContext as Activity
                    mContext.finish()
                    //mContext.startActivity(Intent(mContext, Images::class.java))
                }
            }
        }
//        if (modelList?.size != 0) {
        for (i in modelList!!.indices) {
            Log.d("DiscountHandler", "--------->" + modelList.get(i).customerGroupId + "----------->" + modelList.get(i).dateStarted)
        }
        SweetAlertBox.instance.showProgressDialog(mContext)
        if (!Discount.IS_SPECIAL) {
            ApiCallback.setProductDiscountData(mContext, Discount.FUNCTION, prepareRequestArray(), RetrofitCustomCallback(callback, mContext))
        } else {
            ApiCallback.setProductSpecialData(mContext, Discount.SPECIAL_FUNCTION, prepareRequestArray(), RetrofitCustomCallback(callback, mContext))
        }
//        } else {
//            if (!Discount.IS_SPECIAL && AppSharedPreference.addProductSpecialStatus(mContext)) {
//                val intent = Intent(mContext, Discount::class.java)
//                intent.putExtra("Special", "special")
//                mContext.startActivity(intent)
//            }else{
//                if (AppSharedPreference.addProductImagesStatus(mContext)) {
//                    mContext.startActivity(Intent(mContext, Images::class.java))
//                }
//            }
//        }
    }

    private fun prepareRequestArray(): JSONArray? {
        val obj = JSONArray()
        modelList?.map {
            val jsonObject = JSONObject()
            jsonObject.put("customer_group_id", it.customerGroupId)
            if (!Discount.IS_SPECIAL) {
                jsonObject.put("quantity", it.quantity)
            }
            jsonObject.put("priority", it.priority)
            jsonObject.put("price", it.price)
            jsonObject.put("date_start", it.dateStarted)
            jsonObject.put("date_end", it.dateEnd)
            obj.put(jsonObject)
        }
        println(" JSON DATA === " + obj)
        return obj
    }
}
