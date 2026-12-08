package com.shadowcore.stockfishfloating

import android.app.*
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.*
import android.webkit.*
import android.widget.FrameLayout
import android.widget.TextView

class FloatingBoardService : Service() {
    private lateinit var wm: WindowManager
    private var panel: View? = null
    private var expanded = true
    private lateinit var params: WindowManager.LayoutParams

    override fun onCreate() {
        super.onCreate()
        startForeground(7, notification())
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val root = FrameLayout(this)
        val web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            webViewClient = WebViewClient()
            addJavascriptInterface(BoardBridge(), "AndroidBoard")
            loadUrl("file:///android_asset/board.html")
        }
        root.addView(web, FrameLayout.LayoutParams(-1, -1))
        params = WindowManager.LayoutParams(
            dp(340), dp(480),
            if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.END; x = dp(12); y = dp(90) }
        panel = root
        wm.addView(root, params)
    }

    inner class BoardBridge {
        @JavascriptInterface fun resize(expand: Boolean) {
            expanded = expand
            android.os.Handler(mainLooper).post {
                params.width = dp(if (expanded) 340 else 190)
                params.height = dp(if (expanded) 480 else 58)
                wm.updateViewLayout(panel, params)
            }
        }
        @JavascriptInterface fun moveWindow(dx: Int, dy: Int) {
            android.os.Handler(mainLooper).post {
                params.x = (params.x - dx).coerceAtLeast(0)
                params.y = (params.y + dy).coerceAtLeast(0)
                wm.updateViewLayout(panel, params)
            }
        }
        @JavascriptInterface fun close() { stopSelf() }
    }

    private fun notification(): Notification {
        val channel = "floating_chess"
        if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel(channel, "Floating chessboard", NotificationManager.IMPORTANCE_LOW))
        return Notification.Builder(this, channel)
            .setContentTitle("Stockfish Floating Chess")
            .setContentText("Your floating chessboard is active")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .build()
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    override fun onDestroy() { panel?.let { wm.removeView(it) }; panel = null; super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}
