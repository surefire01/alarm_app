package com.example.alarm_app

import android.app.*
import android.content.*
import android.os.Build
import android.os.Bundle
import io.flutter.embedding.android.FlutterActivity
import io.flutter.plugin.common.MethodChannel
import java.util.*

class MainActivity: FlutterActivity() {
    private val CHANNEL = "alarm_channel"

    override fun configureFlutterEngine(flutterEngine: io.flutter.embedding.engine.FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL).setMethodCallHandler {
            call, result ->
            if (call.method == "setAlarm") {
                val args = call.arguments as Map<String, Int>
                setAlarm(args)
                result.success(null)
            }
        }
    }
    private fun setAlarm(args: Map<String, Any>) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, (args["year"] as Int))
            set(Calendar.MONTH, (args["month"] as Int) - 1)
            set(Calendar.DAY_OF_MONTH, (args["day"] as Int))
            set(Calendar.HOUR_OF_DAY, (args["hour"] as Int))
            set(Calendar.MINUTE, (args["minute"] as Int))
            set(Calendar.SECOND, 0)
        }
        val intervalMillis = (args["intervalMillis"] as? Int) ?: 0
    
        val intent = Intent(applicationContext, AlarmReceiver::class.java)
        intent.putExtra("intervalMillis", intervalMillis)
        val pendingIntent = PendingIntent.getBroadcast(
            applicationContext, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
    
        if (intervalMillis > 0) {
            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                intervalMillis.toLong(),
                pendingIntent
            )
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent
                )
            }
        }
    }
}