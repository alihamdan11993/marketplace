package webkul.opencart.mobikul

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.databinding.DataBindingUtil
import android.net.Uri
import android.os.*
import androidx.core.app.ActivityCompat
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.AbsListView.OnScrollListener
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast

import com.android.volley.Request

import org.json.JSONException
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.ArrayList
import webkul.opencart.mobikul.dagger.AppModule
import webkul.opencart.mobikul.dagger.ContextModule
import webkul.opencart.mobikul.dagger.DaggerAppComponent
import webkul.opencart.mobikul.databinding.ActivityMyDownloadsBinding
import webkul.opencart.mobikul.databinding.ItemMyDownloadableProductBinding
import webkul.opencart.mobikul.downLoadInfo.DownLoadInfoFile
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.helper.setToolbar
import webkul.opencart.mobikul.utils.AppSharedPreference

class MyDownloadsActivity : BaseActivity() {

    lateinit var mDownloadProductInfo: MutableList<DownloadableProductInfo>
    private var mFlag: Int = 0
    private var mTotalItems = 0
    private var mPageNumber = 1
    private var t: Toast? = null
    internal var mAdapter: DownloadableDataAdapter? = null
    lateinit var downloadableList: ListView
    lateinit var mBinding: ActivityMyDownloadsBinding
    private val mLimit = 5

    lateinit var mDownloadManager: DownloadManager
    private var mDownloadedFileID: Long = 0

    override fun onBackPressed() {
        overridePendingTransition(R.anim.nothing, R.anim.fadeout)
        super.onBackPressed()
        this.finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isOnline()
        if (!isInternetAvailable) {
            showDialog(this)
        } else {
            mBinding = DataBindingUtil.setContentView(this, R.layout.activity_my_downloads)
            setToolbar(mBinding?.toolbar?.findViewById(R.id.toolbar),
                    resources.getString(R.string.title_activity_my_downloads),
                    true)
            val isLoggedIn = shared.getBoolean("isLoggedIn", false)
            if (!isLoggedIn) {
                val intent = Intent(this, LoginActivity::class.java)
                this.startActivity(intent)
            }
            makeApiCall()
        }
        mDownloadManager = this.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    }

