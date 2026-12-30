package com.samir.ffvoice

import android.app.*
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.*
import android.widget.*

class FloatingService : Service() {
    private var window: WindowManager? = null
    private var view: View? = null
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onCreate() { super.onCreate(); startForeground(42, notification()); showPanel() }
    private fun notification(): Notification {
        if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel("ffvoice", "FF VOICE", NotificationManager.IMPORTANCE_LOW))
        return if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, "ffvoice").setContentTitle("FF VOICE running").setContentText("Floating control panel active").setSmallIcon(android.R.drawable.ic_btn_speak_now).build() else Notification.Builder(this).setContentTitle("FF VOICE running").setSmallIcon(android.R.drawable.ic_btn_speak_now).build()
    }
    private fun showPanel() {
        window = getSystemService(WINDOW_SERVICE) as WindowManager
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(14,12,14,12); setBackgroundColor(0xee0d174b.toInt()) }
        val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        head.addView(TextView(this).apply { text = "👑 FF VOICE"; textSize = 16f; setTextColor(0xff22dcf2.toInt()) }, LinearLayout.LayoutParams(0,-2,1f))
        head.addView(small("S") { })
        head.addView(small("■") { stopSelf() }) // Close 1: stop service/app floating feature
        head.addView(small("—") { window?.removeView(box); stopForeground(STOP_FOREGROUND_REMOVE); stopSelf() }) // Close 2: hide menu
        box.addView(head)
        box.addView(small("🎙 Voice OFF / Inject unavailable") { Toast.makeText(this,"System-wide microphone replacement needs OS/root support",Toast.LENGTH_LONG).show() })
        box.addView(small("♫ Voice Library") { Toast.makeText(this,"Open FF VOICE to manage saved audio",Toast.LENGTH_SHORT).show() })
        val lp = WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.START; x = 24; y = 180 }
        box.setOnTouchListener(object : View.OnTouchListener { var sx=0f; var sy=0f; var ox=0; var oy=0; override fun onTouch(v: View, e: MotionEvent): Boolean { when(e.action) { MotionEvent.ACTION_DOWN -> { sx=e.rawX; sy=e.rawY; ox=lp.x; oy=lp.y; return true }; MotionEvent.ACTION_MOVE -> { lp.x=ox+(e.rawX-sx).toInt(); lp.y=oy+(e.rawY-sy).toInt(); window?.updateViewLayout(box,lp); return true } }; return false } })
        view = box; window?.addView(box, lp)
    }
    private fun small(label: String, action: () -> Unit) = TextView(this).apply { text=label; textSize=14f; setTextColor(Color.WHITE); setPadding(12,12,12,12); setOnClickListener { action() } }
    override fun onDestroy() { try { view?.let { window?.removeView(it) } } catch (_: Exception) {}; view=null; super.onDestroy() }
}
