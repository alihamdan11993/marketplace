package webkul.opencart.mobikul.utils

import android.widget.ImageView
import android.widget.LinearLayout
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.google.android.material.appbar.AppBarLayout
import webkul.opencart.mobikul.contactus.model.GetStoreLocationResponse


object BindingUtils {

    @JvmStatic
    @BindingAdapter(value = ["bind:storeImage"])
    fun bindStoreImage(imageView: ImageView, getStoreLocationResponse: GetStoreLocationResponse?) {
        getStoreLocationResponse?.let {getStoreLocationResponse ->
            getStoreLocationResponse.image.let { imagePath ->
                if (!imagePath.isBlank()) {
                    if (!getStoreLocationResponse.image_width.isBlank() && !getStoreLocationResponse.image_height.isBlank()) {
                        val density = imageView.context.getResources().getDisplayMetrics().density
                        val width = (getStoreLocationResponse.image_width.toInt() * density).toInt()
                        val height = (getStoreLocationResponse.image_height.toInt() * density).toInt()
                        imageView.layoutParams.width = width//if(!getStoreLocationResponse.image_width.isBlank()) getStoreLocationResponse.image_width.toInt() else webkul.opencart.mobikul.helper.Utils.deviceScreenWidth
                        imageView.layoutParams.height = height//if(!getStoreLocationResponse.image_height.isBlank()) getStoreLocationResponse.image_height.toInt() else 100
                        Glide.with(imageView.context)
                                .load(imagePath)
                                .diskCacheStrategy(DiskCacheStrategy.SOURCE)
                                .dontAnimate()
                                .into(imageView)
                    }
                }
            }

        }
    }


}