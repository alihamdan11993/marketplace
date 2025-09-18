package webkul.opencart.mobikul.marketplace.addProduct.handler

import android.content.Context
import android.content.Intent
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.addProduct.activity.AddProduct
import webkul.opencart.mobikul.marketplace.addProduct.activity.Images
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.marketplace.databinding.AddProductImagesLayoutBinding
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */

class ImagesHandler(val mContext: Context) {

    fun onClickSubmit() {
//        if (Images.IMAGES_SET != null && Images.IMAGES_SET!!.size != 0) {
        val callback = object : Callback<BaseModel> {
            override fun onFailure(call: Call<BaseModel>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<BaseModel>?, response: Response<BaseModel>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response?.body()?.error != 1) {
                    (mContext as BaseActivity).finish()
                    //mContext.startActivity(Intent(mContext, AddProduct::class.java))
                } else {
                    SweetAlertBox.instance.showErrorPopUp(mContext, mContext.getString(R.string.Error), response!!.body()!!.message)
                }
            }
        }
        SweetAlertBox().showProgressDialog(mContext)
        ApiCallback.setImages(mContext, Images.FUNCTION, getProductImageArray(Images.IMAGES_SET!!),
                RetrofitCustomCallback(callback, mContext))
//        } else {
//            mContext.startActivity(Intent(mContext, AddProduct::class.java))
//        }
    }

    private fun getProductImageArray(imageS_SET: HashSet<AddProductImagesLayoutBinding>): JSONArray? {
        val array = JSONArray()
        for (obj in imageS_SET.toArray()) {
            val binding = obj as AddProductImagesLayoutBinding
            val jsonObject = JSONObject()
            var image = if (binding.img.getTag() != null) binding.img.getTag() else ""
            if (image.toString().contains("com.bumptech.glide.request")) {
                binding.sortOrder.getTag()?.let {
                    image = it.toString()
                }
            } else {

            }
            jsonObject.put("image", image)
            jsonObject.put("sort_order", binding.sortOrder.text.toString())
            array.put(jsonObject)
        }
        return array
    }
}
