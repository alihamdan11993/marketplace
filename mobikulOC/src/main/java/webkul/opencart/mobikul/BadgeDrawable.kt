package webkul.opencart.mobikul


import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.util.DisplayMetrics

class BadgeDrawable(private val mContext: Context) : Drawable() {
    private var mTextSize: Float = 0.toFloat()
    private val mBadgePaint: Paint
    private val mBadgePaint1: Paint
    private val mTextPaint: Paint
    private val mTxtRect = Rect()
    private var mCount = ""
    private var mWillDraw = false

    init {
        mTextSize = mContext.resources.getDimension(R.dimen.badge_text_size_low)
        mBadgePaint = Paint()
        mBadgePaint.color = Color.RED
        mBadgePaint.isAntiAlias = true
        mBadgePaint.style = Paint.Style.FILL
        mBadgePaint1 = Paint()
        mBadgePaint1.color = Color.parseColor("#EEEEEE")
        mBadgePaint1.isAntiAlias = true
        mBadgePaint1.style = Paint.Style.FILL
        mTextPaint = Paint()
        mTextPaint.color = Color.WHITE
        mTextPaint.typeface = Typeface.DEFAULT
        mTextPaint.textSize = mTextSize
        mTextPaint.isAntiAlias = true
        mTextPaint.textAlign = Paint.Align.CENTER
    }

    override fun draw(canvas: Canvas) {
        if (!mWillDraw) {
            return
        }

        val bounds = bounds
        val width = (bounds.right - bounds.left).toFloat()
        val height = (bounds.bottom - bounds.top).toFloat()
        // Position the badge in the top-right quadrant of the icon.
        /*Using Math.max rather than Math.min */
        val metrics = mContext.resources.displayMetrics
        val radius = Math.max(width, height) / 2 / 2
        var centerX = width - radius - 1f + 5
        var centerY = radius - 4
        if (metrics.xdpi < 200) {
            mTextSize = mContext.resources.getDimension(R.dimen.badge_text_size_low)
            mTextPaint.textSize = mTextSize
            mTextPaint.typeface = Typeface.DEFAULT_BOLD
            centerX = centerX - 2
            centerY = centerY - 2
            if (mCount.length <= 2) {
                // Draw badge circle.
                canvas.drawCircle(centerX, centerY, radius + 5, mBadgePaint1)
                canvas.drawCircle(centerX, centerY, radius + 3, mBadgePaint)
            } else {
                canvas.drawCircle(centerX, centerY, radius + 5, mBadgePaint1)
                canvas.drawCircle(centerX, centerY, radius + 4, mBadgePaint)
                //	        	canvas.drawRoundRect(radius, radius, radius, radius, 10, 10, mBadgePaint);
            }
        } else {
            if (mCount.length <= 2) {
                // Draw badge circle.
                canvas.drawCircle(centerX, centerY, radius + 9, mBadgePaint1)
                canvas.drawCircle(centerX, centerY, radius + 7, mBadgePaint)
            } else {
                canvas.drawCircle(centerX, centerY, radius + 10, mBadgePaint1)
                canvas.drawCircle(centerX, centerY, radius + 8, mBadgePaint)
            }
        }
        // Draw badge count text inside the circle.
        mTextPaint.getTextBounds(mCount, 0, mCount.length, mTxtRect)
        val textHeight = (mTxtRect.bottom - mTxtRect.top).toFloat()
        val textY = centerY + textHeight / 2f
        if (mCount.length > 2 && !mCount.equals("null", ignoreCase = true))
            canvas.drawText("99+", centerX, textY, mTextPaint)
        else
            canvas.drawText(mCount, centerX, textY, mTextPaint)
    }

    /*
    Sets the count (i.e notifications) to display.
     */
    fun setCount(count: String) {
        mCount = count
        // Only draw a badge if there are notifications.
        mWillDraw = !count.equals("0", ignoreCase = true)
        invalidateSelf()
    }

    override fun setAlpha(alpha: Int) {
        // do nothing
    }

    override fun setColorFilter(cf: ColorFilter?) {
        // do nothing
    }

    override fun getOpacity(): Int {
        return PixelFormat.UNKNOWN
    }
}