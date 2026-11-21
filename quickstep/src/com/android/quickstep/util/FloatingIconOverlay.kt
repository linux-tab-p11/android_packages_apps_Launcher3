// SPDX-License-Identifier: Apache-2.0

package com.android.quickstep.util

import android.graphics.PixelFormat
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
import android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
import android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
import android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
import android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
import android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
import android.view.WindowManager.LayoutParams.MATCH_PARENT
import android.view.WindowManager.LayoutParams.TYPE_NAVIGATION_BAR_PANEL
import android.widget.FrameLayout
import com.android.launcher3.Launcher

/**
 * A transparent window above the taskbar, covering the screen like the root view of the
 * launcher, for the floating icon of an app that closes to an icon of the taskbar: in the window
 * of the launcher the icon would slide under the taskbar. The window exists only while it holds
 * views, so that it adds no layer to compose otherwise.
 */
class FloatingIconOverlay(private val launcher: Launcher) {

    private var root: FrameLayout? = null
    private var windowManager: WindowManager? = null

    /** The parent for floating views, adding the window if needed */
    fun acquire(): ViewGroup {
        root?.let {
            return it
        }
        val context =
            launcher.createWindowContext(launcher.display!!, TYPE_NAVIGATION_BAR_PANEL, null)
        val wm = context.getSystemService(WindowManager::class.java)
        val view = FrameLayout(launcher)
        view.setOnHierarchyChangeListener(
            object : ViewGroup.OnHierarchyChangeListener {
                override fun onChildViewAdded(parent: View, child: View) {}

                override fun onChildViewRemoved(parent: View, child: View) {
                    view.post { if (view.childCount == 0 && root == view) remove() }
                }
            }
        )
        val lp =
            WindowManager.LayoutParams(
                    MATCH_PARENT,
                    MATCH_PARENT,
                    TYPE_NAVIGATION_BAR_PANEL,
                    FLAG_NOT_FOCUSABLE or
                        FLAG_NOT_TOUCHABLE or
                        FLAG_LAYOUT_IN_SCREEN or
                        FLAG_LAYOUT_NO_LIMITS or
                        FLAG_HARDWARE_ACCELERATED,
                    PixelFormat.TRANSLUCENT,
                )
                .apply {
                    title = WINDOW_TITLE
                    gravity = Gravity.TOP or Gravity.START
                    layoutInDisplayCutoutMode = LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                    fitInsetsTypes = 0
                    windowAnimations = 0
                }
        wm.addView(view, lp)
        root = view
        windowManager = wm
        return view
    }

    private fun remove() {
        root?.let { windowManager?.removeViewImmediate(it) }
        root = null
        windowManager = null
    }

    private companion object {
        const val WINDOW_TITLE = "FloatingIconOverlay"
    }
}
