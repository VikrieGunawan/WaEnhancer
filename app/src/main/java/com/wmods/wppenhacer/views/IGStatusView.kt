package com.wmods.wppenhacer.views

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.LinearLayout

class IGStatusView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : HorizontalScrollView(context, attrs, defStyleAttr) {

    private val statusContainer: LinearLayout
    private var isLocked = false
    private var lockedScrollX = 0

    init {
        isHorizontalScrollBarEnabled = false
        overScrollMode = OVER_SCROLL_NEVER
        
        statusContainer = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LayoutParams(
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT
            )
            setPadding(48, 0, 16, 0)
        }
        
        addView(statusContainer)
    }

    fun addStatusView(view: View) {
        statusContainer.addView(view)
    }

    fun lockPosition() {
        isLocked = true
        lockedScrollX = scrollX
        scrollTo(0, 0)
    }

    fun unlockPosition() {
        isLocked = false
    }

    override fun onInterceptTouchEvent(ev: MotionEvent?): Boolean {
        return if (isLocked) {
            false
        } else {
            super.onInterceptTouchEvent(ev)
        }
    }

    override fun onTouchEvent(ev: MotionEvent?): Boolean {
        return if (isLocked) {
            false
        } else {
            super.onTouchEvent(ev)
        }
    }

    override fun scrollTo(x: Int, y: Int) {
        if (isLocked) {
            super.scrollTo(0, y)
        } else {
            super.scrollTo(x, y)
        }
    }

    override fun computeScroll() {
        if (isLocked) {
            scrollTo(0, scrollY)
        } else {
            super.computeScroll()
        }
    }
}
