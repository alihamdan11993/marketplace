package webkul.opencart.mobikul.marketplace.addProduct.handler

import android.Manifest
import android.animation.ObjectAnimator
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.provider.MediaStore
import com.google.android.material.bottomsheet.BottomSheetDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.FileProvider
import android.text.TextUtils
import android.view.LayoutInflater
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.marketplace.addProduct.activity.Data
import webkul.opencart.mobikul.marketplace.addProduct.activity.Data.Companion.CAMERA_REQUEST
import webkul.opencart.mobikul.marketplace.addProduct.activity.Data.Companion.GALLERY_RESULT
import webkul.opencart.mobikul.marketplace.addProduct.activity.Links
import webkul.opencart.mobikul.marketplace.addProduct.helper.Utils
import webkul.opencart.mobikul.marketplace.addProduct.model.datamodel.Data_
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.marketplace.BuildConfig
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.marketplace.databinding.AddProductBottomSheetBinding
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import webkul.opencart.mobikul.marketplace.databinding.ActivityDataBinding
import java.io.File

class DataHandler(val mContext: Context, val mDatabinding: ActivityDataBinding) {
    private var PRODUCT_ID: String? = null

    fun onClickSubmit(data: Data_) {

        val callback = object : Callback<BaseModel> {

            override fun onFailure(call: Call<BaseModel>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<BaseModel>?, response: Response<BaseModel>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response?.body()?.error != 1 && AppSharedPreference.addProductLinksStatus(mContext)) {
                    //val intent = Intent(mContext, Links::class.java)
                    //mContext.startActivity(intent)
                    (mContext as Activity).finish()

                } else {
                    mContext as Activity
                    mContext.finish()
                }
            }
        }
        if (TextUtils.isEmpty(mDatabinding.modelEt.text)) {
            mDatabinding.modelEt.requestFocus()
            mDatabinding.modelEt.setError(mContext.getString(R.string.model_req))
            ObjectAnimator.ofFloat(mDatabinding.modelEt, "translationX", 0.0f, 25.0f, -25.0f, 25.0f, -25.0f, 15.0f, -15.0f, 6.0f, -6.0f, 0.0f)
                    .setDuration(1400)
                    .start()
        } else if (mDatabinding.modelEt.text.length > 64) {
            mDatabinding.modelEt.requestFocus()
            mDatabinding.modelEt.setError(mContext.getString(R.string.model_req_validaton))
            ObjectAnimator.ofFloat(mDatabinding.modelEt, "translationX", 0.0f, 25.0f, -25.0f, 25.0f, -25.0f, 15.0f, -15.0f, 6.0f, -6.0f, 0.0f)
                    .setDuration(1400)
                    .start()
        } else {
            if (Utils.getProductId(mContext) != "") {
                PRODUCT_ID = Utils.getProductId(mContext)
            } else {
                PRODUCT_ID = ""
            }
            SweetAlertBox.instance.showProgressDialog(mContext)
            ApiCallback.setProductDataTab(mContext,
                    Data.FUNCTION,
                    data.model!!,
                    data.sku.toString(),
                    data.upc.toString(),
                    data.ean.toString(),
                    data.jan.toString(),
                    data.isbn.toString(),
                    data.mpn.toString(),
                    data.location.toString(),
                    "",
                    data.price!!,
                    data.taxSpinnerClassId!!,
                    data.quantity as String,
                    data.minimum.toString(),
                    data.subtract.toString(),
                    data.subtractStockSpinnerClassId!!,
                    data.shippingRequired!!,
                    data.keyword.toString(),
                    mDatabinding.tapToUpload.tag as String,
                    data.dateAvailable.toString(),
                    data.length.toString(),
                    data.width.toString(),
                    data.height.toString(),
                    data.lengthSpinnerClassId!!,
                    data.weight.toString(),
                    data.weightSpinnerClassId!!,
                    data.sortOrder.toString(),
                    (mContext as Data).status!!,
                    RetrofitCustomCallback(callback, mContext))
        }
    }

    fun onClickUploadImage() {
        if (Utils.checkCameraPermission(mContext)) {
            showBottomSheet()
        } else {
            ActivityCompat.requestPermissions(mContext as Data, arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    Manifest.permission.READ_EXTERNAL_STORAGE),
                    Data.REQUEST_CODE)
        }
    }

    private fun showBottomSheet() {
        mContext as Data
        val bottomSheet = BottomSheetDialog(mContext)
        val bottomSheetBinding = AddProductBottomSheetBinding.inflate(LayoutInflater.from(mContext))
        bottomSheetBinding.gallery.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI)
            mContext.startActivityForResult(intent, GALLERY_RESULT)
            bottomSheet.dismiss()
        }

        bottomSheetBinding.camera.setOnClickListener {
            val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            if (cameraIntent.resolveActivity(mContext.packageManager) != null) {
                val file: File? = (mContext as Data).createImageFile()
                if (file != null) {
                    file.also {
                        println(" >>>>>>>>>  "+mContext.packageName)
                        (mContext as Data).mFileUri = FileProvider.getUriForFile(mContext, mContext.packageName, it)
                        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, mContext.mFileUri)
                        mContext.startActivityForResult(cameraIntent, CAMERA_REQUEST)
                    }
                }
            }
            bottomSheet.dismiss()
        }
        bottomSheet.setContentView(bottomSheetBinding.root)
        bottomSheet.show()
    }


}