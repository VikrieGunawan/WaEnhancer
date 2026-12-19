package com.wmods.wppenhacer.views

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.widget.HorizontalScrollView
import android.widget.LinearLayout

class IGStatusView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : HorizontalScrollView(context, attrs, defStyleAttr) {

    private val statusContainer: LinearLayout
    private var isLocked = false

    init {
        isHorizontalScrollBarEnabled = false
        overScrollMode = OVER_SCROLL_NEVER
        
        statusContainer = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LayoutParams(
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT
            )
            // Add left margin to shift "My Status" to the right
            setPadding(48, 0, 16, 0) // 48px left padding (adjust as needed: 32-64px)
        }
        
        addView(statusContainer)
    }

    fun addStatusView(view: android.view.View) {
        statusContainer.addView(view)
    }

    fun lockPosition() {
        isLocked = true
        scrollTo(0, 0)
    }

    fun unlockPosition() {
        isLocked = false
    }

    override fun onInterceptTouchEvent(ev: MotionEvent?): Boolean {
        return if (isLocked) {
            false // Block scrolling when locked
        } else {
            super.onInterceptTouchEvent(ev)
        }
    }

    override fun onTouchEvent(ev: MotionEvent?): Boolean {
        return if (isLocked) {
            false // Block touch when locked
        } else {
            super.onTouchEvent(ev)
        }
    }

    override fun scrollTo(x: Int, y: Int) {
        if (isLocked) {
            super.scrollTo(0, y) // Force scroll to start when locked
        } else {
            super.scrollTo(x, y)
        }
    }
}
