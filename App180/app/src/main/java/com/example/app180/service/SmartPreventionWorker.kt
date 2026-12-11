package com.example.app180.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.app180.MainActivity
import java.util.Calendar

class SmartPreventionWorker(private val context: Context, workerParams: WorkerParameters) : Worker(context, workerParams) {

    override fun doWork(): Result {
        val sharedPrefs = context.getSharedPreferences("App180Prefs", Context.MODE_PRIVATE)
        val currentStreak = sharedPrefs.getInt("currentStreak", 0)
        
        // Smart Logic
        // In a real app we'd query a database of falls, here we use heuristics
        val cal = Calendar.getInstance()
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val isWeekend = dayOfWeek == Calendar.FRIDAY || dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY
        
        var message = "☀️ Tu devocional de hoy ya está listo, dedica un minuto a Dios."
        
        if (currentStreak == 0 && isWeekend) {
            message = "Sabemos que los fines de semana son difíciles. Recuerda que Dios es tu fortaleza. ¡No estás solo!"
        } else if (currentStreak > 0 && currentStreak % 5 == 0) {
            message = "¡Increíble! Llevas $currentStreak días limpio. Sigue adelante, un día a la vez."
        }

        sendNotification("180 - Escudo Activo", message)

        return Result.success()
    }

    private fun sendNotification(title: String, message: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "app180_daily_channel"
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Recordatorios Diarios", NotificationManager.IMPORTANCE_DEFAULT)
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Fallback icon
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1, notification)
    }
}
