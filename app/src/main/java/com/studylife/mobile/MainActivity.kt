package com.studylife.mobile

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    private val requestPermissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(36,48,36,36); gravity=Gravity.CENTER_HORIZONTAL }
        root.addView(TextView(this).apply { text="Study Life Mobile"; textSize=28f })
        root.addView(TextView(this).apply { text="Tracks phone activity only after you grant permission. YouTube is recorded as Wasted. GPS locations are stored locally and can be synced over your home Wi-Fi."; textSize=16f; setPadding(0,20,0,20) })
        val desktop = EditText(this).apply { hint="Desktop address, e.g. 192.168.1.10:9876"; setText(getSharedPreferences("settings",0).getString("desktop", "")) }
        root.addView(desktop, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        root.addView(Button(this).apply { text="Save desktop address"; setOnClickListener { getSharedPreferences("settings",0).edit().putString("desktop",desktop.text.toString()).apply(); toast("Saved") } })
        root.addView(Button(this).apply { text="Grant usage access"; setOnClickListener { startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) } })
        root.addView(Button(this).apply { text="Start phone tracking"; setOnClickListener { requestNeeded(); ContextCompat.startForegroundService(this@MainActivity, Intent(this@MainActivity, TrackingService::class.java)); toast("Tracking started") } })
        root.addView(Button(this).apply { text="Stop tracking"; setOnClickListener { stopService(Intent(this@MainActivity, TrackingService::class.java)); toast("Tracking stopped") } })
        setContentView(root)
    }
    private fun requestNeeded(){ requestPermissions.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.POST_NOTIFICATIONS)) }
    private fun toast(text:String)=Toast.makeText(this,text,Toast.LENGTH_SHORT).show()
}
