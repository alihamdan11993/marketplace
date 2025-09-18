package webkul.opencart.mobikul.marketplace.addProduct.handler

import android.app.Activity
import android.content.Intent
import android.util.Log
import androidx.databinding.DataBindingUtil
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.addProduct.activity.Discount
import webkul.opencart.mobikul.marketplace.addProduct.activity.Option
import webkul.opencart.mobikul.marketplace.addProduct.helper.AddProductConstant
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.marketplace.databinding.AddProductDatetimeOptionBinding
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.marketplace.databinding.AddProductOptionCheckboxLayoutBinding
import webkul.opencart.mobikul.marketplace.databinding.AddProductTextOptionBinding
import webkul.opencart.mobikul.marketplace.databinding.ItemAddProductOptionCheckboxLayoutBinding
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */

class OptionHandler(val mContext: Activity) {

    fun onClickContinue() {
        mContext as Option
//        getProductOptionArray(mContext)
        makeApiCall(getProductOptionArray(mContext))
    }

    private fun getProductOptionArray(mContext: Option): JSONArray {
        val array = JSONArray()
        if (mContext.getCheckboxSets() != null && mContext.getCheckboxSets()?.size != 0) {
            addProductOption(array, mContext.getCheckboxSets()!!)
        }
        if (mContext.getTextSet() != null && mContext.getTextSet()?.size != 0) {
            addTextOption(array, mContext.getTextSet()!!)
        }
        if (mContext.getTimeSet() != null && mContext.getTimeSet()?.size != 0) {
            addTimeOption(array, mContext.getTimeSet()!!)
        }
        println(" Array in option ==== " + array)
        return array
    }

    private fun addTimeOption(array: JSONArray, timeSet: HashSet<AddProductDatetimeOptionBinding>) {
        for (obj in timeSet.toArray()) {
            val binding = obj as AddProductDatetimeOptionBinding
            val type = binding.root.getTag()
            val required = binding.requiredSpinner.getTag().toString()
            var date = ""
            val optionId = binding.optionId.getTag().toString()
            when (binding.root.getTag() as String) {

                AddProductConstant.DATE_TIME -> {
                    date = binding.date.text.toString() + " " + binding.time.text.toString()
                }

                AddProductConstant.TIME -> {
                    date = binding.time.text.toString()
                }

                AddProductConstant.DATE -> {
                    date = binding.date.text.toString()
                }
            }
            val obj = JSONObject()
            obj.put("option_id", optionId)
            obj.put("type", type)
            obj.put("name", binding.mainLinear.getTag(R.string.tag_option_name).toString())
            obj.put("required", required)
            obj.put("option_value", date)
            array.put(obj)
        }
    }

    private fun addTextOption(array: JSONArray, textSet: HashSet<AddProductTextOptionBinding>) {
        for (obj in textSet) {
            val binding = obj as AddProductTextOptionBinding

            val type = binding.root.getTag().toString()
            val required = binding.requiredSpinner.getTag().toString()
            val text = binding.text.text.toString()
            val name = binding.mainLinear.getTag(R.string.tag_option_name).toString()
            val optionId = binding.optionId.getTag().toString()

            val obj = JSONObject()
            obj.put("option_id", optionId)
            obj.put("type", type)
            obj.put("required", required)
            obj.put("name", name)
            obj.put("option_value", text.trim())
            array.put(obj)
        }
    }

    private fun addProductOption(array: JSONArray, checkboxSet: HashSet<ItemAddProductOptionCheckboxLayoutBinding>) {

        for (objItem in checkboxSet.toArray()) {
            val parent = objItem as ItemAddProductOptionCheckboxLayoutBinding
            println(" >>>>>>>>>>>>>  hhhhhh  ")
            val obj = JSONObject()
            array.put(obj)
            val optionArray = JSONArray()
            for (count in 0..(parent.llParentOption.childCount-1)) {
                var childView = parent.llParentOption.getChildAt(count)
                var binding = DataBindingUtil.findBinding<AddProductOptionCheckboxLayoutBinding>(childView)!!
                val type = binding.root.getTag().toString()
                val optionId = binding.optionId.getTag().toString()
                val required = parent.requiredSpinner.getTag().toString()

                println(" >>>>>>>>>>>>  "+optionId)
                val subtract = binding.substockSpinner.getTag().toString()
                val pricePrefix = binding.priceSpinner.getTag().toString()
                val price = binding.price.text.toString()
                val pointPrefix = binding.pointSpinner.getTag().toString()
                val points = binding.points.text.toString()
                val weightPrefix = binding.weightSpinner.getTag().toString()
                val weight = binding.weight.text.toString()
                val quantity = binding.qty.text.toString()
                var optionValueId: String? = null
                if (binding.optionSpinner.getTag() != null)
                    optionValueId = binding.optionSpinner.getTag().toString()
                else {
                    optionValueId = ""
                }
                if (count == 0) {
                    obj.put("type", type)
                    obj.put("option_id", optionId)
                    obj.put("name", binding.mainLinear.getTag().toString())
                    obj.put("required", required)
                    obj.put("product_option_value", optionArray)
                }

                val optionSubObject = JSONObject()
                optionArray.put(optionSubObject)
                optionSubObject.put("option_value_id", optionValueId)
                optionSubObject.put("quantity", quantity)
                optionSubObject.put("subtract", subtract)
                optionSubObject.put("price_prefix", pricePrefix)
                optionSubObject.put("price", price)
                optionSubObject.put("points_prefix", pointPrefix)
                optionSubObject.put("points", points)
                optionSubObject.put("weight_prefix", weightPrefix)
                optionSubObject.put("weight", weight)

                println(array.length().toString()+" >>>>>>>> "+obj)
            }
        }
    }

    private fun makeApiCall(array: JSONArray) {

        val callback = object : Callback<BaseModel> {
            override fun onFailure(call: Call<BaseModel>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<BaseModel>?, response: Response<BaseModel>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response!!.body()!!.error == 0 && AppSharedPreference.addProductDiscountStatus(mContext)) {
                    //mContext.startActivity(Intent(mContext, Discount::class.java))
                    (mContext as BaseActivity).finish()
                } else if (!AppSharedPreference.addProductDiscountStatus(mContext)) {
                    mContext as Activity
                    mContext.finish()
                } else {
                    SweetAlertBox.instance.showErrorPopUp(mContext, mContext.getString(R.string.Error), response!!.body()!!.message)
                }
            }
        }
        Log.d("OptionHandler", "-------->" + array)
        SweetAlertBox.instance.showProgressDialog(mContext)
        ApiCallback.setOptionData(mContext,
                Option.FUNCTION, array, RetrofitCustomCallback(callback, mContext))
    }
}