    private fun makeApiCall() {
        val callback = object : Callback<DownLoadInfoFile> {
            override fun onFailure(call: Call<DownLoadInfoFile>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(call: Call<DownLoadInfoFile>, response: Response<DownLoadInfoFile>) {
                if (response.body()?.fault != 1) {
                    if (response.body()?.error != 1) {
                        mBinding.errorTv.visibility = View.GONE
                        getDownloadInfoResponse(response.body())
                    } else {
                        mBinding.errorTv.visibility = View.VISIBLE
                    }
                }
            }

        }

        DaggerAppComponent.builder()
                .contextModule(ContextModule(this))
                .appModule(AppModule())
                .build()
                .getApiInterface()
                ?.getDownloadInfo(mPageNumber.toString(),
                        mLimit.toString(),
                        AppSharedPreference.getWkToken(this, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
                ?.enqueue(callback)
    }


    fun getDownloadInfoResponse(response: DownLoadInfoFile?) {
        try {
            mDownloadProductInfo = ArrayList()
            if (response?.error != 1 && response?.downloadData?.isNotEmpty()!!) {
                downloadableList = mBinding.mydownloadsLayout
                mTotalItems = mTotalItems + response?.downloadData?.size!!
                for (i in 0 until response?.downloadData?.size!!) {
                    mDownloadProductInfo.add(DownloadableProductInfo(
                            response?.downloadData?.get(i)?.orderId!!,
                            response?.downloadData?.get(i)?.dateAdded!!,
                            response?.downloadData?.get(i)?.name!!,
                            response?.downloadData?.get(i)?.size!!,
                            response?.downloadData?.get(i)?.extension!!,
                            response?.downloadData?.get(i)?.url!!))
                }

                downloadableList.setOnScrollListener(object : OnScrollListener {
                    override fun onScrollStateChanged(view: AbsListView, scrollState: Int) {
                        if (scrollState == 0) {
                            try {
                                if (view.lastVisiblePosition == mTotalItems - 1 && mTotalItems < Integer.parseInt(response.downloadsTotal.toString())) {
                                    if (mFlag == 0) {
                                        mBinding.myDownloadableProductRequestBar.visibility = View.VISIBLE
                                        mFlag = 1
                                        mPageNumber++
                                        makeLazyCall()
                                    }
                                }
                            } catch (e: NumberFormatException) {
                                e.printStackTrace()
                            } catch (e: JSONException) {
                                e.printStackTrace()
                            }

                        }
                    }

                    override fun onScroll(view: AbsListView, firstVisibleItem: Int, visibleItemCount: Int, totalItemCount: Int) {
                    }

                })
                mAdapter = DownloadableDataAdapter(this@MyDownloadsActivity, mDownloadProductInfo)
                downloadableList.adapter = mAdapter
            } else {
                val noDownloadsView = mBinding.errorTv
                noDownloadsView.text = response.message
                noDownloadsView.visibility = View.VISIBLE
            }
            val spinner = mBinding.mydownloadsprogress
            spinner?.visibility = View.GONE
            val myorderContainer = mBinding.mydownloadsContainer
            myorderContainer.visibility = View.VISIBLE
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun makeLazyCall() {
        val callback = object : Callback<DownLoadInfoFile> {
            override fun onFailure(call: Call<DownLoadInfoFile>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(call: Call<DownLoadInfoFile>, response: Response<DownLoadInfoFile>) {
                if (response.body()?.fault != 1) {
                    if (response.body()?.error != 1) {
                        getDownloadInfoResponseLazyLoad(response.body())
                    }
                }
            }

        }

        DaggerAppComponent.builder()
                .contextModule(ContextModule(this))
                .appModule(AppModule())
                .build()
                .getApiInterface()
                ?.getDownloadInfo(mPageNumber.toString(),
                        mLimit.toString(),
                        AppSharedPreference.getWkToken(this, Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
                ?.enqueue(callback)
    }

    fun getDownloadInfoResponseLazyLoad(backresult: DownLoadInfoFile?) {
        mBinding.myDownloadableProductRequestBar.visibility = View.GONE
        mDownloadProductInfo = ArrayList()
        mTotalItems = mTotalItems + backresult?.downloadData?.size!!
        for (i in 0 until backresult?.downloadData?.size!!) {
            mDownloadProductInfo.add(DownloadableProductInfo(
                    backresult?.downloadData?.get(i)?.orderId!!,
                    backresult?.downloadData?.get(i)?.dateAdded!!,
                    backresult?.downloadData?.get(i)?.name!!,
                    backresult?.downloadData?.get(i)?.size!!,
                    backresult?.downloadData?.get(i)?.extension!!,
                    backresult?.downloadData?.get(i)?.url!!))
        }
        mAdapter?.addAll(mDownloadProductInfo)
        mFlag = 0
    }

    internal inner class DownloadableDataAdapter(context: Context, myList: List<DownloadableProductInfo>) :
            ArrayAdapter<DownloadableProductInfo>(context, R.layout.item_my_downloadable_product, myList) {

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            var convertView = convertView
            try {
                val downloadData = getItem(position)
                @SuppressLint("ViewHolder")
                val binding = ItemMyDownloadableProductBinding.inflate(LayoutInflater.from(this@MyDownloadsActivity), parent, false)
                binding.orderNo.text = resources.getString(R.string.order_id) + " #" + downloadData!!.orderId
                binding.date.text = downloadData.dateAdded
                binding.title.text = downloadData.fileName
                binding.size.text = downloadData.size
                binding.downloadBtn.tag = position
                binding.downloadBtn.setOnClickListener { v ->
                    val alert = androidx.appcompat.app.AlertDialog.Builder(this@MyDownloadsActivity, R.style.AlertDialogTheme)
                    alert.setNegativeButton(resources.getString(android.R.string.cancel)) { dialog, which -> dialog.dismiss() }
                    alert.setPositiveButton(resources.getString(android.R.string.ok)) { dialog, which ->
                        try {
                            if (haveStoragePermission()) {
                                val url = downloadData.url
                                val fileName = downloadData.fileName
                                val request = DownloadManager.Request(Uri.parse(webkul.opencart.mobikul.helper.Utils.fromHtml(url).toString() + ""))
                                request.setTitle(fileName)
                                request.allowScanningByMediaScanner()
                                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                request.setMimeType(downloadData.extension)
                                request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                                val manager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                                mDownloadedFileID = manager.enqueue(request)
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }

                        Toast.makeText(applicationContext, getString(R.string.download_started), Toast.LENGTH_SHORT).show()
                    }
                    alert.setMessage(getString(R.string.do_you_want_download)).show()
                }
                convertView = binding.root
            } catch (e: Exception) {
                return convertView!!
            }

            return convertView
        }
    }

    fun haveStoragePermission(): Boolean {
        if (Build.VERSION.SDK_INT >= 23) {
            if (checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                return true
            } else {
                ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.WRITE_EXTERNAL_STORAGE), 1)
                return false
            }
        } else { //you dont need to worry about these stuff below api level 23
            return true
        }
    }
}
