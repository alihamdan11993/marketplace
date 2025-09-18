package webkul.opencart.mobikul.activity

import androidx.databinding.DataBindingUtil
import android.os.Bundle
import androidx.appcompat.widget.Toolbar
import android.view.Menu
import android.view.MenuItem
import android.view.View

import java.util.ArrayList

import webkul.opencart.mobikul.adapter.BrandsAdapter
import webkul.opencart.mobikul.adapterModel.CarousalAdapterModel
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.databinding.ActivityBrowerByBrandsBinding
import webkul.opencart.mobikul.helper.setToolbar

class BrowerByBrands : BaseActivity() {
    private var mBinding: ActivityBrowerByBrandsBinding? = null
    private var mModel: ArrayList<CarousalAdapterModel>? = null

    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.fadeout, R.anim.nothing)
        this.finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_brower_by_brands)
        setToolbar(mBinding!!.toolbar!!.findViewById<View>(R.id.toolbar) as Toolbar, resources.getString(R.string.browse_by_brands), true)
        if (intent.hasExtra("data")) {
            mModel = intent.getParcelableArrayListExtra("data")
        }
        mBinding!!.brandsRecyclerview!!.adapter = BrandsAdapter(this@BrowerByBrands, mModel!!)
        mBinding!!.brandsRecyclerview!!.layoutManager = androidx.recyclerview.widget.GridLayoutManager(this@BrowerByBrands, 2)
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.action_bell).isVisible = false
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return super.onOptionsItemSelected(item)
    }

}
