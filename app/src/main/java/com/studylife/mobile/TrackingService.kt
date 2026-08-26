package com.studylife.mobile

import android.app.*
import android.content.*
import android.content.pm.ServiceInfo
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.*
import android.app.usage.UsageStatsManager
import androidx.core.app.NotificationCompat
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

class TrackingService: Service(), LocationListener {
    private val handler=Handler(Looper.getMainLooper()); private var last=System.currentTimeMillis()
    private val tick=object:Runnable { override fun run(){ collectUsage(); handler.postDelayed(this,60_000) } }
    override fun onStartCommand(i:Intent?,flags:Int,startId:Int):Int { startForeground(11,notification(),ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION); try { (getSystemService(LOCATION_SERVICE) as LocationManager).requestLocationUpdates(LocationManager.GPS_PROVIDER,60_000,25f,this) } catch(_:SecurityException){}; handler.post(tick); return START_STICKY }
    private fun notification():Notification { val channel=NotificationChannel("tracking","Study Life tracking",NotificationManager.IMPORTANCE_LOW); (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel); return NotificationCompat.Builder(this,"tracking").setSmallIcon(android.R.drawable.ic_menu_mylocation).setContentTitle("Study Life Mobile is tracking").setContentText("Usage and location tracking are active").build() }
    private fun collectUsage(){ val now=System.currentTimeMillis(); val manager=getSystemService(USAGE_STATS_SERVICE) as UsageStatsManager; val stats=manager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY,last,now); last=now; for(s in stats){ val sec=s.totalTimeInForeground/1000; if(sec>0){ val name=s.packageName; val type=if(name.contains("youtube"))"Wasted" else "Other"; sync("usage",name,type,sec.toString(),"") } } }
    override fun onLocationChanged(l:Location){ sync("location","gps","", "", "${l.latitude},${l.longitude},${l.accuracy}") }
    private fun sync(kind:String,app:String,type:String,seconds:String,location:String){ val host=getSharedPreferences("settings",0).getString("desktop","") ?: return; if(host.isBlank())return; Thread { try { val c=URL("http://$host/mobile").openConnection() as HttpURLConnection; c.requestMethod="POST"; c.doOutput=true; c.setRequestProperty("Content-Type","application/x-www-form-urlencoded"); OutputStreamWriter(c.outputStream).use{it.write("kind=$kind&app=$app&type=$type&seconds=$seconds&location=$location&time="+System.currentTimeMillis())}; c.inputStream.close() }catch(_:Exception){} }.start() }
    override fun onBind(i:Intent?)=null
    override fun onDestroy(){handler.removeCallbacks(tick);super.onDestroy()}
}
