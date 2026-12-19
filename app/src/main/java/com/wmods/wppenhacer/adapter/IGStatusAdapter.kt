package com.wmods.wppenhacer.adapter

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.wmods.wppenhacer.xposed.utils.Utils

class IGStatusAdapter(
    private val context: Context,
    private val statusItems: List<Any>
) : BaseAdapter() {

    override fun getCount(): Int = statusItems.size + 1 // +1 for "My Status"

    override fun getItem(position: Int): Any? {
        return if (position == 0) null else statusItems[position - 1]
    }

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: createStatusItemView(parent)
        
        if (position == 0) {
            bindMyStatusView(view)
        } else {
            bindStatusView(view, statusItems[position - 1])
        }
        
        return view
    }

    private fun createStatusItemView(parent: ViewGroup): View {
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            val params = LinearLayout.LayoutParams(
                Utils.dpToPx(72f).toInt(),
                Utils.dpToPx(90f).toInt()
            )
            layoutParams = params
        }
        
        val statusCircle = ImageView(context).apply {
            val circleParams = LinearLayout.LayoutParams(
                Utils.dpToPx(56f).toInt(),
                Utils.dpToPx(56f).toInt()
            )
            circleParams.gravity = android.view.Gravity.CENTER
            layoutParams = circleParams
            tag = "status_circle"
        }
        
        val statusLabel = TextView(context).apply {
            gravity = android.view.Gravity.CENTER
            textSize = 12f
            val textParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            textParams.topMargin = Utils.dpToPx(4f).toInt()
            layoutParams = textParams
            tag = "status_label"
        }
        
        container.addView(statusCircle)
        container.addView(statusLabel)
        
        return container
    }

    private fun bindMyStatusView(view: View) {
        val container = view as LinearLayout
        
        // Add extra left margin for "My Status"
        val params = container.layoutParams as LinearLayout.LayoutParams
        params.setMargins(Utils.dpToPx(16f).toInt(), 0, Utils.dpToPx(8f).toInt(), 0)
        container.layoutParams = params
        
        val statusCircle = view.findViewWithTag<ImageView>("status_circle")
        val statusLabel = view.findViewWithTag<TextView>("status_label")
        
        statusLabel.text = "My status"
        // Set user's profile picture
        statusCircle.setImageDrawable(getUserStatusDrawable())
    }

    private fun bindStatusView(view: View, statusItem: Any) {
        val container = view as LinearLayout
        
        // Normal margin for other status items
        val params = container.layoutParams as LinearLayout.LayoutParams
        params.setMargins(Utils.dpToPx(8f).toInt(), 0, Utils.dpToPx(8f).toInt(), 0)
        container.layoutParams = params
        
        val statusCircle = view.findViewWithTag<ImageView>("status_circle")
        val statusLabel = view.findViewWithTag<TextView>("status_label")
        
        try {
            val contactName = de.robv.android.xposed.XposedHelpers.getObjectField(statusItem, "contactName") as? String ?: ""
            val contactJid = de.robv.android.xposed.XposedHelpers.getObjectField(statusItem, "contactJid")
            
            statusLabel.text = contactName
            statusCircle.setImageDrawable(getContactStatusDrawable(contactJid))
        } catch (e: Throwable) {
            statusLabel.text = "Status"
        }
    }

    private fun getUserStatusDrawable(): android.graphics.drawable.Drawable {
        return try {
            val meClass = de.robv.android.xposed.XposedHelpers.findClass("com.whatsapp.Me", context.classLoader)
            val jid = de.robv.android.xposed.XposedHelpers.callStaticMethod(meClass, "getMeJid")
            getContactStatusDrawable(jid)
        } catch (e: Throwable) {
            context.resources.getDrawable(android.R.drawable.ic_menu_gallery, null)
        }
    }

    private fun getContactStatusDrawable(contactJid: Any?): android.graphics.drawable.Drawable {
        return try {
            val contactManagerClass = de.robv.android.xposed.XposedHelpers.findClass(
                "com.whatsapp.ContactManager",
                context.classLoader
            )
            val manager = de.robv.android.xposed.XposedHelpers.callStaticMethod(contactManagerClass, "getInstance")
            val bitmap = de.robv.android.xposed.XposedHelpers.callMethod(manager, "getPhotoBitmap", contactJid)
            if (bitmap != null) {
                android.graphics.drawable.BitmapDrawable(context.resources, bitmap)
            } else {
                context.resources.getDrawable(android.R.drawable.ic_menu_gallery, null)
            }
        } catch (e: Throwable) {
            context.resources.getDrawable(android.R.drawable.ic_menu_gallery, null)
        }
    }
}
