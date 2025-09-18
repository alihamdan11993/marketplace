package webkul.opencart.mobikul.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView

import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.drawable.GlideDrawable
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import webkul.opencart.mobikul.MainActivity

import java.util.ArrayList

import webkul.opencart.mobikul.adapterModel.RightNavAdapterModel
import webkul.opencart.mobikul.handlers.LeftNavHandlers
import webkul.opencart.mobikul.helper.Utils
import webkul.opencart.mobikul.databinding.LeftNavLayoutBinding


/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class LeftNavAdapter(private val mcontext: Context, private val list: ArrayList<RightNavAdapterModel>) : androidx.recyclerview.widget.RecyclerView.Adapter<LeftNavAdapter.Holder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val layoutBinding = LeftNavLayoutBinding.inflate(LayoutInflater.from(mcontext))
        return Holder(layoutBinding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val navDataholder = list[position]
        holder.leftNavLayoutBinding.data = navDataholder
        holder.leftNavLayoutBinding.leftNavLl.tag = position
        holder.leftNavLayoutBinding.handler = LeftNavHandlers(mcontext, holder.leftNavLayoutBinding)
        holder.leftNavLayoutBinding.image.setBackgroundColor(Color.parseColor(navDataholder.dominantColor))
        Glide.with(mcontext)
                .load(navDataholder.iconUrl)
                .diskCacheStrategy(DiskCacheStrategy.SOURCE)
                .dontAnimate()
                .listener(object : RequestListener<String, GlideDrawable> {
                    override fun onException(e: java.lang.Exception?, model: String?, target: Target<GlideDrawable>?, isFirstResource: Boolean): Boolean {
                        return false
                    }

                    override fun onResourceReady(resource: GlideDrawable?, model: String?, target: Target<GlideDrawable>?, isFromMemoryCache: Boolean, isFirstResource: Boolean): Boolean {
                        holder.leftNavLayoutBinding.image.setBackgroundColor(0)
                        return false
                    }

                })
                .skipMemoryCache(true)
                .into(holder.sub_image)
        holder.leftNavLayoutBinding.executePendingBindings()
    }

    override fun getItemCount(): Int {
        return list.size
    }

    inner class Holder(val leftNavLayoutBinding: LeftNavLayoutBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(leftNavLayoutBinding.root) {
        private val linearLayout: LinearLayout
        private val categoryName: TextView
        val sub_image: ImageView

        init {
            val params = RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT)
            linearLayout = leftNavLayoutBinding.leftNavLl
            categoryName = leftNavLayoutBinding.categoryName
            sub_image = leftNavLayoutBinding.image
            val params1 = LinearLayout.LayoutParams(
                    Utils.deviceScreenWidth / 10,
                    Utils.deviceScreenWidth / 10)
            sub_image.layoutParams = params1
            if (MainActivity.sHomeDataModel?.languages?.code.equals("ar")) {
                params1.setMargins(0, 0, 20, 0)
            } else {
                params1.setMargins(20, 0, 0, 0)
            }
            linearLayout.layoutParams = params
            params.setMargins(0, 4, 0, 4)
        }
    }
}
