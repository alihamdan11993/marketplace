package webkul.opencart.mobikul.marketplace

import android.content.Context
import android.os.Bundle
import android.os.StrictMode
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

import webkul.opencart.mobikul.callback.GetSellerDashdoardData
import webkul.opencart.mobikul.model.sellerdashboardmodel.SellerDashboard

class TwoFragment : androidx.fragment.app.Fragment(), OnMapReadyCallback, GetSellerDashdoardData {
    var mMapView: MapView? = null
    private var googleMap: GoogleMap? = null
    private var sellerDashboard: webkul.opencart.mobikul.model.sellerdashboardmodel.SellerDashboard? = null


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_two, container, false)

        mMapView = rootView.findViewById<View>(R.id.mapView) as MapView
        mMapView?.onCreate(savedInstanceState)

        if (android.os.Build.VERSION.SDK_INT > 9) {
            val policy = StrictMode.ThreadPolicy.Builder().permitAll().build()
            StrictMode.setThreadPolicy(policy)
        }

        mMapView?.onResume() // needed to get the map to display immediately
        try {
            MapsInitializer.initialize(activity!!.applicationContext)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        mMapView?.getMapAsync(this)

        return rootView
    }

    override fun onResume() {
        super.onResume()
        mMapView?.onResume()
    }

    override fun onPause() {
        super.onPause()
        mMapView?.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        mMapView?.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mMapView?.onLowMemory()
    }

    override fun onMapReady(mMap: GoogleMap) {
        googleMap = mMap
        for (countryIndex in 0 until sellerDashboard!!.data!!.mapdata!!.size) {
            val countryName = sellerDashboard!!.data!!.mapdata!![countryIndex].country
            val countryTitle = "total: " + sellerDashboard!!.data!!.mapdata!![countryIndex].total + ", amount: " + sellerDashboard!!.data!!.mapdata!![countryIndex].amount
            getLatLong(getLocationInfo(countryName))
            val marker = MarkerOptions().position(LatLng(latitude1, longitute1))
                    .title(countryName).snippet(countryTitle)
            val m = googleMap!!.addMarker(marker)
            val builder = LatLngBounds.Builder()
            builder.include(m.position)
            val cu = CameraUpdateFactory.newLatLngZoom(marker.position, 3f)
            googleMap!!.moveCamera(cu)
        }
    }

    override fun getSellerDashboardData(context: Context, sellerDashboard: SellerDashboard) {
        mContext = context
        this.sellerDashboard = sellerDashboard
    }

    companion object {

        private val responseObject: JSONObject? = null
        private var mContext: Context? = null
        private var longitute1: Double = 0.toDouble()
        private var latitude1: Double = 0.toDouble()


        fun getLatLong(jsonObject: JSONObject): Boolean {
            try {
                longitute1 = (jsonObject.get("results") as JSONArray).getJSONObject(0)
                        .getJSONObject("geometry").getJSONObject("location")
                        .getDouble("lng")

                latitude1 = (jsonObject.get("results") as JSONArray).getJSONObject(0)
                        .getJSONObject("geometry").getJSONObject("location")
                        .getDouble("lat")

            } catch (e: JSONException) {
                return false
            }

            return true
        }

        fun getLocationInfo(address: String?): JSONObject {
            var address = address
            val responseStrBuilder = StringBuilder()
            address = address!!.replace(" ".toRegex(), "%20")
            try {
                val url = URL("http://maps.google.com/maps/api/geocode/json?address=$address&sensor=false")
                val conn = url.openConnection() as HttpURLConnection
                conn.connect()
                val `is` = conn.inputStream
                val streamReader = BufferedReader(InputStreamReader(`is`, "UTF-8"))
                streamReader.lineSequence().map {
                    if (it != null)
                        responseStrBuilder.append(it)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            var jsonObject = JSONObject()
            try {
                jsonObject = JSONObject(responseStrBuilder.toString())
            } catch (e: Exception) {
                e.printStackTrace()
            }

            return jsonObject
        }
    }
}