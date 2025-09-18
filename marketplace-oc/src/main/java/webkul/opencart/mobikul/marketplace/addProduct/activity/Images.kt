package webkul.opencart.mobikul.marketplace.addProduct.activity

import android.Manifest
import android.app.Activity
import android.content.Intent
import androidx.databinding.DataBindingUtil
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import com.google.android.material.bottomsheet.BottomSheetDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.appcompat.widget.Toolbar
import android.view.LayoutInflater
import android.view.Menu
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.drawable.GlideDrawable
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.marketplace.addProduct.handler.ImagesHandler
import webkul.opencart.mobikul.marketplace.addProduct.model.imagesmodel.GetImageData
import webkul.opencart.mobikul.marketplace.addProduct.model.imagesmodel.ProductImage
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.helper.Utils
import webkul.opencart.mobikul.model.fileupload.FileUpload
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference
import webkul.opencart.mobikul.utils.SweetAlertBox
import webkul.opencart.mobikul.ViewProductSimple
import webkul.opencart.mobikul.marketplace.BuildConfig
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.marketplace.databinding.ActivityImagesBinding
import webkul.opencart.mobikul.marketplace.databinding.AddProductBottomSheetBinding
import webkul.opencart.mobikul.marketplace.databinding.AddProductImagesLayoutBinding
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class Images : BaseActivity() {
    private lateinit var imagesBinding: ActivityImagesBinding
    private lateinit var getImage: GetImagesBinding
    private var PRODUCT_ID: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imagesBinding = DataBindingUtil.setContentView(this, R.layout.activity_images)
        imagesBinding.handler = ImagesHandler(this)
        IMAGES_SET = HashSet()
        setToolbar()
        makeApiCall()
        imagesBinding.add.setOnClickListener {
            addSingleImageLayout(null)
        }
    }

    private fun makeApiCall() {
        if (webkul.opencart.mobikul.marketplace.addProduct.helper.Utils.getProductId(this) != "") {
            PRODUCT_ID = webkul.opencart.mobikul.marketplace.addProduct.helper.Utils.getProductId(this)
        }
        val callback = object : Callback<GetImageData> {
            override fun onFailure(call: Call<GetImageData>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
            }

            override fun onResponse(call: Call<GetImageData>?, response: Response<GetImageData>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response!!.body()!!.error == 0) {
                    for (i in 0..response.body()!!.tab!!.images!!.product_images!!.size - 1) {
                        addSingleImageLayout(response!!.body()!!.tab!!.images!!.product_images!!.get(i))
                    }
                } else {
                }
            }
        }
        SweetAlertBox.instance.showProgressDialog(this)
        ApiCallback.getImages(this, FUNCTION, PRODUCT_ID, RetrofitCustomCallback<GetImageData>(callback, this))
    }

    private fun addSingleImageLayout(get: ProductImage?) {
        val singleImageLayoutBinding = AddProductImagesLayoutBinding.inflate(LayoutInflater.from(this))
        IMAGES_SET?.add(singleImageLayoutBinding)
        val params: LinearLayout.LayoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                Utils.deviceScreenWidth / 2)
        singleImageLayoutBinding.img.layoutParams = params
        params.setMargins(8, 8, 8, 8)
        singleImageLayoutBinding.delete.setOnClickListener {
            IMAGES_SET?.remove(singleImageLayoutBinding)
            imagesBinding.imageContainer.removeView(singleImageLayoutBinding.root)
        }

        singleImageLayoutBinding.remove.setOnClickListener {
            singleImageLayoutBinding.img.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.placeholder))
        }

        singleImageLayoutBinding.replace.setOnClickListener {
            singleImageLayoutBinding.img.setTag(null)
            if (webkul.opencart.mobikul.marketplace.addProduct.helper.Utils.checkCameraPermission(this)) {
                showBottomSheet(singleImageLayoutBinding)
            } else {
                ActivityCompat.requestPermissions(this, arrayOf(
                        Manifest.permission.CAMERA,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_EXTERNAL_STORAGE),
                        REQUEST_CODE)
            }
        }

        if (get != null) {
            singleImageLayoutBinding.sortOrder.setText(get!!.sortOrder)
            singleImageLayoutBinding.sortOrder.setTag(get!!.thumgImg)
            if (get!!.thumb != null) {
//                singleImageLayoutBinding.img.setTag(get!!.thumgImg)
                Glide.with(this)
                        .load(get!!.thumb).placeholder(R.drawable.placeholder)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)
                        .listener(object : RequestListener<String, GlideDrawable> {
                            override fun onException(e: Exception, model: String, target: Target<GlideDrawable>, isFirstResource: Boolean): Boolean {
                                return false
                            }

                            override fun onResourceReady(resource: GlideDrawable, model: String, target: Target<GlideDrawable>, isFromMemoryCache: Boolean, isFirstResource: Boolean): Boolean {
                                return false
                            }
                        })
                        .dontAnimate()
                        .skipMemoryCache(true)
                        .into(singleImageLayoutBinding.img)
            } else {
//                singleImageLayoutBinding.img.setTag("")
                Glide.with(this)
                        .load("").placeholder(R.drawable.placeholder)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)
                        .listener(object : RequestListener<String, GlideDrawable> {
                            override fun onException(e: Exception, model: String, target: Target<GlideDrawable>, isFirstResource: Boolean): Boolean {
                                return false
                            }

                            override fun onResourceReady(resource: GlideDrawable, model: String, target: Target<GlideDrawable>, isFromMemoryCache: Boolean, isFirstResource: Boolean): Boolean {
                                return false
                            }
                        })
                        .dontAnimate()
                        .skipMemoryCache(true)
                        .into(singleImageLayoutBinding.img)
            }
        }
        imagesBinding.imageContainer.addView(singleImageLayoutBinding.root)
    }

    var mFileUri: Uri? = null
    private fun showBottomSheet(singleImageLayoutBinding: AddProductImagesLayoutBinding) {
        val bottomSheet = BottomSheetDialog(this)
        val bottomSheetBinding = AddProductBottomSheetBinding.inflate(LayoutInflater.from(this))
        getImage = object : GetImagesBinding {
            override fun getImageBinding(): AddProductImagesLayoutBinding {
                return singleImageLayoutBinding
            }
        }
        bottomSheetBinding.gallery.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI)
            startActivityForResult(intent, GALLERY_RESULT)
            bottomSheet.dismiss()
        }
        bottomSheetBinding.camera.setOnClickListener {

            val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            if (cameraIntent.resolveActivity(packageManager) != null) {
                val file: File? = createImageFile()
                if (file != null) {
                    file.also {
                        mFileUri = FileProvider.getUriForFile(this, packageName, it)
                        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, mFileUri)
                        startActivityForResult(cameraIntent, CAMERA_REQUEST)
                    }
                }
            }
            bottomSheet.dismiss()
        }
        bottomSheet.setContentView(bottomSheetBinding.root)
        bottomSheet.show()
    }

    private fun uploadImageToServer(dataImagePath: String?, img: ImageView) {
        val f = File(dataImagePath!!)
        val uri = Uri.fromFile(f)
        val reqfile = RequestBody.create(MediaType.parse(ViewProductSimple.getMimeType(uri.toString())), f)
        val dataFragmentBody = MultipartBody.Part.createFormData("file", f.name, reqfile)
        val dataFramentName = RequestBody.create(MediaType.parse(ViewProductSimple.getMimeType(uri.toString())),
                "Upload File Description")
        val dataFramentName1 = RequestBody.create(okhttp3.MediaType.parse("text/plain"), AppSharedPreference.getWkToken(this,
                Constant.CUSTOMER_SHARED_PREFERENCE_NAME));
        SweetAlertBox().showProgressDialog(this)
        ApiCallback.getMultipartFileNew(this, dataFramentName, dataFramentName1, dataFragmentBody, object : Callback<FileUpload> {
            override fun onResponse(call: Call<FileUpload>, response: Response<FileUpload>) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response.body() != null&&response.body()?.error!=1) {
                    img.setTag(dataImagePath)
                } else {
                    IMAGES_SET?.remove( getImage.getImageBinding())
                    imagesBinding.imageContainer.removeView( getImage.getImageBinding().root)
                    Toast.makeText(this@Images,response.body()?.message,Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<FileUpload>, t: Throwable) {
                SweetAlertBox.dissmissSweetAlertBox()
            }
        })
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == GALLERY_RESULT && resultCode == Activity.RESULT_OK) {
            val selectedImage = data?.getData()
            Glide.with(this)
                    .load(selectedImage)
                    .into(getImage.getImageBinding().img)
            uploadImageToServer(selectedImage?.let { webkul.opencart.mobikul.marketplace.addProduct.helper.Utils.getPath(this, it) }, getImage.getImageBinding().img)
        }

        if (requestCode == CAMERA_REQUEST && resultCode == Activity.RESULT_OK) {
            if (mFileUri != null) {
                Glide.with(this)
                        .load(currentPhotoPath)
                        .into(getImage.getImageBinding().img)
                uploadImageToServer(currentPhotoPath, getImage.getImageBinding().img)
            }
        }
    }

    var currentPhotoPath: String? = null

    @Throws(IOException::class)
    private fun createImageFile(): File {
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


    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        return true
    }

    private fun setToolbar() {
        val toolbar = imagesBinding.toolbar!!.findViewById<Toolbar>(R.id.toolbar)
        val title = imagesBinding.toolbar!!.findViewById<TextView>(R.id.title)
        title.setText(R.string.images)
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setDisplayShowHomeEnabled(true)
        }
    }

    companion object {
        val FUNCTION: String = "images"
        const val CAMERA_REQUEST = 213
        const val GALLERY_RESULT = 321
        const val REQUEST_CODE: Int = 324
        var IMAGES_SET: HashSet<AddProductImagesLayoutBinding>? = null
    }

    interface GetImagesBinding {
        fun getImageBinding(): AddProductImagesLayoutBinding
    }
}
