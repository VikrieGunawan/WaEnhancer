package com.wmods.wppenhacer.xposed.features.customization

import android.app.Activity
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.wmods.wppenhacer.views.IGStatusView
import com.wmods.wppenhacer.xposed.core.Feature
import com.wmods.wppenhacer.xposed.utils.Utils
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedHelpers

class IGStatus : Feature() {
    
    override fun initialize() {
        if (!prefs.getBoolean("igstatus", false)) return
        
        hookStatusView()
    }

    private fun hookStatusView() {
        try {
            val homeActivityClass = XposedHelpers.findClass(
                "com.whatsapp.HomeActivity",
                classLoader
            )
            
            XposedHelpers.findAndHookMethod(
                homeActivityClass,
                "onResume",
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val activity = param.thisObject as Activity
                        addIGStatusToHome(activity)
                    }
                }
            )
        } catch (e: Throwable) {
            logDebug("IGStatus hook failed: ${e.message}")
        }
    }

    private fun addIGStatusToHome(activity: Activity) {
        try {
            val rootView = activity.findViewById<ViewGroup>(android.R.id.content)
            val chatListContainer = findChatListContainer(rootView) ?: return
            
            val existingStatus = chatListContainer.findViewWithTag<View>("igstatus_view")
            if (existingStatus != null) return
            
            val statusView = createIGStatusView(activity)
            statusView.tag = "igstatus_view"
            
            val layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
            
            chatListContainer.addView(statusView, 0, layoutParams)
            
            statusView.post {
                if (statusView is IGStatusView) {
                    statusView.lockPosition()
                }
            }
        } catch (e: Throwable) {
            logDebug("Failed to add IGStatus: ${e.message}")
        }
    }

    private fun createIGStatusView(activity: Activity): View {
        val statusView = IGStatusView(activity)
        statusView.layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            Utils.dpToPx(90f).toInt()
        )
        
        loadStatusItems(activity, statusView)
        
        return statusView
    }

    private fun loadStatusItems(activity: Activity, statusView: IGStatusView) {
        try {
            val myStatusView = createMyStatusView(activity)
            statusView.addStatusView(myStatusView)
            
            val statusItems = getStatusItems(activity)
            statusItems?.forEach { item ->
                val itemView = createStatusItemView(activity, item)
                statusView.addStatusView(itemView)
            }
        } catch (e: Throwable) {
            logDebug("Failed to load status items: ${e.message}")
        }
    }

    private fun createMyStatusView(activity: Activity): View {
        val myStatusContainer = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            val params = LinearLayout.LayoutParams(
                Utils.dpToPx(72f).toInt(),
                Utils.dpToPx(90f).toInt()
            )
            params.setMargins(Utils.dpToPx(16f).toInt(), 0, Utils.dpToPx(8f).toInt(), 0)
            layoutParams = params
        }
        
        val statusCircle = ImageView(activity).apply {
            val circleParams = LinearLayout.LayoutParams(
                Utils.dpToPx(56f).toInt(),
                Utils.dpToPx(56f).toInt()
            )
            circleParams.gravity = android.view.Gravity.CENTER
            layoutParams = circleParams
            
            setImageDrawable(getUserStatusDrawable(activity))
        }
        
        val myStatusLabel = TextView(activity).apply {
            text = "My status"
            gravity = android.view.Gravity.CENTER
            textSize = 12f
            val textParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            textParams.topMargin = Utils.dpToPx(4f).toInt()
            layoutParams = textParams
        }
        
        myStatusContainer.addView(statusCircle)
        myStatusContainer.addView(myStatusLabel)
        
        return myStatusContainer
    }

    private fun createStatusItemView(activity: Activity, statusItem: Any): View {
        val statusContainer = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            val params = LinearLayout.LayoutParams(
                Utils.dpToPx(72f).toInt(),
                Utils.dpToPx(90f).toInt()
            )
            params.setMargins(Utils.dpToPx(8f).toInt(), 0, Utils.dpToPx(8f).toInt(), 0)
            layoutParams = params
        }
        
        val statusCircle = ImageView(activity).apply {
            val circleParams = LinearLayout.LayoutParams(
                Utils.dpToPx(56f).toInt(),
                Utils.dpToPx(56f).toInt()
            )
            circleParams.gravity = android.view.Gravity.CENTER
            layoutParams = circleParams
            
            val contactJid = XposedHelpers.getObjectField(statusItem, "contactJid")
            setImageDrawable(getContactStatusDrawable(activity, contactJid))
        }
        
        val statusLabel = TextView(activity).apply {
            val contactName = XposedHelpers.getObjectField(statusItem, "contactName") as? String ?: ""
            text = contactName
            gravity = android.view.Gravity.CENTER
            textSize = 12f
            val textParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            textParams.topMargin = Utils.dpToPx(4f).toInt()
            layoutParams = textParams
        }
        
        statusContainer.addView(statusCircle)
        statusContainer.addView(statusLabel)
        
        return statusContainer
    }

    private fun findChatListContainer(rootView: ViewGroup): ViewGroup? {
        return try {
            val recyclerViewClass = XposedHelpers.findClass(
                "androidx.recyclerview.widget.RecyclerView",
                classLoader
            )
            
            for (i in 0 until rootView.childCount) {
                val child = rootView.getChildAt(i)
                if (recyclerViewClass.isInstance(child)) {
                    return child.parent as? ViewGroup
                }
            }
            null
        } catch (e: Throwable) {
            null
        }
    }

    private fun getStatusItems(activity: Activity): List<Any>? {
        return try {
            val statusProviderClass = XposedHelpers.findClass(
                "com.whatsapp.status.StatusProvider",
                classLoader
            )
            val getInstanceMethod = XposedHelpers.findMethodExactIfExists(
                statusProviderClass,
                "getInstance"
            )
            if (getInstanceMethod != null) {
                val provider = XposedHelpers.callStaticMethod(statusProviderClass, "getInstance")
                XposedHelpers.callMethod(provider, "getStatusItems") as? List<Any>
            } else null
        } catch (e: Throwable) {
            null
        }
    }

    private fun getUserStatusDrawable(activity: Activity): Drawable {
        return try {
            val meClass = XposedHelpers.findClass("com.whatsapp.Me", classLoader)
            val jid = XposedHelpers.callStaticMethod(meClass, "getMeJid")
            getContactStatusDrawable(activity, jid)
        } catch (e: Throwable) {
            activity.resources.getDrawable(android.R.drawable.ic_menu_gallery, null)
        }
    }

    private fun getContactStatusDrawable(activity: Activity, contactJid: Any?): Drawable {
        return try {
            val contactManagerClass = XposedHelpers.findClass(
                "com.whatsapp.ContactManager",
                classLoader
            )
            val getInstanceMethod = XposedHelpers.findMethodExactIfExists(
                contactManagerClass,
                "getInstance"
            )
            if (getInstanceMethod != null) {
                val manager = XposedHelpers.callStaticMethod(contactManagerClass, "getInstance")
                val bitmap = XposedHelpers.callMethod(manager, "getPhotoBitmap", contactJid)
                if (bitmap != null) {
                    BitmapDrawable(activity.resources, bitmap)
                } else {
                    activity.resources.getDrawable(android.R.drawable.ic_menu_gallery, null)
                }
            } else {
                activity.resources.getDrawable(android.R.drawable.ic_menu_gallery, null)
            }
        } catch (e: Throwable) {
            activity.resources.getDrawable(android.R.drawable.ic_menu_gallery, null)
        }
    }

    override fun dispose() {
    }
}
