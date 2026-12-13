package com.example.approtatex

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: AppAdapter
    private lateinit var btnStart: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnStart = findViewById(R.id.btnStart)
        val recycler = findViewById<RecyclerView>(R.id.recycler)
        
        val installedApps = loadApps()
        adapter = AppAdapter(installedApps)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        btnStart.setOnClickListener {
            if (checkPermissions()) {
                startRotationService()
            }
        }
    }

    private fun loadApps(): List<AppInfo> {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val infos = if (Build.VERSION.SDK_INT >= 33) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
        return infos.map { AppInfo(it.activityInfo.packageName, it.loadLabel(pm).toString()) }
            .filter { it.packageName != packageName }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    private fun checkPermissions(): Boolean {
        // Cek izin Overlay (Tombol Melayang)
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Izinkan 'Tampilkan di atas aplikasi lain' dulu!", Toast.LENGTH_LONG).show()
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivity(intent)
            return false
        }

        // Cek izin Notifikasi (Android 13+)
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            return false
        }
        return true
    }

    private fun startRotationService() {
        val selected = adapter.getSelectedApps()
        if (selected.isEmpty()) {
            Toast.makeText(this, "Pilih minimal 1 aplikasi!", Toast.LENGTH_SHORT).show()
            return
        }
        Prefs.saveSelected(this, selected)
        
        // Jalankan Service
        val serviceIntent = Intent(this, RotationService::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
        
        // Sembunyikan aplikasi (minimize) agar user langsung lihat tombol melayang
        moveTaskToBack(true) 
    }
}
