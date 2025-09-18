package webkul.opencart.mobikul

import android.content.Context
import androidx.databinding.DataBindingUtil
import android.graphics.Color
import android.net.ConnectivityManager
import android.os.Bundle
import androidx.appcompat.widget.Toolbar
import android.util.Log
import android.view.*
import android.widget.LinearLayout
import android.widget.TextView
import com.bumptech.glide.Glide
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.ArrayList
import webkul.opencart.mobikul.databinding.ActivitySubcategoryBinding
import webkul.opencart.mobikul.helper.Utils
import webkul.opencart.mobikul.helper.setToolbar
import webkul.opencart.mobikul.model.subcategoryModel.Category
import webkul.opencart.mobikul.model.subcategoryModel.SubCategoryModel
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.SweetAlertBox

class Subcategory : BaseActivity() {
    lateinit var mBinding: ActivitySubcategoryBinding
    var mCategories: ArrayList<Category>? = ArrayList()

    override fun onBackPressed() {
        if (supportFragmentManager.backStackEntryCount <= 1) {
            super.onBackPressed()
        }
    }

    override fun isOnline() {
        val conMgr = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        isInternetAvailable = !(netInfo == null || !netInfo.isConnected || !netInfo.isAvailable)
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.action_bell).isVisible = false
        return super.onPrepareOptionsMenu(menu)
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isOnline()
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_subcategory)
        setToolbar(mBinding.toolbar?.findViewById<Toolbar>(R.id.toolbar), intent.extras?.getString("CATEGORY_NAME"), true)
        mBinding.catImage.layoutParams = LinearLayout.LayoutParams(Utils.deviceScreenWidth, Utils.deviceScreenWidth / 2)
        mBinding.catImage.setBackgroundColor(Color.parseColor(intent.getStringExtra("dominant")))
        Glide.with(this).load(intent.getStringExtra("image")).into(mBinding.catImage)
        makeApiCall()
    }


    private fun makeApiCall() {
        val callback = object : Callback<SubCategoryModel> {
            override fun onFailure(call: Call<SubCategoryModel>?, t: Throwable?) {
                SweetAlertBox.dissmissSweetAlertBox()
                t?.printStackTrace()
                Log.d("Navdrawer", t.toString())
            }

            override fun onResponse(call: Call<SubCategoryModel>?, response: Response<SubCategoryModel>?) {
                SweetAlertBox.dissmissSweetAlertBox()
                if (response?.body()?.error != 1 &&
                        response?.body()?.categories?.size != 0) {
                    val cat = Category()
                    cat.childStatus = false
                    cat.name = getString(R.string.view_all) + " " + intent.extras?.getString("CATEGORY_NAME")
                    //cat.dominantColor = intent.getStringExtra("dominant")
                    cat.path = intent.getStringExtra("id")
                    cat.icon = intent.getStringExtra("image")
                    cat.image = intent.getStringExtra("image")
                    mCategories?.add(cat)
                    mCategories?.addAll(response?.body()?.categories!!)
                    supportFragmentManager.beginTransaction()
                            .add(mBinding.container.id,
                                    SubcateryFragment.newInstance(mCategories!!))
                            .commit()
                }
            }
        }
        SweetAlertBox.instance.showProgressDialog(this)
        RetrofitCallback.getSubCategory(this, intent?.extras?.getString("id")?.toString()?:"", RetrofitCustomCallback(callback, this))
    }

}