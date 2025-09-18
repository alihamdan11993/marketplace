package webkul.opencart.mobikul

import android.content.Context
import android.graphics.drawable.LayerDrawable

class Utils internal constructor(var context: Context) {

    companion object {
        fun setBadgeCount(context: Context, icon: LayerDrawable, count: String) {
            val badge: BadgeDrawable
            val reuse = icon.findDrawableByLayerId(R.id.ic_badge)
            if (reuse != null && reuse is BadgeDrawable) {
                badge = reuse
            } else {
                badge = BadgeDrawable(context)
            }
            badge.setCount(count)
            icon.mutate()
            icon.setDrawableByLayerId(R.id.ic_badge, badge)
        }
    }

}