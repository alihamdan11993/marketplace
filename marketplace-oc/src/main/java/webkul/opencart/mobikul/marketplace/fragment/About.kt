package webkul.opencart.mobikul.marketplace.fragment

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import android.os.Bundle
import android.os.StrictMode
import androidx.core.app.ActivityCompat
import androidx.core.app.ShareCompat
import androidx.appcompat.content.res.AppCompatResources
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapFragment
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions
import de.hdodenhof.circleimageview.CircleImageView
import webkul.opencart.mobikul.model.sellerprofilemodel.SellerProfile
import webkul.opencart.mobikul.marketplace.handlers.SellerProfileAboutHandler
import webkul.opencart.mobikul.marketplace.callback.GetSellerId
import webkul.opencart.mobikul.marketplace.callback.GetSellerProfileData
import webkul.opencart.mobikul.marketplace.R
import webkul.opencart.mobikul.marketplace.databinding.FragmentAboutBinding
import webkul.opencart.mobikul.marketplace.databinding.ReviewRatingLayoutBinding
import android.os.Build.VERSION.SDK_INT
import android.text.Html
import kotlinx.android.synthetic.main.fragment_about.*
import webkul.opencart.mobikul.MainActivity

class About : androidx.fragment.app.Fragment(), GetSellerProfileData, OnMapReadyCallback, GetSellerId {
    private var aboutBinding: FragmentAboutBinding? = null
    private var sellerProfile: SellerProfile? = null
    private var googleMap: GoogleMap? = null
    private var aboutHandler: SellerProfileAboutHandler? = null
    private val mapFragment: MapFragment? = null
    private var id: String? = null
    private var mMapView: MapView? = null
    private var profileImage: CircleImageView? = null
    private var socialIconsParams1: LinearLayout.LayoutParams? = null
    private val googleMapFragment: GoogleMapFragment? = null
    private val socialIconsId = intArrayOf(R.drawable.ic_facebook_logo, R.drawable.ic_twitter, R.drawable.ic_email_black_24dp, R.drawable.ic_call_black_24dp)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        aboutBinding = FragmentAboutBinding.inflate(LayoutInflater.from(activity), container, false)
        val profileBackground = AppCompatResources.getDrawable(activity!!, webkul.opencart.mobikul.R.drawable.profile_background)
        profileImage = aboutBinding!!.profileImage
        profileImage!!.background = profileBackground
        return aboutBinding!!.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mMapView = aboutBinding!!.mapView
        mMapView!!.onCreate(savedInstanceState)
        mMapView!!.onResume()
        try {
            MapsInitializer.initialize(activity!!.applicationContext)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (SDK_INT > 8) {
            val policy = StrictMode.ThreadPolicy.Builder()
                    .permitAll().build()
            StrictMode.setThreadPolicy(policy)
        }
        if (sellerProfile != null) {
            aboutBinding!!.data = sellerProfile
            aboutHandler = SellerProfileAboutHandler(activity!!)
            aboutBinding!!.handler = aboutHandler
            try {
//                val html = sellerProfile!!.companydescription
//                val mime = "text/html"
//                val encoding = "utf-8"
//                webView!!.isFocusable = true
//                if(MainActivity.sHomeDataModel!=null && MainActivity.sHomeDataModel?.languages?.code?.contains("ar")!!)
//                    webView!!.loadDataWithBaseURL(null, "<html dir=\"rtl\" lang=\"\"><body>" +  html + "</body></html>", "text/html", "utf-8", null)
//                else
//                    webView!!.loadDataWithBaseURL(null, html,"text/html", "utf-8", null)

                webView.setText(Html.fromHtml(sellerProfile!!.companydescription))
            } catch (e: Exception) {
                e.printStackTrace()
            }

            if (id != null) {
                aboutHandler!!.getSellerId(id!!)
            }

            if (!sellerProfile!!.facebookid!!.equals("", ignoreCase = true) && sellerProfile!!.facebookid!!.length > 1) {
                facebookId = sellerProfile!!.facebookid
                setSocialIcon(socialIconsId[0])
            }
            if (!sellerProfile!!.telephone!!.equals("", ignoreCase = true) && sellerProfile!!.telephone!!.length > 1) {
                telephone = sellerProfile!!.telephone
                setSocialIcon(socialIconsId[3])
            }

            if (!sellerProfile!!.email!!.equals("", ignoreCase = true) && sellerProfile!!.email!!.length > 1) {
                email = sellerProfile!!.email
                setSocialIcon(socialIconsId[2])
            }

            if (!sellerProfile!!.twitterid!!.equals("", ignoreCase = true) && sellerProfile!!.twitterid!!.length > 1) {
                twitterId = sellerProfile!!.twitterid
                setSocialIcon(socialIconsId[1])
            }

            if (sellerProfile!!.reviewFields != null) {
                if (sellerProfile!!.reviewFields!!.size != 0) {
                    for (i in 0 until sellerProfile!!.reviewFields!!.size) {
                        val layoutBinding = ReviewRatingLayoutBinding.inflate(LayoutInflater.from(activity))
                        layoutBinding.title.text = sellerProfile!!.reviewFields!![i].title
                        layoutBinding.productRating.rating = /*Integer.parseInt(*/sellerProfile!!.reviewFields!![i].averageRating!!/*)*/.toFloat()
                        layoutBinding.ratingText.text = "(" + sellerProfile!!.reviewFields!![i].averageRating + ")"
                        aboutBinding!!.averageRating.addView(layoutBinding.root)
                    }
                } else {
                    val noReview = TextView(activity)
                    val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                    noReview.text = activity!!.resources.getString(R.string.no_review_text)
                    noReview.gravity = Gravity.CENTER
                    noReview.textSize = 16f
                    noReview.layoutParams = params
                    aboutBinding!!.averageRating.addView(noReview)
                }
            } else {
                val noReview = TextView(activity)
                noReview.text = activity!!.resources.getString(R.string.no_review_text)
                noReview.textSize = 16f
                noReview.setPadding(5, 5, 5, 5)
                noReview.gravity = Gravity.CENTER
                val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                noReview.layoutParams = params
                aboutBinding!!.averageRating.addView(noReview)
            }
            aboutBinding!!.aboutSeller.text = sellerProfile!!.textStore
            if (sellerProfile!!.companylocality != null && !sellerProfile!!.companylocality!!.equals("", ignoreCase = true)) {
                mMapView!!.getMapAsync(this)
                val country = arrayOf(sellerProfile!!.companylocality!!.toUpperCase())
                getLatLong(country[0])
            }
        }
    }


