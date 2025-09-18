package webkul.opencart.mobikul

import androidx.databinding.DataBindingUtil
import android.graphics.Color
import android.os.Bundle
import androidx.viewpager.widget.PagerAdapter
import androidx.appcompat.app.ActionBar
import androidx.appcompat.widget.Toolbar
import android.text.Html
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.drawable.GlideDrawable
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.squareup.picasso.Picasso

import org.json.JSONArray

import java.util.ArrayList

import webkul.opencart.mobikul.databinding.ActivityViewPagerExampleBinding
import webkul.opencart.mobikul.databinding.LayoutViewProductSmallImageViewBinding

class ViewPagerExampleActivity : BaseActivity() {

    private var imageUrl: String? = null
    private var childImage: ArrayList<*>? = null
    private var productName: String? = null
    private var productImageArrString: List<Any>? = null
    private var imageSelection: Int = 0
    private var mViewPager: ExtendedViewPager? = null
    lateinit var viewPagerExampleBinding: ActivityViewPagerExampleBinding
    var dominantColor: String? = null
    /**
     * Step 1: Download and set up v4 support library: http://developer.android.com/tools/support-library/setup.html
     * Step 2: Create ExtendedViewPager wrapper which calls TouchImageView.canScrollHorizontallyFroyo
     * Step 3: ExtendedViewPager is a custom view and must be referred to by its full package name in XML
     * Step 4: Write TouchImageAdapter, located below
     * Step 5. The ViewPager in the XML should be ExtendedViewPager
     */

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        super.onCreateOptionsMenu(menu)
        menu.findItem(R.id.action_cart).isVisible = false
        menu.findItem(R.id.action_bell).isVisible = false
        menu.findItem(R.id.search).isVisible = false
        menu.findItem(R.id.action_wishlist).isVisible = false
        return true
    }

    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            viewPagerExampleBinding = DataBindingUtil.setContentView(this, R.layout.activity_view_pager_example)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        toolbarLoginActivity = viewPagerExampleBinding.toolbar?.findViewById<View>(R.id.toolbar) as Toolbar
        setSupportActionBar(toolbarLoginActivity)
        val actionBar = supportActionBar
        actionBar!!.setDisplayHomeAsUpEnabled(true)
        val extras = intent.extras
        if (extras != null) {
            imageUrl = extras.getString("imageUrl")
            productName = extras.getString("productName")
            productImageArrString = extras.getStringArrayList("productImageArr")
            imageSelection = extras.getInt("imageSelection")
            childImage = extras.getStringArrayList("childList")
            dominantColor = extras.getString("dominant")
        }
        var productImageArr = JSONArray(productImageArrString)
        imageUrls = arrayOfNulls(productImageArr.length())
        (viewPagerExampleBinding.toolbar?.findViewById<View>(R.id.title) as TextView).text = productName
        for (i in productImageArrString!!.indices) {
            imageUrls!![i] = productImageArrString!![i].toString()
            if (imageUrl == productImageArrString!![i]) {
                imageSelection = i
            }
        }
        title = Html.fromHtml(productName)
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        val smallImageBtnlayout = viewPagerExampleBinding.smallImageBtnlayout
        for (noOfImages in childImage!!.indices) {
            val child = LayoutViewProductSmallImageViewBinding.inflate(layoutInflater)
            child.root.id = View.generateViewId()
            child.root.tag = noOfImages
            smallImageBtnlayout.addView(child.root)
            var smallImageURL = ""
            val smallimageButton = child.smallimageButton
            smallImageURL = childImage!![noOfImages].toString()
            smallimageButton.tag = noOfImages
            try {
                Picasso.with(this@ViewPagerExampleActivity).load(smallImageURL).into(smallimageButton)
                child.root.tag = noOfImages
                if (noOfImages < productImageArr.length() - 1) {
                    val view = View(this@ViewPagerExampleActivity)
                    view.layoutParams = android.app.ActionBar.LayoutParams(1, android.app.ActionBar.LayoutParams.MATCH_PARENT)
                    view.setBackgroundColor(Color.TRANSPARENT)
                    smallImageBtnlayout.addView(view)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

        }
        mViewPager = viewPagerExampleBinding.viewPager
        mViewPager!!.adapter = TouchImageAdapter()
        mViewPager!!.currentItem = imageSelection
    }

    inner class TouchImageAdapter : androidx.viewpager.widget.PagerAdapter() {
        override fun getCount(): Int {
            return imageUrls?.size?:0
        }

        override fun instantiateItem(container: ViewGroup, position: Int): View {
            val img = TouchImageView(container.context, viewPagerExampleBinding.smallImageBtnHSV)
            //            ImageView img = new ImageView(container.getContext());
            //            img.setBackgroundColor(Color.parseColor(getIntent().getStringExtra("dominant")));

            if (dominantColor != null) {
                img.setBackgroundColor(Color.parseColor(dominantColor))
            }
            img.setImageResource(R.drawable.placeholder)
            img.layoutParams = LinearLayout.LayoutParams(
                    webkul.opencart.mobikul.helper.Utils.deviceScreenWidth,
                    webkul.opencart.mobikul.helper.Utils.deviceScrenHeight)
            try {
                Glide.with(this@ViewPagerExampleActivity)
                        .load(imageUrls!![position])
                        .placeholder(R.drawable.placeholder)
                        .diskCacheStrategy(DiskCacheStrategy.SOURCE)
                        .listener(object : RequestListener<String, GlideDrawable> {
                            override fun onException(e: Exception, model: String, target: Target<GlideDrawable>, isFirstResource: Boolean): Boolean {
                                return false
                            }

                            override fun onResourceReady(resource: GlideDrawable, model: String, target: Target<GlideDrawable>,
                                                         isFromMemoryCache: Boolean, isFirstResource: Boolean): Boolean {
                                img.setBackgroundColor(0)
                                return false
                            }
                        })
                        .dontAnimate()
                        .skipMemoryCache(false)
                        .into(img)

                //                Picasso.with(ViewPagerExampleActivity.this).load(imageUrls[position]).into(img);
            } catch (e: Exception) {
                e.printStackTrace()
            }

            //            img.setImageResource(imageUrls[position]);
            container.addView(img, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            return img
        }

        override fun destroyItem(container: ViewGroup, position: Int, `object`: Any) {
            container.removeView(`object` as View)
        }

        override fun isViewFromObject(view: View, `object`: Any): Boolean {
            return view === `object`
        }

    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        val id = item.itemId
        if (id == android.R.id.home) {
            onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    fun changeProductsLargeImage(v: View) {
        val imageSelection = v.tag as Int
        mViewPager!!.currentItem = imageSelection
    }

    companion object {
        private var imageUrls: Array<String?>? = null
    }

}



