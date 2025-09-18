package webkul.opencart.mobikul.marketplace.addProduct.activity

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import androidx.databinding.DataBindingUtil
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import androidx.core.content.ContextCompat
import androidx.appcompat.widget.Toolbar
import android.text.TextUtils
import android.util.Log
import android.view.Menu
import android.view.MotionEvent
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import com.bumptech.glide.Glide
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.marketplace.addProduct.helper.GetCalender
import webkul.opencart.mobikul.marketplace.addProduct.callback.GetDateTime
import webkul.opencart.mobikul.marketplace.addProduct.handler.DataHandler
import webkul.opencart.mobikul.marketplace.addProduct.helper.Utils
import webkul.opencart.mobikul.marketplace.addProduct.model.datamodel.*
import webkul.opencart.mobikul.marketplace.addProduct.model.datamodel.Data
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.model.fileupload.FileUpload
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.ViewProductSimple
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.marketplace.databinding.ActivityDataBinding
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class Data : BaseActivity() {
    private lateinit var mDatabinding: ActivityDataBinding
    private var PRODUCT_ID: String? = null
    var status: Int? = 1


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mDatabinding = DataBindingUtil.setContentView(this, R.layout.activity_data)
        mDatabinding.handler = DataHandler(this, mDatabinding)
        setCompoundDrawable()
        setToolbar()
        makeApiCall()
        mDatabinding.deleteImg.setOnClickListener {
            mDatabinding.image.background = null
            mDatabinding.image.setImageResource(R.drawable.placeholder)
            mDatabinding.tapToUpload.tag = ""
        }
    }

    private fun makeApiCall() {
        if (Utils.getProductId(this) != "") {
            PRODUCT_ID = Utils.getProductId(this)
        }

        val callback = object : Callback<Data> {
            override fun onFailure(call: Call<Data>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<Data>?, response: Response<Data>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response!!.body()!!.error != 1) {
                    data = response.body()!!.tab!!.data
                    mDatabinding.data = data
                    mDatabinding.tapToUpload.tag = data?.image
                    setSpinnerData(response.body()!!.tab!!.data)
                } else {
                    SweetAlertBox.instance.showErrorPopUp(this@Data, resources.getString(R.string.Error), response.body()!!.message)
                }
            }
        }

        SweetAlertBox.instance.showProgressDialog(this)
        ApiCallback.addProductGetData(this, FUNCTION, PRODUCT_ID, RetrofitCustomCallback<Data>(callback, this))
    }

    private fun setSpinnerData(data: Data_?) {
        setStatusSpinner()
        setTaxClassData(data?.taxClasses)
        setStockStatus(data?.stockStatuses)
        setOutOfStock(data?.stockStatuses)
        setLengthClass(data?.lengthClasses)
        setWeightClass(data?.weightClasses)
        setShippingRequired()
    }

    private fun setShippingRequired() {
        val spinner = mDatabinding.reqShippingSpinner
        val list = ArrayList<String>()
        list.add(getString(R.string.yes))
        list.add(getString(R.string.no))
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, list)
        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(p0: AdapterView<*>?) {
            }

            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                if (p2 == 0) {
                    data?.shippingRequired = "1"
                } else {
                    data?.shippingRequired = "0"
                }
            }
        }
        if (data?.shipping?.equals("0")?:false) {
            spinner.setSelection(1)
        } else {
            spinner.setSelection(0)
        }
    }

    var currentPhotoPath: String? = null
    var mFileUri: Uri? = null

    @Throws(IOException::class)
    public fun createImageFile(): File {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
        val storageDir: File = getExternalFilesDir(Environment.DIRECTORY_PICTURES)!!
        return File.createTempFile(
                "JPEG_${timeStamp}_", /* prefix */
                ".jpg", /* suffix */
                storageDir /* directory */
        ).apply {
            currentPhotoPath = absolutePath
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == GALLERY_RESULT && resultCode == Activity.RESULT_OK) {
            val selectedImage = data?.getData()
            mDatabinding.tapToUpload.text = getString(R.string.replace)
           /* Glide.with(this)
                    .load(selectedImage)
                    .into(mDatabinding.image)*/
            uploadImageToServer(selectedImage?.let { webkul.opencart.mobikul.marketplace.addProduct.helper.Utils.getPath(this, it) })
        }

        if (requestCode == CAMERA_REQUEST && resultCode == Activity.RESULT_OK) {
            mDatabinding.tapToUpload.text = getString(R.string.replace)
            if (mFileUri != null) {
                /*Glide.with(this)
                        .load(currentPhotoPath)
                        .into(mDatabinding.image)*/
                uploadImageToServer(currentPhotoPath)
            }
        }
    }

    private fun uploadImageToServer(dataImagePath: String?) {
        val f = File(dataImagePath!!)
        val uri = Uri.fromFile(f)
        val reqfile = RequestBody.create(MediaType.parse(ViewProductSimple.getMimeType(uri.toString())), f)
        val dataFragmentBody = MultipartBody.Part.createFormData("file", f.name, reqfile)
        val dataFramentName = RequestBody.create(MediaType.parse(ViewProductSimple.getMimeType(uri.toString())),
                "Upload File Description")
        val dataFramentName1 = RequestBody.create(okhttp3.MediaType.parse("text/plain"),
                AppSharedPreference.getWkToken(this, Constant.CUSTOMER_SHARED_PREFERENCE_NAME));
        SweetAlertBox().showProgressDialog(this)
        ApiCallback.getMultipartFileNew(this, dataFramentName, dataFramentName1, dataFragmentBody, object : Callback<FileUpload> {
            override fun onResponse(call: Call<FileUpload>, response: Response<FileUpload>) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response.body() != null) {
//                    mAdapterList?.imageFileCode = response.body()?.code
                    if (response.body()?.error == 0) {
                        Glide.with(this@Data)
                                .load(dataImagePath)
                                .into(mDatabinding.image)
                        data?.imageFileCode = dataImagePath
                        mDatabinding.tapToUpload.tag = dataImagePath
                    } else {
                        mDatabinding.tapToUpload.tag = ""
                    }
                    Toast.makeText(this@Data, response.body()?.message, Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<FileUpload>, t: Throwable) {
                SweetAlertBox.dissmissSweetAlertBox()
            }
        })
    }

    private fun setWeightClass(weightClasses: List<WeightClass>?) {
        val spinner = mDatabinding.weightClass
        val list = ArrayList<String>()
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, list)
        weightClasses?.map {
            list.add(it.title!!)
        }
        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                data?.weightSpinnerClassId = weightClasses?.get(p2)?.weightClassId
            }
        }
        for (i in 0..weightClasses?.size!! - 1) {
            if (data?.weightClassId == weightClasses[i].weightClassId) {
                spinner?.setSelection(i)
            }
        }
    }

    private fun setLengthClass(lengthClasses: List<LengthClass>?) {
        val spinner = mDatabinding.lengthClass
        val list = ArrayList<String>()
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, list)
        lengthClasses?.map {
            list.add(it.title!!)
        }
        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                data?.lengthSpinnerClassId = lengthClasses?.get(p2)?.lengthClassId
            }
        }

        for (i in 0..list.size - 1) {
            if (data?.lengthClassId != null &&
                    !TextUtils.isEmpty(data!!.lengthClassId?.toString()) &&
                    data!!.lengthClassId!!.equals(lengthClasses?.get(i)!!.lengthClassId)) {
                spinner.setSelection(i)
            }
        }
    }

    private fun setOutOfStock(stockStatuses: List<StockStatus>?) {
        val spinner = mDatabinding.outOfStock
        val list = ArrayList<String>()
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, list)
        stockStatuses?.map {
            list.add(it.name!!)
        }
        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                data?.subtractStockSpinnerClassId = stockStatuses?.get(p2)?.stockStatusId
            }
        }
        for (i in 0..list.size - 1) {
            if (data!!.stockStatusId != null && !TextUtils.isEmpty(data!!.stockStatusId?.toString()) && data!!.stockStatusId!!.equals(stockStatuses?.get(i)!!.stockStatusId)) {
                spinner!!.setSelection(i)
            }
        }
    }

    private fun setStatusSpinner() {
        val spinner = mDatabinding.statusSpinner
        val list = ArrayList<String>()
        list.add(getString(R.string.enable))
        list.add(getString(R.string.disable))
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, list)
        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                if (list.get(p2).equals(getString(R.string.enable))) {
                    status = 1
                } else {
                    status = 0
                }
            }
        }
        if (data!!.status == 1) {
            spinner?.setSelection(0)
        } else {
            spinner?.setSelection(1)
        }
    }

    private fun setStockStatus(stockStatuses: List<StockStatus>?) {
        val spinner = mDatabinding.subStock
        val list = ArrayList<String>()
        list.add(getString(R.string.yes))
        list.add(getString(R.string.no))
        val adapter = ArrayAdapter(this, android.R.layout.simple_expandable_list_item_1, list)
        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                if (p2 == 0) {
                    data?.subtract = "1"
                } else {
                    data?.subtract = "0"
                }
            }
        }
        /*for (i in 0..list.size - 1) {
            if (!TextUtils.isEmpty(data?.stock_status_id.toString()) && data?.stock_status_id!!.equals(stockStatuses?.get(i)!!.stock_status_id)) {
                spinner?.setSelection(i)
            }
        }*/
        if (data?.subtract?.equals("0")?:false) {
            spinner?.setSelection(1)
        } else {
            spinner?.setSelection(0)
        }

    }

    private fun setTaxClassData(taxClasses: List<TaxClass>?) {
        val spinner = mDatabinding.taxClass
        val list = ArrayList<String>()
        var index: Int;
        list.add("None")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, list)
        taxClasses?.map {
            list.add(it.title!!)
        }
        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                if (p2 != 0 /*&& p2 < taxClasses?.size!!*/) {
                    Log.d("DataFIlter", "---pos-->" + p2 + "-------->" + taxClasses?.size)
                    data?.taxSpinnerClassId = taxClasses?.get((p2-1))?.taxClassId  // as none is also added at first pos.
                } else {
                    data?.taxSpinnerClassId = ""
                }
            }
        }

        for (i in 1..list.size - 1) {
            Log.d("IndexData", i?.toString() + "---Size-->" + taxClasses?.size)
            if (data?.taxClassId != null && !TextUtils.isEmpty(data?.taxClassId?.toString()) &&
                    data?.taxClassId?.equals(
                            taxClasses?.get(i - 1)?.taxClassId)!!) {
                spinner?.setSelection(i)
            }
        }

    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setCompoundDrawable() {
        mDatabinding.dateAvailableEdt.setCompoundDrawablesWithIntrinsicBounds(null, null,
                ContextCompat.getDrawable(this, R.drawable.calender), null)
        mDatabinding.dateAvailableEdt.setOnTouchListener { _, event ->
            val right = 2
            if (event.action == MotionEvent.ACTION_UP) {
                if (event.rawX >= (mDatabinding.dateAvailableEdt.right - mDatabinding!!.dateAvailableEdt.compoundDrawables[right].bounds.width())) {
                    GetCalender.getDate(this, Calendar.getInstance(), object : GetDateTime {
                        override fun getCalenderData(date: String) {
                            mDatabinding.dateAvailableEdt.setText(date)
                        }
                    })
                    return@setOnTouchListener true
                }
            }
            return@setOnTouchListener false
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        return true
    }

    private fun setToolbar() {
        val toolbar = mDatabinding.toolbar!!.findViewById<Toolbar>(R.id.toolbar)
        val title = mDatabinding.toolbar!!.findViewById<TextView>(R.id.title)
        title.setText(R.string.data)
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setDisplayShowHomeEnabled(true)
        }
    }

    companion object {
        var UPLOAD: Boolean = false
        const val REQUEST_CODE: Int = 324
        val FUNCTION: String = "data"
        var data: Data_? = null
        const val CAMERA_REQUEST = 213
        const val GALLERY_RESULT = 321
        var FILE_CODE: String? = null
    }
}
