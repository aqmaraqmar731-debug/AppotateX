package com.example.approtatex

import android.app.*
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat

class RotationService : Service() {

    private var apps: List<AppInfo> = emptyList()
    
    // Variabel untuk melacak posisi aplikasi dan putaran
    private var currentIndex = 0
    private var currentCycle = 1 

    private lateinit var windowManager: WindowManager
    private var floatingView: View? = null
    private lateinit var params: WindowManager.LayoutParams
    private var tvNextApp: TextView? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        apps = Prefs.loadSelected(this)
        
        if (apps.isEmpty()) {
            stopSelf()
            return START_NOT_STICKY
        }

        // Reset index dan putaran setiap kali service dijalankan
        currentIndex = 0
        currentCycle = 1

        startForeground(1, createNotification())
        showFloatingMenu()

        return START_STICKY
    }

    private fun showFloatingMenu() {
        if (floatingView != null) return

        floatingView = LayoutInflater.from(this).inflate(R.layout.floating_menu, null)
        tvNextApp = floatingView?.findViewById(R.id.tvNextApp)
        
        updateNextAppText() 

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 300
        }

        floatingView?.findViewById<View>(R.id.root_layout)?.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f

            override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                when (event?.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX + (event.rawX - initialTouchX).toInt()
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager.updateViewLayout(floatingView, params)
                        return true
                    }
                }
                return false
            }
        })

        floatingView?.findViewById<Button>(R.id.btnNext)?.setOnClickListener {
            triggerNextApp()
        }

        floatingView?.findViewById<Button>(R.id.btnClose)?.setOnClickListener {
            stopSelf()
        }

        windowManager.addView(floatingView, params)
    }

    private fun updateNextAppText() {
        if (apps.isEmpty()) return
        val nextApp = apps[currentIndex]
        // Format: Putaran [X] | [Y]/[Total]: [Nama App]
        tvNextApp?.text = "Putaran $currentCycle | ${currentIndex + 1}/${apps.size}: ${nextApp.label}"
    }

    private fun triggerNextApp() {
        if (apps.isEmpty()) return
        
        // 1. Buka aplikasi yang sedang aktif
        val nextApp = apps[currentIndex]
        openApp(nextApp)
        
        // 2. Majukan index ke aplikasi berikutnya
        currentIndex++
        
        // 3. Jika index sudah melebihi jumlah aplikasi, reset ke 0 dan tambah putaran
        if (currentIndex >= apps.size) {
            currentIndex = 0
            currentCycle++
        }
        
        // 4. Perbarui teks di layar
        updateNextAppText() 
    }

    private fun openApp(app: AppInfo) {
        val launchIntent = packageManager.getLaunchIntentForPackage(app.packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                startActivity(launchIntent)
            } catch (e: Exception) {
                Toast.makeText(this, "Gagal buka aplikasi", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Aplikasi tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun createNotification(): Notification {
        val channelId = "rotate_service"
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(channelId, "AppRotateX", NotificationManager.IMPORTANCE_LOW)
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("AppRotateX Aktif")
            .setContentText("Tombol melayang siap digunakan")
            .setSmallIcon(android.R.drawable.ic_menu_rotate)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (floatingView != null) {
            windowManager.removeView(floatingView)
            floatingView = null
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}