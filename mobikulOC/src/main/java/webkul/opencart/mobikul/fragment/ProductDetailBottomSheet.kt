package webkul.opencart.mobikul.fragment

import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.GeolocationPermissions
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.widget.FrameLayout
import androidx.appcompat.content.res.AppCompatResources
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.MainActivity
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.ViewProductSimple
import webkul.opencart.mobikul.databinding.FragmentBottomSheetBinding
import webkul.opencart.mobikul.model.getproduct.ProductDetail

//class ProductDetailBottomSheet : BottomSheetDialogFragment() {
//
//    private lateinit var mBinding: FragmentBottomSheetBinding
//    private var data: ProductDetail? = null
//
//    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
//        if(isAdded && activity is ViewProductSimple){
//            (activity as BaseActivity).setLocale()
//        }
//        mBinding = FragmentBottomSheetBinding.inflate(LayoutInflater.from(activity), container, false)
//        mBinding.toolbar.navigationIcon = AppCompatResources.getDrawable(activity!!, R.drawable.cross)
//        mBinding.toolbar.setNavigationOnClickListener {
//            this.dialog?.dismiss()
//        }
//        mBinding.toolbar.title = activity?.getString(R.string.description)
//        setData()
//        return mBinding.root
//    }
//
//    private fun setData() {
//        var text = "<p><a href=\"https://www.youtube.com/watch?v=a4MuUkS3Jlg&amp;t=68s \" target=\"\">NYKKKAAA</a></p>\n" +
//                "<p><br></p>\n" +
//                "<p><br></p>\n" +
//                "<iframe src=\"https://www.youtube.com/embed/a4MuUkS3Jlg\" width=\"150\" height=\"75\" frameborder=\"0\"></iframe><p><br></p>\n" +
//                "<p><br></p>\n" +
//                "<p><br><br><br></p>"
//        if (data?.description != null && data?.description?.length!! > 1) {
//            if(MainActivity.sHomeDataModel!=null && MainActivity.sHomeDataModel?.languages?.code?.contains("ar")!!)
//                mBinding.webView.loadDataWithBaseURL(null,"<html dir=\"rtl\" lang=\"\"><body>" +  text + "</body></html>", "text/html", "utf-8", null)
//            else
//                mBinding.webView.loadDataWithBaseURL(null, text?:"" , "text/html", "utf-8", null)
//        } else {
//            mBinding.errorTv.visibility = View.VISIBLE
//        }
//    }
//
//    override fun onStart() {
//        val view = dialog?.findViewById<FrameLayout>(R.id.design_bottom_sheet)
//        view?.layoutParams?.height = ViewGroup.LayoutParams.MATCH_PARENT
//        super.onStart()
//    }
//
//    fun getData(data: ProductDetail) {
//        this.data = data
//    }
//}
class ProductDetailBottomSheet : BottomSheetDialogFragment() {

    private lateinit var mBinding: FragmentBottomSheetBinding
    private var data: ProductDetail? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        if (isAdded && activity is ViewProductSimple) {
            (activity as BaseActivity).setLocale()
        }
        mBinding = FragmentBottomSheetBinding.inflate(LayoutInflater.from(activity), container, false)
        mBinding.toolbar.navigationIcon = AppCompatResources.getDrawable(activity!!, R.drawable.cross)
        mBinding.toolbar.setNavigationOnClickListener {
            this.dialog?.dismiss()
        }
        mBinding.toolbar.title = activity?.getString(R.string.description)
        setData()
        return mBinding.root
    }

    private fun setData() {
        if (data?.description != null && data?.description?.length!! > 1) {
            /*mBinding.webView.settings.setLoadWithOverviewMode(true);
            mBinding.webView.settings.setUseWideViewPort(true);
            mBinding.webView.settings.setBuiltInZoomControls(true);
            mBinding.webView.settings.setDisplayZoomControls(false);*/
            mBinding.webView.getSettings().setJavaScriptEnabled(true);
            // mBinding.webView.getSettings().setGeolocationEnabled(true);
            mBinding.webView.setInitialScale(1);
            //  mBinding.webView.setSoundEffectsEnabled(true);
            mBinding.webView.getSettings().setLayoutAlgorithm(WebSettings.LayoutAlgorithm.NORMAL);
            mBinding.webView.getSettings().setUseWideViewPort(true);
            mBinding.webView.getSettings().setBuiltInZoomControls(true);
            mBinding.webView.getSettings().setSupportZoom(true);

            mBinding.webView.setWebChromeClient(object : WebChromeClient() {

                override fun getDefaultVideoPoster(): Bitmap? {
                    println(" ************************ default method")
                    return super.getDefaultVideoPoster()
                }

                override fun getVideoLoadingProgressView(): View? {
                    println(" ************************ getVideoLoadingProgressView")
                    return super.getVideoLoadingProgressView()
                }

                override fun onGeolocationPermissionsShowPrompt(origin: String, callback: GeolocationPermissions.Callback) {
                    callback.invoke(origin, true, false)
                }
            })
            var htmlData = data?.description?.toString() ?: ""
            println(" ********* " + data?.description)
            if (MainActivity.sHomeDataModel != null && MainActivity.sHomeDataModel?.languages?.code?.contains("ar")!!) {
                mBinding.webView.loadData("<html dir=\"rtl\" lang=\"\"><body>" + htmlData + "</body></html>", "text/html", "utf-8")

            } else {
                mBinding.webView.loadData(changedHeaderHtml(htmlData), "text/html", "utf-8")
            }//
        } else {
            mBinding.errorTv.visibility = View.VISIBLE
        }
    }

    fun changedHeaderHtml(htmlText: String): String {
        Log.d("efdssdfsd", htmlText)
        val head = "<head><meta name=\"viewport\" content=\"width=device-width, user-scalable=yes\" /></head>"
        val style = "<style>\n" +
                "iframe {max-width:100%;}\n" +
                "</style>"
        val closedTag = "</body></html>"
        return head /*+style*/ + htmlText + closedTag
    }

    override fun onStart() {
        val view = dialog?.findViewById<FrameLayout>(R.id.design_bottom_sheet)
        view?.layoutParams?.height = ViewGroup.LayoutParams.MATCH_PARENT
        super.onStart()
    }

    fun getData(data: ProductDetail) {
        this.data = data
    }
}
