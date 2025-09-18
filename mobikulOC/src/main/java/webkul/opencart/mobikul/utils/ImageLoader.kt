package webkul.opencart.mobikul.utils

import androidx.databinding.BindingAdapter
import android.graphics.Color
import android.util.Log
import android.widget.ImageView

import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.drawable.GlideDrawable
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target

import webkul.opencart.mobikul.helper.Utils
import webkul.opencart.mobikul.R

object ImageLoader {

    @JvmStatic
    @BindingAdapter(value = ["bind:loadImage", "bind:dominantColor"], requireAll = false)
    fun loadImage(view: ImageView?, imageUrl: String?, dominantColor: String?) {

        if (dominantColor != null) {
            view?.setBackgroundColor(Color.parseColor(dominantColor))
        }
        if (imageUrl != null && imageUrl != "") {
            Glide.with(view?.context)
                    .load(imageUrl)
                    .listener(object : RequestListener<String, GlideDrawable> {
                        override fun onException(e: java.lang.Exception?, model: String?, target: Target<GlideDrawable>?, isFirstResource: Boolean): Boolean {
                            return false
                        }

                        override fun onResourceReady(resource: GlideDrawable?, model: String?, target: Target<GlideDrawable>?, isFromMemoryCache: Boolean, isFirstResource: Boolean): Boolean {
                            view?.setBackgroundColor(0)
                            return false
                        }

                    })
                    .diskCacheStrategy(DiskCacheStrategy.SOURCE)
                    .dontAnimate()
                    .override(Utils.deviceScreenWidth / 2,
                            Utils.deviceScreenWidth / 2)
                    .fitCenter()
                    .skipMemoryCache(false)
                    .into(view)
        } else {
            Glide.with(view?.context)
                    .load(R.drawable.placeholder)
                    .listener(object : RequestListener<Int, GlideDrawable> {
                        override fun onException(e: Exception, model: Int?, target: Target<GlideDrawable>,
                                                 isFirstResource: Boolean): Boolean {
                            return false
                        }

                        override fun onResourceReady(resource: GlideDrawable, model: Int?, target: Target<GlideDrawable>,
                                                     isFromMemoryCache: Boolean, isFirstResource: Boolean): Boolean {
                            view?.setBackgroundColor(0)
                            return false
                        }
                    })
                    .diskCacheStrategy(DiskCacheStrategy.SOURCE)
                    .dontAnimate()
                    .centerCrop()
                    .skipMemoryCache(false)
                    .into(view)
        }

    }

    @JvmStatic
    @BindingAdapter("bind:loadBannerImage")
    fun loadBannerImage(view: ImageView?, imageUrl: String?) {
        println(" ********************** "+imageUrl)
        if (imageUrl != null && imageUrl != "") {
            Log.d("Image", "loadImage: $imageUrl")
            Glide.with(view?.context)
                    .load(imageUrl)
                    .diskCacheStrategy(DiskCacheStrategy.SOURCE)
                    .dontAnimate()
                    .into(view)
        } else {
            Glide.with(view?.context)
                    .load(R.drawable.placeholder)
                    .diskCacheStrategy(DiskCacheStrategy.SOURCE)
                    .dontAnimate()
                    .centerCrop()
                    .skipMemoryCache(false)
                    .into(view)
        }
    }

    @JvmStatic
    @BindingAdapter(value = ["bind:loadProductBannerImage", "bind:dominantColor"], requireAll = false)
    fun loadProductBannerImage(view: ImageView?, imageUrl: String?, dominantColor: String?) {
        if (dominantColor != null) {
            view?.setBackgroundColor(Color.parseColor(dominantColor))
        }
        if (imageUrl != null && imageUrl != "") {
            Log.d("Image", "loadImage: $imageUrl")
            Glide.with(view?.context)
                    .load(imageUrl)
                    .listener(object : RequestListener<String, GlideDrawable> {
                        override fun onException(e: java.lang.Exception?, model: String?, target: Target<GlideDrawable>?, isFirstResource: Boolean): Boolean {
                            return false
                        }

                        override fun onResourceReady(resource: GlideDrawable?, model: String?, target: Target<GlideDrawable>?, isFromMemoryCache: Boolean, isFirstResource: Boolean): Boolean {
                            view?.setBackgroundColor(0)
                            return false
                        }

                    })
                    .diskCacheStrategy(DiskCacheStrategy.SOURCE)
                    .dontAnimate()
                    .skipMemoryCache(false)
                    .into(view)


        } else {
            Glide.with(view?.context)
                    .load(R.drawable.placeholder)
                    .diskCacheStrategy(DiskCacheStrategy.SOURCE)
                    .dontAnimate()
                    .centerCrop()
                    .skipMemoryCache(false)
                    .into(view)
        }
    }

