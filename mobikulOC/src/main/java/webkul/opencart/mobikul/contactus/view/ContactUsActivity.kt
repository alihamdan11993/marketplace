package webkul.opencart.mobikul.contactus.view

import android.os.Bundle
import android.view.Menu
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.contactus.viewmodel.ContactUsViewModel
import webkul.opencart.mobikul.contactus.viewmodel.CustomViewModelFactory
import webkul.opencart.mobikul.databinding.ActivityContactUsBinding
import webkul.opencart.mobikul.helper.setToolbar

class ContactUsActivity : BaseActivity() {

    lateinit var mBinding : ActivityContactUsBinding
    lateinit var mViewModel : ContactUsViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_contact_us)
        mViewModel = ViewModelProvider(this, CustomViewModelFactory(this)).get(ContactUsViewModel::class.java)
        setToolbar(mBinding.toolbar?.findViewById(R.id.toolbar), getString(R.string.contact_us), true)
        mBinding.viewmodel = mViewModel
        mBinding.storeLocation = mViewModel.getStoreLocationResponse.value
        mBinding.contactUsForm = mViewModel.contactUsForm
        setiveData()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        super.onCreateOptionsMenu(menu)
        return true
    }

    /* **********************************************************
    * ********************* HELPER METHOD *************************
    * **************************************************************/

    private fun setiveData() {
        mViewModel.getStoreLocationResponse.observe(this, Observer {
            mBinding.storeLocation = it
        })
    }

}