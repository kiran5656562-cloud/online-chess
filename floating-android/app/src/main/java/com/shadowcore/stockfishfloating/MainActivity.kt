package com.shadowcore.stockfishfloating

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
        }
        layout.addView(TextView(this).apply {
            text = "Stockfish Floating Chess\n\nAllow display over other apps, then start the floating board. Enter opponent moves manually; Stockfish suggests a reply."
            textSize = 18f
            gravity = Gravity.CENTER
        })
        layout.addView(Button(this).apply {
            text = "1. Grant overlay permission"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                } else startBoard()
            }
        })
        layout.addView(Button(this).apply {
            text = "2. Start floating chessboard"
            setOnClickListener { if (Settings.canDrawOverlays(this@MainActivity)) startBoard() else startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))) }
        })
        setContentView(layout)
    }
    private fun startBoard() {
        startForegroundService(Intent(this, FloatingBoardService::class.java))
        finish()
    }
}