    @JvmStatic
    @BindingAdapter(value = ["bind:loadCarousal", "bind:dominantColor"], requireAll = false)
    fun loadCarousal(view: ImageView?, imageUrl: String?, dominantColor: String?) {
        if (dominantColor != null) {
            view?.setBackgroundColor(Color.parseColor(dominantColor))
        }
        if (imageUrl != null && imageUrl != "") {
            Log.d("Image", "loadImage: $imageUrl")
            Glide.with(view?.context)
                    .load(imageUrl)
                    .listener(object : RequestListener<String, GlideDrawable> {
                        override fun onException(e: java.lang.Exception?, model: String?, target: Target<GlideDrawable>?, isFirstResource: Boolean): Boolean {
                            return false
                        }

                        override fun onResourceReady(resource: GlideDrawable?, model: String?, target: Target<GlideDrawable>?, isFromMemoryCache: Boolean, isFirstResource: Boolean): Boolean {
                            view?.setBackgroundColor(0)
                            return false
                        }

                    })
                    .diskCacheStrategy(DiskCacheStrategy.SOURCE)
                    .dontAnimate()
                    .skipMemoryCache(false)
                    .into(view)


        } else {
            Glide.with(view?.context)
                    .load(R.drawable.placeholder)
                    .diskCacheStrategy(DiskCacheStrategy.SOURCE)
                    .dontAnimate()
                    .centerCrop()
                    .skipMemoryCache(false)
                    .into(view)
        }
    }

    @JvmStatic
    @BindingAdapter("bind:loadCategoryIcon")
    fun loadCategoryIcon(view: ImageView?, imageUrl: String?) {
        if (imageUrl != null && imageUrl != "") {
            Glide.with(view?.context)
                    .load(imageUrl)
                    .diskCacheStrategy(DiskCacheStrategy.SOURCE)
                    .override(70, 70)
                    .dontAnimate()
                    .into(view)

        } else {
            Glide.with(view?.context)
                    .load(R.drawable.placeholder)
                    .diskCacheStrategy(DiskCacheStrategy.SOURCE)
                    .dontAnimate()
                    .centerCrop()
                    .override(70, 70)
                    .skipMemoryCache(false)
                    .into(view)
        }
    }

    @JvmStatic
    @BindingAdapter("bind:loadSubCategoryIcon")
    fun loadSubCategoryIcon(view: ImageView?, imageUrl: String?) {
        if (imageUrl != null && imageUrl != "") {
            Log.d("Image", "loadImage: $imageUrl")
            Glide.with(view?.context)
                    .load(imageUrl)
                    .diskCacheStrategy(DiskCacheStrategy.SOURCE)
                    .dontAnimate()
                    .centerCrop()
                    .skipMemoryCache(false)
                    .into(view)


        } else {
            Glide.with(view?.context)
                    .load(R.drawable.placeholder)
                    .diskCacheStrategy(DiskCacheStrategy.SOURCE)
                    .dontAnimate()
                    .centerCrop()
                    .skipMemoryCache(false)
                    .into(view)
        }
    }

    @JvmStatic
    @BindingAdapter("bind:loadProfile")
    fun loadImageProfile(view: ImageView?, imageUrl: String?) {
        if (imageUrl != null && imageUrl != "") {
            Log.d("Image", "loadImage: $imageUrl")
            Glide.with(view?.context)
                    .load(imageUrl)
                    .placeholder(R.drawable.placeholder)
                    .diskCacheStrategy(DiskCacheStrategy.SOURCE)
                    .dontAnimate()
                    .override(100, 100)
                    .centerCrop()
                    .skipMemoryCache(false)
                    .into(view)

        } else {
            Glide.with(view?.context)
                    .load(R.drawable.placeholder)
                    .diskCacheStrategy(DiskCacheStrategy.SOURCE)
                    .dontAnimate()
                    .centerCrop()
                    .skipMemoryCache(false)
                    .into(view)
        }
    }

}