    internal fun setSocialIcon(id: Int) {
        val socialIcons = ImageView(activity)
        socialIconsParams1 = LinearLayout.LayoutParams(70, 70)
        socialIconsParams1!!.setMargins(20, 4, 4, 4)
        socialIcons.layoutParams = socialIconsParams1
        socialIcons.setBackgroundResource(id)
        socialIcons.setPadding(10, 5, 10, 5)
        aboutBinding!!.socialLayout.addView(socialIcons)
        socialIcons.tag = id
        socialIcons.setOnClickListener { v ->
            val socialId = Integer.parseInt(v.tag.toString())
            socialLinks(socialId)
        }
    }

    private fun socialLinks(socialId: Int) {
        if (socialId == R.drawable.ic_facebook_logo) {
            val facebookIntent = getOpenFacebookIntent(activity)
            startActivity(facebookIntent)
        } else if (socialId == R.drawable.ic_twitter) {
            val twitterIntent = getOpenTwitterIntent(activity)
            startActivity(twitterIntent)
        } else if (socialId == R.drawable.ic_email_black_24dp) {
            ShareCompat.IntentBuilder.from(activity!!)
                    .setType("message/rfc822")
                    .addEmailTo(email?.toString()?:"")
                    .setChooserTitle("Send Mail")
                    .startChooser()

        } else if (socialId == R.drawable.ic_call_black_24dp) {
            try {
                val callIntent = Intent(Intent.ACTION_DIAL)
                callIntent.data = Uri.parse("tel:" + telephone!!)
                startActivity(callIntent)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, getString(R.string.something_went_wrog), Toast.LENGTH_LONG).show()
            }

        }
    }

    fun getLatLong(address: String): Boolean {
        try {
            val addressList = Geocoder(context).getFromLocationName(address, 1)
            if (addressList != null && addressList.size > 0) {
                latitude1 = addressList[0].latitude
                longitute1 = addressList[0].longitude
            }

        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }

        return true
    }

    override fun getSellerProfileData(sellerProfile: SellerProfile) {
        this.sellerProfile = sellerProfile
    }

    override fun onMapReady(googleMap: GoogleMap) {
        this.googleMap = googleMap
        googleMap.uiSettings.isZoomControlsEnabled = true
        googleMap.mapType = GoogleMap.MAP_TYPE_HYBRID
        if (ActivityCompat.checkSelfPermission(activity!!,
                        android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(activity!!,
                        android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return
        }
        val country = arrayOf(sellerProfile!!.companylocality!!.toUpperCase())
        getLatLong(country[0])
        val marker = MarkerOptions()
                .position(LatLng(latitude1, longitute1))
                .title(country[0])
        val m = googleMap.addMarker(marker)
        val builder = LatLngBounds.Builder()
        builder.include(m.position)
        val cu = CameraUpdateFactory.newLatLngZoom(marker.position, 3f)
        googleMap.moveCamera(cu)
        googleMap.isMyLocationEnabled = false
        googleMap.isTrafficEnabled = true
        googleMap.isIndoorEnabled = true
        googleMap.isBuildingsEnabled = true
        this.googleMap = googleMap
    }

    override fun onResume() {
        super.onResume()
        mMapView!!.onResume()
    }

    override fun onPause() {
        super.onPause()
        mMapView!!.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        mMapView!!.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mMapView!!.onLowMemory()
    }


    override fun onDetach() {
        super.onDetach()
    }

    override fun onStop() {
        super.onStop()
        mMapView!!.onStop()
    }

    override fun onDestroyView() {
        val f = fragmentManager!!.findFragmentById(R.id.map)
        if (f != null) {
            fragmentManager!!.beginTransaction().remove(f).commit()
        }
        super.onDestroyView()
    }

    override fun getSellerId(id: String) {
        this.id = id
    }

    companion object {
        private var longitute1: Double = 0.toDouble()
        private var latitude1: Double = 0.toDouble()
        private var facebookId: String? = null
        private var telephone: String? = null
        private var email: String? = null
        private var twitterId: String? = null

        fun getOpenFacebookIntent(context: Context?): Intent {
            try {
                Log.d("facebook", "getOpenFacebookIntent: --------->")
                val applicationInfo = context!!.packageManager.getApplicationInfo("com.facebook.katana", 0)
                //                    .getPackageInfo("com.facebook.katana", 0); //Checks if FB is even installed.
                Log.d("try", "inside")
                return if (applicationInfo.enabled) {
                    Intent(Intent.ACTION_VIEW,
                            Uri.parse("fb://profile/" + facebookId!!)) //Trys to make intent with FB's URI
                } else {
                    Intent(Intent.ACTION_VIEW,
                            Uri.parse("http://facebook.com/" + facebookId!!)) //catches and opens a url to the desired page
                }

            } catch (e: Exception) {
                Log.d("catch", "called")
                Log.d("facebook", "getOpenFacebookIntent:Exception --------->")
                return Intent(Intent.ACTION_VIEW,
                        Uri.parse("http://facebook.com/" + facebookId!!)) //catches and opens a url to the desired page
            }

        }

        fun getOpenTwitterIntent(context: Context?): Intent {
            try {
                context!!.packageManager
                        .getPackageInfo("com.twitter.android", 0) //Checks if twitter is even installed.
                //			return new Intent(Intent.ACTION_VIEW, Uri.parse("twitter://user?screen_name"));
                return Intent(Intent.ACTION_VIEW, Uri.parse("twitter://user?screen_name=" + twitterId!!))
            } catch (e: Exception) {
                //        	return new Intent(Intent.ACTION_VIEW, Uri.parse("https://twitter.com/#!/" + Username));
                return Intent(Intent.ACTION_VIEW, Uri.parse("https://twitter.com/" + twitterId!!))
            }

        }
    }

}
