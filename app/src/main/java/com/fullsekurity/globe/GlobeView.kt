package com.fullsekurity.globe

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.widget.RelativeLayout


/**
 * Handles the reusable GlobeView XML component.
 */
class GlobeView(context: Context, attributes: AttributeSet?) : RelativeLayout(context, attributes) {

    private var numberOfDots = 200
    private var otherDrawable = 0
    private var breachedDrawable = 0
    private var recentDrawable = 0
    private var fillerDrawable = 0
    private var breachedPopupDrawable = 0
    private var recentPopupDrawable = 0
    private var filledPopupDrawable = 0

    /**
     * Set the user-supplied custom XML parameters.
     */
    init {
        context.theme.obtainStyledAttributes(attributes, R.styleable.GlobeView,0, 0).apply {
            val a = context.theme.obtainStyledAttributes(
                attributes,
                R.styleable.GlobeView,
                0, 0)
            try {
                numberOfDots = getInteger(R.styleable.GlobeView_numberOfDots, 200)
                otherDrawable = a.getResourceId(R.styleable.GlobeView_filledDrawable, R.drawable.globe_dot_other)
                breachedDrawable = a.getResourceId(R.styleable.GlobeView_breachedDrawable, R.drawable.globe_dot_breached)
                recentDrawable = a.getResourceId(R.styleable.GlobeView_recentDrawable, R.drawable.globe_dot_recent)
                fillerDrawable = a.getResourceId(R.styleable.GlobeView_unseenDrawable, R.drawable.globe_dot_filler)
                breachedPopupDrawable = a.getResourceId(R.styleable.GlobeView_breachedPopupDrawable, R.drawable.globe_popup_icon_breached)
                recentPopupDrawable = a.getResourceId(R.styleable.GlobeView_recentPopupDrawable, R.drawable.globe_popup_icon_recent)
                filledPopupDrawable = a.getResourceId(R.styleable.GlobeView_filledPopupDrawable, R.drawable.globe_popup_icon_filled)
            } finally {
                recycle()
            }
        }
    }

    /**
     * These methods are getters for the user-supplied custom XML parameters.
     */

    fun getOtherDrawableResId(): Int = otherDrawable

    fun getBreachedDrawableResId(): Int = breachedDrawable

    fun getRecentDrawableResId(): Int = recentDrawable

    fun getFillerDrawableResId(): Int = fillerDrawable

    fun getBreachedPopupDrawableResId(): Int = breachedPopupDrawable

    fun getRecentPopupDrawableResId(): Int = recentPopupDrawable

    fun getFilledPopupDrawableResId(): Int = filledPopupDrawable

}