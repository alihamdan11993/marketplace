package webkul.opencart.mobikul.activity

import androidx.databinding.DataBindingUtil
import android.os.Bundle
import android.view.MenuItem
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.dagger.AppModule
import webkul.opencart.mobikul.dagger.ContextModule
import webkul.opencart.mobikul.dagger.DaggerAppComponent
import webkul.opencart.mobikul.databinding.ActivityNewsLetterBinding
import webkul.opencart.mobikul.helper.setToolbar
import webkul.opencart.mobikul.helper.showToast
import webkul.opencart.mobikul.model.basemodel.BaseModel
import webkul.opencart.mobikul.networkManager.RetrofitCustomCallback
import webkul.opencart.mobikul.utils.AppSharedPreference

class NewsLetter : BaseActivity() {

    private lateinit var mBinding: ActivityNewsLetterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_news_letter)
        setToolbar(mBinding.toolbar?.findViewById(R.id.toolbar), getString(R.string.newsletter), true)
        makeApiCall()
        var check = 0
        mBinding.isSubscribed.setOnCheckedChangeListener { group, checkedId ->
            if (checkedId == mBinding.no.id) {
                check = 0
            } else {
                check = 1
            }
        }
        mBinding.saveSubscription.setOnClickListener {
            updateNewsLetter(check)
        }
    }

    private fun updateNewsLetter(check: Int) {
        val callback = object : Callback<BaseModel> {
            override fun onFailure(call: Call<BaseModel>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(call: Call<BaseModel>, response: Response<BaseModel>) {
                if (response.body()?.fault != 1 && response.body()?.error != 1) {
                    if (response.body()?.newsLetter?.toInt() == 0) {
                        mBinding.no.isChecked = true
                        mBinding.yes.isChecked = false
                    } else {
                        mBinding.no.isChecked = false
                        mBinding.yes.isChecked = true
                    }
                    showToast(response?.body()?.message)
                    finish()
                }
            }
        }

        DaggerAppComponent.builder()
                .contextModule(ContextModule(this))
                .appModule(AppModule())
                .build()
                .getApiInterface()
                ?.setNewLetter(
                        check.toString(),
                        AppSharedPreference.getWkToken(this, webkul.opencart.mobikul.helper.Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
                ?.enqueue(RetrofitCustomCallback(callback, this))
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return super.onOptionsItemSelected(item)
    }

    private fun makeApiCall() {
        val callback = object : Callback<BaseModel> {
            override fun onFailure(call: Call<BaseModel>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(call: Call<BaseModel>, response: Response<BaseModel>) {
                if (response.body()?.fault != 1 && response.body()?.error != 1) {
                    if (response.body()?.newsLetter?.toInt() == 0) {
                        mBinding.no.isChecked = true
                        mBinding.yes.isChecked = false
                    } else {
                        mBinding.no.isChecked = false
                        mBinding.yes.isChecked = true
                    }
                }
            }
        }

        DaggerAppComponent.builder()
                .contextModule(ContextModule(this))
                .appModule(AppModule())
                .build()
                .getApiInterface()
                ?.getNewLetter(AppSharedPreference.getWkToken(this, webkul.opencart.mobikul.helper.Constant.CUSTOMER_SHARED_PREFERENCE_NAME))
                ?.enqueue(RetrofitCustomCallback(callback, this))
    }
}
