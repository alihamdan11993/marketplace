package webkul.opencart.mobikul.marketplace.addProduct.handler

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.addProduct.activity.Attribute
import webkul.opencart.mobikul.marketplace.addProduct.activity.Option
import webkul.opencart.mobikul.marketplace.addProduct.model.attributemodel.Language
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.marketplace.databinding.AddProductAttributeLayoutBinding
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class AttributeHandler(val mContext: Context, val attributE_SET: HashSet<AddProductAttributeLayoutBinding>?) {
    private var languages: List<Language>? = null
    fun onClickSubmit() {
        if (attributE_SET != null && attributE_SET.size > 0) {
            val callback = object : Callback<BaseModel> {
                override fun onFailure(call: Call<BaseModel>?, t: Throwable?) {
                    SweetAlertBox.dissmissSweetAlertBox()
                }

                override fun onResponse(call: Call<BaseModel>?, response: Response<BaseModel>?) {
                    SweetAlertBox.dissmissSweetAlertBox()
                    if (response?.body()?.error != 1 && AppSharedPreference.addProductOptionsStatus(mContext)) {
                        //val intent = Intent(mContext, Option::class.java)
                       // mContext.startActivity(intent)
                        (mContext as BaseActivity).finish()
                    } else if (!AppSharedPreference.addProductOptionsStatus(mContext)) {
                        mContext as Activity
                        mContext.finish()
                    } else {
                        SweetAlertBox.instance.showErrorPopUp(mContext, mContext.getString(R.string.Error), response!!.body()!!.message)
                    }
                }
            }
            getAttributeDescription()?.let {
                SweetAlertBox.instance.showProgressDialog(mContext)
                ApiCallback.setAttributeData(mContext, Attribute.FUNCTION, it, RetrofitCustomCallback(callback, mContext))
            }

        } else {
            /*if(AppSharedPreference.addProductOptionsStatus(mContext)){
                val intent = Intent(mContext, Option::class.java)
                mContext.startActivity(intent)
            }*/
            (mContext as BaseActivity).finish()
        }
    }

    private fun getAttributeDescription(): JSONArray? {
        val array = JSONArray()
        val objects = attributE_SET?.toArray()
        for (i in objects!!.indices) {
            val obj = JSONObject()
            val layoutBinding: AddProductAttributeLayoutBinding = objects[i] as AddProductAttributeLayoutBinding
            obj.put("name", layoutBinding.attributeName.text)
            if (layoutBinding.attributeName.getTag() != null)
                obj.put("attribute_id", layoutBinding.attributeName.getTag().toString())
            else {
                layoutBinding.attributeName.requestFocus()
                Toast.makeText(mContext, mContext.getString(webkul.opencart.mobikul.marketplace.R.string.valid_attribute_name)
                        , Toast.LENGTH_SHORT).show()
                return null;
            }
            val attrDescriptionObject = JSONObject()
            for (j in 1 until layoutBinding.attributeText.childCount) {
                val attrTextObject = JSONObject()
                val editText: TextView = layoutBinding.attributeText.getChildAt(j) as TextView
                val textView: TextView = layoutBinding.attributeText.getChildAt(j - 1) as TextView
                attrTextObject.put("text", editText.text.toString())
                attrTextObject.put("name", textView.text.toString())
                if (editText.getTag() != null) {
                    attrDescriptionObject.put(editText.getTag().toString(), attrTextObject)
                }
            }
            obj.put("product_attribute_description", attrDescriptionObject)
            array.put(obj)
        }
        println("mAdapterList in attribute ==== " + array)
        return array
    }

    fun setLanguageList(languages: List<Language>) {
        this.languages = languages
    }
}
