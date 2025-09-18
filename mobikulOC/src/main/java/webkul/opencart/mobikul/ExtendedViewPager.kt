package webkul.opencart.mobikul

import android.content.Context
import androidx.viewpager.widget.ViewPager
import android.util.AttributeSet
import android.view.View

class ExtendedViewPager : androidx.viewpager.widget.ViewPager {

    constructor(context: Context) : super(context) {}

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {}

    override fun canScroll(v: View, checkV: Boolean, dx: Int, x: Int, y: Int): Boolean {
        return (v as? TouchImageView)?.canScrollHorizontallyFroyo(-dx)
                ?: super.canScroll(v, checkV, dx, x, y)
    }

}