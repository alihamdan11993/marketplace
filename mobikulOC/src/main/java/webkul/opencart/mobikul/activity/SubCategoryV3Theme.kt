package webkul.opencart.mobikul.activity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import java.util.ArrayList
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.adapter.SubCategoryV3ThemeAdapter
import webkul.opencart.mobikul.adapterModel.SubCategoryV3ThemeAdapterModel
import webkul.opencart.mobikul.MainActivity
import webkul.opencart.mobikul.model.gethomepage.HomeDataModel
import webkul.opencart.mobikul.networkManager.RetrofitCallback
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.databinding.ActivitySubCategoryV3ThemeBinding

class SubCategoryV3Theme : androidx.fragment.app.Fragment() {
    private var mCategoryRv: androidx.recyclerview.widget.RecyclerView? = null
    private var mHomeDataModel: HomeDataModel? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val binding = ActivitySubCategoryV3ThemeBinding.inflate(inflater, container, false)
        mCategoryRv = binding.subcategoryV3Recylcer
        mHomeDataModel = MainActivity.sHomeDataModel
        makeApiCall()
        return binding.root
    }

    private fun makeApiCall() {
        if (mHomeDataModel != null && isAdded) {
            setCategoryImage()
        } else {
            val homeDataModelCallback = object : Callback<HomeDataModel> {
                override fun onResponse(call: Call<HomeDataModel>, response: Response<HomeDataModel>) {
                    mHomeDataModel = response.body()
                    setCategoryImage()
                }

                override fun onFailure(call: Call<HomeDataModel>, t: Throwable) {
                    t.printStackTrace()
                }
            }
            RetrofitCallback.getHomePageCall(activity!!,
                    RetrofitCustomCallback(homeDataModelCallback, activity!!))
        }
    }

    private fun setCategoryImage() {
        val adapterModels = ArrayList<SubCategoryV3ThemeAdapterModel>()
        for (i in 0 until mHomeDataModel!!.categories!!.size) {
            adapterModels.add(SubCategoryV3ThemeAdapterModel(
                    mHomeDataModel?.categories!![i].image,
                    mHomeDataModel?.categories!![i].name!!,
                    mHomeDataModel?.categories!![i].path, i,
                    mHomeDataModel?.categories!![i].dominantColorIcon,
                    mHomeDataModel?.categories!![i].childStatus))
        }

        val adapter = SubCategoryV3ThemeAdapter(adapterModels, activity!!)
        mCategoryRv?.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(activity, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
        mCategoryRv?.adapter = adapter
    }

}
